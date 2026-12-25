# EFU Banca Case (Android App)

**Direct APK Download (`2.8 MB`):** [Download EFU-Banca-Case-v1.0.apk](https://github.com/aqeeltraveller/efu-banca-case/raw/main/downloads/EFU-Banca-Case-v1.0.apk)

Native Android app built with **Kotlin + Jetpack Compose + CameraX + Google ML Kit** for EFU Bancassurance field agents.

## Features
- **CNIC OCR Scanner (Offline on-device)**
  - **Scan Camera**: Live CameraX viewfinder with a CNIC card guide frame and flash toggle.
  - **From Gallery**: Pick a CNIC photo sent from a bank branch on WhatsApp.
  - Auto-extracts **Full Name**, **CNIC Number**, **Date of Birth**, **Date of Issue**, and **Date of Expiry** (including `Lifetime` CNICs).
  - Includes a **Raw OCR Text** viewer so agents can double-check any scanned line.
- **Complete Bancassurance Form**
  - Customer details: Name, CNIC (`XXXXX-XXXXXXX-X` auto-formatted), DOB, Issue Date, Expiry Date (with expired CNIC warning), Mobile (`03XX-XXXXXXX`), Bank Account / IBAN.
  - Branch & Plan details: Branch Name/Code, Plan Name (with quick suggestions), Term (Years), Amount / Premium (PKR formatted preview), Payment Mode (`Annual`, `Semi-Annual`, `Quarterly`, `Monthly`).
  - Nominee details: Name, Relationship, Optional CNIC / B-Form, Age (with Calendar DOB picker to auto-calculate age).
- **Automatic Minor Nominee Guardian Window**
  - Whenever Nominee Age is under **18** (`0–17`), a **Guardian Details** modal window opens automatically (debounced `650ms` while typing so typing `18`/`19` doesn't flash prematurely, and instant when picked from Calendar or on Send).
  - Saves Guardian Name, Relationship, optional CNIC, and optional Mobile, and displays a summary card with an **Edit** button.
- **Bilingual UI (English & Urdu RTL)**
  - Toggle button in the top bar switches live between **English (LTR)** and **اردو (RTL)**.
  - Preference is persisted automatically.
- **WhatsApp Sharing & Preview**
  - **Preview** dialog shows the formatted message and lets you **Copy Text** or send directly.
  - **Send via WhatsApp** validates required fields (and opens the Guardian modal if missing for a minor), saves the case locally to **Recent Cases**, and opens WhatsApp (`com.whatsapp` or WhatsApp Business `com.whatsapp.w4b`) so you can pick any contact or group.

## Build Output
- Compact Signed Release APK (`2.8 MB`): `app/build/outputs/apk/release/app-release.apk` (uses Google Play Services ML Kit OCR + R8 shrinking; signed with Android debug key for direct sideload installation)
- Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## Rebuild Command
```bash
gradle testDebugUnitTest assembleRelease --no-daemon --max-workers=2
```
