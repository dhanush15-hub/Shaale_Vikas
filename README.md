# 🏫 Shaale-Vikas — School Alumni Bridge

> **MindMatrix VTU Internship Program | Project #02**  
> Android App Development using GenAI | Education / Infrastructure Domain

---

## 📌 What is Shaale-Vikas?

Shaale-Vikas (meaning "School Progress" in Kannada) is an Android application 
that bridges the gap between rural government schools and their alumni communities.

School administrators can publish repair needs (leaking roof, broken desks) with 
photos and cost estimates. Alumni can view these needs and make symbolic pledges 
of support. The app tracks progress in real time and shows Before/After photos 
as proof of completed repairs.

---

## 🎯 Problem Statement

Rural government schools face persistent infrastructure issues. By the time 
government funds arrive, damage worsens. Alumni want to help but have no 
visibility into what their school needs. Shaale-Vikas solves this by creating 
a transparent, real-time platform connecting schools with their alumni network.

---

## ✨ Features

### 👨‍💼 Admin (Headmaster)
- 🔐 PIN-protected Admin Panel
- ➕ Add school repair needs with title, description, cost & photo
- ✏️ Edit or delete existing needs (long press)
- 📸 Upload Before & After photos for completed repairs
- ✅ Mark needs as complete

### 👨‍🎓 Alumni (General Users)
- 📋 View all school needs on the Needs Dashboard
- 💛 Pledge support (simulated — no real payment)
- 📊 Track funding progress in real time
- 🏆 View Donor Hall of Fame with medal rankings
- 📸 See Before/After impact photo comparisons

### 🤖 GenAI Features
- Motivational messages based on overall funding progress
- Most urgent need detection and highlighting
- Contextual pledge nudge messages

---

## 📱 Screenshots

| Home Screen | Admin Panel | Hall of Fame |
|---|---|---|
| Needs Dashboard with cards | PIN protected form | Ranked donor list |

---

## 🛠️ Tech Stack

| Component | Technology |
|---|---|
| Language | Kotlin |
| Platform | Android (Min SDK 24) |
| Architecture | MVVM + Repository |
| Database | Firebase Realtime Database |
| Image Storage | Base64 in Firebase DB (free) |
| Image Loading | Glide 4.16.0 |
| UI Framework | Material Design 3 |
| GenAI Layer | Rule-based Advisory Engine |

---

## 🗂️ Project Structure
com.shaalevikas.app/
├── MainActivity.kt          # Home screen — Needs Dashboard
├── AdminActivity.kt         # Admin panel — add/edit needs
├── HallOfFameActivity.kt    # Donor leaderboard screen
├── BeforeAfterActivity.kt   # Before/After photo comparison
├── SplashActivity.kt        # Welcome screen
├── NeedAdapter.kt           # RecyclerView adapter for needs
├── DonorAdapter.kt          # RecyclerView adapter for donors
├── NeedItem.kt              # Data class for repair needs
├── DonorItem.kt             # Data class for donors
├── NeedAdvisor.kt           # GenAI advisory engine
└── PledgeDialog.kt          # Pledge dialog handler
---

## 🔥 Firebase Structure
ShaaleVikas/
├── needs/
│   └── {id}/
│       ├── title
│       ├── description
│       ├── costEstimate
│       ├── fundsCollected
│       ├── imageUrl        ← Base64 encoded image
│       ├── afterImageUrl   ← Base64 encoded after photo
│       └── isCompleted
└── donors/
└── {id}/
├── name
├── amount
├── needTitle
└── timestamp
---

## ⚙️ Setup Instructions

### Prerequisites
- Android Studio Hedgehog or later
- Android device or emulator (API 24+)
- Firebase account (free Spark plan)

### Steps to Run

1. **Clone the repository**
```bash
git clone https://github.com/dhanush15-hub/Shaale_Vikas
```

2. **Open in Android Studio**
File → Open → Select the ShaaleVikas folder

3. **Connect Firebase**
- Go to firebase.google.com
- Create a project named ShaaleVikas
- Add Android app with package: `com.shaalevikas.app`
- Download `google-services.json`
- Place it in the `app/` folder

4. **Enable Firebase Realtime Database**
- Firebase Console → Realtime Database → Create Database
- Start in Test Mode

5. **Run the app**
- Click the ▶️ Run button in Android Studio
- Select your emulator or device

---

## 🔐 Admin Access
Default PIN: 1234
To change: update the PIN constant in `AdminActivity.kt`

---

## ✅ Success Criteria Met

| Criteria | Status |
|---|---|
| Needs Dashboard editable by Admin | ✅ Met |
| Pledge button = no real money | ✅ Met |
| UI professional and inspiring | ✅ Met |

---

## 📋 Development Phases

| Phase | Feature | Status |
|---|---|---|
| Phase 1 | Firebase Setup | ✅ Done |
| Phase 2 | Needs Dashboard | ✅ Done |
| Phase 3 | Admin Panel | ✅ Done |
| Phase 4 | Pledge System | ✅ Done |
| Phase 5 | Hall of Fame | ✅ Done |
| Phase 6 | Before/After Photos | ✅ Done |
| Phase 7 | UI Polish & Testing | ✅ Done |

---

## 👨‍💻 Developer

- **Name:** Dhanush 
- **Program:** MindMatrix VTU Internship
- **Project:** #02 — Android App Development using GenAI
- **Domain:** Education / Infrastructure

---

## 📄 License

This project was built as part of the MindMatrix VTU Internship Program.  
For educational purposes only.

---

*"Building Tomorrow's Schools Today"* 🏫
