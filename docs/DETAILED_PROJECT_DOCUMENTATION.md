# LifeLink Detailed Project Documentation

Prepared from source code review of:
- `app.py` (Flask backend, 3537 lines, 75 routes, 119 functions)
- `templates/` (28 UI templates)
- `static/` assets and scripts
- `database.sql`
- Android companion apps (`android_driver_app`, `android_patient_app`)

---

## Chapter 1 - SYNOPSIS

### 1.1 Title of the project
**LifeLink: Specific Disease Ambulance Dispatch and Live Tracking System**

### 1.2 Introduction
LifeLink is an emergency ambulance coordination platform built mainly as a Flask + MySQL web application.  
It supports three operational roles:
- **User/Patient** for signup, booking, tracking, and feedback
- **Driver** for booking acceptance and live GPS updates
- **Admin** for complete dispatch control, monitoring, and system management

The system automates ambulance-driver assignment based on availability, disease severity hints, and nearest-hospital mapping.

### 1.3 Objective
Main objectives implemented in this project:
- Provide a fast web-based ambulance booking workflow
- Reduce dispatch delay using automatic hospital/resource assignment
- Suggest ambulance type (Basic/ICU/Ventilator) from disease and emergency text
- Enable real-time location updates from driver side
- Give admin centralized control over users, drivers, ambulances, hospitals, bookings, notifications, feedback, payments, and bugs
- Improve communication with built-in notifications and optional SMS/email support

### 1.4 Scope
Current implementation scope:
- Full role-based web system (admin, user, driver)
- Real-time tracking APIs and map-based tracking views
- Operational management modules (users, drivers, ambulances, bookings, hospitals)
- Feedback, payment receipt download, runtime bug tracker
- Android companion apps for driver GPS push and patient web-shell access

Out-of-scope in current code:
- Production-grade payment gateway flow
- Full ML model integration (placeholder model file exists but is not used in code)
- Cloud-native deployment and high-availability scaling

### 1.5 Hardware and Software Interface
**Hardware (recommended for demo/lab):**
- System with 4+ GB RAM, dual-core CPU, internet/Wi-Fi
- Android phone (for driver app and patient app validation)
- GPS-enabled mobile device for live location tests

**Software stack:**
- Python 3.10+
- Flask 3.0.0
- MySQL (database name: `lifelink`)
- Browser (Chrome/Edge/Firefox)
- Android Studio (for APK build)

**External interfaces used by code:**
- Twilio REST API for SMS (`/2010-04-01/Accounts/.../Messages.json`)
- SMTP (Gmail) for email receipt sending
- OpenStreetMap + Leaflet for map rendering

### 1.6 Programming languages
- **Python** (backend business logic in `app.py`)
- **SQL** (schema + DML scripts)
- **HTML/CSS/JavaScript** (templates + client interactions)
- **Java (Android)** (driver app and patient app)
- **Batch scripting** (`run_lifelink.bat`, `start_app.bat`)

### 1.7 Project modules
Implemented modules:
- Authentication module (user/admin/driver login, signup, guest/social demo login)
- User module (home, symptoms checker, booking, my booking, tracking, notifications, feedback)
- Driver module (dashboard, status updates, live GPS sharing)
- Admin dashboard module
- User management module
- Driver management module
- Ambulance management module
- Hospital management module
- Booking and dispatch module
- Notifications module (user/driver/admin + popup APIs)
- Live tracking module (user and admin map views)
- Feedback module
- Payments and receipt module
- Bug tracking module

### 1.8 Future scope
- Integrate true ML inference for disease-risk-based ambulance triage
- Add hospital-side dashboard and pre-arrival readiness workflows
- Add full payment gateway transaction lifecycle for users
- Add push notifications (FCM) and stronger mobile-native flows
- Add production security hardening (2FA, audit logging, rate limits, CSRF strategy, secrets vault)
- Add test automation and CI pipeline

---

## Chapter 2 - SOFTWARE REQUIREMENT SPECIFICATION

### 2.1 Introduction
This section defines functional and non-functional requirements for LifeLink as implemented in the reviewed codebase.

### 2.2 Overall description
LifeLink is a role-based emergency response platform that processes:
1. User emergency booking requests
2. Automatic or manual dispatch assignment
3. Driver status transitions and location updates
4. Administrative monitoring and control

The system is built as a monolithic Flask application with MySQL persistence and HTML template rendering.

