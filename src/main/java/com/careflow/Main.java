package com.careflow;

import com.careflow.db.Database;
import com.careflow.repository.ClinicalRepository;
import com.careflow.service.*;
import com.careflow.web.Router;

public class Main {
    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getProperty("careflow.port", "8080"));
        Database db = new Database();
        db.initialize();
        ClinicalRepository repo = new ClinicalRepository(db);
        PatientService ps = new PatientService(repo);
        EncounterService es = new EncounterService(repo);
        ReportService rs = new ReportService(repo);
        DataQualityService qs = new DataQualityService(repo);
        DashboardService ds = new DashboardService(repo, rs, qs);
        new Router(port, ps, es, rs, qs, ds).start();
    }
}
