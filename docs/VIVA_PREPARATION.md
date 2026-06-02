# Viva Preparation

## Short Explanation
"My project is LifeLink, a specific disease ambulance dispatch system. It is a Flask and MySQL based web application with user, driver, and admin modules. The user can book and track an ambulance, the driver can update trip status, and the admin can manage the complete system."

## Long Explanation
"LifeLink is an emergency support project built for faster ambulance coordination. The user can register, enter disease or emergency details, and request an ambulance. The system stores the request in MySQL and suggests a suitable ambulance type. If resources are available, the backend assigns an ambulance and driver. The driver can accept the booking and update status, while the admin controls all modules from the dashboard. The project also supports notifications, feedback, live tracking, payment records, and bug tracking."

## Common Viva Questions
1. **What is the aim of your project?**  
   To create a disease-aware ambulance dispatch and tracking system.
2. **Which technologies are used?**  
   Flask, MySQL, HTML, CSS, JavaScript.
3. **Why did you use Flask?**  
   It is simple, lightweight, and suitable for student projects.
4. **What are the main modules?**  
   User, driver, admin, booking, tracking, feedback, notifications, payments, bug tracker.
5. **How does booking work?**  
   User submits form, backend stores booking, suggests ambulance type, and assigns resources.
6. **How is nearest ambulance found?**  
   Using latitude/longitude and distance calculation.
7. **What is the purpose of the admin module?**  
   It manages users, drivers, ambulances, bookings, and system activity.
8. **How does live tracking work?**  
   Driver location is updated in database and fetched through API.
9. **Is this full AI?**  
   Not full ML AI; current version uses rule-based recommendation.
10. **What is future scope?**  
   Hospital integration, stronger AI, and advanced reports.

## Code-Based Questions
- What does `ensure_schema()` do?  
  It creates missing tables and columns.
- What does `assign_nearest_resources()` do?  
  It assigns suitable available ambulance and driver.
- Why are sessions used?  
  To maintain login state.
- What does `api_track_booking()` return?  
  JSON tracking data for the booking.

## Scenario Questions
- **What if no ambulance is available?**  
  Booking is created and waits for manual admin assignment.
- **What if driver rejects booking?**  
  Booking is reset for reassignment and notifications are sent.
- **What if database fails?**  
  The app shows database unavailable message and retry logic is used.
