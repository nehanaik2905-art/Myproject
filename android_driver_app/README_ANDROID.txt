LifeLink Driver Android App
===========================

What it does:
- Runs on Android phone
- Sends driver's live GPS location to the Flask server
- Updates admin live tracking and user tracking pages

How to use:
1. Open this folder in Android Studio:
   `android_driver_app`
2. Let Gradle sync complete
3. Install the app on an Android phone
4. In admin -> Drivers page, click `Copy Live Link`
5. Paste the token part into the app, or use the token from the copied URL
6. Enter the server URL using your computer's LAN IP, not `127.0.0.1`
   Example: `http://192.168.1.10:5000`
7. Tap `Start Live Sharing`
8. Allow location permission

Important:
- Phone and laptop must be on the same Wi-Fi network
- Flask app must be running on the laptop
- MySQL must also be running
- If Windows Firewall blocks the port, allow Python/port 5000

Token hint:
- If copied link is:
  `http://192.168.1.10:5000/driver/live/ABC123`
  then the token is:
  `ABC123`
