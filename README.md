# Kharcha — Sure Shift expense & job profit tracker

An Android app for a packers-and-movers business. Records every cost — manpower
wages, fuel, maintenance, permits, tolls, packing material, platform charges —
and shows profit or loss on each booking, split between direct jobs and
platform jobs (NoBroker, Porter and the like).

Everything is stored on the phone in SQLite. The app has **no internet
permission at all**, so nothing leaves the device.

## Installing

Every push to `main` builds the app on GitHub Actions. Open the repository's
**Releases → Latest build** page on your phone and tap the `.apk` file. Android
asks once for permission to install from unknown sources.

## How the money is worked out

Costs come in two kinds:

| Kind | Examples | Where it lands |
|------|----------|----------------|
| **Job cost** | labour for that shift, toll, diesel for the trip, cartons, hired lorry | subtracted from that booking's margin |
| **Fixed cost** | monthly salary, insurance, permit, EMI, office rent | a monthly pool, subtracted at company level |

So:

```
Booking margin  = job value − platform commission − job costs
Monthly gross   = all job values − all commission − all job costs
Monthly net     = monthly gross − fixed costs
```

Fixed costs are deliberately **not** spread across individual bookings. A
booking's margin answers "was this job worth doing", and the monthly net answers
"did the business make money". If you later want fixed costs allocated per job,
that is a change to `ReportDao` only.

Monthly reports match a job's revenue and its costs to the **shifting date**, so
a job done in March stays in March even if its diesel bill was entered in April.
Fixed costs fall in the month they were paid.

## First steps after installing

1. **More → Masters → Sources** — set the real commission percentage for
   NoBroker and Porter. They start at 0%, which would make platform jobs look
   more profitable than they are.
2. **Masters → Vehicles** — add your vehicles to get cost per vehicle.
3. **Masters → Staff** — add drivers, labour and packers to tag wages to people.
4. Categories are pre-filled for Indian movers; edit or add your own.

## Screens

- **Home** — this month's revenue, net profit, spend and pending money
- **Jobs** — every booking with its margin; filter by direct, platform, unpaid
- **Kharcha** — every expense, with a bill photo if you took one
- **Reports** — monthly P&L, direct vs platform, spend by category, per vehicle, wages per person
- **More** — masters, and backup & export

## Backup

There is no cloud. **More → Backup & export** gives you:

- CSV of the month's jobs (with margins) and the month's expenses, for Excel or Google Sheets
- A copy of the whole database, to keep on Drive or a laptop

Uninstalling the app deletes the data. Take a backup before changing phones.

## Stack

Kotlin, Jetpack Compose (Material 3), Room over SQLite, Navigation Compose.
No dependency injection framework, no backend, no third-party SDKs. Amounts are
stored as integer paise, never floating point.

```
app/src/main/java/com/sureshift/expenses/
  data/      entities, DAOs, reports, repository, seed
  ui/        navigation, theme, shared components, screens
  util/      money formatting, dates, labels
```

Screens read Room `Flow`s directly with `collectAsStateWithLifecycle`, so there
are no ViewModels to keep in sync. Form state uses `rememberSaveable`.

## Building locally

Open the folder in Android Studio and press Run, or:

```bash
./gradlew assembleDebug
```

The APK lands in `app/build/outputs/apk/debug/`.

## Later

This is deliberately standalone. When the Sure Shift ERP is ready, the same
tables map onto it: `bookings` becomes the shipment record, `expenses` keeps its
shape, and the P&L queries move across unchanged.
