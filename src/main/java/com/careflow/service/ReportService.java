package com.careflow.service;

import com.careflow.domain.ReportRow;
import com.careflow.repository.ClinicalRepository;

import java.util.*;

public class ReportService {
    private final ClinicalRepository repo;

    public ReportService(ClinicalRepository repo) {
        this.repo = repo;
    }

    public Map<String, String> catalog() {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("daily-encounters", "Daily Encounter Report");
        m.put("patient-utilization", "Patient Utilization Report");
        m.put("provider-productivity", "Provider Productivity Report");
        m.put("department-performance", "Department Performance Report");
        m.put("abnormal-labs", "Abnormal Lab Result Report");
        m.put("diagnosis-trends", "Diagnosis Trend Report");
        m.put("medication-utilization", "Medication Utilization Report");
        m.put("readmissions", "Readmission Analysis Report");
        m.put("demographics", "Patient Demographic Analysis");
        m.put("data-quality", "Clinical Data Quality Report");
        return m;
    }

    public List<ReportRow> run(String id) {
        return switch (id) {
            case "daily-encounters" ->
                    repo.report(
                            "SELECT CAST(admission_date AS VARCHAR),COUNT(*),SUM(CASE WHEN"
                                + " status='CLOSED' THEN 1 ELSE 0 END),'closed encounters' FROM"
                                + " encounters GROUP BY admission_date ORDER BY admission_date DESC"
                                + " FETCH FIRST 30 ROWS ONLY");
            case "patient-utilization" ->
                    repo.report(
                            "SELECT p.last_name || ', ' ||"
                                + " p.first_name,COUNT(e.encounter_id),COUNT(DISTINCT"
                                + " dx.diagnosis_id),p.medical_record_number FROM patients p JOIN"
                                + " encounters e ON e.patient_id=p.patient_id LEFT JOIN diagnoses"
                                + " dx ON dx.encounter_id=e.encounter_id GROUP BY"
                                + " p.patient_id,p.last_name,p.first_name,p.medical_record_number"
                                + " HAVING COUNT(e.encounter_id)>=1 ORDER BY COUNT(e.encounter_id)"
                                + " DESC FETCH FIRST 25 ROWS ONLY");
            case "provider-productivity" ->
                    repo.report(
                            "SELECT pr.provider_name,COUNT(e.encounter_id),AVG(CASE WHEN"
                                + " e.discharge_date IS NULL THEN 0 ELSE"
                                + " DATEDIFF('DAY',e.admission_date,e.discharge_date)"
                                + " END),pr.specialty FROM providers pr LEFT JOIN encounters e ON"
                                + " e.provider_id=pr.provider_id GROUP BY"
                                + " pr.provider_id,pr.provider_name,pr.specialty ORDER BY"
                                + " COUNT(e.encounter_id) DESC");
            case "department-performance" ->
                    repo.report(
                            "SELECT d.department_name,COUNT(e.encounter_id),SUM(CASE WHEN"
                                + " l.abnormal_flag='Y' THEN 1 ELSE 0 END),'abnormal labs' FROM"
                                + " departments d LEFT JOIN encounters e ON"
                                + " e.department_id=d.department_id LEFT JOIN lab_results l ON"
                                + " l.encounter_id=e.encounter_id GROUP BY d.department_name ORDER"
                                + " BY COUNT(e.encounter_id) DESC");
            case "abnormal-labs" ->
                    repo.report(
                            "SELECT"
                                + " test_name,COUNT(*),AVG(CAST(REGEXP_REPLACE(result_value,'[^0-9.]','')"
                                + " AS DOUBLE)),unit || ' abnormal results' FROM lab_results WHERE"
                                + " abnormal_flag='Y' GROUP BY test_name,unit ORDER BY COUNT(*)"
                                + " DESC");
            case "diagnosis-trends" ->
                    repo.report(
                            "SELECT diagnosis_code || ' - ' ||"
                                + " diagnosis_description,COUNT(*),COUNT(DISTINCT"
                                + " e.patient_id),'unique patients' FROM diagnoses dx JOIN"
                                + " encounters e ON e.encounter_id=dx.encounter_id GROUP BY"
                                + " diagnosis_code,diagnosis_description ORDER BY COUNT(*) DESC"
                                + " FETCH FIRST 15 ROWS ONLY");
            case "medication-utilization" ->
                    repo.report(
                            "SELECT medication_name,COUNT(*),COUNT(DISTINCT patient_id),'patients"
                                + " prescribed' FROM medications GROUP BY medication_name ORDER BY"
                                + " COUNT(*) DESC");
            case "readmissions" ->
                    repo.report(
                            "WITH ordered AS (SELECT patient_id,admission_date,LAG(discharge_date)"
                                + " OVER(PARTITION BY patient_id ORDER BY admission_date)"
                                + " prev_discharge FROM encounters) SELECT p.last_name || ', ' ||"
                                + " p.first_name,COUNT(*),AVG(DATEDIFF('DAY',prev_discharge,admission_date)),'avg"
                                + " days from prior discharge' FROM ordered o JOIN patients p ON"
                                + " p.patient_id=o.patient_id WHERE prev_discharge IS NOT NULL AND"
                                + " DATEDIFF('DAY',prev_discharge,admission_date) BETWEEN 0 AND 30"
                                + " GROUP BY p.patient_id,p.last_name,p.first_name ORDER BY"
                                + " COUNT(*) DESC");
            case "demographics" ->
                    repo.report(
                            "SELECT"
                                + " gender,COUNT(*),AVG(DATEDIFF('YEAR',date_of_birth,CURRENT_DATE)),'average"
                                + " age' FROM patients GROUP BY gender ORDER BY gender");
            case "data-quality" ->
                    repo.report(
                            "SELECT issue_type,COUNT(*),CASE severity WHEN 'HIGH' THEN 3 WHEN"
                                + " 'MEDIUM' THEN 2 ELSE 1 END,severity FROM data_quality_v GROUP"
                                + " BY issue_type,severity ORDER BY 3 DESC,COUNT(*) DESC");
            default -> throw new IllegalArgumentException("Unknown report: " + id);
        };
    }
}
