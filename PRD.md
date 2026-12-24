# FitGuard — Product Requirements Document (PRD)

**Status:** v2 rebuild baseline. It supersedes two decisions in
`docs/superpowers/specs/2026-12-21-fitguard-firebase-rebuild-design.md`:
"no custom server" and "on-device LiteRT/TFLite inference". A narrow Node.js
backend now runs prediction (TF.js) + privileged operations, and the app
never loads a model. Where the spec differs from these root docs, the root
docs win (delta list at the top of the spec).
**Rule:** this project is recreated from scratch. Do not reference, copy, or
depend on any previous FitGuard code, prompts, or assets (`*-old/` folders).

## 1. Problem

People with diabetes must repeatedly record blood glucose, blood pressure,
meals, water, activity, and medication — yet most health apps are cluttered,
hard for older users, or fragmented across several tools. Poor adherence to
logging and medication is a primary reason self-management fails.

## 2. Product

FitGuard is an Android app (Kotlin) for daily diabetes self-management:

- Fast, low-clutter logging of glucose/BP, meals, water, and activity.
- Medication schedules with on-device reminders and taken/missed adherence.
- A calm dashboard: today at a glance, weekly trends.
- Diabetes **risk screening** (not diagnosis) for users who indicate they
  have not been diagnosed, computed by a TensorFlow model served by the
  Node.js backend.
- Optional Health Connect sync (steps, weight, exercise).
- Export of the user's own data (CSV) for doctor visits.

Target users: adults managing type 1/type 2 diabetes, including older
users — simple language, large text, one primary action per screen
(see `DESIGN_SYSTEM.md`).

## 3. Hard constraints

1. **Firebase replaces MySQL entirely.** No SQL database anywhere.
2. **Google services: Firebase Spark (no-billing) only.** No Cloud Run,
   Cloud Functions, Cloud Build, GCS, Vertex AI, or anything requiring a
   billing account/card (see `ARCHITECTURE.md` §Deployment constraints).
3. **Stack:** Kotlin Android app · Node.js (TypeScript) backend ·
   TensorFlow (Python/Keras training → TF.js serving). Only the diabetes
   prediction model is built and used; no other ML features in v1.
4. **No password storage by the app/backend.** Firebase Auth owns credentials.
5. **No secrets in the repo.** Keys live in local `.env` files / CI secrets
   (see `SECURITY.md`).

## 4. Goals / non-goals

Goals: one-thumb daily logging in <30 s per entry; medication adherence
visible at a glance; honest screening with disclaimers; zero-billing
architecture; thesis-defensible serverless design (Firebase BaaS + a thin,
stateless Node service).

Non-goals (v1): web app, doctor portal, glucometer/CGM hardware sync,
chat/AI coach, social features, iOS, Play Store release (sideloaded pilot).

## 5. Users & permissions

- **Guest:** only welcome/onboarding.
- **User:** full access to own data only.
- **Admin:** backend operator capabilities only (model/config management,
  viewing aggregate service health) — never a back door into user health
  records. Admin is a Firebase custom claim set by the backend; admin
  routes are additionally token- and role-checked (`SECURITY.md`).

## 6. Functional requirements

### 6.1 Onboarding & profile
Email/Google sign-in; email verification; profile: name, birth year/age,
sex, height, weight, diabetes status (diagnosed type 1 / type 2 / not
diagnosed / prefer not to say), daily goals (water, activity), large-text
accessibility toggle, language (Bahasa Indonesia default, English optional).

### 6.2 Daily logging (one primary action per screen)
- Glucose + blood pressure (systolic/diastolic) with units and sane ranges.
- Meals: breakfast/lunch/dinner/snack, food name, calories, portion;
  one-tap re-add of recent/favourite meals (NEW).
- Water: quick-add glasses/ml against a daily goal (NEW: goal ring).
- Activity: steps, calories, exercise list; manual entry + Health Connect
  import (NEW).

### 6.3 Medication
Medication CRUD with type, schedule times, quantity; on-device reminders
(WorkManager/AlarmManager) with **snooze + grace period** (NEW); mark
taken/missed; **adherence streaks and a weekly adherence summary** (NEW).

### 6.4 Dashboard & reports
Today summary cards (glucose trend, water ring, steps ring, next medication),
history lists (paginated), simple charts, **weekly insights card** —
plain-language averages/trends computed on-device (NEW). Export own data
as CSV and share sheet (NEW: doctor-visit export).

### 6.5 Prediction (backend-served TensorFlow)
Shown only when the user indicates *not diagnosed*. Inputs are only what a
user can actually provide: age, latest/recorded glucose, blood pressure,
BMI (from height/weight), optional pregnancies, and a required yes/no
family-history flag.
Backend (Node + TF.js) loads the exported TF.js model at startup, validates
and rate-limits, returns probability + label + model version; the client
saves the result to the user's `predictions` subcollection. Cohort mismatch
(Pima: women ≥21) shows a warning, not a block. Copy always says
"screening estimate", never diagnosis.

### 6.6 Smart alerts (NEW)
At log time, on-device threshold warnings (e.g. very low/high glucose the
user configured) as calm, plain-language notices — not alarms.

### 6.7 Backend-only operations
Prediction endpoint; privileged Firestore writes via Admin SDK (prediction
records, caregiver-link creation in a later phase); custom-claim management;
service health endpoint. Everything else is client-direct to Firestore
under Security Rules.

## 7. Non-functional requirements

- Offline-first logging: entries queue locally and sync when online;
  prediction requests queue and send when online.
- Accessibility: WCAG AA contrast, ≥48dp targets, scalable text, large-text
  mode, simple Bahasa Indonesia copy.
- Performance: quota budget ≈30 reads / 25–40 writes per active user/day;
  pilot ceiling ≈200–500 DAU on Spark (see `DATABASE.md`, `TESTING.md`).
- Security: see `SECURITY.md` (token verification, sanitized input, rate
  limiting, CORS allowlist, security headers, no debug in release).

## 8. Success criteria

1. A new user can register, set up profile, and log all five data types.
2. Medication reminder fires on time offline; adherence streaks update.
3. Prediction returns a probability from the backend-served TF.js model and
   stores it under the user's own subcollection; unauthorized calls fail.
4. Security checklist (`SECURITY.md` §9) passes with evidence.
5. No billing account or card is required at any step; all Google usage is
   Firebase Spark.
6. No reference to any `*-old/` artifact in code, docs, or prompts.
