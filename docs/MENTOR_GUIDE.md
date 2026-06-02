# Mentor Guide

## Step 1: Run the Project Correctly
- Start MySQL service.
- Create or confirm database `lifelink`.
- Install packages from `requirements.txt`.
- Run `python app.py`.

## Step 2: Test Basic Login Flow
- Create one user account.
- Login as user.
- Login as admin using default admin credentials.
- Login as driver using generated driver account.

## Step 3: Test Booking Flow
- Add at least one ambulance and one driver from admin side.
- Login as user and create booking.
- Check whether auto-assignment works.
- Open `My Booking` and `Track Ambulance`.

## Step 4: Test Driver Flow
- Login as driver.
- Accept booking.
- Mark `on-the-way`, `reached`, and `completed`.
- Confirm that status changes are visible for user and admin.

## Step 5: Test Admin Flow
- Manage drivers and ambulances.
- Send notifications.
- View feedback and payments.
- Open bug tracker and dashboard.

## Step 6: Prepare Submission
- Read `docs/FINAL_PROJECT_REPORT.md`
- Read `docs/CODE_EXPLANATION.md`
- Read `docs/SYNOPSIS_VERIFICATION.md`
- Revise from `docs/VIVA_PREPARATION.md`

## Step 7: Improve Before Final Demo
- Add more sample drivers and ambulances.
- Keep one test booking ready.
- Keep one driver phone for live location demo.
- Prepare short introduction and architecture explanation.
