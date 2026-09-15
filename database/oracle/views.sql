CREATE OR REPLACE VIEW cf_v_daily_encounters AS SELECT TRUNC(admission_date) report_date, encounter_type, COUNT(*) encounter_count, SUM(CASE WHEN status = 'CLOSED' THEN 1 ELSE 0 END) closed_count FROM cf_encounters GROUP BY TRUNC(admission_date), encounter_type;
/
CREATE OR REPLACE VIEW cf_v_data_quality AS SELECT 'MISSING_DIAGNOSIS' issue_type, 'HIGH' severity, TO_CHAR(e.encounter_id) record_reference FROM cf_encounters e WHERE e.status='CLOSED' AND NOT EXISTS (SELECT 1 FROM cf_diagnoses d WHERE d.encounter_id=e.encounter_id) UNION ALL SELECT 'ABNORMAL_LAB_REVIEW','MEDIUM',TO_CHAR(lab_result_id) FROM cf_lab_results WHERE abnormal_flag='Y';
/
