# Digital Scholarship Management System (DSMS) - Local Run Guide

This guide explains how to start, access, and stop the **Digital Scholarship Management System (DSMS)** using the one-click launcher script and Desktop shortcut.

---

## 🚀 Quick Start (One-Click Launcher)

You do **not** need to open VS Code, Copilot, or run manual terminal commands to start the application.

### Method 1: Desktop Shortcut
1. Go to your **Desktop**.
2. Double-click **`Digital Scholarship Management System`**.
3. The launcher will automatically start the Backend and Frontend servers, wait until they are ready, and open the website in **Google Chrome**.

### Method 2: Direct Batch Launcher
Double-click `start-dsms.bat` directly inside the project root folder:
```text
start-dsms.bat
```

---

## 🌐 Application URLs & Endpoints

| Service | Local URL | Description |
|---|---|---|
| **Frontend Web App** | [`http://localhost:5500`](http://localhost:5500) | Main user interface (Student & Admin portal) |
| **Backend REST API** | [`http://localhost:8080/api`](http://localhost:8080/api) | Spring Boot REST API endpoints |
| **H2 Console** (Optional) | [`http://localhost:8080/h2-console`](http://localhost:8080/h2-console) | In-memory DB viewer (`jdbc:h2:mem:dsms`, user: `sa`, password: empty) |

---

## 🔑 Pre-seeded Demo Accounts

The backend includes an automatic `DataSeeder` that populates sample accounts and scholarships on startup:

| Account Type | Email | Password | Role / Access |
|---|---|---|---|
| **Admin** | `admin@dsms.edu` | `admin123` | Document Verification, Approval, Reports & Analytics |
| **Student** | `student@dsms.edu` | `student123` | Profile, Available Scholarships, Apply, Status Tracking |

---

## 🛑 How to Stop the Application

To stop the servers cleanly without killing unrelated Java or Node.js applications:

1. Double-click `stop-dsms.bat` in the project root folder, or run in terminal:
   ```cmd
   stop-dsms.bat
   ```
2. This script identifies only the processes bound to ports **8080** and **5500** and safely terminates them.

---

## ⚙️ How the Launcher Works

The launcher script (`start-dsms.bat`) executes the following automated workflow:

```text
Double-click Desktop Shortcut / start-dsms.bat
                     │
                     ▼
  Check if Backend (Port 8080) is running
  ├── Active  ➜ Reuse existing backend
  └── Inactive ➜ Launch Spring Boot in separate window ("DSMS Backend Server")
                     │
                     ▼
  Check if Frontend (Port 5500) is running
  ├── Active  ➜ Reuse existing frontend
  └── Inactive ➜ Launch http-server in separate window ("DSMS Frontend Server")
                     │
                     ▼
  Poll Health Check until both ports (8080 & 5500) respond
                     │
                     ▼
  Open Google Chrome automatically at http://localhost:5500
```

---

## 📋 Prerequisites

 ensure the following tools are installed on your machine:

1. **Java 17 (JDK)** — Required for the Spring Boot backend (`java -version`).
2. **Node.js (v18+)** — Required for `npx http-server` (`node -v`).
3. **Google Chrome** (Optional) — The launcher opens Chrome by default if present; otherwise, it falls back to your Windows default browser.

---

## 🔍 Troubleshooting & FAQs

### 1. The website didn't open or timed out
- Check the terminal windows titled **"DSMS Backend Server"** or **"DSMS Frontend Server"** for error messages.
- If port 8080 or 5500 is blocked by another application, run `stop-dsms.bat` and then try starting again.

### 2. Can I move the DSMS project folder?
- **Yes!** All paths in `start-dsms.bat` and `stop-dsms.bat` use relative resolution (`%~dp0`). If you move the project folder, simply run `create-shortcut.ps1` once to update the Desktop shortcut location.

### 3. What if Maven (`mvn`) is not installed in system PATH?
- The launcher automatically detects whether `mvn` is installed. If `mvn` is missing, it automatically falls back to running the compiled Spring Boot application using `java -cp` with local repository jars (`backend/run.ps1`).

---

## 📁 Launcher Files Reference

- **Launcher Script**: [`start-dsms.bat`](file:///d:/WEBDEV%20PROJECTS/DSMS/start-dsms.bat)
- **Stop Script**: [`stop-dsms.bat`](file:///d:/WEBDEV%20PROJECTS/DSMS/stop-dsms.bat)
- **Shortcut Generator**: [`create-shortcut.ps1`](file:///d:/WEBDEV%20PROJECTS/DSMS/create-shortcut.ps1)
- **Desktop Shortcut**: `Digital Scholarship Management System.lnk` on your Windows Desktop
