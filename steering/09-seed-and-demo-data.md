# Seed and Demo Data Steering

## Goal
The project must be easy to test realistically.
Do not generate a tiny empty demo.

## Seed Expectations
Include enough data for meaningful testing of:
- multiple dealers
- multiple employees per dealer
- multiple users by role
- customers
- leads
- enquiries
- test drives
- quotations
- bookings
- inventory or vehicle records
- statuses across modules
- dashboard and analytics views

## Sample Volume Direction
Prepare realistic demo data such as:
- 1 super admin
- several dealers
- multiple employees under each dealer
- many customers and leads
- mixed statuses across workflows
- enough records to test pagination, sorting, filtering, and charts

## Demo Data Quality
Demo data should:
- reflect real dealership operations
- include success and failure cases
- include pending/approved/rejected states where useful
- support dashboard insights
- support analytics comparisons
- support role-based testing

## Testing Purpose
Seed data must help verify:
- RBAC
- dealer isolation
- dashboards
- analytics
- searching/filtering
- pagination
- status workflows
