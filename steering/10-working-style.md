# Working Style Steering

## How to Work on This Project
Always follow this order:

1. understand the module and role scope
2. identify the workflow
3. identify entities and DTOs
4. identify permissions
5. design endpoints
6. design service logic
7. implement validations
8. implement exception handling
9. implement pagination/filtering/sorting
10. implement audit/logging where needed
11. connect frontend with modular UI
12. verify role-based behavior

## Planning Rule
Before generating major implementation, first provide:
- plan
- modules
- role-wise features
- workflows
- architecture
- technical options if needed

## Decision Rule
When technical choices are not finalized, provide options first instead of assuming blindly.

## Code Generation Rule
Generate code in modular parts.
Avoid giant monolithic output when module-based delivery is possible.

## Backend First Rule
Implement backend before frontend unless explicitly told otherwise.

## Frontend Rule
Frontend must follow backend contract and permissions.

## Maintainability Rule
Prefer clarity and long-term readability over clever but confusing code.

## Project Style Reminder
This project should feel like a professional internal business system:
- practical
- structured
- secure
- scalable
- role-aware
- easy to test
