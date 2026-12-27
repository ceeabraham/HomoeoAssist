# HomoeoAssist

Offline-first homeopathic clinical management system for Android.

## Phase 1

- Room offline storage for patients, visits, prescriptions, follow-ups and a remedy library.
- Jetpack Compose screens for dashboard, patient management, visit entry, follow-up and remedy reference.
- Dr. Eahma on-device TFLite intent classifier with local remedy lookup, previous-case search and prescription safety alerts.
- Clinical data and inference stay on the device; Google Play Billing is used only for subscription purchase and renewal.

## Phase 2

- Payments and billing with consultation/medicine charges, discounts, amount paid, balance due and outstanding dues.
- Four-digit PIN lock with Android Keystore encryption and biometric unlock when available.
- AES-256-GCM encrypted JSON backup and restore through Android Keystore.

## Phase 3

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

- Licensing and feature flags with trial patient/visit limits and paid feature checks for PDF, backup, full reports and Dr. Eahma chat.

## Phase 10

- QR verification on prescription PDF, CSV export and automatic backup reminder.

## Phase 11

- Add Patient form with calendar DOB picker, age-only option, country code list with default +91 India and 10-digit mobile validation, gender list, and mandatory name/mobile/age-or-DOB fields.
- Add patient emergency contact, occupation, marital status, blood group, habits, household group and photo URI fields, including CSV/Excel export support.
- Add prescription sharing through the Android share sheet for WhatsApp and other installed apps, plus Excel workbook export.

## Phase 12

- Mother tincture (Q) remedy entries and prescription fields for drops and normal/lukewarm/hot temperature with timing and before/after food administration.

## Phase 13

- Quantity text box for drops/pills/tabs for all remedies, Q water dropdown (normal/lukewarm/hot water), and pipe-format prescription output in grouped view, patient detail and PDF.

## Phase 14

- Offline multi-repertory symptom search in Dr. Eahma with ranked remedy options, source names and matched rubric text.
- A read-only on-device SQLite repertory database with 16 public-domain/CC0 sources, source quality metadata and conservative remedy-name resolution.
- Tamil and English symptom routing without changing the existing intent classifier.

## Build

Requirements: JDK 17 and Android SDK 35.

```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Debug builds set `DEBUG_LICENSE_UNLOCK=true` for temporary full-feature testing. Release builds set it to `false` and require an active subscription for paid features. Disable this flag before distributing a release build.

## Clinical scope

The app focuses on case taking, patient inward records, prescriptions, follow-up symptoms and improvement tracking, and offline Dr. Eahma reference checks.

Dr. Eahma checks configured duplicate, allergy, inimical and antidote relationships and shows complementary/follows-well references. These are reference aids only; the doctor must verify every remedy relationship with a qualified homeopathic materia medica.

## Subscriptions

Release builds use Google Play Billing with the product IDs `sub_weekly`, `sub_monthly` and `sub_yearly`. Create these subscription products and their offers in Play Console before testing purchases. Successful or restored purchases are acknowledged and saved as an encrypted local subscription record with an expiry date.

Offline paid access uses that cached expiry: paid features remain available until the expiry and then lock without requiring a network connection. Purchase and renewal status still require a Play Store connection, and auto-renew is managed by Google Play rather than by the app. Play Billing dependencies can add INTERNET/ACCESS_NETWORK_STATE to the merged manifest; clinical data and inference are not sent by the app. An optional local renewal reminder can be enabled in Settings; Android 13+ notification permission is required.

## CI

GitHub Actions runs unit tests, the debug APK build and lint on pull requests and pushes to `main`. The debug APK is uploaded as a workflow artifact. To also produce a signed release APK, add `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD` under GitHub Settings → Secrets and variables → Actions. The keystore is decoded only into the CI runner temporary directory and is never committed or printed. If these secrets are absent, CI skips the signed release artifact without failing the debug checks.

## Offline model

`app/src/main/assets/dr_eahma_intent.tflite` is a small intent classifier trained on synthetic English and Tamil examples. It classifies the request intent; Dr. Eahma then uses local Room data and deterministic safety rules. The synthetic holdout accuracy is recorded in `tools/intent_model_metrics.json`.

To retrain with TensorFlow 2.17.1:

```bash
python tools/train_intent_model.py
```

## Offline repertory

Dr. Eahma routes explicit repertory requests and natural-language symptom descriptions to `RepertoryRepository`. The repository parses conversational wording and symptom synonyms, searches the bundled SQLite FTS index on the device with prefix/LIKE fallback, ranks matching rubrics, and returns remedy options with their source repertories. Exact rubric wording is not required. Previous-case, safety, notes, favourites and remedy-reference requests continue through the existing intent classifier.

The compressed asset is `app/src/main/assets/repertory_offline.db.bin`; no repertory network request is made. See [REPERTORY_SOURCES.md](REPERTORY_SOURCES.md) for attribution, included books, exclusions, quality limitations and regeneration instructions.

## Safety and scope

Use synthetic or de-identified data for testing. Dr. Eahma supports reference only; the doctor makes the final clinical decision. Verify remedy relationships with a qualified homeopathic materia medica.

Further clinical validation and additional materia medica sources are planned for later phases. Traditional remedy relationships must be verified with a qualified homeopathic materia medica before prescribing.
