# 📲 TapSync — NFC Attendance & Academic Management System

A real-time, contactless attendance system using **NFC technology** and **Firebase**, designed for educational institutions to manage attendance, users, and academic data efficiently.

---

## 🚀 Features

### 👑 Master Admin
- Full system control
- Manage users (Admins & Students)
- Manage courses & subjects
- View global analytics
- Access audit logs
- Export reports

---

### 👨‍🏫 Admin (Professor)
- Select Course → Subject → Session
- Start/Stop attendance sessions
- NFC-based attendance marking
- Prevent duplicate attendance
- Auto-mark absent students
- View attendance records

---

### 👨‍🎓 Student
- View subject-wise attendance
- View overall attendance percentage
- Visual indicators:
  - 🟢 >75% (Good)
  - 🟡 35–75% (Warning)
  - 🔴 <35% (Critical)

---

## 📡 How It Works

1. Professor logs in
2. Selects course and subject
3. Starts a session
4. Students tap NFC on professor’s phone
5. Attendance is recorded instantly
6. Session ends → absentees marked automatically
7. Data stored in Firebase and visible on dashboards

---

## 🏗️ Tech Stack

- **Kotlin (Android)**
- **Firebase Authentication**
- **Firebase Firestore**
- **NFC (Near Field Communication)**
- **RecyclerView + Material UI**

---

## 📁 Project Structure
app/src/main/java/com/college/nfcattendance/

├── model/ # Data models
├── repository/ # Firebase + business logic
├── adapter/ # RecyclerView adapters
├── ui/ # Activities (auth, admin, student, master)
└── utils/ # Helpers (routing, extensions)


---

## 🔐 Authentication

- Firebase Auth (Email/Password)
- Role-based access:
  - Master Admin
  - Admin (Professor)
  - Student

---

## 📊 Database (Firestore)

Collections:
users/
courses/
subjects/
sessions/
attendance/
audit_logs/

