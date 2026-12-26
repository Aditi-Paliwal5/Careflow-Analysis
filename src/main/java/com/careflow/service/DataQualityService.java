package com.careflow.service;

import com.careflow.domain.DataQualityIssue;
import com.careflow.repository.ClinicalRepository;

import java.util.*;

public class DataQualityService {
    private final ClinicalRepository repo;

    public DataQualityService(ClinicalRepository repo) {
        this.repo = repo;
    }

    public List<DataQualityIssue> issues() {
        return repo.dataQualityIssues();
    }
}
