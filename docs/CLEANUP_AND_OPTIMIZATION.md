# Cleanup and Optimization

## Issues Found
- Some UI text had encoding problems.
- Ambulance assignment needed better disease-type preference.
- `database.sql` is older than the runtime schema in `app.py`.

## Fixes Applied
- Cleaned symptom checker text output.
- Rebuilt symptoms page text labels cleanly.
- Improved booking flow with disease-aware ambulance preference.
- Cleaned admin payments display text.

## Redundant Items to Review
- `node_modules`
- `.git`
- `.vscode`
- old sample receipts

## Better Structure Suggestion
```text
Lifelink/
  app.py
  database.sql
  requirements.txt
  templates/
  static/
  docs/
  model/
  receipts/
  android_driver_app/      optional companion
  android_patient_app/     optional companion
```

## Best Practices
- split `app.py` into smaller route modules in future
- keep secrets in environment variables
- maintain one final schema source
- add test files for login and booking flow
