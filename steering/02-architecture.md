# Architecture Steering

## Overall Stack
- Backend: Spring Boot
- Frontend: React
- Architecture should support future growth without major rewrites

## Architectural Style
Use clean layered architecture with clear separation of concerns.

## Backend Layers
- controller -> handles request/response only
- service -> business logic contract
- service/impl -> business logic implementation
- repository -> persistence access
- entity -> database table mappings
- dto -> request/response models
- mapper -> entity <-> dto conversion
- config -> security, cache, app configuration, cors
- exception -> global exception handling
- util -> helpers
- enums -> roles, statuses, codes, fixed values

## Frontend Structure
Use a clear React folder structure with separation between:
- pages
- layouts
- components
- forms
- tables
- hooks
- services/api
- types
- constants
- utils
- feature modules

## Design Principle
Always design role-first and workflow-first, not screen-first.

## Scope Isolation Principle
Dealer data must be isolated from other dealers.
An employee should only work within permitted dealer scope and permissions.

## Scalability Principle
Every module should be written in a way that supports:
- more dealers
- more users
- more roles
- more inventory
- more leads
- more bookings
- more reports
- more dashboards

## Reuse Principle
Avoid duplication.
Create reusable:
- response wrappers
- validation handling
- table patterns
- pagination helpers
- role guards
- permission checks
- audit logging helpers
- status enums/constants

## Coupling Principle
Keep coupling low and cohesion high.

The system must be easy to extend by future developers.
New roles, modules, reports, fields, and workflows should be addable with minimal impact on existing code.

Avoid god classes, deep dependency chains, tightly bound components, and scattered business rules.
