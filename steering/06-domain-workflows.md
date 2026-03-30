# Domain Workflow Steering

## Business Approach
This system is not just CRUD.
It must reflect real dealership workflows.

## Core Sales Workflow
Expected flow:
1. Lead is created
2. Lead is assigned
3. Customer is contacted
4. Enquiry details are updated
5. Follow-up is tracked
6. Test drive is scheduled
7. Quotation is created
8. Insurance and exchange details are added if needed
9. Booking is created/confirmed
10. Sale outcome is updated
11. Dashboard and analytics are updated

## Important Modules
- Authentication
- Users
- Roles
- Dealers
- Employees
- Customers
- Leads
- Enquiries
- Test Drives
- Quotations
- Bookings
- Insurance
- Exchange
- Inventory
- Menu Management
- Code Management
- Audit Logs
- Dashboard
- Analytics

## Workflow Rules
- every major record should have clear status values
- status transitions should follow business logic
- actions affecting multiple records should be transactional
- audit logs should be created for sensitive actions
- dealer isolation must be preserved in every workflow

## Example Status Families
Possible statuses:
- user: active, inactive, blocked
- dealer: active, inactive, suspended
- lead: new, contacted, qualified, lost, converted
- enquiry: open, in_progress, closed
- test drive: scheduled, completed, missed, cancelled
- booking: pending, confirmed, cancelled
- document: pending, approved, rejected

## Dashboard Thinking
Dashboards should reflect real workflow progression, not only raw counts.

## Analytics Thinking
Analytics should be role-specific:
- Admin -> system-wide and dealer comparison
- Dealer -> local dealership performance
- Employee -> personal productivity and conversions
