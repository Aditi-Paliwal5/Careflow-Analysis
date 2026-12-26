package com.careflow.domain;

public record Provider(
        long providerId,
        String providerName,
        String specialty,
        String departmentName,
        String licenseNumber,
        String status) {}
