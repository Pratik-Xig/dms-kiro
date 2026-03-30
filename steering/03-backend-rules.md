# Backend Development Rules

## Core Backend Rules
- Use Spring Boot best practices
- Use DTOs everywhere
- Never expose entities directly in API responses
- Keep controllers thin
- Put business logic in service layer only
- Use service interfaces and service implementations
- Use repository only for data access
- Use mapper classes for DTO/entity transformation
- Use global exception handling
- Use validation annotations and business validations
- Use transactions for multi-step flows
- Protect all endpoints properly

## Package Expectations
Expected package organization:
- controller
- service
- service.impl
- repository
- entity
- dto
- mapper
- config
- exception
- util
- enums

## Controller Rules
Controllers must:
- receive request
- validate request
- call service
- return structured response

Controllers must not:
- contain business logic
- contain heavy workflow rules
- directly implement complex security logic
- perform repository-heavy orchestration

## Service Rules
Service layer handles:
- workflows
- business validations
- permission-aware operations
- status transitions
- transactional operations
- dashboard aggregation use cases

## DTO Rules
Use separate DTOs for:
- create requests
- update requests
- filter/search requests
- response payloads
- dashboard summary payloads
- analytics payloads

## Validation Rules
Always validate on server side even if frontend also validates.

Use:
- @Valid
- @NotBlank
- @NotNull
- @Size
- @Pattern
- @Email
- custom business validations

Examples of business validations:
- dealer code must be unique
- inactive dealer cannot log in
- employee cannot belong to multiple dealers unless explicitly designed
- booking cannot happen for unavailable vehicle
- role changes must follow authorization rules

## Security Rules
Backend security is mandatory.
Never rely on frontend hiding buttons as actual security.

Must include:
- authentication
- authorization
- role-based access control
- password hashing
- endpoint protection
- secure error handling
- dealer-level isolation
- audit trails for sensitive changes

## Password Rules
- never store raw passwords
- never log passwords
- always hash passwords
- never return password fields in API responses

## Exception Handling Rules
Use centralized exception handling.
Return consistent response structures for:
- validation failure
- resource not found
- unauthorized access
- forbidden access
- duplicate record
- business rule violation
- internal server error

## Data Access Rules
- avoid N+1 issues
- avoid blind eager loading
- paginate large lists
- allow sorting/filtering
- design queries intentionally
- use Query DSL where dynamic querying is needed

## Config Rules
Externalize configuration:
- datasource
- secrets
- jwt/auth settings
- cache config
- upload/file settings
- environment-specific values
- ports

## Reporting and Analytics Rule
Dashboard and analytics data must be generated dynamically from current database state.

Use:
- aggregation queries
- reporting services
- dedicated DTOs/projections
- optimized endpoints for dashboard/analytics

Do not hardcode dashboard totals or analytics values in code.
Keep analytics logic in backend, not scattered in frontend.

## Required Port
Backend port must be 8085
