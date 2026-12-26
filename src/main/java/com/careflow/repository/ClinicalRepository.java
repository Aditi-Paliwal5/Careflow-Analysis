package com.careflow.repository;

import com.careflow.db.Database;
import com.careflow.domain.*;

import java.sql.*;
import java.util.*;

public class ClinicalRepository {
    private final Database db;

    public ClinicalRepository(Database db) {
        this.db = db;
    }

    public List<Patient> searchPatients(String q) {
        String term = q == null ? "" : q.toLowerCase();
        return query(
                "SELECT * FROM patients WHERE LOWER(first_name) LIKE ? OR LOWER(last_name) LIKE ?"
                    + " OR LOWER(medical_record_number) LIKE ? ORDER BY last_name, first_name FETCH"
                    + " FIRST 100 ROWS ONLY",
                ps -> {
                    String l = "%" + term + "%";
                    ps.setString(1, l);
                    ps.setString(2, l);
                    ps.setString(3, l);
                },
                this::patient);
    }

    public Optional<Patient> findPatient(long id) {
        return single(
                "SELECT * FROM patients WHERE patient_id=?",
                ps -> ps.setLong(1, id),
                this::patient);
    }

    public Optional<Patient> findPatientByMrn(String mrn) {
        return single(
                "SELECT * FROM patients WHERE medical_record_number=?",
                ps -> ps.setString(1, mrn),
                this::patient);
    }

    public long createPatient(Patient p) {
        return insert(
                "INSERT INTO"
                    + " patients(medical_record_number,first_name,last_name,date_of_birth,gender,phone,email,insurance_plan,status)"
                    + " VALUES(?,?,?,?,?,?,?,?,?)",
                ps -> {
                    ps.setString(1, p.medicalRecordNumber());
                    ps.setString(2, p.firstName());
                    ps.setString(3, p.lastName());
                    ps.setString(4, p.dateOfBirth());
                    ps.setString(5, p.gender());
                    ps.setString(6, p.phone());
                    ps.setString(7, p.email());
                    ps.setString(8, p.insurancePlan());
                    ps.setString(9, p.status());
                });
    }

    public void updatePatient(long id, Patient p) {
        update(
                "UPDATE patients SET"
                    + " first_name=?,last_name=?,date_of_birth=?,gender=?,phone=?,email=?,insurance_plan=?,status=?,updated_at=CURRENT_TIMESTAMP"
                    + " WHERE patient_id=?",
                ps -> {
                    ps.setString(1, p.firstName());
                    ps.setString(2, p.lastName());
                    ps.setString(3, p.dateOfBirth());
                    ps.setString(4, p.gender());
                    ps.setString(5, p.phone());
                    ps.setString(6, p.email());
                    ps.setString(7, p.insurancePlan());
                    ps.setString(8, p.status());
                    ps.setLong(9, id);
                });
    }

    public List<Provider> providers(String q) {
        String term = q == null ? "" : q.toLowerCase();
        return query(
                "SELECT p.*,d.department_name FROM providers p JOIN departments d ON"
                    + " d.department_id=p.department_id WHERE LOWER(provider_name) LIKE ? OR"
                    + " LOWER(specialty) LIKE ? ORDER BY provider_name",
                ps -> {
                    String l = "%" + term + "%";
                    ps.setString(1, l);
                    ps.setString(2, l);
                },
                rs ->
                        new Provider(
                                rs.getLong("provider_id"),
                                rs.getString("provider_name"),
                                rs.getString("specialty"),
                                rs.getString("department_name"),
                                rs.getString("license_number"),
                                rs.getString("status")));
    }

    public List<Encounter> encounters(long patientId) {
        String base =
                "SELECT e.*,p.first_name || ' ' || p.last_name"
                    + " patient_name,pr.provider_name,d.department_name FROM encounters e JOIN"
                    + " patients p ON p.patient_id=e.patient_id JOIN providers pr ON"
                    + " pr.provider_id=e.provider_id JOIN departments d ON"
                    + " d.department_id=e.department_id";
        if (patientId > 0)
            return query(
                    base + " WHERE e.patient_id=? ORDER BY e.admission_date DESC",
                    ps -> ps.setLong(1, patientId),
                    this::encounter);
        return query(
                base + " ORDER BY e.admission_date DESC FETCH FIRST 200 ROWS ONLY",
                ps -> {},
                this::encounter);
    }

    public long createEncounter(
            long patientId,
            long providerId,
            String type,
            String admission,
            String discharge,
            long departmentId,
            String status) {
        return insert(
                "INSERT INTO"
                    + " encounters(patient_id,provider_id,encounter_type,admission_date,discharge_date,department_id,status)"
                    + " VALUES(?,?,?,?,?,?,?)",
                ps -> {
                    ps.setLong(1, patientId);
                    ps.setLong(2, providerId);
                    ps.setString(3, type);
                    ps.setString(4, admission);
                    if (discharge == null || discharge.isBlank()) ps.setNull(5, Types.DATE);
                    else ps.setString(5, discharge);
                    ps.setLong(6, departmentId);
                    ps.setString(7, status);
                });
    }

    public List<Diagnosis> diagnoses(long patientId) {
        return query(
                "SELECT dx.* FROM diagnoses dx JOIN encounters e ON e.encounter_id=dx.encounter_id"
                    + " WHERE e.patient_id=? ORDER BY diagnosis_date DESC",
                ps -> ps.setLong(1, patientId),
                rs ->
                        new Diagnosis(
                                rs.getLong(1),
                                rs.getLong(2),
                                rs.getString(3),
                                rs.getString(4),
                                rs.getString(5),
                                rs.getString(6)));
    }

