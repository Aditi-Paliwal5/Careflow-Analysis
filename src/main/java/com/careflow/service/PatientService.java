package com.careflow.service;

import com.careflow.domain.Patient;
import com.careflow.exception.ValidationException;
import com.careflow.repository.ClinicalRepository;

import java.util.*;

public class PatientService {
    private final ClinicalRepository repo;

    public PatientService(ClinicalRepository repo) {
        this.repo = repo;
    }

    public List<Patient> search(String q) {
        return repo.searchPatients(q);
    }

    public Patient get(long id) {
        return repo.findPatient(id).orElseThrow(() -> new ValidationException("Patient not found"));
    }

    public long create(Patient p) {
        validate(p, true);
        long id = repo.createPatient(p);
        repo.audit(
                "system",
                "CREATE",
                "PATIENT",
                String.valueOf(id),
                "Created patient " + p.medicalRecordNumber());
        return id;
    }

    public void update(long id, Patient p) {
        validate(p, false);
        repo.updatePatient(id, p);
        repo.audit(
                "system", "UPDATE", "PATIENT", String.valueOf(id), "Updated demographic profile");
    }

    private void validate(Patient p, boolean checkMrn) {
        if (blank(p.medicalRecordNumber()) || !p.medicalRecordNumber().matches("MRN-[0-9]{5}"))
            throw new ValidationException("MRN must match MRN-00000 format");
        if (blank(p.firstName()) || blank(p.lastName()))
            throw new ValidationException("Patient first and last name are required");
        if (blank(p.dateOfBirth())) throw new ValidationException("Date of birth is required");
        if (checkMrn && repo.findPatientByMrn(p.medicalRecordNumber()).isPresent())
            throw new ValidationException("Duplicate MRN is not allowed");
    }

    private boolean blank(String s) {
        return s == null || s.isBlank();
    }
}
