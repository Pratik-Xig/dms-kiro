# RBAC and Permission Steering

## RBAC Model
This is a role-based access control system.

Primary roles:
- Admin
- Dealer
- Employee

## Admin Role
Admin is the super controller of the system.

Admin can:
- manage all dealers
- activate/deactivate/suspend dealers
- manage users
- assign roles
- reset passwords
- manage menu visibility
- manage features by role
- manage master/code data
- approve/reject documents
- monitor logs and audit trails
- enforce security settings and policies
- view all dashboards and analytics
- view cross-dealer performance
- view suspicious activity
- control module accessibility

## Dealer Role
Dealer is the local admin under Admin.

Dealer can:
- manage employees of their dealership
- create/update/disable employee accounts
- assign leads
- monitor dealership performance
- view local dashboard
- track local bookings and quotations
- manage customer workflow inside their dealership
- monitor employee performance
- access dealer-scoped reports
- access only their own dealership data

Dealer cannot:
- access other dealers' records
- override system-wide admin controls
- change global policies unless explicitly allowed

## Employee Role
Employee performs daily operational and sales work.

Employee can:
- manage assigned leads
- manage assigned customers
- update enquiry details
- schedule test drives
- create quotations
- create bookings
- update insurance/exchange flow if allowed
- track own activities
- view own dashboard and KPIs

Employee cannot:
- access admin controls
- access other dealer data
- perform restricted dealer-only or admin-only actions

## Permission Principles
For every module, define:
- who can create
- who can view
- who can update
- who can delete
- who can approve/reject
- who can only view within scope

## Backend Enforcement
Permissions must be enforced at API level.
Never rely only on frontend visibility.

## Menu Management Principle
Menu visibility should align with permissions.
Menus should be role-aware and optionally feature-flag aware.

## Feature Visibility Principle
Admin should be able to show/hide selected menus or modules by role where supported by design.
