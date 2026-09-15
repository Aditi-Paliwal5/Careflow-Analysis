# API Documentation

All responses are JSON. Errors use `{ "error": "message" }`.

- `GET /api/patients?q=value` searches by name or MRN.
- `POST /api/patients` creates a patient with MRN validation and duplicate prevention.
- `GET /api/patients/{id}` returns one patient.
- `GET /api/encounters` returns recent encounters.
- `POST /api/encounters` creates an encounter with date validation.
- `GET /api/reports` returns the report catalog.
- `GET /api/reports/{id}` runs one of ten reports.
- `GET /api/data-quality` returns data quality findings.
