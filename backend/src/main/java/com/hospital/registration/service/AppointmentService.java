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
        Patient patient = patientRepository.findById(request.patientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        return createForPatient(patient, request.scheduleId(), request.note());
    }

    @Transactional
    public Appointment createPublic(PublicAppointmentRequest request) {
        String phone = PhoneNumbers.normalizeRequired(request.phone());
        Patient patient = patientRepository.findByPhone(phone)
                .orElseGet(Patient::new);
        if (patient.getId() != null && StringUtils.hasText(request.idCard())) {
            String currentIdCard = patient.getIdCard();
            if (StringUtils.hasText(currentIdCard) && !currentIdCard.equals(request.idCard())) {
                throw new BusinessException("This phone is already bound to another id card");
            }
            if (patientRepository.existsByIdCardAndIdNot(request.idCard(), patient.getId())) {
                throw new BusinessException("Patient id card already exists");
            }
        }
        if (patient.getId() == null && StringUtils.hasText(request.idCard()) && patientRepository.existsByIdCard(request.idCard())) {
            throw new BusinessException("Patient id card already exists");
        }
        patient.setName(request.patientName());
        patient.setGender(request.gender());
        patient.setPhone(phone);
        patient.setIdCard(StringUtils.hasText(request.idCard()) ? request.idCard().trim() : patient.getIdCard());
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
        String normalizedPhone = PhoneNumbers.normalizeRequired(phone);
        return appointmentRepository.findByPatientPhoneOrderByCreatedAtDesc(normalizedPhone);
    }

    @Transactional(readOnly = true)
    public List<Appointment> findForDoctorPortal(Long doctorId, String phone, AppointmentStatus status,
            LocalDate from, LocalDate to) {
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
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor not found"));
        String normalizedPhone = PhoneNumbers.normalizeRequired(phone);
        if (!normalizedPhone.equals(doctor.getPhone())) {
            throw new BusinessException("医生手机号校验失败");
        }
        return doctor;
    }

    private String generateAppointmentNo() {
        int random = ThreadLocalRandom.current().nextInt(1000, 10000);
        return "REG" + LocalDateTime.now().format(NO_FORMATTER) + random;
    }
}
