# CareFlow Analytics & Clinical Reporting Platform

## Why this project is relevant to the Oracle Software Engineer role

CareFlow Analytics demonstrates Java development, SQL-heavy reporting, PL/SQL deployment assets, relational data modeling, debugging/root-cause analysis, unit testing, auditability, and healthcare workflow awareness in one runnable portfolio project.

## Quick Start

Windows: `run.bat`

Linux/macOS: `./run.sh`

Then open `http://localhost:8080`. Run tests with `run-tests.bat` or `./run-tests.sh`.

## What It Does

The app simulates a clinical reporting workflow for synthetic patients, providers, encounters, diagnoses, medications, and lab results. It includes a professional dashboard, patient search/details, encounter views, ten report pages, data quality checks, and REST APIs.

## Technology Stack

Java 17, JDBC, H2 embedded database, Java HttpServer, server-rendered HTML, SQL scripts, Oracle PL/SQL scripts, Maven metadata, and an offline local test harness. The H2 JDBC jar is bundled in `lib/` so the application does not require an external database or service.

## Reports

Daily encounters, patient utilization, provider productivity, department performance, abnormal labs, diagnosis trends, medication utilization, readmission analysis, demographics, and clinical data quality.

## SQL and PL/SQL

Runtime reports use joins, grouping, CASE expressions, HAVING, CTEs, window functions, views, indexes, constraints, and prepared statements. Oracle deployment scripts under `database/oracle` include procedures, functions, triggers, views, exception handling, and cursor-based reporting examples.

## Architecture

The code is organized into domain records, repository, service, web/API routing, validation, and database bootstrap layers. H2 runs locally; Oracle scripts are deployment material and are intentionally isolated.

## API Examples

`GET /api/patients?q=MRN-00001`, `GET /api/patients/{id}`, `POST /api/patients`, `GET /api/encounters`, `POST /api/encounters`, `GET /api/reports/provider-productivity`, `GET /api/reports/readmissions`, and `GET /api/data-quality`.

## Security and Quality

The project uses parameterized JDBC, validation before writes, check constraints, safe JSON error responses, audit logging, no hardcoded secrets, and synthetic-only data.

## Limitations

Authentication is intentionally out of scope. The local H2 database is in-memory for evaluation. Oracle PL/SQL scripts are not executed by the local launcher because Oracle Database is not bundled.
