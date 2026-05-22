package com.hospital.registration.dto;

public record DashboardStats(
        long departmentCount,
        long activeDoctorCount,
        long patientCount,
        long todayScheduleCount,
        long bookedAppointmentCount,
        long todayAppointmentCount
) {
}
