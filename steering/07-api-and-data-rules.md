# API and Data Rules

## API Design Rules
- use clean RESTful conventions unless a special case requires otherwise
- keep endpoint naming consistent
- separate command operations from reporting endpoints when useful
- keep request and response models explicit
- support pagination, sorting, and filtering for list endpoints
- use standard response envelopes where helpful

## Pagination Rules
Apply pagination to:
- dealers
- users
- employees
- customers
- leads
- quotations
- bookings
- audit logs
- inventory listings
- reports where applicable

## Sorting Rules
Support relevant sorting on major list pages such as:
- created date
- updated date
- name
- status
- priority
- assigned employee
- performance figures where applicable

## Filtering Rules
Support useful filtering rather than only raw keyword search.

Examples:
- users by role/status
- dealers by active state
- employees by dealer/status
- leads by status/source/assigned employee/date
- bookings by status/date
- inventory by model/availability/location
- documents by status/type

## Query Rules
Use dynamic query capability where needed for advanced filter combinations.
Prefer a structured and scalable query approach.

## Data Modeling Rules
Model entities carefully and avoid giant all-in-one tables.

Expected domain entities may include:
- User
- Role
- Dealer
- Employee
- Customer
- Lead
- Enquiry
- TestDrive
- Booking
- Vehicle
- Quotation
- Insurance
- Exchange
- Menu
- Feature
- CodeMaster / CodeValue
- AuditLog

## Relationship Rules
Examples of relationships:
- one dealer -> many employees
- one dealer -> many customers
- one dealer -> many leads
- one employee -> many assigned leads
- one customer -> many enquiries
- one lead -> one or many follow-up activities depending on design
- one booking -> one quotation depending on flow design
- one dealer -> many visible inventory items

## Response Design Rules
Keep API output predictable and consistent.
Never leak internal fields unintentionally.

## Validation and Integrity Rules
Maintain both:
- technical validation
- business validation

Examples:
- unique email
- unique dealer code
- valid role assignment
- scope checks
- status transition checks
