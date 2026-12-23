# Academy Hub — Sports Academy Management (Java)

A sports academy management system built in **100% Java**. It manages players, coaches, sports, attendance, fees, and performance.

This project includes a **pure Java web server** (`AcademyServer.java`, built-in `com.sun.net.httpserver`) that serves the full UI with server-side rendering — **no JavaScript, no external web framework**. The original Java domain/OOP classes are kept as the source of truth for the model.

## Why it looked like "JavaScript" before

The original `MyProject` was a Java/JavaFX desktop app. To deploy it on static hosting (Vercel), a browser UI was added using `index.html` + `app.js` + `styles.css`, which made GitHub's language breakdown show JavaScript/CSS/HTML as dominant. This version removes that frontend and replaces it with a Java server (`AcademyServer.java`), so the project is Java-only.

## Run (pure Java)

Requires JDK 11+ (JDK 17/21 recommended).

```bash
javac AcademyServer.java
java AcademyServer
```

Then open: http://localhost:8080

(Optional) set a custom port:

```bash
# Windows PowerShell
$env:PORT=9090; java AcademyServer

# macOS/Linux
PORT=9090 java AcademyServer
```

### Login (mirrors `login.java`)

- Roles: Administrator, Coach, Player, Parent
- Demo accounts: `admin` / `Admin123`, `coach` / `Coach123`, `player` / `Player123`, `parent` / `Parent123`
- Behavior: 5 failed attempts locks the account for 5 minutes; shows “Complete all fields.” / “Invalid credentials. Remaining attempts: N” / “Account temporarily locked.” / “Account locked for 5 minutes.”; successful sign-in opens the dashboard.

## Features

- **Dashboard** — totals for players, coaches, sports, and fees collected, plus recent players and sports overview
- **Players** — add/remove players, assign sport and coach, search roster, see latest marks
- **Coaches** — manage coaching staff (experience, skill, specialization)
- **Sports** — define sports and base fees, see enrolled player counts
- **Attendance** — record monthly present/absent days per player with attendance rate
- **Fees** — record monthly payments per player and see total collected
- **Performance** — record marks (0–100) and see latest/average/rating

> Note: the Java server stores data in memory (resets on restart). The `database/` classes (`DBConnection.java`, `DBSetup.java`) are kept for the JDBC/SQLite version of the project.

## Java source (OOP / domain model)

Core Java classes (source of truth for the domain):

- `AcademyServer.java` — pure Java HTTP server + server-rendered UI (no JS)
- `login.java` — JavaFX login (original), mirrored by the web login
- `Person.java`, `Player.java`, `Coach.java`, `Sport.java`, `Attendance.java`, `Fee.java`, `Performance.java` — domain models
- `features/ForPlayer.java`, `ForCoach.java`, `ForSport.java`, `ForAttendance.java`, `ForFee.java`, `ForPerformance.java` — OOP feature model
- `DBConnection.java`, `DBSetup.java` — SQLite/JDBC setup (database package)
- `ProjectExceptionDemo.java` — custom exception/validation demo
- `theme.java` — white/dark theme source of truth (palette/mode)

## Project structure

```text
.
├── AcademyServer.java  # Pure Java web server + server-rendered UI (no JS)
├── login.java          # JavaFX login (original, source of truth)
├── theme.java          # Theme (Java source of truth)
├── Person.java         # Domain model
├── Player.java
├── Coach.java
├── Sport.java
├── Attendance.java
├── Fee.java
├── Performance.java
├── ForPlayer.java      # features/ OOP model
├── ForCoach.java
├── ForSport.java
├── ForAttendance.java
├── ForFee.java
├── ForPerformance.java
├── DBConnection.java   # JDBC/SQLite
├── DBSetup.java
├── ProjectExceptionDemo.java
├── .gitignore
└── README.md
```

## Deploy note

This is a Java server application (not a static site). It runs anywhere a JDK is available. For hosting, use a Java-capable platform (Render/Railway/Fly.io/VM) and run:

```bash
javac AcademyServer.java
java AcademyServer
```

(Set the `PORT` environment variable if the platform requires it.)

## Based on

Original project: https://github.com/tahmid029/MyProject (Java, sports academy management).
