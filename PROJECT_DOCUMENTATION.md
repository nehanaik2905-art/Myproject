# LifeLink Project Documentation

## Overview
LifeLink is an ambulance booking and live tracking system with:

- a Flask + MySQL web application
- a user side for signup, login, booking, tracking, notifications, and feedback
- an admin side for users, drivers, ambulances, bookings, notifications, feedback, live dispatch, and bug tracking
- a driver Android app for sending live GPS location
- a patient Android app for mobile login, booking, tracking, and notifications

This project is designed to demonstrate ambulance dispatch, live location updates, and emergency response coordination in a college-project-friendly way.

## Main Project Structure

- Backend: [app.py](F:/New folder/Lifelink/Lifelink/app.py)
- Database setup: [database.sql](F:/New folder/Lifelink/Lifelink/database.sql)
- Python dependencies: [requirements.txt](F:/New folder/Lifelink/Lifelink/requirements.txt)
- Templates: `F:\New folder\Lifelink\Lifelink\templates`
- Static files: `F:\New folder\Lifelink\Lifelink\static`
- Driver app: [android_driver_app](F:/New folder/Lifelink/Lifelink/android_driver_app)
- Patient app: [android_patient_app](F:/New folder/Lifelink/Lifelink/android_patient_app)
- Driver dashboard sample data: [driver_dashboard_sample_data.sql](F:/New folder/Lifelink/Lifelink/driver_dashboard_sample_data.sql)
- Startup guide: [README_RUN.txt](F:/New folder/Lifelink/README_RUN.txt)
- Windows launcher: [run_lifelink.bat](F:/New folder/Lifelink/run_lifelink.bat)

## Core Roles

### User / Patient
The user can:

- sign up with name, email, password, phone, location, and medical info
- login or use guest/demo login options available on the website
- book an ambulance
- view current booking
- track ambulance live on a map
- see website notifications
- submit feedback
- use emergency call links

### Admin
The admin can:

- manage users
- manage drivers
- manage ambulances
- manage bookings
- assign drivers and ambulances
- send notifications
- view and reply to feedback
- view live tracking map
- use bug tracker
- review automatically recorded runtime bugs

### Driver
The driver can share live location in two ways:

- by opening the browser live-share link on a phone
- by using the Android driver app

## How The System Works

## 1. User Registration
When a user signs up:

- their account is created in the `users` table
- phone number, location text, medical info, latitude, and longitude can be stored
- this helps with faster future booking

## 2. Ambulance Booking
When a user opens the booking page:

- the app reads the saved profile data
- the user can confirm pickup location and medical notes
- the booking is saved in the `bookings` table

During booking, the system tries to:

- find an available ambulance
- find an available driver
- choose the nearest suitable ambulance based on stored coordinates
- assign them automatically
- estimate arrival time
- notify the user

## 3. Live Tracking
Tracking works by storing live coordinates from the driver side.

There are two live tracking sources:

- browser live-share page: `/driver/live/<tracking_token>`
- Android driver app: posts GPS to `/api/driver-location/<tracking_token>`

When driver coordinates are updated:

- driver current location is updated
- ambulance current location is synced
- ETA can be recalculated
- admin live tracking page reflects the new location
- user tracking page reflects the new location

## 4. Notifications
Notifications are used for:

- booking confirmation
- assignment updates
- status changes
- custom admin messages

Notifications appear:

- on the website
- as popup messages for users
- as SMS if Twilio is configured correctly

## 5. Bug Tracking
The app includes:

- manual bug tracker for admin
- automatic runtime bug recording

If an unhandled runtime error happens, the app tries to:

- record the route
- record the error type
- record the message
- record traceback
- save it into the admin bug tracker

## Important Main URLs

