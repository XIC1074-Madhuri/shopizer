# Tasks: SCAFFOLD-SVC-001

The following tasks are derived directly from the implementation_constraints, quality/security obligations, and test_plan. Each task is intended to be independently reviewable and is ordered to support scaffolding of the service.

- [ ] T001 Set up the project skeleton for this stack: dependency manifest, entrypoint, and linting/formatting config.
- [ ] T002 Add environment-based configuration loading (no hardcoded secrets or endpoints).
- [ ] T003 Add a health-check endpoint so the service can be verified as running locally.
- [ ] T004 Add a database connection helper for the stack's datastore (PostgreSQL, with optional Redis), configured via environment variables.
- [ ] T005 Implement basic wiring needed for the User Authentication and Password Management Service scaffold, consistent with the approved architecture (per AC-1), without yet implementing full business logic:
      - Prepare placeholders or interfaces for authentication (email/password and delegated IdP logic).
      - Prepare placeholders for session or token issuance and management after successful login.
      - Prepare placeholders for login validation, including lockout/throttling hooks.
      - Prepare placeholders for the forgot-password flow, including secure, single-use, time-limited reset tokens.
      - Prepare placeholders for delegating password reset email sending to a notification mechanism or integration layer.
      - Prepare placeholders for reset token validation (15-minute expiry) and password reset.
      - Prepare placeholders for secure password hashing and storage.
      - Prepare placeholders for logging security-relevant events (login success/failure, password reset requests, password changes).
- [ ] T006 Verify AC-1 using the agreed test approach and capture the **test result for AC-1** as evidence:
      - AC-1: Scaffold the User Authentication and Password Management Service (business) per its approved architecture. Technology stack: Java 17, Spring Boot, Spring Security, Hibernate/JPA, PostgreSQL, Redis (for token/session caching, optional), OpenAPI (REST), Kafka or RabbitMQ for async events (optional). Responsibilities: Authenticate users using email and password against stored credentials or delegated IdP logic; Issue and manage application sessions or tokens after successful login; Validate login attempts, enforce lockout or throttling policies on repeated failures; Initiate forgot-password flow by generating secure, single-use, time-limited reset tokens; Send password reset emails by delegating to a notification mechanism or integration layer; Validate reset tokens, enforce 15-minute expiry, and allow users to set a new password; Hash and store new passwords securely and invalidate old reset tokens; Log security-relevant events (login success/failure, password reset requests, password changes). Ground the generated spec in this service's own C3/C4 diagrams and API spec already on file in Architecture, not just this summary.

## Evidence and Traceability Notes
- This task list preserves the acceptance-criterion identifier **AC-1** and its obligation text, as required.
- Expected evidence linked to these tasks: `test result for AC-1`.
- No additional accepted impact revision is recorded; `accepted_impact_hash` is null in the source implementation specification.
