# Campus Complaint Management System

An Android application built using **Java**, **XML**, **Material Design 3**, and **SQLite** in Android Studio for reporting, tracking, and managing campus complaints without requiring login or registration.

## Features

- **Home Screen:** Direct navigation to Student Complaint, Admin Panel, and About & Support with live complaint summary counts.
- **Student Complaint Module:** Submit complaints with student details, category dropdown (Classroom, Laboratory, Library, Hostel, Electricity, Water Supply, Cleanliness, Other), auto-generated date, inline validation, and unique Complaint ID (`CMP-YYYY-XXXX`).
- **My Complaints:** View submitted complaints, search by Enrollment Number/Complaint ID/Subject, and track real-time status updates.
- **Admin Dashboard:** Summary cards (Total, Pending, In Progress, Resolved, Rejected), horizontal **Manage by Category** cards (with Pending count & Resolved progress bar), Department & Category filter dropdowns, Status filter chips, live search, one-tap **Bulk Update Status**, and smooth pagination (50 per page).
- **Preloaded Demo Data:** SQLite automatically seeds **60 realistic complaints per department** (10 departments × 60 = **600 complaints**) inside a single transaction on first launch or database upgrade.
- **Complaint Management:** Shared details screen with resolution progress bar. Admin mode supports status updates (`Pending`, `In Progress`, `Resolved`, `Rejected`), editing complaint details, and deleting complaints.
- **About & Support:** Project banner, development team cards with GitHub/LinkedIn links, project guide card, and Privacy & Data Notice screen.

## Technology Stack

- **Language:** Java (Java 11)
- **UI:** XML with Material Design 3
- **Database:** SQLite (`campus_complaints.db`)
- **Min SDK:** Android 7.0 (API 24)
- **Target / Compile SDK:** API 37

## Development Team — Marwadi University

- **Manish Kumar** (`92400527202`) — [GitHub](https://github.com/manish127899) · [LinkedIn](https://linkedin.com/in/manish-kumar-182768330)
- **Milan Kumar** (`92400527188`) — [GitHub](https://github.com/milankumar127571-jpg) · [LinkedIn](https://www.linkedin.com/in/milan-kumar-a79a313b0)

**Project Guide:** Prof. Hardik Chavda, Marwadi University

## How to Run

1. Open this folder in **Android Studio**.
2. Wait for Gradle Sync to complete.
3. Click **Run** on an Android emulator or physical device (API 24+).
