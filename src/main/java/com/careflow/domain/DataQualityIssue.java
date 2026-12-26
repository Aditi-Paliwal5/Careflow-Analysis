package com.careflow.domain;

public record DataQualityIssue(
        String severity,
        String issueType,
        String recordReference,
        String description,
        String recommendedAction) {}
