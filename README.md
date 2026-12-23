# Academy Hub — Sports Academy Management

Introducing AcademyHub, a clean, static web app for managing a sports academy: players, coaches, sports, attendance, fees, and performance — all in one place.

**Live demo:** https://academy-hub.vercel.app/

## Login (web)

Opening the Vercel app shows a login page that mirrors `login.java` (the JavaFX login in this repo).

- **Roles:** Administrator, Coach, Player, Parent
- **Demo accounts (from `login.java`):** `admin` / `Admin123`, `coach` / `Coach123`, `player` / `Player123`, `parent` / `Parent123`
- **Behavior (from `login.java`):** 5 failed attempts locks the account for 5 minutes; shows “Complete all fields.” / “Invalid credentials. Remaining attempts: N” / “Account temporarily locked.”; successful sign-in opens the dashboard.

> The Java files (`login.java`, `Person.java`, `Player.java`, etc.) remain the source of truth for the domain/login logic. The `html/`, `css/`, `js/` (and root `index.html`) provide the web UI so the project can be opened on Vercel.

## White / Dark Theme

A White (Light) / Dark theme toggle is available on the login screen and in the top bar of the dashboard. Your choice is saved in `localStorage` (`academyhub_theme_v1`).

- **`theme.java`** — Java source of truth for the theme modes, palettes, and toggle rules (`Mode.LIGHT` / `Mode.DARK`, `theme.apply(Scene, Mode)`).
- **`theme/theme.css`**, **`theme/theme.js`** — Web mirror of `theme.java` for the Vercel app (sets `<html data-theme="light|dark">`).

## Features

- **Dashboard** — At-a-glance stats (total players, coaches, sports, fees collected) plus recent players and a sports overview.
- **Players** — Add and remove players, assign a sport and coach, and search the roster. Shows latest performance marks per player.
- **Coaches** — Manage coaching staff with experience, skill, and specialization details.
- **Sports** — Define available sports and their base fees, with enrolled player counts.
- **Attendance** — Record monthly attendance (present/absent days) per player with automatic attendance percentage.
- **Fees** — Record fee payments by player and month, with a running total of fees collected.
- **Performance** — Record marks (0–100) per player and view latest score, average, entries, and a rating (Excellent / Good / Average / Needs work).
- **Local persistence** — Data is saved in your browser's `localStorage` (no backend required).
- **Demo data** — Comes preloaded with sample data and includes a "Reset demo data" option.

## Tech Stack

- **Java** — Core/domain logic (`login.java` + model classes). **Primary/source of truth.**
- **HTML/CSS/JS** — Web UI (`index.html`, `css/login.css`, `js/login.js`, `styles.css`, `app.js`) so the app can run on Vercel.
- **Vercel** — Static hosting / deployment (`vercel.json`)

## Project Structure

```text
.
├── index.html      # Web app markup (includes login screen + theme toggle)
├── styles.css      # App styles
├── app.js          # App logic & localStorage persistence (web)
├── theme.java      # White/Dark theme (Java source of truth)
├── theme/
│   ├── theme.css   # White/Dark theme styles (web mirror of theme.java)
│   └── theme.js    # Theme toggle logic (web mirror of theme.java)
├── css/
│   └── login.css   # Login page styles (mirrors login.java UI)
├── js/
│   └── login.js    # Login logic (mirrors login.java)
├── login.java      # JavaFX login (source of truth)
├── *.java          # Domain/model classes (Player, Coach, Sport, etc.)
├── vercel.json     # Vercel static deployment config
└── README.md
```

## Run Locally

Because this is a static site, you can run it directly:

1. Clone/download this repository.
2. Open `index.html` in your browser.

Or serve the folder with any static server (optional), for example:

```bash
npx serve .
```

## Deploy to Vercel

### Vercel Dashboard
1. Push this project to a GitHub repository.
2. Go to [vercel.com](https://vercel.com) and click **Add New → Project**.
3. Import the repository.
4. Use these settings:
   - **Framework Preset:** Other
   - **Build Command:** *(leave empty)*
   - **Output Directory:** `.`
5. Click **Deploy**.

### Vercel CLI

```bash
npm i -g vercel
vercel
```

## Data & Limitations

- Data is stored in **browser localStorage**.
- Login state is stored locally per browser/device (demo auth, mirrors `login.java` rules; no real backend).
- For multi-user or persistent server-side storage/auth, connect the UI to a backend (API + database).

## Based On

Original project: https://github.com/tahmid029/MyProject (Java, sports academy management).
