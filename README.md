# Studio Booking

AI-assisted Java portfolio practice project for reserving one-hour slots at a shared rehearsal studio. A plain HTML/CSS/JS form calls Spring Boot REST endpoints. Spring Data JPA saves reservations in PostgreSQL. A database constraint prevents overlapping requests from reserving the same hour.

[Live demo](https://studio-booking-taupe-nine.vercel.app/) uses a shared demo database. Use sample activities only.

## Local setup

1. Install Java 21, Maven and PostgreSQL.
2. Create an empty PostgreSQL database and a user with permission to create tables. Set the environment values from `.env.example` in your shell, using your own database password.
3. Run `mvn spring-boot:run` and open http://localhost:8080.
4. Enter a purpose and a whole-hour start time. The reservation appears in the schedule. Try reserving the same slot again to see the conflict message.

Use `sample-booking.json` as an example request body for `POST /api/bookings`. `GET /api/bookings` lists reservations. Dates use the studio's local time.

Run `mvn verify` with a **separate empty test database** configured in `DB_URL`. Tests create and drop their schema. This unauthenticated prototype is intended for local practice or a protected environment.