### 2.3 Purpose
Purpose of the software:
- Digitize ambulance dispatch for faster coordination
- Provide transparent booking-to-completion tracking
- Improve communication between patient, driver, and admin
- Offer operational visibility and issue logging for administrators

### 2.4 Scope
Functional scope includes:
- User signup/login and emergency booking
- Driver assignment and acceptance workflow
- GPS-based location synchronization
- Status transitions: `requested -> pending -> accepted -> on-the-way -> reached -> completed`
- Notifications and feedback channels
- Admin CRUD and system oversight

### 2.5 Product perspective
LifeLink is a standalone academic prototype with optional third-party integrations (Twilio, SMTP, maps).  
It can run locally on a laptop with MySQL, and Android apps connect over LAN for mobile demonstrations.

### 2.6 Product function
Core functions from source code:
- Dynamic schema initialization (`ensure_schema`) and admin auto-recovery (`ensure_default_admin`)
- Booking creation with optional profile geodata and emergency metadata
- Ambulance recommendation rules from symptom/medical text
- Hospital-aware dispatch matching (nearest hospital and available team)
- ETA computation based on Haversine distance
- Driver-controlled status and dispatch progression
- JSON APIs for tracking and unread notifications
- Admin bug tracker with automatic runtime error recording

### 2.7 User characteristics
- **Patient/User:** basic smartphone/web user, minimal technical knowledge
- **Driver:** operational user with location permission and trip action usage
- **Admin:** supervisory user managing records and dispatch operations

### 2.8 Assumption
Assumptions required by current implementation:
- MySQL service is active and reachable
- Database credentials/environment variables are valid
- Browser geolocation permissions are granted where needed
- Driver phone has GPS and internet access
- Patient and backend are reachable on same network in LAN demo mode
- Twilio/SMTP credentials are configured only if SMS/email is required

### 2.9 Project module
Module grouping in implementation:
- **Presentation Layer:** `templates/*`, `static/*`
- **Application Layer:** `app.py` route handlers + business helpers
- **Data Layer:** MySQL tables (`users`, `drivers`, `ambulances`, `hospitals`, `bookings`, `notifications`, `feedback`, `payments`, `login_activity`, `bug_tickets`)
- **Mobile Clients:** Android driver and patient apps

### 2.10 Design constraints
- Monolithic architecture in a single backend file (`app.py`)
- No formal unit/integration test suite in repository
- No background worker/queue; synchronous request model
- Production-grade auth hardening and secret management not fully enforced
- Payment routes are intentionally simplified/redirect-driven
- Machine learning model artifact exists (`model/disease_model.pkl`) but is not active in runtime code

### 2.11 System attributes
**Security:**
- Password hashing via Werkzeug for users and drivers
- Session-based role checks for protected routes
- Auto-upgrade plaintext password to hash on successful login

**Reliability:**
- DB reconnection logic (`retry_db_once`)
- Runtime error capture into bug tracker

**Usability:**
- Role-specific dashboards
- Notification popups with mark-read APIs
- Location auto-fill from browser geolocation

**Maintainability:**
- Schema compatibility checks with incremental column creation
- Clear module-wise route naming

---

## Chapter 3 - SYSTEM DESIGN

### 3.1 Introduction
The system design combines role-based workflows, database-backed state transitions, and location-aware dispatching.  
It follows request-response architecture with template rendering and JSON APIs.

### 3.2 Context flow diagram
```mermaid
flowchart LR
    U["User / Patient"] -->|"Signup, booking, tracking, feedback"| S["LifeLink Flask System"]
    D["Driver"] -->|"Login, status update, GPS updates"| S
    A["Admin"] -->|"Manage resources and bookings"| S
    S -->|"Reads/Writes"| DB[("MySQL Database")]
    S -->|"SMS alerts (optional)"| T["Twilio API"]
    S -->|"Email receipt (optional)"| M["SMTP Server"]
    S -->|"Live map tiles"| O["OpenStreetMap/Leaflet"]
```

### 3.3 State diagram
```mermaid
stateDiagram-v2
    [*] --> requested
    requested --> pending: assignment created
    pending --> accepted: driver accepts
    pending --> requested: driver rejects/reassign
    accepted --> on_the_way: driver starts trip
    on_the_way --> reached: driver arrives
    reached --> completed: trip closed
    completed --> [*]
```

