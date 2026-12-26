package com.careflow.web;

import com.careflow.domain.*;

import java.util.*;

public class Pages {
    public static String layout(String t, String b) {
        return "<!doctype html><html><head><meta charset='utf-8'><meta name='viewport'"
                   + " content='width=device-width,initial-scale=1'><title>"
                + t
                + "</title><link rel='stylesheet'"
                + " href='/assets/styles.css'></head><body><nav><strong>CareFlow"
                + " Analytics</strong><a href='/'>Dashboard</a><a href='/patients'>Patients</a><a"
                + " href='/encounters'>Encounters</a><a href='/reports'>Reports</a><a"
                + " href='/quality'>Data Quality</a></nav><main>"
                + b
                + "</main></body></html>";
    }

    public static String dashboard(Map<String, Object> m, List<ReportRow> p, List<ReportRow> l) {
        StringBuilder cards = new StringBuilder("<section class='metrics'>");
        m.forEach(
                (k, v) ->
                        cards.append("<article><span>")
                                .append(k)
                                .append("</span><strong>")
                                .append(v)
                                .append("</strong></article>"));
        cards.append("</section>");
        return layout(
                "Dashboard",
                "<h1>Clinical Operations Dashboard</h1>"
                        + cards
                        + "<div class='grid'><section><h2>Provider Productivity</h2>"
                        + table(p)
                        + "</section><section><h2>Abnormal Lab Mix</h2>"
                        + table(l)
                        + "</section></div>");
    }

    public static String patients(List<Patient> rows, String q) {
        StringBuilder b =
                new StringBuilder(
                        "<h1>Patient Search</h1><form><input name='q' value='"
                                + e(q)
                                + "' aria-label='Search name or"
                                + " MRN'><button>Search</button></form><table><tr><th>MRN</th><th>Name</th><th>DOB</th><th>Insurance</th><th>Status</th></tr>");
        for (Patient p : rows)
            b.append("<tr><td><a href='/patients/")
                    .append(p.patientId())
                    .append("'>")
                    .append(p.medicalRecordNumber())
                    .append("</a></td><td>")
                    .append(e(p.lastName()))
                    .append(", ")
                    .append(e(p.firstName()))
                    .append("</td><td>")
                    .append(p.dateOfBirth())
                    .append("</td><td>")
                    .append(e(p.insurancePlan()))
                    .append("</td><td>")
                    .append(p.status())
                    .append("</td></tr>");
        return layout("Patients", b.append("</table>").toString());
    }

    public static String patient(
            Patient p,
            List<Encounter> en,
            List<Diagnosis> d,
            List<Medication> m,
            List<LabResult> l) {
        return layout(
                "Patient",
                "<h1>"
                        + e(p.firstName() + " " + p.lastName())
                        + "</h1><p><b>MRN:</b> "
                        + p.medicalRecordNumber()
                        + " | <b>DOB:</b> "
                        + p.dateOfBirth()
                        + " | <b>Insurance:</b> "
                        + e(p.insurancePlan())
                        + "</p><div class='grid'><section><h2>Encounter History</h2>"
                        + encounterTable(en)
                        + "</section><section><h2>Clinical Timeline</h2>"
                        + timeline(d, m, l)
                        + "</section></div>");
    }

    public static String encounters(List<Encounter> r) {
        return layout("Encounters", "<h1>Encounters</h1>" + encounterTable(r));
    }

    public static String reports(Map<String, String> c) {
        StringBuilder b = new StringBuilder("<h1>Reports</h1><section class='list'>");
        c.forEach(
                (id, n) ->
                        b.append("<a class='row' href='/reports/")
                                .append(id)
                                .append("'>")
                                .append(n)
                                .append("</a>"));
        return layout("Reports", b.append("</section>").toString());
    }

    public static String report(String n, List<ReportRow> r) {
        return layout(n, "<h1>" + e(n) + "</h1>" + table(r));
    }

    public static String quality(List<DataQualityIssue> rows) {
        StringBuilder b =
                new StringBuilder(
                        "<h1>Clinical Data Quality"
                            + " Report</h1><table><tr><th>Severity</th><th>Issue</th><th>Record</th><th>Description</th><th>Action</th></tr>");
        for (var r : rows)
            b.append("<tr><td><b>")
                    .append(r.severity())
                    .append("</b></td><td>")
                    .append(r.issueType())
                    .append("</td><td>")
                    .append(r.recordReference())
                    .append("</td><td>")
                    .append(e(r.description()))
                    .append("</td><td>")
                    .append(e(r.recommendedAction()))
                    .append("</td></tr>");
        return layout("Quality", b.append("</table>").toString());
    }

    public static String table(List<ReportRow> rows) {
        StringBuilder b =
                new StringBuilder(
                        "<table><tr><th>Label</th><th>Count</th><th>Metric</th><th>Detail</th></tr>");
        for (var r : rows)
            b.append("<tr><td>")
                    .append(e(r.label()))
                    .append("</td><td>")
                    .append(r.countValue())
                    .append("</td><td>")
                    .append(String.format("%.2f", r.metricValue()))
                    .append("</td><td>")
                    .append(e(r.detail()))
                    .append("</td></tr>");
        return b.append("</table>").toString();
    }

    static String encounterTable(List<Encounter> rows) {
        StringBuilder b =
                new StringBuilder(
                        "<table><tr><th>ID</th><th>Patient</th><th>Provider</th><th>Type</th><th>Admission</th><th>Department</th><th>Status</th></tr>");
        for (var x : rows)
            b.append("<tr><td>")
                    .append(x.encounterId())
                    .append("</td><td>")
                    .append(e(x.patientName()))
                    .append("</td><td>")
                    .append(e(x.providerName()))
                    .append("</td><td>")
                    .append(x.encounterType())
                    .append("</td><td>")
                    .append(x.admissionDate())
                    .append("</td><td>")
                    .append(e(x.departmentName()))
                    .append("</td><td>")
                    .append(x.status())
                    .append("</td></tr>");
        return b.append("</table>").toString();
    }

    static String timeline(List<Diagnosis> d, List<Medication> m, List<LabResult> l) {
        StringBuilder b = new StringBuilder("<ol class='timeline'>");
        for (var x : d)
            b.append("<li><b>Diagnosis</b> ")
                    .append(x.diagnosisDate())
                    .append(" - ")
                    .append(x.code())
                    .append(" ")
                    .append(e(x.description()))
                    .append("</li>");
        for (var x : m)
            b.append("<li><b>Medication</b> ")
                    .append(x.startDate())
                    .append(" - ")
                    .append(e(x.medicationName()))
                    .append(" ")
                    .append(e(x.dosage()))
                    .append("</li>");
        for (var x : l)
            b.append("<li><b>Lab</b> ")
                    .append(x.resultDate())
                    .append(" - ")
                    .append(e(x.testName()))
                    .append(": ")
                    .append(e(x.resultValue()))
                    .append(x.abnormalFlag().equals("Y") ? " <mark>abnormal</mark>" : "")
                    .append("</li>");
        return b.append("</ol>").toString();
    }

    static String e(String s) {
        return s == null
                ? ""
                : s.replace("&", "&amp;")
                        .replace("<", "&lt;")
                        .replace(">", "&gt;")
                        .replace("'", "&#39;");
    }
}
