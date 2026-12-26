package com.careflow.domain;

public record LabResult(
        long labResultId,
        long patientId,
        long encounterId,
        String testName,
        String resultValue,
        String unit,
        String referenceRange,
        String abnormalFlag,
        String resultDate) {}