### 3.4 State diagram symbols
- **Initial state (`[*]`)**: booking lifecycle has not started
- **State box**: a stable booking status (`requested`, `pending`, etc.)
- **Transition arrow**: event-triggered status change (admin action or driver action)
- **Terminal state (`[*]`)**: completed booking exits active lifecycle

### 3.5 Flowchart
```mermaid
flowchart TD
    A["User login/signup"] --> B["Open Booking Form"]
    B --> C["Submit pickup + disease + emergency data"]
    C --> D["Create booking in DB with status=requested"]
    D --> E["Select nearest hospital"]
    E --> F{"Available ambulance+driver in that hospital?"}
    F -- Yes --> G["Assign resources and set status=pending"]
    F -- No --> H["Keep requested/pending for manual assignment"]
    G --> I["Send notifications to user, driver, admin"]
    H --> I
    I --> J{"Driver action"}
    J -- Accept --> K["status=accepted"]
    J -- Reject --> L["Requeue booking"]
    K --> M["status=on-the-way"]
    M --> N["status=reached"]
    N --> O["status=completed and free resources"]
```

---

## Chapter 4 - DETAILED DESIGN

### 4.1 Introduction
Detailed design in LifeLink is implemented as:
- Utility/helper functions (distance, ETA, schema checks, notifications)
- Route-centric controllers for each module
- Template pages for presentation
- JavaScript polling for live notifications/tracking
- Database normalization across operational entities

Key backend design facts:
- Single Flask app instance with DB global connection handling
- `@app.before_request` ensures DB + schema availability on every request (except static/logout)
- All major entities are managed by explicit SQL queries
- Driver location updates synchronize both `drivers` and linked `ambulances` records

### 4.2 Flowchart
Detailed processing flow for booking assignment and tracking:

```mermaid
flowchart TD
    A["POST /booking"] --> B["Validate session and user profile"]
    B --> C["Parse coordinates and emergency fields"]
    C --> D["Insert booking row"]
    D --> E["assign_hospital_dispatch()"]
    E --> F["select_nearest_hospital()"]
    F --> G["Find available ambulance+driver in selected hospital"]
    G --> H{"Match found?"}
    H -- Yes --> I["Update booking: pending + ambulance_id + driver_id + ETA"]
    H -- No --> J["Send pending/manual notifications"]
    I --> K["Update resources: ambulance assigned, driver busy"]
    K --> L["Driver sees booking in /driver/dashboard"]
    L --> M["POST /driver/update_status actions"]
    M --> N["Status transitions and notifications"]
    N --> O["POST /api/driver-location/<token> updates GPS"]
    O --> P["/api/track-booking and /admin/api/live-tracking consume live data"]
```

---

## Chapter 5 - CODING

### 5.1 Front end coding
Front end is template-driven (Jinja + HTML/CSS/JS).

Implemented page groups:
- **Auth pages**: `templates/auth/login.html`, `templates/auth/signup.html`
- **User pages**: `templates/user/home.html`, `templates/user/symptoms.html`, `templates/user/track_ambulance.html`
- **Booking pages**: `templates/booking/booking.html`, `templates/booking/my_booking.html`
- **Driver pages**: `templates/driver/login.html`, `templates/driver/dashboard.html`, `templates/driver/live_location.html`
- **Admin pages**: 12 pages under `templates/admin/`
- **Shared pages**: message and notifications views

Static scripts:
- `static/predict.js`: symptom triage UI logic
- `static/user_notifications.js`: unread polling and popup toasts
- `static/admin.js`: active sidebar link highlight
- `static/admin.css`: admin layout/theme and component styles

Front-end behavior highlights:
- Geolocation autofill in signup and booking forms
- Live map tracking with Leaflet on user and admin pages
- Polling cycle for notifications (10 seconds)
- Responsive layout rules for mobile and desktop

### 5.2 Back end coding
Backend is implemented in `app.py` with grouped responsibilities:

1. **System setup and resilience**
- DB connection/reconnect logic
- Schema auto-migration and default admin creation
- Global exception capture and automatic bug ticket insertion

2. **Authentication**
- `/login`, `/signup`, `/driver/login`, `/logout`
- guest login and social demo login routes

3. **Booking and dispatch**
- `/booking`, `/my-booking`, `/api/track-booking/<booking_id>`
- hospital-based assignment (`assign_hospital_dispatch`)
- ETA/distance calculations

