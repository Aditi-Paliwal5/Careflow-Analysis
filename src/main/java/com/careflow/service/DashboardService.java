package com.careflow.service;

import com.careflow.repository.ClinicalRepository;

import java.util.*;

public class DashboardService {
    private final ClinicalRepository repo;
    private final DataQualityService quality;

    public DashboardService(
            ClinicalRepository repo, ReportService reports, DataQualityService quality) {
        this.repo = repo;
        this.quality = quality;
    }

    public Map<String, Object> metrics() {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("Total Patients", repo.count("SELECT COUNT(*) FROM patients"));
        m.put(
                "Recent Encounters",
                repo.count(
                        "SELECT COUNT(*) FROM encounters WHERE"
                            + " admission_date>=DATEADD('DAY',-30,CURRENT_DATE)"));
        m.put(
                "Active Providers",
                repo.count("SELECT COUNT(*) FROM providers WHERE status='ACTIVE'"));
        m.put(
                "Abnormal Labs",
                repo.count("SELECT COUNT(*) FROM lab_results WHERE abnormal_flag='Y'"));
        m.put(
                "Readmission Rate",
                String.format(
                        "%.1f%%",
                        repo.scalarDouble(
                                "WITH ordered AS (SELECT"
                                    + " patient_id,admission_date,LAG(discharge_date)"
                                    + " OVER(PARTITION BY patient_id ORDER BY admission_date)"
                                    + " prev_discharge FROM encounters) SELECT 100.0*SUM(CASE WHEN"
                                    + " prev_discharge IS NOT NULL AND"
                                    + " DATEDIFF('DAY',prev_discharge,admission_date) BETWEEN 0 AND"
                                    + " 30 THEN 1 ELSE 0 END)/COUNT(*) FROM ordered")));
        m.put("Data Quality Issues", quality.issues().size());
        return m;
    }
}
