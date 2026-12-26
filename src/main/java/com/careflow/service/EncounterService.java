package com.careflow.service;

import com.careflow.domain.*;
import com.careflow.exception.ValidationException;
import com.careflow.repository.ClinicalRepository;

import java.time.LocalDate;
import java.util.*;

public class EncounterService {
    private final ClinicalRepository repo;

    public EncounterService(ClinicalRepository repo) {
        this.repo = repo;
    }

    public List<Encounter> list(long patientId) {
        return repo.encounters(patientId);
    }

    public long create(
            long patientId,
            long providerId,
            String type,
            String admission,
            String discharge,
            long departmentId,
            String status) {
        if (repo.findPatient(patientId).isEmpty())
            throw new ValidationException("Patient does not exist");
        if (type == null || type.isBlank())
            throw new ValidationException("Encounter type is required");
        LocalDate admit = LocalDate.parse(admission);
        if (discharge != null && !discharge.isBlank() && LocalDate.parse(discharge).isBefore(admit))
            throw new ValidationException("Discharge cannot be before admission");
        long id =
                repo.createEncounter(
                        patientId,
                        providerId,
                        type,
                        admission,
                        discharge,
                        departmentId,
                        status == null ? "OPEN" : status);
        repo.audit(
                "system",
                "CREATE",
                "ENCOUNTER",
                String.valueOf(id),
                "Created " + type + " encounter");
        return id;
    }

    public List<Diagnosis> diagnoses(long patientId) {
        return repo.diagnoses(patientId);
    }

    public List<Medication> medications(long patientId) {
        return repo.medications(patientId);
    }

    public List<LabResult> labs(long patientId) {
        return repo.labs(patientId);
    }
}
