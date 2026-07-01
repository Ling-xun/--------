package com.hospital.registration.dto;

import com.hospital.registration.entity.Gender;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/**
 * 患者公开预约请求体。
 * 患者在首页提交个人信息和排班 id 后，由后端创建或更新患者档案并生成预约。
 */
public record PublicAppointmentRequest(
        // 首页表单中的就诊人姓名。
        @NotBlank @Size(max = 60) String patientName,
        @NotNull Gender gender,
        // 手机号用于创建患者档案，也用于后续查询预约。
        @NotBlank @Size(max = 30) String phone,
        // 身份证号可选；有值时会参与患者唯一性校验。
        @Size(max = 30) String idCard,
        LocalDate birthday,
        @Size(max = 200) String address,
        // 患者选择的具体医生排班。
        @NotNull Long scheduleId,
        @Size(max = 300) String note
) {
}
