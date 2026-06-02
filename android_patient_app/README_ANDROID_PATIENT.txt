LifeLink Patient Android App
============================

What it does:
- Runs on Android phone
- Opens the real patient web flow in a mobile app shell
- Lets patient login, book an ambulance, track current booking, and view notifications
- Supports browser geolocation inside the app so booking and tracking can use location

How to use:
1. Open this folder in Android Studio:
   `android_patient_app`
2. Let Gradle sync complete
3. Install the app on an Android phone
4. Enter the Flask server URL using your computer's LAN IP, not `127.0.0.1`
   Example: `http://192.168.1.10:5000`
5. Tap `Open Login`
6. Login as patient and use the top buttons for booking, tracking, and notifications

Important:
- Phone and laptop must be on the same Wi-Fi network
- Flask app must be running on the laptop
- MySQL must also be running
- If Windows Firewall blocks the port, allow Python/port 5000
- This app uses the same server pages, so changes in Flask automatically reflect here

Recommended patient flow:
1. Open Login
2. Sign up or login
3. Open Booking
4. Request Ambulance
5. Open My Booking
6. Open Track
