# SONALI MEDICAL - নিয়ামতি (Pharmacy Billing App)

Offline-first, encrypted Android point-of-sale and pharmacy billing application built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and Android Keystore AES-256-GCM encryption.

## Key Features

- **Fast Counter Billing**: Live quantity steppers (`-` / `+` and direct tap-to-edit numeric entry) and quick medicine catalog search.
- **Exact Discount & Change Math**: Deterministic `BigDecimal` (`HALF_UP`) calculation for per-item percentage discounts (`0%`–`100%`), net unit prices (`পিস`/`pcs`), total payable (`মোট`), due (`বাকি`), cash return (`ফেরত`), and overall discount percentage (`ছাড় %`).
- **Offline-First Encrypted Storage**:
  - Medicine catalog and invoice metadata stored locally in **Room** (`PharmacyDatabase`) with indexed queries and in-memory `StateFlow` caching.
  - Saved invoice line-item payloads encrypted via **AES-256-GCM** using `AndroidKeyStore` (`KeystoreCryptoManager`).
- **Bilingual & Adaptive UI**:
  - Instant **বাংলা / English** toggle and **Dark / Light** theme toggle persisted in DataStore Preferences.
  - Default dark charcoal-emerald theme tailored for counter legibility, with custom bundled Google Fonts (`Plus Jakarta Sans`, `Noto Sans Bengali`, `JetBrains Mono`).
  - Adaptive single-column (phone) and two-pane (tablet/foldable) layouts.
- **Sales History, Analytics & Receipt Sharing**:
  - Daily sales KPIs, Jetpack Compose `Canvas` bar chart of recent invoices, and shareable text receipts (`Intent.ACTION_SEND`).
- **Privacy & Zero-Cookie Compliance**:
  - 100% offline execution with no tracking cookies or third-party telemetry, paired with an in-app GDPR-aligned privacy notice.

## Running Automated Tests

```bash
gradle :app:testDebugUnitTest
```

Includes unit tests (`BillingCalculatorAndCryptoTest`) and Robolectric Compose CUJ tests (`ExampleRobolectricTest`).
