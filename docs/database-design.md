# Database Design

The schema is normalized around patients, providers, departments, encounters, diagnoses, medications, and lab results. Encounters are the workflow hub that connects a patient, provider, department, and downstream clinical facts.

Primary keys are generated numeric identifiers. Business uniqueness is enforced for patient MRN and provider license number. Foreign keys protect encounter and clinical child records. Indexes support MRN lookup, encounter history, abnormal lab reporting, and diagnosis trend reporting.
