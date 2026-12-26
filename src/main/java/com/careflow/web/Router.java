package com.careflow.web;

import com.careflow.domain.*;
import com.careflow.exception.ValidationException;
import com.careflow.service.*;
import com.sun.net.httpserver.*;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class Router {
    private final int port;
    private final PatientService patients;
    private final EncounterService encounters;
    private final ReportService reports;
    private final DataQualityService quality;
    private final DashboardService dashboard;

    public Router(
            int port,
            PatientService p,
            EncounterService e,
            ReportService r,
            DataQualityService q,
            DashboardService d) {
        this.port = port;
        patients = p;
        encounters = e;
        reports = r;
        quality = q;
        dashboard = d;
    }

    public void start() throws IOException {
        HttpServer s = HttpServer.create(new InetSocketAddress(port), 0);
        s.createContext("/", this::handle);
        s.setExecutor(null);
        s.start();
        System.out.println("CareFlow Analytics running at http://localhost:" + port);
    }

    private void handle(HttpExchange ex) throws IOException {
        try {
            route(ex);
        } catch (ValidationException ve) {
            send(ex, 400, Json.stringify(Map.of("error", ve.getMessage())), "application/json");
        } catch (Exception e) {
            e.printStackTrace();
            send(
                    ex,
                    500,
                    Json.stringify(
                            Map.of(
                                    "error",
                                    "Unexpected server error",
                                    "requestId",
                                    UUID.randomUUID().toString())),
                    "application/json");
        }
    }

    private void route(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        if (path.equals("/assets/styles.css")) {
            send(ex, 200, css(), "text/css");
            return;
        }
        if (path.equals("/")) {
            sendHtml(
                    ex,
                    Pages.dashboard(
                            dashboard.metrics(),
                            reports.run("provider-productivity"),
                            reports.run("abnormal-labs")));
            return;
        }
        if (path.equals("/patients")) {
            String q = query(ex, "q");
            sendHtml(ex, Pages.patients(patients.search(q), q));
            return;
        }
        if (path.startsWith("/patients/")) {
            long id = Long.parseLong(path.substring(10));
            Patient p = patients.get(id);
            sendHtml(
                    ex,
                    Pages.patient(
                            p,
                            encounters.list(id),
                            encounters.diagnoses(id),
                            encounters.medications(id),
                            encounters.labs(id)));
            return;
        }
        if (path.equals("/encounters")) {
            sendHtml(ex, Pages.encounters(encounters.list(0)));
            return;
        }
        if (path.equals("/reports")) {
            sendHtml(ex, Pages.reports(reports.catalog()));
            return;
        }
        if (path.startsWith("/reports/")) {
            String id = path.substring(9);
            sendHtml(ex, Pages.report(reports.catalog().getOrDefault(id, id), reports.run(id)));
            return;
        }
        if (path.equals("/quality")) {
            sendHtml(ex, Pages.quality(quality.issues()));
            return;
        }
        if (path.equals("/api/patients") && method.equals("GET")) {
            sendJson(ex, patients.search(query(ex, "q")));
            return;
        }
        if (path.equals("/api/patients") && method.equals("POST")) {
            Map<String, String> m = Json.parseFlat(body(ex));
            long id =
                    patients.create(
                            new Patient(
                                    0,
                                    m.get("medicalRecordNumber"),
                                    m.get("firstName"),
                                    m.get("lastName"),
                                    m.get("dateOfBirth"),
                                    m.get("gender"),
                                    m.get("phone"),
                                    m.get("email"),
                                    m.get("insurancePlan"),
                                    m.getOrDefault("status", "ACTIVE"),
                                    null,
                                    null));
            send(ex, 201, Json.stringify(Map.of("patientId", id)), "application/json");
            return;
        }
        if (path.startsWith("/api/patients/") && method.equals("GET")) {
            sendJson(ex, patients.get(Long.parseLong(path.substring(14))));
            return;
        }
        if (path.equals("/api/encounters") && method.equals("GET")) {
            sendJson(ex, encounters.list(0));
            return;
        }
        if (path.equals("/api/encounters") && method.equals("POST")) {
            Map<String, String> m = Json.parseFlat(body(ex));
            long id =
                    encounters.create(
                            Long.parseLong(m.get("patientId")),
                            Long.parseLong(m.get("providerId")),
                            m.get("encounterType"),
                            m.get("admissionDate"),
                            m.get("dischargeDate"),
                            Long.parseLong(m.get("departmentId")),
                            m.getOrDefault("status", "OPEN"));
            send(ex, 201, Json.stringify(Map.of("encounterId", id)), "application/json");
            return;
        }
        if (path.startsWith("/api/reports/")) {
            sendJson(ex, reports.run(path.substring(13)));
            return;
        }
        if (path.equals("/api/reports")) {
            sendJson(ex, reports.catalog());
            return;
        }
        if (path.equals("/api/data-quality")) {
            sendJson(ex, quality.issues());
            return;
        }
        send(ex, 404, "Not found", "text/plain");
    }

    private String body(HttpExchange ex) throws IOException {
        return new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
    }

    private void sendHtml(HttpExchange ex, String h) throws IOException {
        send(ex, 200, h, "text/html; charset=utf-8");
    }

    private void sendJson(HttpExchange ex, Object o) throws IOException {
        send(ex, 200, Json.stringify(o), "application/json");
    }

    private void send(HttpExchange ex, int code, String body, String type) throws IOException {
        byte[] b = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type);
        ex.sendResponseHeaders(code, b.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(b);
        }
    }

    private String query(HttpExchange ex, String key) {
        String q = ex.getRequestURI().getRawQuery();
        if (q == null) return "";
        for (String p : q.split("&")) {
            String[] kv = p.split("=", 2);
            if (URLDecoder.decode(kv[0], StandardCharsets.UTF_8).equals(key))
                return kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
        }
        return "";
    }

    private String css() {
        return "body{margin:0;font-family:Segoe"
                   + " UI,Arial,sans-serif;background:#f5f7fb;color:#1d2636}nav{height:56px;background:#14324a;color:white;display:flex;gap:22px;align-items:center;padding:0"
                   + " 28px}nav"
                   + " a{color:#dce8f4;text-decoration:none}main{max-width:1180px;margin:28px"
                   + " auto;padding:0"
                   + " 20px}h1{font-size:30px}h2{font-size:18px}.metrics{display:grid;grid-template-columns:repeat(auto-fit,minmax(170px,1fr));gap:14px}.metrics"
                   + " article,section{background:white;border:1px solid"
                   + " #d9e1ea;border-radius:8px;padding:16px}.metrics"
                   + " span{display:block;color:#607086;font-size:13px}.metrics"
                   + " strong{font-size:28px}.grid{display:grid;grid-template-columns:1fr"
                   + " 1fr;gap:18px;margin-top:18px}table{width:100%;border-collapse:collapse;background:white}th,td{padding:10px;border-bottom:1px"
                   + " solid"
                   + " #e3e8ef;text-align:left;font-size:14px}th{background:#eef3f8}input{padding:10px;border:1px"
                   + " solid #bdc7d4;border-radius:6px;min-width:280px}button{padding:10px"
                   + " 14px;background:#1f6f9f;color:white;border:0;border-radius:6px}.list{display:grid;gap:8px}.row{display:block;padding:12px;border:1px"
                   + " solid"
                   + " #dde5ee;border-radius:6px;text-decoration:none;color:#14324a;background:#fff}.timeline"
                   + " li{margin-bottom:10px}mark{background:#ffe1df;padding:2px"
                   + " 6px;border-radius:4px}@media(max-width:800px){.grid{grid-template-columns:1fr}nav{overflow:auto}}";
    }
}
