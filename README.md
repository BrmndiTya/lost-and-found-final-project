# Lost & Found – Campus Lost and Found App

An Android app that helps students find lost items on campus and return found items to their owners. Users can report what they lost or found, search all reports, and submit a claim for an item they believe is theirs.

This project was made for the **Mobile Application Development** course (Semester 20261).

---

## Table of Contents

1. [The Problem](#the-problem)
2. [Features](#features)
3. [How the App Works](#how-the-app-works)
4. [Course Requirements Checklist](#course-requirements-checklist)
5. [Tech Stack](#tech-stack)
6. [Project Structure](#project-structure)
7. [Database Design](#database-design)
8. [How to Run the Project](#how-to-run-the-project)
9. [Screenshots](#screenshots)
10. [Limitations and Future Work](#limitations-and-future-work)
11. [Team](#team)

---

## The Problem

On a busy campus, students often lose things like wallets, keys, phones, and ID cards. Most of the time they ask around in group chats, and the people who found the items have no easy way to reach the owners. Lost items are often never returned.

**Lost & Found** puts everything in one place. Anyone can post a report, search through existing reports, and contact the right person.

---

## Features

- **Register and log in** with email and password (Firebase Authentication).
- **Home screen** with a personal greeting, two quick-action cards (*I lost something* / *I found something*), and the latest reports.
- **Report an item** as either *Lost* or *Found*, with item name, category, date, and description.
- **Privacy setting:** the reporter can hide their phone number from other users.
- **Search and filter** reports by item name, by status (*Lost*, *Found*, *Returned*), and by date range (the last 1 to 30 days).
- **Item details** with the reporter's name and phone number (unless the reporter chose to hide it).
- **Claim system:** a user can claim a *Found* item by describing proof of ownership. The person who found the item can **approve or reject** the claim.
- **My Claims:** users can follow the status of their claims (*Pending*, *Approved*, or *Rejected*).
- **Returned status:** when a claim is approved, or when the owner marks a report as returned, the report moves to *Returned*. It is hidden from Home and Search by default, and it can be shown again with the *Returned* filter.

---

## How the App Works

```
Login ──► Home ──┬─► Report (Lost / Found) ──► saved to Firestore
   │             ├─► Search (name + status + date range) ──► Detail
   ▼             ├─► Detail ──► Claim this item ──► My Claims
Register         └─► My Claims
```

1. A new user registers with a name, email, phone number, and password.
2. After logging in, the user lands on **Home** and sees the latest reports.
3. Someone who lost an item taps **Report lost**. Someone who found an item taps **Report found**.
4. Anyone can use **Search** to look for an item and open its **Detail** page.
5. If the item is a *Found* report posted by someone else, the user can tap **Claim this item** and write proof of ownership.
6. The finder opens their own report, sees the incoming claims with the claimant's name and phone number, and chooses **Approve** or **Reject**.
7. On approval, the report is marked as **Returned**. The claimant sees the result in **My Claims**.

---

## Course Requirements Checklist

| Requirement | Where it is used |
|---|---|
| **Intent and Activity** | 8 activities connected with explicit Intents (data is passed with extras): `LoginActivity`, `RegisterActivity`, `MainActivity`, `ReportActivity`, `SearchActivity`, `DetailActivity`, `ClaimActivity`, `MyClaimsActivity` |
| **Text input** | Name, email, phone, item name, description, search box, claim proof |
| **Password input** | Login and Register screens (with a show/hide toggle) |
| **Selection (Spinner)** | *Item category* in the report form (`ReportActivity`) |
| **Checkbox / Radio button** | Checkbox: *Hide my phone number* (privacy setting) in the report form, and the *Lost / Found / Returned* status filter in Search. Radio buttons: *Lost / Found* status in the report form |
| **Button** | Used on every screen |
| **SeekBar** | *Date range filter* (1 to 30 days) in `SearchActivity` |
| **Database** | Firebase Authentication and Cloud Firestore |
| **Workflow and design** | A full flow from login to claim approval, with a custom colour theme and card-based layout |

---

## Tech Stack

- **Language:** Java
- **IDE:** Android Studio
- **Minimum SDK:** API 24 (Android 7.0)
- **UI:** XML layouts, Material Components, RecyclerView
- **Backend:** Firebase Authentication (email and password) and Cloud Firestore
- **Version control:** Git and GitHub

---

## Project Structure

```
app/src/main/
├── java/com/tya/lostandfound/
│   ├── LoginActivity.java       # Login screen
│   ├── RegisterActivity.java    # Create an account (saves the user profile)
│   ├── MainActivity.java        # Home: greeting, quick actions, latest reports
│   ├── ReportActivity.java      # Report form (spinner, radio buttons, checkbox)
│   ├── SearchActivity.java      # Search with checkbox and SeekBar filters
│   ├── DetailActivity.java      # Report details, claim button, incoming claims
│   ├── ClaimActivity.java       # Submit a claim with proof
│   ├── MyClaimsActivity.java    # List of the user's own claims
│   ├── Report.java              # Data model for a report
│   ├── Claim.java               # Data model for a claim
│   ├── ReportAdapter.java       # RecyclerView adapter for reports
│   └── ClaimAdapter.java        # RecyclerView adapter for claims
└── res/
    ├── layout/                  # activity_*.xml and item_*.xml
    ├── drawable/                # Card, input, and badge backgrounds
    └── values/                  # Colours and strings
```

---

## Database Design

The app uses three Firestore collections.

**`users`** (document ID = user ID)

| Field | Type | Description |
|---|---|---|
| name | string | Full name |
| email | string | Email address |
| phone | string | Phone number |
| role | string | `user` |

**`reports`**

| Field | Type | Description |
|---|---|---|
| type | string | `Lost` or `Found` |
| itemName | string | Name of the item |
| category | string | Wallet, Phone, Keys, Cards (ID / ATM), Bag, Electronics, Clothing, Others |
| description | string | Colour, brand, place, etc. |
| date | string | Date shown to users (`dd-MM-yyyy`) |
| dateMillis | number | Same date in milliseconds, used by the SeekBar filter |
| hidePhone | boolean | `true` if the reporter keeps their phone number private |
| phone | string | Reporter's phone number |
| userId / userName | string | Who made the report |
| createdAt | number | Creation time, used for sorting |
| resolved | boolean | `true` when the item has been returned |

**`claims`**

| Field | Type | Description |
|---|---|---|
| reportId | string | The *Found* report being claimed |
| itemName | string | Name of the item |
| claimantId / claimantName / claimantPhone | string | Who submitted the claim |
| proof | string | Proof of ownership written by the claimant |
| claimDate | string | Date of the claim |
| status | string | `Pending`, `Approved`, or `Rejected` |
| createdAt | number | Creation time |

---

## How to Run the Project

**You will need:** Android Studio (latest stable version), an emulator or an Android phone (API 24 or higher), and an internet connection.

1. Clone the repository:
   ```bash
   git clone https://github.com/BrmndiTya/lost-and-found-final-project.git
   ```
2. Open the folder in **Android Studio** and wait for the Gradle sync to finish.
3. Select an emulator or a connected phone, then press **Run ▶**.
4. Register a new account on the first screen and start using the app.

The file `app/google-services.json` is already included, so the app connects to our Firebase project without any extra setup.

**Using your own Firebase project (optional):**
1. Create a project in the [Firebase Console](https://console.firebase.google.com) and add an Android app with the package name `com.tya.lostandfound`.
2. Replace `app/google-services.json` with your own file.
3. Enable **Authentication → Email/Password** and create a **Firestore** database in test mode.

**Tip for testing the claim flow:** use two accounts. Account A posts a *Found* item. Account B claims it. Then account A approves or rejects the claim.

---

## Screenshots

> Add your screenshots to a `screenshots/` folder and update the file names below.

| Login | Register | Home |
|:---:|:---:|:---:|
| ![Login](screenshots/login.png) | ![Register](screenshots/register.png) | ![Home](screenshots/home.png) |

| Report | Search | Detail |
|:---:|:---:|:---:|
| ![Report](screenshots/report.png) | ![Search](screenshots/search.png) | ![Detail](screenshots/detail.png) |

| Claim | My Claims | Approve / Reject |
|:---:|:---:|:---:|
| ![Claim](screenshots/claim.png) | ![My Claims](screenshots/my_claims.png) | ![Approve](screenshots/approve.png) |

---

## Limitations and Future Work

- There is no admin panel. Claims are reviewed by the person who found the item.
- Users cannot upload photos of items yet.
- Firestore currently runs in **test mode**, which is fine for a course project. A real release would need proper security rules.
- Possible next steps: photo upload, push notifications for claim updates, and an in-app chat between the finder and the owner.

---

## Team

| Name | Role |
|---|---|
| *Your name* | *e.g. Firebase setup, Login and Register, Report form* |
| *Teammate name* | *e.g. Search, Detail, Claim screens* |

Mobile Application Development, Semester 20261.
