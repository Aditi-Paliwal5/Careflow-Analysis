package com.careflow.domain;

public record Patient(
        long patientId,
        String medicalRecordNumber,
        String firstName,
        String lastName,
        String dateOfBirth,
        String gender,
        String phone,
        String email,
        String insurancePlan,
        String status,
        String createdAt,
        String updatedAt) {}
