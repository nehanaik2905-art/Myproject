# Completion Guide

## 1. Improve Disease-to-Ambulance Matching
Steps:
1. Keep ambulance types as `Basic`, `ICU`, and `Ventilator`.
2. Store recommended ambulance type in booking table.
3. Show it on admin booking page.
4. Use it in assignment preference logic.

## 2. Add Hospital Module
Steps:
1. Create `hospitals` table.
2. Add hospital management page for admin.
3. Add `hospital_id` to `bookings`.
4. Notify selected hospital when booking is accepted.

Suggested table:
```sql
CREATE TABLE hospitals (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    location_text VARCHAR(255),
    latitude DECIMAL(10,7),
    longitude DECIMAL(10,7),
    emergency_contact VARCHAR(20)
);
```

## 3. Add Better Reports
Steps:
1. Create `/admin/reports`.
2. Show total bookings by date.
3. Show booking status counts.
4. Show average feedback rating.
5. Add CSV export if needed.

## 4. Strengthen Validation
Steps:
1. Validate phone numbers.
2. Validate latitude/longitude range.
3. Prevent empty medical notes or feedback misuse.
4. Add clear error messages on forms.

## 5. Improve Payment Module
Steps:
1. Link payments directly with bookings.
2. Add user-side payment success page.
3. Store success/failure status properly.
4. Allow receipt download for users too.
