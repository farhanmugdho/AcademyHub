# Academy Hub — Sports Academy Management

A clean, static web app for managing a sports academy: players, coaches, sports, attendance, fees, and performance — all in one place.

**Live demo:** https://academy-hub.vercel.app/

> Web version of the original Java project: [tahmid029/MyProject](https://github.com/tahmid029/MyProject).  
> The original was a desktop/SQLite (JDBC) application; this version is rebuilt as a static web app so it can be deployed on Vercel.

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

- **HTML** — Structure (`index.html`)
- **CSS** — Custom responsive styling (`styles.css`, Inter font)
- **JavaScript** — App logic and localStorage persistence (`app.js`)
- **Vercel** — Static hosting / deployment (`vercel.json`)

No framework, no build step, no dependencies.

## Project Structure

```text
.
├── index.html      # App markup and layout
├── styles.css      # Styles (responsive, dashboard UI)
├── app.js          # Application logic & data handling
├── vercel.json     # Vercel static deployment config
└── README.md       # Project documentation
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

For a production deployment:

```bash
vercel --prod
```

## Data & Limitations

- Data is stored in **browser localStorage** under a single key (`sports_academy_data_v1`).
- Data is **per browser/device** (clearing browser storage or using a different browser/device will reset it).
- There is **no authentication or shared backend** — this is a lightweight demo/management UI.
- For multi-user or persistent server-side storage, connect the UI to a backend (API + database).

## Based On

Original project: https://github.com/tahmid029/MyProject (Java, sports academy management).  
This repository adapts the same core concepts into a deployable web interface.
