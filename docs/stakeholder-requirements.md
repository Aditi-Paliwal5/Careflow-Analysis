# Stakeholder Collaboration Example

Client request: show which providers are seeing the most patients and whether visits create abnormal lab follow-up work.

Clarification questions: Which date range matters? Should cancelled encounters count? Are abnormal labs counted by result or encounter?

Requirement: provide provider productivity and department performance reports backed by SQL aggregation.

Technical solution: join providers, encounters, departments, and lab results; expose via UI and REST API.
