# Incident & Root Cause Analysis

## INC-001 Incorrect encounter count in daily report
Problem: Operations saw fewer closed encounters than expected. Investigation SQL: `SELECT admission_date, status, COUNT(*) FROM encounters GROUP BY admission_date, status`. Root cause: the query counted all encounters but the UI label implied closed encounters. Resolution: the report now exposes all encounters plus a closed-encounter metric.

## INC-002 Duplicate patient record detected
Problem: two intake records attempted the same MRN. Investigation SQL: `SELECT medical_record_number, COUNT(*) FROM patients GROUP BY medical_record_number HAVING COUNT(*) > 1`. Root cause: validation relied only on the unique constraint. Resolution: PatientService checks duplicate MRN before insert and returns a safe validation message.

## INC-003 Abnormal lab result missing from report
Problem: a clinical user expected a lab to appear in the abnormal lab report. Investigation SQL: `SELECT lab_result_id, abnormal_flag FROM lab_results WHERE test_name='Troponin'`. Root cause: source flag normalization. Resolution: H2 check constraints and Oracle procedures/triggers document enforced `Y`/`N` handling.
