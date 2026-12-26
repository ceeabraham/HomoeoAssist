# HomoeoAssist

Offline-first homeopathic clinical management system for Android.

## Phase 1

- Room offline storage for patients, visits, prescriptions, follow-ups and a remedy library.
- Jetpack Compose screens for dashboard, patient management, visit entry, follow-up and remedy reference.
- Dr. Eahma on-device TFLite intent classifier with local remedy lookup, previous-case search and prescription safety alerts.
- No INTERNET permission; application data and inference stay on the device.

## Phase 2

- Payments and billing with consultation/medicine charges, discounts, amount paid, balance due and outstanding dues.
- Four-digit PIN lock with Android Keystore encryption and biometric unlock when available.
- AES-256-GCM encrypted JSON backup and restore through Android Keystore.

## Phase 3

- Inventory stock entries with batch, expiry, supplier, low-stock and 30-day expiry alerts.
- Daily, weekly, monthly and yearly reports for patients, visits, income, follow-ups, outstanding dues and most used remedies.

## Phase 4

- Offline prescription PDF export with clinic header, patient details, remedies, advice, review date and doctor signature.

## Phase 5

- Expanded offline remedy/materia medica library with traditional complementary, antidote, inimical, follows-well, duration, miasm and thermals references.
- Existing installations update reference data automatically without duplicates.

## Phase 6

- Full case-taking fields for mental symptoms, physical generals, desires/aversions, modalities and investigations.
- Follow-up analytics with improvement percentage, aggravation/amelioration trackers, direction of cure and symptom trends.
- Potency advisor with age, sensitivity, acute/chronic, past response and pathology-depth suggestions.
- Additional pregnancy and duplicate-potency safety warnings.

## Phase 7

- Dashboard today's patients, follow-ups and income.
- Prescription builder potency, administration, timing, duration and repeat options with auto-grouped output.

## Phase 8

- Clinical notes, favourite remedies and knowledge search in Dr. Eahma and Clinical tools.

## Phase 9

- Licensing and feature flags with trial patient/visit limits and paid feature checks for PDF, backup, inventory, full reports and Dr. Eahma chat.

## Phase 10

- QR verification on prescription PDF, CSV export and automatic backup reminder.

## Phase 11

- Add Patient form with calendar DOB picker, age-only option, country code list with default +91 India and 10-digit mobile validation, gender list, and mandatory name/mobile/age-or-DOB fields.

## Phase 12

- Mother tincture (Q) remedy entries and prescription fields for drops and normal/lukewarm/hot temperature with timing and before/after food administration.

## Phase 13

- Quantity text box for drops/pills/tabs for all remedies, Q water dropdown (normal/lukewarm/hot water), and pipe-format prescription output in grouped view, patient detail and PDF.

## Build

Requirements: JDK 17 and Android SDK 35.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Debug builds set `DEBUG_LICENSE_UNLOCK=true` for temporary feature testing. Release builds set it to `false` and keep the normal trial/paid licence checks. Disable this flag before distributing a release build.

## CI

GitHub Actions runs unit tests, the debug APK build and lint on pull requests and pushes to `main`. The debug APK is uploaded as a workflow artifact.

## Offline model

`app/src/main/assets/dr_eahma_intent.tflite` is a small intent classifier trained on synthetic English and Tamil examples. It classifies the request intent; Dr. Eahma then uses local Room data and deterministic safety rules. The synthetic holdout accuracy is recorded in `tools/intent_model_metrics.json`.

To retrain with TensorFlow 2.17.1:

```bash
python tools/train_intent_model.py
```

## Safety and scope

Use synthetic or de-identified data for testing. Dr. Eahma supports reference only; the doctor makes the final clinical decision. Verify remedy relationships with a qualified homeopathic materia medica.

Further clinical validation and additional materia medica sources are planned for later phases. Traditional remedy relationships must be verified with a qualified homeopathic materia medica before prescribing.
