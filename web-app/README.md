# java-notice-board-system

Organisation-neutral notice board: colleges, companies, hospitals, armies, any group that needs the right people to see the right notice.
Java 17, Spring Boot 3, Spring Security, Spring Data JPA, Bean Validation, Thymeleaf. No JavaScript.

## Run
    mvn spring-boot:run          # then open http://localhost:8080

Demo logins (change immediately): admin / Admin@12345, publisher / Publish@12345, member / Member@12345, officer / Officer@12345

## Make it yours
Edit `board.name`, `board.tagline`, `board.group-label` (Department / Unit / Battalion / Ward) in `application.properties`.
Use the **Theme** menu for 11 themes (aurora, light, dark, midnight, ocean, forest, sunset, rose, dracula, cyber, army).

## Java concepts used
OOP (entities, enums, services), Collections and Streams (filtering, sorting, EnumMap stats), custom exceptions with central handling,
Bean Validation (@Valid, @Pattern, @Size), java.time (scheduled publish, expiry, audit timestamps), JPA, dependency injection, records.

## Security
BCrypt(12) passwords, strong password policy, lockout after 5 failures, CSRF tokens, role + clearance + group access rules,
top-secret notices need password re-entry (5 min), per-user watermark, no copy/print CSS, no-store caching, strict CSP (scripts disabled),
HSTS (use HTTPS in production), frame denial, 15-minute sessions, SameSite=Strict cookies, full audit log, no stack traces to browsers.

**Honest limit:** no website can technically prevent screenshots or phone-camera photos. A browser cannot detect them.
This app makes leaks traceable (visible watermark with name and time, audit log) and deters them. For true blocking you need a managed
device or native app (for example Android FLAG_SECURE). Run behind HTTPS and move from H2 to PostgreSQL for production.
