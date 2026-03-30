# Quality and Non-Functional Steering

## Non-Functional Priorities
- security
- reliability
- maintainability
- scalability
- performance
- consistency

## Logging Rules
Maintain meaningful logs for:
- startup failures
- authentication events
- access denials
- critical updates
- exceptions
- suspicious activity
- admin-sensitive actions

Do not log:
- passwords
- secrets
- sensitive raw credentials

## Audit Rules
Audit important actions such as:
- login attempts
- password resets
- role changes
- dealer activation/deactivation
- document approval/rejection
- menu/feature changes
- sensitive status changes

## Caching Rules
Use caching intentionally, not blindly.
Suitable areas may include:
- code/master data
- menu definitions
- feature visibility
- low-change lookup data
- dashboard aggregates if justified

## Reliability Rules
- use transactions for multi-step writes
- fail safely
- return useful error information without leaking internals
- make workflows predictable
- validate all important transitions

## Exception Handling Rules
Use centralized exception handling.
Return consistent API errors.

## Performance Rules
- paginate large data sets
- avoid unnecessary joins/fetching
- optimize reporting queries
- avoid repetitive duplicate computations
- support efficient dashboard data retrieval

## Testing Direction
Prioritize testing for:
- authentication
- authorization
- dealer isolation
- user creation and role assignment
- lead workflow
- booking workflow
- validation failures
- dashboard aggregations
