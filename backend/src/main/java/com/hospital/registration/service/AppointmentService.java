package com.hospital.registration.service;

import com.hospital.registration.dto.AppointmentCreateRequest;
import com.hospital.registration.dto.PublicAppointmentRequest;
import com.hospital.registration.entity.Appointment;
import com.hospital.registration.entity.AppointmentStatus;
import com.hospital.registration.entity.Doctor;
import com.hospital.registration.entity.DoctorSchedule;
import com.hospital.registration.entity.Patient;
import com.hospital.registration.exception.BusinessException;
import com.hospital.registration.exception.ResourceNotFoundException;
import com.hospital.registration.repository.AppointmentRepository;
import com.hospital.registration.repository.DoctorScheduleRepository;
import com.hospital.registration.repository.DoctorRepository;
import com.hospital.registration.repository.PatientRepository;
import com.hospital.registration.security.PasswordHasher;
import com.hospital.registration.util.IdCards;
import com.hospital.registration.util.PhoneNumbers;
import jakarta.persistence.criteria.Predicate;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * 挂号预约核心业务服务。
 * 负责预约创建、取消、完成、患者/医生门户查询等规则，是答辩时最核心的业务层。
 */
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final DateTimeFormatter NO_FORMATTER = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final AppointmentRepository appointmentRepository;
    private final DoctorScheduleRepository scheduleRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Transactional(readOnly = true)
    public List<Appointment> findAll(AppointmentStatus status, LocalDate visitDate, Long patientId) {
        // 后台现场挂号页支持按状态、就诊日期和患者过滤，三个条件都可为空。
        Specification<Appointment> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (visitDate != null) {
                predicates.add(criteriaBuilder.equal(root.get("visitDate"), visitDate));
            }
            if (patientId != null) {
                predicates.add(criteriaBuilder.equal(root.get("patient").get("id"), patientId));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        return appointmentRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional(readOnly = true)
    public Page<Appointment> findPage(AppointmentStatus status, LocalDate visitDate, Long patientId, Pageable pageable) {
        Specification<Appointment> spec = appointmentSpec(status, visitDate, patientId);
        return appointmentRepository.findAll(spec, pageable);
    }

    private Specification<Appointment> appointmentSpec(AppointmentStatus status, LocalDate visitDate, Long patientId) {
        // 使用 JPA Specification 组合动态查询条件，前端传什么筛什么。
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (visitDate != null) {
                predicates.add(criteriaBuilder.equal(root.get("visitDate"), visitDate));
            }
            if (patientId != null) {
                predicates.add(criteriaBuilder.equal(root.get("patient").get("id"), patientId));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
    }

    @Transactional(readOnly = true)
    public Appointment get(Long id) {
        return getById(id);
    }

    @Transactional
    public Appointment create(AppointmentCreateRequest request) {
        // 后台现场挂号必须基于已经存在的患者档案，避免同一患者重复建档。
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return createForPatient(patient, request.scheduleId(), request.note());
    }

    @Transactional
    public Appointment createPublic(PublicAppointmentRequest request) {
        // 公开预约会先按手机号找到或创建患者，保证同一手机号对应同一患者档案。
        String phone = PhoneNumbers.normalizeRequired(request.phone());
        String idCard = IdCards.normalizeOptional(request.idCard());
        Patient patient = patientRepository.findByPhone(phone)
                .orElseGet(Patient::new);
        if (patient.getId() != null && StringUtils.hasText(idCard)) {
            String currentIdCard = patient.getIdCard();
            if (StringUtils.hasText(currentIdCard) && !currentIdCard.equals(idCard)) {
                throw new BusinessException("This phone is already bound to another id card");
            }
            if (patientRepository.existsByIdCardAndIdNot(idCard, patient.getId())) {
                throw new BusinessException("Patient id card already exists");
            }
        }
        if (patient.getId() == null && StringUtils.hasText(idCard) && patientRepository.existsByIdCard(idCard)) {
            throw new BusinessException("Patient id card already exists");
        }
        patient.setName(request.patientName());
        patient.setGender(request.gender());
        patient.setPhone(phone);
        patient.setIdCard(StringUtils.hasText(idCard) ? idCard : patient.getIdCard());
        if (!StringUtils.hasText(patient.getPasswordHash())) {
            patient.setPasswordHash(PasswordHasher.hash("123456"));
        }
        patient.setBirthday(request.birthday());
        patient.setAddress(request.address());
        Patient savedPatient = patientRepository.save(patient);
        return createForPatient(savedPatient, request.scheduleId(), request.note());
    }

    @Transactional(readOnly = true)
    public Appointment findPublic(String appointmentNo, String phone) {
        String normalizedPhone = PhoneNumbers.normalizeRequired(phone);
        return appointmentRepository.findByAppointmentNoAndPatientPhone(appointmentNo, normalizedPhone)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }

    @Transactional(readOnly = true)
    public List<Appointment> findPublicByPhone(String phone) {
        // 公开查询只用手机号即可查看该手机号下的全部预约记录。
        String normalizedPhone = PhoneNumbers.normalizeRequired(phone);
        return appointmentRepository.findByPatientPhoneOrderByCreatedAtDesc(normalizedPhone);
    }

    @Transactional(readOnly = true)
    public List<Appointment> findForDoctorPortal(Long doctorId, String phone, AppointmentStatus status,
            LocalDate from, LocalDate to) {
        // 医生端按医生本人过滤预约，避免看到其他医生的就诊安排。
        validateDoctorAccess(doctorId, phone);
        Specification<Appointment> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("doctor").get("id"), doctorId));
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (from != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("visitDate"), from));
            }
            if (to != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("visitDate"), to));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        Sort sort = Sort.by("visitDate").ascending()
                .and(Sort.by("period").ascending())
                .and(Sort.by("createdAt").ascending());
        return appointmentRepository.findAll(spec, sort);
    }

    @Transactional
    public Appointment completeForDoctorPortal(Long id, Long doctorId, String phone) {
        validateDoctorAccess(doctorId, phone);
        Appointment appointment = getById(id);
        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new BusinessException("预约不属于当前医生");
        }
        return complete(id);
    }

    @Transactional(readOnly = true)
    public List<Appointment> findForPatientPortal(Long patientId, AppointmentStatus status, LocalDate from,
            LocalDate to) {
        // 患者中心只能查看自己的预约，可继续按状态和日期范围筛选。
        Specification<Appointment> spec = (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(criteriaBuilder.equal(root.get("patient").get("id"), patientId));
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }
            if (from != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("visitDate"), from));
            }
            if (to != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("visitDate"), to));
            }
            return criteriaBuilder.and(predicates.toArray(Predicate[]::new));
        };
        return appointmentRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "createdAt"));
    }

    @Transactional
    public Appointment cancelForPatientPortal(Long id, Long patientId) {
        Appointment appointment = getById(id);
        if (!appointment.getPatient().getId().equals(patientId)) {
            throw new BusinessException("预约不属于当前患者");
        }
        return cancel(id);
    }

    private Appointment createForPatient(Patient patient, Long scheduleId, String note) {
        // 对排班加悲观锁，避免多人同时抢最后一个号时 bookedSlots 统计不准确。
        DoctorSchedule schedule = scheduleRepository.findByIdForUpdate(scheduleId)
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));
        if (!Boolean.TRUE.equals(schedule.getEnabled())) {
            throw new BusinessException("Schedule is disabled");
        }
        if (schedule.getWorkDate().isBefore(LocalDate.now())) {
            throw new BusinessException("Cannot book a past schedule");
        }
        if (schedule.getBookedSlots() >= schedule.getTotalSlots()) {
            throw new BusinessException("Schedule has no remaining slots");
        }
        if (appointmentRepository.existsByPatientIdAndScheduleIdAndStatus(
                patient.getId(), schedule.getId(), AppointmentStatus.BOOKED)) {
            throw new BusinessException("Patient already booked this schedule");
        }

        // 创建预约和扣减余号放在同一个事务内，任何一步失败都会回滚。
        schedule.setBookedSlots(schedule.getBookedSlots() + 1);
        Appointment appointment = new Appointment();
        appointment.setAppointmentNo(generateAppointmentNo());
        appointment.setPatient(patient);
        appointment.setDoctor(schedule.getDoctor());
        appointment.setSchedule(schedule);
        appointment.setVisitDate(schedule.getWorkDate());
        appointment.setPeriod(schedule.getPeriod());
        appointment.setFee(schedule.getDoctor().getConsultationFee());
        appointment.setNote(note);
        appointment.setStatus(AppointmentStatus.BOOKED);
        scheduleRepository.save(schedule);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment cancel(Long id) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new BusinessException("Only booked appointments can be cancelled");
        }
        DoctorSchedule schedule = scheduleRepository.findByIdForUpdate(appointment.getSchedule().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Schedule not found"));
        // 取消预约需要归还号源，Math.max 防止异常数据导致余号变成负数。
        schedule.setBookedSlots(Math.max(0, schedule.getBookedSlots() - 1));
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointment.setCancelledAt(LocalDateTime.now());
        scheduleRepository.save(schedule);
        return appointmentRepository.save(appointment);
    }

    @Transactional
    public Appointment complete(Long id) {
        Appointment appointment = getById(id);
        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new BusinessException("Only booked appointments can be completed");
        }
        appointment.setStatus(AppointmentStatus.COMPLETED);
        return appointmentRepository.save(appointment);
    }

    private Appointment getById(Long id) {
        return appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment not found"));
    }

    private Doctor validateDoctorAccess(Long doctorId, String phone) {
        // 医生门户的轻量身份校验：医生 id 必须存在，手机号也必须与档案一致。
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        String normalizedPhone = PhoneNumbers.normalizeRequired(phone);
        if (!normalizedPhone.equals(doctor.getPhone())) {
            throw new BusinessException("医生手机号校验失败");
        }
        return doctor;
    }

    private String generateAppointmentNo() {
        // 预约号由时间戳加四位随机数组成，便于患者查询且基本避免重复。
        int random = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "REG" + LocalDateTime.now().format(NO_FORMATTER) + random;
    }
}
