package com.careflow.domain;

public record Medication(
        long medicationId,
        long patientId,
        long encounterId,
        String medicationName,
        String dosage,
        String frequency,
        String startDate,
        String endDate,
        String prescribingProvider) {}
