# Frontend Development Rules

## Frontend Goal
Frontend must be:
- simple
- fast
- modular
- data-first
- responsive
- maintainable

## Stack Direction
Use React with a modular component-based structure.

## Core Frontend Rules
- split UI into reusable components
- each major section should be its own component
- avoid giant pages with mixed logic
- keep state close to where it belongs
- centralize API calling patterns
- centralize route guards
- centralize permission checks
- centralize table/filter/pagination patterns
- use semantic HTML where possible
- keep styling clean and readable

## UI Philosophy
This is an internal-use business platform.
Do not make it flashy.
Prefer:
- clarity
- information density
- good spacing
- fast workflows
- easy navigation
- readable tables
- understandable forms
- role-based menus

## Required Frontend Features
- login flow
- role-based routing
- role-based sidebars/menus
- table pages with pagination/sorting/filtering
- dashboards
- analytics views
- forms with validation
- error/loading/empty states
- activity or status visibility where needed

## Component Rules
Create reusable components for:
- page header
- stat cards
- dashboard sections
- tables
- filters
- search bars
- pagination
- form inputs
- modals/drawers
- role guard wrappers
- badges/status chips
- charts

## Form Rules
- validate on client side
- match backend DTO contract
- show user-friendly validation errors
- keep forms compact and understandable
- do not overload one form with unrelated fields

## Responsiveness
The system must remain usable on smaller screens/laptops.
Use responsive layouts without sacrificing information clarity.

## Dynamic Data Rule
Do not hardcode business data in components.
All dashboard cards, tables, charts, lists, and details must render from dynamic API data.

Components should be reusable and data-driven:
- receive data through props
- use hooks/services for fetching
- support loading/error/empty states
- avoid embedded sample values in production code

## Analytics Rendering Rule
Frontend analytics must display live backend-calculated values.
Do not fake or hardcode chart metrics in UI.

## Frontend Port
Frontend port must be 5136
