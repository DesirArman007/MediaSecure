# MediaSecureAPI

A Spring Boot backend for a media platform that tracks views, logs analytics, and secures access with JWT authentication.

This project implements Redis caching for analytics and basic rate limiting for media views.

---

## Features Implemented

- **POST /auth/signup** – Admin user registration
- **POST /auth/login** – Returns JWT token for authentication
- **POST /media** – Add media metadata (authenticated route)
- **GET /media/:id/stream-url** – Returns a secure 10-minute streaming link
- **POST /media/:id/view** – Log a view (IP + timestamp) with **rate limiting**
- **GET /media/:id/analytics** – Returns analytics with **Redis caching**
- `.env.example` provided for environment configuration
- Starter README included

**Planned Features:**

- Automated tests (JUnit, PyTest, or Jest)
- Dockerization of the project
- Full production-grade security features

---

## Setup Instructions

1. **Clone the repository**

```bash
git clone https://github.com/DesirArman007/MediaSecure.git
cd MediaSecure