4. **Driver operations**
- `/driver/dashboard`
- `/driver/update_status`
- `/driver/live/<tracking_token>`
- `/api/driver-location/<tracking_token>`

5. **Admin operations**
- dashboards and CRUD for users/drivers/ambulances/hospitals/bookings
- live tracking API endpoint (`/admin/api/live-tracking`)
- notifications, feedback, payments, bug tracker

6. **Notifications**
- role-based creation helper and optional SMS integration
- unread polling API and mark-read API

### 5.3 Input images
This project is primarily input-form and coordinate-data driven.  
From code review, the key "input assets" and user-provided inputs are:

- **Text input fields**:
  - user details (name, email, phone)
  - pickup location
  - disease type and medical notes
  - admin messages and bug reports
- **Selection inputs**:
  - emergency level
  - status transitions
  - role targeting
- **Geolocation inputs**:
  - browser geolocation (signup/booking/tracking)
  - driver GPS via browser and Android app
- **Static image in repository**:
  - `static/LifeLink Logo.png`

Notes:
- No disease-image classification pipeline is implemented in current source.
- Symptom handling is text-based rule logic in frontend/backend.

### 5.4 Google-Colab file coding
Current repository status:
- No `.ipynb` Google Colab notebook exists in the source tree.
- `model/disease_model.pkl` exists but is empty (0 bytes) and not loaded in backend runtime.

What is currently implemented instead:
- Rule-based ambulance recommendation:
  - `Ventilator` for respiratory keywords
  - `ICU` for cardiac/critical/trauma keywords
  - `Basic` otherwise

Suggested Colab integration path (future):
1. Prepare symptom dataset and training notebook in Colab.
2. Train model and export valid `.pkl`.
3. Add `joblib.load(...)` in Flask startup.
4. Replace rule-based recommendation with model inference fallback strategy.
5. Keep rule engine as backup if model fails.

---

## Chapter 6 - SCREENSHOT

### 6.1 Screenshots
Source repository currently contains one direct static image asset:

![LifeLink Logo](../static/LifeLink%20Logo.png)

Recommended screenshot set for final report submission (capture while app is running):
- Login page (`/login`)
- Signup page (`/signup`)
- User home dashboard (`/home`)
- Symptoms checker (`/symptoms`)
- Booking form (`/booking`)
- My booking page (`/my-booking`)
- Live track map (`/track-ambulance`)
- Driver login (`/driver/login`)
- Driver dashboard with assigned booking (`/driver/dashboard`)
- Driver live GPS page (`/driver/live/<tracking_token>`)
- Admin dashboard (`/admin/dashboard`)
- Admin drivers page with live-link actions (`/admin/drivers`)
- Admin bookings page (`/admin/bookings`)
- Admin live tracking map (`/admin/live-tracking`)
- Admin notifications (`/admin/notifications`)
- Admin bug tracker (`/admin/bugs`)
- Admin feedback page (`/admin/feedback`)

---

## Chapter 7 - CONCLUSION

### 7.1 Conclusion
LifeLink successfully demonstrates an end-to-end ambulance dispatch prototype with:
- role-based authentication and access control
- booking lifecycle with dispatch transitions
- automatic resource assignment with hospital and location awareness
- live location sharing and map tracking
- complete admin control suite for operations
- communication support through notifications, optional SMS/email, and feedback loop

The current build is suitable for academic demonstration and documentation.  
Its strongest areas are workflow coverage, practical UI modules, and operational integration across web and Android companion clients.

---

## Chapter 8 - BIBLIOGRAPHY

### 8.1 Bibliography
- Flask Documentation: https://flask.palletsprojects.com/
- Werkzeug Security Helpers: https://werkzeug.palletsprojects.com/
- MySQL Documentation: https://dev.mysql.com/doc/
- mysql-connector-python Docs: https://dev.mysql.com/doc/connector-python/en/
- Twilio Messaging API Docs: https://www.twilio.com/docs/messaging
- Python `smtplib` Docs: https://docs.python.org/3/library/smtplib.html
- Leaflet Docs: https://leafletjs.com/
- OpenStreetMap: https://www.openstreetmap.org/
- Android Developer Documentation: https://developer.android.com/docs
- Google Play Services Location API: https://developers.google.com/android/reference/com/google/android/gms/location/package-summary