- User Login: [http://127.0.0.1:5000/login](http://127.0.0.1:5000/login)
- Home: [http://127.0.0.1:5000/home](http://127.0.0.1:5000/home)
- Booking: [http://127.0.0.1:5000/booking](http://127.0.0.1:5000/booking)
- My Booking: [http://127.0.0.1:5000/my-booking](http://127.0.0.1:5000/my-booking)
- Track Ambulance: [http://127.0.0.1:5000/track-ambulance](http://127.0.0.1:5000/track-ambulance)
- Notifications: [http://127.0.0.1:5000/notifications](http://127.0.0.1:5000/notifications)
- Driver Login: [http://127.0.0.1:5000/driver/login](http://127.0.0.1:5000/driver/login)
- Driver Dashboard: [http://127.0.0.1:5000/driver/dashboard](http://127.0.0.1:5000/driver/dashboard)
- Admin Dashboard: [http://127.0.0.1:5000/admin/dashboard](http://127.0.0.1:5000/admin/dashboard)
- Admin Live Tracking: [http://127.0.0.1:5000/admin/live-tracking](http://127.0.0.1:5000/admin/live-tracking)
- Bug Tracker: [http://127.0.0.1:5000/admin/bugs](http://127.0.0.1:5000/admin/bugs)

## Default Admin Login

- Email: `admin@lifelink.com`
- Password: `admin123`

## Default Driver Login

- Existing drivers without custom credentials are auto-prepared with:
  - email format: `driver<ID>@lifelink.com`
  - password: `driver123`
- Sample driver login is also included in [driver_dashboard_sample_data.sql](F:/New folder/Lifelink/Lifelink/driver_dashboard_sample_data.sql)

## Web App Setup

## Requirements

- Python 3.10 or newer
- MySQL server running locally
- database named `lifelink`

## Install Python Packages
Open terminal inside `F:\New folder\Lifelink\Lifelink` and run:

```powershell
pip install -r requirements.txt
```

## Database Setup
Create MySQL database:

```sql
CREATE DATABASE lifelink;
```

Import the SQL file if needed:

```powershell
mysql -u root -p lifelink < database.sql
```

Note:
- the app also creates several missing tables/columns at startup
- MySQL still needs to be running

## Start The Web App
Simplest way:

1. Double-click [run_lifelink.bat](F:/New folder/Lifelink/run_lifelink.bat)
2. Keep the black terminal window open
3. Open the login page in browser

Manual way:

```powershell
cd "F:\New folder\Lifelink\Lifelink"
python app.py
```

## SMS Setup
SMS works only if these environment variables are configured:

- `TWILIO_ACCOUNT_SID`
- `TWILIO_AUTH_TOKEN`
- `TWILIO_FROM_NUMBER`

Without them:

- website notifications still work
- SMS is skipped safely

## Live Tracking Setup

## Option 1: Browser Link For Driver
Admin goes to Drivers page and uses:

- `Open Live Share`
- or `Copy Live Link`

Driver then:

1. opens the link on a phone
2. allows location permission
3. keeps the page open

This is enough for demo and testing.

## Option 2: Android Driver App
The Android driver app sends live GPS directly to the backend.

Folder:
- [android_driver_app](F:/New folder/Lifelink/Lifelink/android_driver_app)

How it works:

1. admin copies the driver live token/link
2. driver enters server URL and tracking token into app
3. app requests phone GPS
4. app posts live coordinates to Flask
5. admin and user pages show updated location

## Patient Android App
Folder:
- [android_patient_app](F:/New folder/Lifelink/Lifelink/android_patient_app)

What it does:

- opens the patient web flow inside a mobile app shell
- supports login
- supports booking
- supports my booking
- supports tracking
- supports notifications
- supports phone geolocation inside the app

This app uses the same Flask routes as the website, so patient-side features stay in sync with web changes.

## How To Build APK

## Important Note
This project currently contains Android Studio projects, not ready-made signed release APKs.

You must build APK from Android Studio.

## Build Driver APK

1. Open Android Studio
2. Choose `Open`
3. Select [android_driver_app](F:/New folder/Lifelink/Lifelink/android_driver_app)
4. Wait for Gradle sync
5. If Android Studio asks to trust/open the project, allow it
6. Build debug APK:
   - `Build > Build APK(s)`
7. After build completes, APK is usually created in:

```text
android_driver_app\app\build\outputs\apk\debug\
```

Typical file:

```text
app-debug.apk
```

## Build Patient APK

1. Open Android Studio
2. Choose `Open`
3. Select [android_patient_app](F:/New folder/Lifelink/Lifelink/android_patient_app)
4. Wait for Gradle sync
5. Build debug APK:
   - `Build > Build APK(s)`
6. APK is usually created in:

```text
android_patient_app\app\build\outputs\apk\debug\
```

Typical file:

```text
app-debug.apk
```

## Build Signed Release APK
If you need a shareable release APK:

1. Open project in Android Studio
2. Go to `Build > Generate Signed Bundle / APK`
3. Choose `APK`
4. Create or select keystore
5. Complete wizard
6. Android Studio will generate a signed release APK

## How To Test On Phone

## For Web App

1. Start Flask app on laptop
2. Open browser on laptop
3. Test:
   - login
   - signup
   - booking
   - my booking
   - track ambulance
   - notifications
   - admin dashboard
   - live tracking

## For Patient App

1. Phone and laptop must be on same Wi-Fi
2. Start Flask app on laptop
3. Find laptop LAN IP
4. Open patient app
5. Enter server URL like:

```text
http://192.168.1.10:5000
```

6. Open Login
7. Login/signup
8. Open Booking
9. Request ambulance
10. Open My Booking and Track

## For Driver App

1. Phone and laptop must be on same Wi-Fi
2. Start Flask app on laptop
3. Admin copies driver live link/token
4. Open driver app
5. Enter server URL using LAN IP
6. Enter token
7. Start live sharing
8. Allow location permission
9. Open admin live tracking and user track page

## Troubleshooting

## 1. Browser says `127.0.0.1 refused to connect`
Reason:
- Flask app is not running

Fix:
- restart with [run_lifelink.bat](F:/New folder/Lifelink/run_lifelink.bat)
- keep terminal open

## 2. Login fails for admin
Use:

- email: `admin@lifelink.com`
- password: `admin123`

If database has wrong admin row, update it manually in MySQL.

## 3. Mobile app cannot connect
Check:

- same Wi-Fi on phone and laptop
- using laptop LAN IP, not `127.0.0.1`
- Flask is running
- Windows Firewall is not blocking port `5000`

## 4. GPS not updating
Check:

- location permission granted on phone
- phone GPS is on
- browser live-share page or driver app remains open

## 5. SMS not sending
Check Twilio env vars:

- `TWILIO_ACCOUNT_SID`
- `TWILIO_AUTH_TOKEN`
- `TWILIO_FROM_NUMBER`

## Suggested Demo Flow

1. Start Flask app
2. Login as user
3. Book ambulance
4. Show notification and my booking page
5. Open admin dashboard
6. Show booking and assignment
7. Start driver live sharing on phone
8. Open admin live tracking page
9. Open user tracking page
10. Show bug tracker if needed

## Notes

- The web app is the main source of truth.
- Both Android apps are companions to the Flask backend.
- The patient app uses the same web pages inside an Android shell.
- The driver app sends native GPS updates to the backend.
- A real production deployment would still need hosting, stronger security, and more extensive device testing.
