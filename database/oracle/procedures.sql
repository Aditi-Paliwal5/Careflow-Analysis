CREATE OR REPLACE PROCEDURE cf_generate_encounter_summary(p_start_date IN DATE, p_end_date IN DATE, p_cursor OUT SYS_REFCURSOR) IS BEGIN OPEN p_cursor FOR SELECT d.department_name, e.encounter_type, COUNT(*) encounter_count, AVG(NVL(e.discharge_date, SYSDATE) - e.admission_date) avg_length_of_stay FROM cf_encounters e JOIN cf_departments d ON d.department_id = e.department_id WHERE e.admission_date BETWEEN p_start_date AND p_end_date GROUP BY d.department_name, e.encounter_type ORDER BY encounter_count DESC; END;
/
CREATE OR REPLACE PROCEDURE cf_calculate_patient_utilization(p_patient_id IN NUMBER, p_total OUT NUMBER, p_risk_score OUT NUMBER) IS BEGIN SELECT COUNT(*) INTO p_total FROM cf_encounters WHERE patient_id = p_patient_id; p_risk_score := cf_readmission_risk_score(p_patient_id); END;
/
CREATE OR REPLACE PROCEDURE cf_detect_abnormal_labs(p_since IN DATE, p_cursor OUT SYS_REFCURSOR) IS BEGIN OPEN p_cursor FOR SELECT patient_id, encounter_id, test_name, result_value, reference_range, result_date FROM cf_lab_results WHERE abnormal_flag='Y' AND result_date >= p_since ORDER BY result_date DESC; END;
/
CREATE OR REPLACE PROCEDURE cf_validate_data_quality(p_cursor OUT SYS_REFCURSOR) IS BEGIN OPEN p_cursor FOR SELECT * FROM cf_v_data_quality ORDER BY severity, issue_type; END;
/
