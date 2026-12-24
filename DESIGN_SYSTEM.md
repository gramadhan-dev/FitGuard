# FitGuard — Design System

Goal: calm, uncluttered UI that works for **all age groups**, especially
older adults. If a screen needs explanation, the screen is wrong.

## 1. UX principles (non-negotiable)

1. **One primary action per screen.** Everything else is secondary or hidden
   behind progressive disclosure ("Show more").
2. **Bottom navigation: four items only** — Home, Log, Medication, Profile.
   Reports/insights live inside Home; prediction lives inside Profile/Health.
3. **Plain language first.** Bahasa Indonesia default; short sentences;
   medical terms always paired with a plain explanation ("Gula darah
   (blood sugar)"). English is a setting, not a fork in the layout.
4. **Large by default.** Body text ≥16sp, primary buttons ≥56dp tall,
   touch targets ≥48dp, generous spacing. A **Large text** toggle in
   Profile scales the type system up (Body to 20sp, Title to 24sp —
   see §3).
5. **Forgiving forms.** Presets and quick-add (recent meals, water glasses,
   steppers +/-) instead of free typing; units always shown; invalid input
   explained in the same field, kindly, without losing typed data.
6. **Never alarm the user.** Colours and copy for out-of-range values are
   informative, not red-alert. Warnings suggest an action ("Consider
   rechecking in 15 minutes"), never diagnose.
7. **Offline is invisible.** Logging works offline; sync state is a quiet
   icon, not a modal. Prediction queues and sends when online.

## 2. Colour tokens (Material 3, light theme is canonical)

| Token | Value | Use |
|---|---|---|
| `primary` | `#0B6E4F` (deep teal-green) | Primary actions, active nav |
| `onPrimary` | `#FFFFFF` | Text on primary |
| `secondary` | `#2B6CB0` (calm blue) | Links, info, water |
| `tertiary` | `#B7791F` (warm amber) | Attention (not error) |
| `error` | `#B3261E` | True errors only, with text — never colour alone |
| `background` | `#F7FAF8` | App background |
| `surface` | `#FFFFFF` | Cards |
| `onSurface` | `#16211C` | Body text (contrast ≥ 7:1 on surface) |
| `outline` | `#C7D2CC` | Borders, dividers |

Semantic data colours (always paired with label/icon): glucose `#0B6E4F`,
water `#2B6CB0`, activity `#B7791F`, medication `#6B4FA1` (muted violet).
Dark theme: same hues darkened per Material 3 tonal palette; never a
separate redesign. **Contrast rule:** all text ≥ WCAG AA (4.5:1); large
text ≥ 3:1. Colour is never the only signal (icons + labels required).

## 3. Typography

Font: system default (Roboto) for maximum device compatibility — no custom
font downloads. Scale (sp): Display 32 / Headline 24 / Title 20 /
BodyLarge 18 / Body 16 / Label 14. Large-text mode multiplies Body ≥20,
Title ≥24. Line height 1.4× minimum. Number entry uses tabular figures so
glucose/BP values don't jitter.

## 4. Components (build these once, reuse everywhere)

- `PrimaryButton` — full-width, ≥56dp, one per screen max.
- `QuickAddRow` — stepper chips for water (1 glass, +100 ml, custom) and
  recent-meal one-tap rows.
- `StatCard` — label + big number + trend arrow + plain-language caption.
- `GoalRing` — water/activity progress ring with % text (not colour alone).
- `MedicationRow` — name, next dose time, Taken / Snooze / Missed actions.
- `InsightCard` — one plain-language weekly insight + "Details" disclosure.
- `InfoBanner` — calm notices (offline queue, cohort warning, screening
  disclaimer) with icon + text + dismiss.
- `LabeledField` — label above field, unit suffix, inline error text,
  ≥48dp input height, numeric keyboard where numeric.

## 5. Layout & navigation

- Margins 20dp; card radius 16dp; spacing scale 4/8/12/16/24/32.
- Home = greeting, today's StatCards, next medication, one InsightCard.
  Nothing else above the fold.
- Log = five large tiles (Glucose/BP, Meal, Water, Activity, +Medication
  dose mark). Each tile opens a single-purpose screen.
- Medication = today's schedule timeline + adherence week strip.
- Profile = account, goals, accessibility (large text, language),
  prediction entry (only if not diagnosed), data export, privacy, sign out.

## 6. Motion & feedback

Short (150–250ms), purposeful transitions only; respect system
"remove animations". Synchronous feedback for every tap (ripple + state
change). Success = quiet confirmation (checkmark + haptic tick), never a
celebration modal.

## 7. Content rules

- Screening copy: "This is a screening estimate, not a diagnosis." always
  visible with a prediction result, plus the cohort warning when relevant.
- Empty states teach the next action in one sentence ("No glucose readings
  yet — tap Log to add your first.").
- Errors state what happened and what to do next, in plain language.

## 8. Accessibility checklist (per screen, before done)

Large-text mode still fits without clipping · screen-reader labels on all
icon buttons · focus order logical · contrast AA · targets ≥48dp ·
colour never sole signal · works one-handed.
