package com.careflow.domain;

public record Encounter(
        long encounterId,
        long patientId,
        long providerId,
        String patientName,
        String providerName,
        String encounterType,
        String admissionDate,
        String dischargeDate,
        String departmentName,
        String status) {}
