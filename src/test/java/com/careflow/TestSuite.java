package com.careflow;

import com.careflow.db.Database;
import com.careflow.domain.*;
import com.careflow.repository.ClinicalRepository;
import com.careflow.service.*;

public class TestSuite {
    int passed = 0, failed = 0;

    public static void main(String[] a) {
        new TestSuite().run();
    }

    void run() {
        Database db =
                new Database(
                        "jdbc:h2:mem:testcareflow;MODE=Oracle;DATABASE_TO_UPPER=false;DB_CLOSE_DELAY=-1");
        db.initialize();
        ClinicalRepository repo = new ClinicalRepository(db);
        PatientService ps = new PatientService(repo);
        EncounterService es = new EncounterService(repo);
        ReportService rs = new ReportService(repo);
        DataQualityService qs = new DataQualityService(repo);
        test("patient search returns seeded data", () -> ok(ps.search("MRN-00001").size() == 1));
        test(
                "duplicate MRN validation",
                () -> {
                    try {
                        ps.create(
                                new Patient(
                                        0,
                                        "MRN-00001",
                                        "Test",
                                        "Dup",
                                        "1990-01-01",
                                        "Female",
                                        "555",
                                        "t@example.com",
                                        "Plan",
                                        "ACTIVE",
                                        null,
                                        null));
                        fail("expected duplicate");
                    } catch (RuntimeException x) {
                        ok(x.getMessage().contains("Duplicate"));
                    }
                });
        test(
                "encounter date validation",
                () -> {
                    try {
                        es.create(1, 1, "INPATIENT", "2026-03-10", "2026-03-01", 1, "CLOSED");
                        fail("expected date validation");
                    } catch (RuntimeException x) {
                        ok(x.getMessage().contains("Discharge"));
                    }
                });
        test("report catalog has ten reports", () -> ok(rs.catalog().size() == 10));
        test(
                "provider productivity report runs",
                () -> ok(!rs.run("provider-productivity").isEmpty()));
        test("readmission report query runs", () -> ok(rs.run("readmissions") != null));
        test(
                "data quality checks return findings",
                () ->
                        ok(
                                qs.issues().stream()
                                        .anyMatch(
                                                i -> i.issueType().equals("ABNORMAL_LAB_REVIEW"))));
        System.out.println("Tests passed: " + passed + ", failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    interface Block {
        void call() throws Exception;
    }

    void test(String n, Block b) {
        try {
            b.call();
            passed++;
            System.out.println("PASS " + n);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL " + n + ": " + t.getMessage());
            t.printStackTrace(System.out);
        }
    }

    void ok(boolean b) {
        if (!b) throw new AssertionError("assertion failed");
    }

    void fail(String m) {
        throw new AssertionError(m);
    }
}
