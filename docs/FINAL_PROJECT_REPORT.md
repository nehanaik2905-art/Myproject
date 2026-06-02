# LifeLink Final Project Report

## Title
**LifeLink - Specific Disease Ambulance Dispatch System**

## Abstract
LifeLink is a Flask-based ambulance dispatch and tracking system developed as a BCA final year project. The system allows a user to sign up, enter disease or symptom details, book an ambulance, and track the assigned ambulance. It supports three roles: user, driver, and admin. The user can register, request ambulance service, view notifications, and submit feedback. The driver can log in, accept or reject bookings, update trip status, and share live location. The admin can manage users, drivers, ambulances, bookings, notifications, payments, feedback, and bugs. The project uses Python Flask for backend logic, HTML/CSS/JavaScript for frontend pages, and MySQL for data storage.

## Introduction
Emergency healthcare support requires fast response and proper ambulance selection. In many cases, the patient or family does not know which ambulance type is suitable for the disease condition. This causes delay and confusion. LifeLink is designed to reduce this problem by combining ambulance booking, disease-aware ambulance suggestion, tracking, and admin coordination in one system.

## Problem Statement
Manual ambulance booking is slow and unorganized. The user may not receive proper live updates, and the ambulance type may not match the patient condition. There is also no centralized system for admin control, feedback handling, and driver coordination.

## Objectives
- To provide a simple ambulance booking interface.
- To support user, driver, and admin modules in one system.
- To suggest a suitable ambulance type based on disease or emergency details.
- To assign available ambulance and driver resources quickly.
- To provide live tracking and notification updates.
- To collect feedback and maintain admin supervision.

## Scope
The implemented scope includes:
- web-based user registration and login
- disease/emergency-based ambulance booking
- driver and ambulance assignment
- live tracking
- notifications
- admin control panel
- feedback, payment records, and bug tracking

The Android folders are companion demo apps, but the Flask web application is the main project.

## Existing System
- booking is often manual or phone-based
- tracking is limited or unavailable
- ambulance type may not match patient condition
- there is no centralized academic prototype for dispatch monitoring

## Proposed System
- digital booking through forms
- disease-aware ambulance suggestion
- automatic or manual driver and ambulance assignment
- live status and location tracking
- admin dashboard for full management

## System Architecture
1. **Frontend Layer**
   - HTML templates, CSS, and JavaScript
2. **Application Layer**
   - Flask routes in `app.py`
3. **Database Layer**
   - MySQL tables for users, bookings, drivers, ambulances, notifications, feedback, payments, and bugs
4. **Tracking Layer**
   - driver location updates shared to backend and reflected to user/admin pages

## Modules Description

### User Module
- Signup and login
- Symptoms guidance
- Ambulance booking
- Booking status view
- Live tracking
- Notifications
- Feedback submission

### Driver Module
- Driver login
- Assigned booking dashboard
- Accept or reject booking
- Update trip status
- Share live location

### Admin Module
- Dashboard summary
- User, driver, and ambulance management
- Booking assignment and progress control
- Notification management
- Feedback reply
- Payment record review
- Bug tracker

## Technology Stack
- Frontend: HTML, CSS, JavaScript
- Backend: Python Flask
- Database: MySQL
- Libraries: `mysql-connector-python`, `Werkzeug`, `reportlab`
- Tracking UI: Leaflet with OpenStreetMap

## Database Design
Main tables:
- `users`
- `drivers`
- `ambulances`
- `bookings`
- `notifications`
- `feedback`
- `payments`
- `login_activity`
- `bug_tickets`

### ER Diagram Description
```mermaid
erDiagram
    USERS ||--o{ BOOKINGS : creates
    DRIVERS ||--o{ BOOKINGS : handles
    AMBULANCES ||--o{ BOOKINGS : serves
    USERS ||--o{ FEEDBACK : submits
    USERS ||--o{ PAYMENTS : makes
```

## DFD Level 0
```mermaid
flowchart LR
    User --> System[LifeLink System]
    Driver --> System
    Admin --> System
    System --> DB[(MySQL Database)]
    System --> User
    System --> Driver
    System --> Admin
```

## DFD Level 1
```mermaid
flowchart TD
    A[User Signup/Login] --> B[Booking Request]
    B --> C[Disease and Emergency Analysis]
    C --> D[Ambulance and Driver Assignment]
    D --> E[Notifications]
    D --> F[Live Tracking]
    F --> G[Driver Status Updates]
    G --> H[Booking Completion]
    H --> I[Feedback Submission]
    Admin[Admin Dashboard] --> D
```

## Implementation Details
- User submits booking through `/booking`
- Backend stores the booking in `bookings`
- Backend suggests ambulance type from disease/emergency text
- System auto-assigns nearest available ambulance and driver if possible
- Driver updates progress from driver dashboard
- Tracking pages call API endpoints for latest location
- Admin monitors and controls all modules

## Test Cases
| Test ID | Test Case | Expected Result |
|---|---|---|
| TC01 | User signup | user account created |
| TC02 | User login | session created and redirect to home |
| TC03 | Booking creation | booking saved in database |
| TC04 | Auto assignment | booking moves to `pending` if resources available |
| TC05 | Driver accepts booking | status changes to `accepted` |
| TC06 | Driver completes booking | status changes to `completed` |
| TC07 | User tracking | booking and ambulance details shown |
| TC08 | Admin notification | notification stored and displayed |
| TC09 | Feedback submit | feedback record saved |
| TC10 | Runtime error | bug ticket recorded |

## Results
The project successfully demonstrates:
- role-based login
- booking and dispatch flow
- disease-aware ambulance recommendation
- live tracking
- notifications
- feedback, payments, and bug management

## Conclusion
LifeLink is a useful academic prototype for ambulance dispatch and emergency support. It connects users, drivers, and admins in one system and demonstrates booking, assignment, tracking, and communication workflows clearly. It is suitable for BCA final year submission with proper explanation and viva presentation.

## Future Enhancements
- hospital module and hospital alerts
- stronger machine learning based disease prediction
- advanced reports and analytics
- complete online payment integration
- production SMS/email setup
- better mobile deployment
