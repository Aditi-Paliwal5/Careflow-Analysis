package com.careflow.domain;

public record Diagnosis(
        long diagnosisId,
        long encounterId,
        String code,
        String description,
        String diagnosisType,
        String diagnosisDate) {}
