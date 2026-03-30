# Dynamic Data and Loose Coupling Steering

## Core Principle
Do not hardcode application data in the system except for true constants, enums, and configuration values.

All business-facing data shown in UI or returned from APIs must come from dynamic sources such as:
- database
- computed service results
- backend aggregations
- configuration-driven master data
- authorized API responses

## Hardcoding Rule
Do not hardcode:
- dashboard counts
- analytics values
- chart numbers
- table rows
- lead counts
- employee performance numbers
- dealer statistics
- booking statistics
- quotation totals
- inventory summaries
- customer lists
- role-based business data
- demo values directly inside components except temporary mock-only development mode clearly isolated

Allowed hardcoding:
- enum values
- fixed status labels
- reusable constants
- static configuration
- route constants
- column definitions if data remains dynamic
- temporary seed/demo scripts clearly separated from runtime logic

## Dynamic UI Rule
Every screen must render dynamic data from backend APIs or computed state.
UI components must be built to accept data through props, hooks, or service calls rather than embedding fixed business values.

## Live Analytics Rule
Analytics must be calculated from current persisted data at request time or from approved caching layers.
Do not hardcode analytics outputs.

Examples:
- conversion rate must be calculated from actual leads/bookings/sales data
- dealer performance must be computed from current dealer records
- employee KPIs must be derived from current activities
- dashboard counters must reflect current state
- trend charts must use real stored transactional data

## Analytics Design Rule
Analytics should be created using:
- aggregation queries
- reporting services
- projection DTOs
- optimized read endpoints
- cache only when justified, with clear invalidation/update strategy

Do not compute large analytics in frontend when they belong in backend.
Frontend should display analytics, not invent them.

## Loose Coupling Rule
The system must be designed with low coupling and high cohesion.

Avoid tight coupling between:
- controller and repository
- frontend components and backend implementation details
- one module's business logic and unrelated modules
- UI rendering and fixed data assumptions
- analytics logic and presentation layer
- role logic and scattered conditional duplication

## Extensibility Rule
The codebase should be easy to extend.
A future developer should be able to:
- add a new role
- add a new module
- add a new field
- add a new dashboard metric
- add a new status
- add a new report
- add a new menu item
- add a new filter/sort option
without large rewrites.

## Design Expectations for Easy Extension
Use:
- interface-based service design
- modular feature folders
- reusable DTO patterns
- reusable table/filter/pagination components
- centralized permission checks
- centralized config/constants
- composable frontend components
- feature-level isolation
- clear API contracts
- independent analytics service layer where needed

## Dependency Rule
Each module should depend only on what it truly needs.
Minimize cross-module knowledge.

Prefer:
- abstractions over direct deep dependency chains
- reusable helpers over repeated copy-paste logic
- composable services over giant god classes
- feature contracts over hidden side effects

## Frontend Rule for Dynamic Data
Frontend must:
- fetch real data from APIs
- support loading, error, and empty states
- avoid embedding fixed business values inside components
- keep charts/tables/cards driven by API response models
- make pages reusable and easy to extend

## Backend Rule for Dynamic Data
Backend must:
- expose dynamic list/detail/dashboard/reporting endpoints
- compute live metrics from current records
- use DTOs for dashboard/report responses
- separate transactional services from reporting/query services where useful
- support pagination, sorting, filtering, and dynamic querying

## Demo Data Rule
Seed data may exist for local testing, but runtime screens must still work dynamically from persisted data.
Do not build screens that depend on hardcoded sample arrays.

## Maintainability Rule
Write code so that another developer can understand where to:
- add new field
- add new API
- extend analytics
- extend permissions
- add new UI section
without hunting through unrelated files.