    public List<Medication> medications(long patientId) {
        return query(
                "SELECT m.*,pr.provider_name FROM medications m JOIN providers pr ON"
                    + " pr.provider_id=m.prescribing_provider_id WHERE m.patient_id=? ORDER BY"
                    + " start_date DESC",
                ps -> ps.setLong(1, patientId),
                rs ->
                        new Medication(
                                rs.getLong("medication_id"),
                                rs.getLong("patient_id"),
                                rs.getLong("encounter_id"),
                                rs.getString("medication_name"),
                                rs.getString("dosage"),
                                rs.getString("frequency"),
                                rs.getString("start_date"),
                                rs.getString("end_date"),
                                rs.getString("provider_name")));
    }

    public List<LabResult> labs(long patientId) {
        return query(
                "SELECT * FROM lab_results WHERE patient_id=? ORDER BY result_date DESC",
                ps -> ps.setLong(1, patientId),
                this::lab);
    }

    public List<ReportRow> report(String sql) {
        return query(
                sql,
                ps -> {},
                rs ->
                        new ReportRow(
                                rs.getString(1), rs.getLong(2), rs.getDouble(3), rs.getString(4)));
    }

    public long count(String sql) {
        return query(sql, ps -> {}, rs -> rs.getLong(1)).get(0);
    }

    public double scalarDouble(String sql) {
        return query(sql, ps -> {}, rs -> rs.getDouble(1)).get(0);
    }

    public List<DataQualityIssue> dataQualityIssues() {
        List<DataQualityIssue> out = new ArrayList<>();
        out.addAll(
                query(
                        "SELECT 'HIGH','MISSING_DIAGNOSIS',CAST(e.encounter_id AS VARCHAR),'Closed"
                            + " encounter has no diagnosis','Add coded diagnosis before"
                            + " billing/reporting' FROM encounters e LEFT JOIN diagnoses d ON"
                            + " d.encounter_id=e.encounter_id WHERE e.status='CLOSED' GROUP BY"
                            + " e.encounter_id HAVING COUNT(d.diagnosis_id)=0",
                        ps -> {},
                        this::issue));
        out.addAll(
                query(
                        "SELECT 'MEDIUM','ABNORMAL_LAB_REVIEW',CAST(lab_result_id AS"
                            + " VARCHAR),'Abnormal lab result requires clinical review','Verify"
                            + " routing to provider work queue' FROM lab_results WHERE"
                            + " abnormal_flag='Y'",
                        ps -> {},
                        this::issue));
        return out;
    }

    public void audit(String actor, String action, String entity, String ref, String details) {
        update(
                "INSERT INTO audit_log(actor,action,entity_name,entity_reference,details)"
                    + " VALUES(?,?,?,?,?)",
                ps -> {
                    ps.setString(1, actor);
                    ps.setString(2, action);
                    ps.setString(3, entity);
                    ps.setString(4, ref);
                    ps.setString(5, details);
                });
    }

    private Patient patient(ResultSet rs) throws SQLException {
        return new Patient(
                rs.getLong("patient_id"),
                rs.getString("medical_record_number"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("date_of_birth"),
                rs.getString("gender"),
                rs.getString("phone"),
                rs.getString("email"),
                rs.getString("insurance_plan"),
                rs.getString("status"),
                rs.getString("created_at"),
                rs.getString("updated_at"));
    }

    private Encounter encounter(ResultSet rs) throws SQLException {
        return new Encounter(
                rs.getLong("encounter_id"),
                rs.getLong("patient_id"),
                rs.getLong("provider_id"),
                rs.getString("patient_name"),
                rs.getString("provider_name"),
                rs.getString("encounter_type"),
                rs.getString("admission_date"),
                rs.getString("discharge_date"),
                rs.getString("department_name"),
                rs.getString("status"));
    }

    private LabResult lab(ResultSet rs) throws SQLException {
        return new LabResult(
                rs.getLong("lab_result_id"),
                rs.getLong("patient_id"),
                rs.getLong("encounter_id"),
                rs.getString("test_name"),
                rs.getString("result_value"),
                rs.getString("unit"),
                rs.getString("reference_range"),
                rs.getString("abnormal_flag"),
                rs.getString("result_date"));
    }

    private DataQualityIssue issue(ResultSet rs) throws SQLException {
        return new DataQualityIssue(
                rs.getString(1),
                rs.getString(2),
                rs.getString(3),
                rs.getString(4),
                rs.getString(5));
    }

    interface Binder {
        void bind(PreparedStatement ps) throws SQLException;
    }

    interface Mapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    private <T> Optional<T> single(String sql, Binder b, Mapper<T> m) {
        List<T> r = query(sql, b, m);
        return r.isEmpty() ? Optional.empty() : Optional.of(r.get(0));
    }

    private <T> List<T> query(String sql, Binder b, Mapper<T> m) {
        try (Connection c = db.connection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            b.bind(ps);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> list = new ArrayList<>();
                while (rs.next()) list.add(m.map(rs));
                return list;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database query failed: " + sql, e);
        }
    }

    private long insert(String sql, Binder b) {
        try (Connection c = db.connection();
                PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            b.bind(ps);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                return rs.next() ? rs.getLong(1) : 0;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Database insert failed", e);
        }
    }

    private void update(String sql, Binder b) {
        try (Connection c = db.connection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            b.bind(ps);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Database update failed", e);
        }
    }
}
