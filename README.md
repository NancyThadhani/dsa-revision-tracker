cd C:\dev\tracker
@'
# DSA Revision Tracker

Solve it once. Remember it for the interview.

Log the DSA problems you solve, and the app brings each one back for revision after 1, 3, 7, 14 and then every 30 days.

**Live app:** https://dsa-revision-tracker-jb38.onrender.com (free hosting, so the first load can take a minute or two)

![Dashboard](docs/dashboard.png)

## Features

- Signup, login and logout, with passwords stored as bcrypt hashes
- A daily list of problems due for revision
- Gaps that grow each time you revise a problem
- Private lists: each user sees only their own problems
- A 15-minute lock after 5 wrong passwords

## Tech stack

| Part | Built with |
|---|---|
| Backend | Java 21, Spring Boot, Spring Security |
| Database | PostgreSQL, Flyway |
| Frontend | React, Vite |
| Hosting | Docker, Render, Neon |

## Design choices

- **UTC server, India dates:** the server runs in UTC, but "due today" follows India time, so problems appear on the right day.
- **Late revisions:** the next date counts from the day you actually revised, not the day it was due.
- **Duplicate signups:** a unique constraint in the database allows one account per email, even if two requests arrive together.
- **Session cookies:** login uses server sessions with CSRF protection.

## Run it locally

You need Java 21, Node.js 22.12 or newer, and Docker.

Create a `.env` file in the main folder:

    DB_NAME=tracker
    DB_USER=tracker
    DB_PASSWORD=choose_a_password

Start the database and backend (Windows):

    docker compose up -d
    .\mvnw.cmd spring-boot:run

In a second terminal, start the frontend, then open http://localhost:5173

    cd frontend
    npm install
    npm run dev

## Next

- Email reminders with AWS SQS
- Streaks and a leaderboard
'@ | Set-Content README.md -Encoding ascii
git add README.md
git commit -m "Add README with live link"
git push
