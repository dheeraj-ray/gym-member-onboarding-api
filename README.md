# Gym Member Onboarding & Trainer Alert System

A full-stack Spring Boot REST API and interactive dashboard for managing gym member onboarding, plan upgrades, and automated trainer renewal alerts.

## Tech Stack
- **Backend:** Java 21, Spring Boot, Spring Data JPA, Spring Scheduler (`@Scheduled`)
- **Database:** MySQL
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (`Fetch API`)

## Key Features
- **Full CRUD REST APIs:** Register members (`POST`), view active members (`GET`), renew/upgrade membership plans (`PUT`), and remove members (`DELETE`).
- **Automated Trainer & Fee Assignment:** Dynamically calculates expiry dates, fees, and trainer allocation based on selected plans (`BASIC`, `PRO`, `VIP`).
- **Background Renewal Alerts:** Scheduled cron task scans expiring memberships and triggers automated trainer alerts.
- **Global Exception Handling:** Centralized `@RestControllerAdvice` returning clean structured JSON error responses.
