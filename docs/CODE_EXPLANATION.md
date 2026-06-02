# LifeLink Code Explanation

## System Working in Simple Terms
LifeLink is a role-based ambulance dispatch system.

- The **user** signs up, logs in, enters disease or symptom details, and books an ambulance.
- The **backend** stores booking data in MySQL and tries to assign an available ambulance and driver.
- The **driver** logs in, sees the assigned booking, accepts or rejects it, and updates trip status.
- The **admin** manages users, drivers, ambulances, bookings, notifications, feedback, payments, and bug reports.

## Frontend and Backend Connection
- HTML forms send data to Flask routes.
- Flask reads data using `request.form`.
- Flask stores and reads records using SQL queries.
- Flask passes values to templates using `render_template`.
- JavaScript calls API routes for live tracking and notifications.

## Main Files

### `app.py`
Main backend file. It contains:
- database connection logic
- schema creation logic
- user, driver, and admin routes
- booking logic
- tracking logic
- notifications
- feedback and payments
- bug tracker

### `database.sql`
Initial database setup file. The latest real schema is maintained in `ensure_schema()` inside `app.py`.

### `requirements.txt`
Python dependencies needed to run the project.

### `static/predict.js`
Handles front-end symptom checking and emergency guidance.

### `static/user_notifications.js`
Checks unread notifications and supports live alert behavior.

### `templates/auth`
Login and signup pages.

### `templates/user`
User home, symptoms checker, and live tracking pages.

### `templates/booking`
Booking page and booking status page.

### `templates/driver`
Driver login, dashboard, and live location page.

### `templates/admin`
Admin dashboard and management pages.

## Important Functions

### Database Functions
- `ensure_db_connection()`  
  creates or restores MySQL connection.

- `retry_db_once(operation, fallback=None)`  
  retries a database operation once if connection fails.

- `table_has_column(table_name, column_name)`  
  checks for schema compatibility.

- `ensure_schema()`  
  creates all required tables and missing columns.

### Utility Functions
- `parse_coordinate(value)`  
  converts latitude/longitude text to float.

- `calculate_distance_km(lat1, lon1, lat2, lon2)`  
  calculates distance between two coordinates.

- `estimate_arrival_minutes(distance_km)`  
  calculates approximate ETA.

- `booking_status_label(status)`  
  converts internal status to readable text.

- `get_recommended_ambulance_type(disease_type, emergency_level, medical_notes)`  
  suggests `Basic`, `ICU`, or `Ventilator`.

- `assign_nearest_resources(...)`  
  assigns available ambulance and driver and updates booking status.

### Authentication Functions
- `login()`  
  user/admin login.

- `driver_login()`  
  driver login.

- `signup()`  
  user registration.

- `login_guest()`  
  guest login for demo.

- `login_social(provider)`  
  social demo login.

- `logout()`  
  clears session.

### User Functions
- `home()`  
  loads user dashboard.

- `symptoms()`  
  opens symptoms checker page.

- `booking()`  
  creates booking and tries auto-assignment.

- `my_booking()`  
  shows latest booking and first-aid tips.

- `track_ambulance_page()`  
  opens live map page.

- `api_track_booking(booking_id)`  
  returns booking tracking details in JSON.

### Driver Functions
- `fetch_driver_active_booking(driver_id)`  
  fetches active assigned booking.

- `driver_dashboard()`  
  driver control page.

- `driver_update_status()`  
  updates trip status like accept, on-the-way, reached, completed.

### Admin Functions
- `admin_dashboard()`  
  shows summary counts and recent login activity.

- `admin_users()`  
  user management.

- `admin_drivers()`  
  driver management and live share links.

- `admin_ambulances()`  
  ambulance management.

- `admin_bookings()`  
  booking management.

- `assign_booking_resources(booking_id)`  
  manual driver and ambulance assignment.

- `edit_booking(booking_id)`  
  admin status update.

- `update_booking_status(booking_id)`  
  progresses booking through dispatch flow.

- `admin_notifications()`  
  creates and manages notifications.

- `admin_live_tracking()` and `admin_live_tracking_api()`  
  show and fetch live active trips.

### Feedback, Payment, and Bug Functions
- `submit_feedback()`  
  saves feedback.

- `reply_feedback(feedback_id)`  
  saves admin reply.

- `admin_payments()`  
  lists payment records.

- `admin_payment_receipt(payment_id)`  
  downloads receipt.

- `auto_record_bug(...)`  
  stores runtime errors in bug tracker.

- `admin_bugs()`  
  bug listing and creation.

## Main Route List

### User Routes
- `/login`
- `/signup`
- `/home`
- `/symptoms`
- `/booking`
- `/my-booking`
- `/track-ambulance`
- `/notifications`
- `/feedback/submit`

### Driver Routes
- `/driver/login`
- `/driver/dashboard`
- `/driver/update_status`
- `/driver/live/<tracking_token>`
- `/api/driver-location/<tracking_token>`

### Admin Routes
- `/admin/dashboard`
- `/admin/users`
- `/admin/drivers`
- `/admin/ambulances`
- `/admin/bookings`
- `/admin/live-tracking`
- `/admin/notifications`
- `/admin/payments`
- `/admin/feedback`
- `/admin/bugs`

## Data Flow
1. User logs in.
2. User submits booking form.
3. Flask inserts booking in database.
4. System recommends ambulance type and checks available resources.
5. User, driver, and admin notifications are created.
6. Driver updates trip status.
7. Tracking APIs provide latest location/status data.
8. Admin manages system records from dashboard.

## Database Tables
- `users`
- `drivers`
- `ambulances`
- `bookings`
- `notifications`
- `feedback`
- `payments`
- `login_activity`
- `bug_tickets`
