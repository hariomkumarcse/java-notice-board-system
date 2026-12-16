# Java Notice Board System

A notice board built in Java, in two versions: a simple **terminal (console) app** and a full **web app**.
Both show how a notice board can be built step by step, from core Java to a secure full-stack website.

| App | What it is | Folder |
|---|---|---|
| Console app | Original version. Runs in the terminal, no browser needed. | [`console-app/`](console-app) |
| Web app | Full-stack website with login, roles and security. | [`web-app/`](web-app) |

```
java-notice-board-system/
├── console-app/    # terminal version (core Java)
├── web-app/        # Spring Boot website
├── LICENSE
└── README.md
```

---

## 1. Console app

The first version of the project. It runs fully in the terminal and is a good place to see the core Java ideas
(classes, collections, input and output) without any framework.

**Run it**

```bash
cd console-app
# compile all Java files, then run the class that contains main()
javac -d out $(find . -name "*.java")
java -cp out <MainClassName>
```

Replace `<MainClassName>` with the main class of the console app, for example `Main` or `com.example.Main`.
You can also open the folder in Eclipse or IntelliJ and run the main class from there.

---

## 2. Web app

An organisation-neutral notice board for colleges, companies, hospitals, armies or any group that needs
the right people to see the right notice.

**Tech stack:** Java 17, Spring Boot 3, Spring Security, Spring Data JPA, Bean Validation, Thymeleaf, H2 database. No JavaScript.

**Main features**
- Login with three roles: **Admin** (manages users), **Publisher** (posts notices), **Member** (reads notices)
- Four classification levels: Public, Internal, Confidential, Top secret
- Notices can target one group or department, or everyone
- Search, filter, pin, schedule and expire notices
- Top-secret notices need the password again, and show a watermark with the viewer's name and time
- 11 colour themes
- Admin page to add and disable users
- Full audit log of logins, views, denied access and changes

**Security:** BCrypt passwords, strong password rules, account lock after 5 wrong passwords, CSRF protection,
role and clearance checks, strict content security policy, 15-minute sessions.

**Run it**

Requirements: JDK 17 or newer and Maven (or open the `web-app` folder in Eclipse as an *Existing Maven Project*).

```bash
cd web-app
mvn spring-boot:run
```

Then open http://localhost:8080

**Demo logins (change these before real use)**

| Username | Role |
|---|---|
| `admin` | Admin |
| `publisher` | Publisher |
| `member` | Member |
| `officer` | Member with top-secret clearance |

The demo passwords are listed in [`web-app/README.md`](web-app/README.md).

More details are in [`web-app/README.md`](web-app/README.md).

---

## Which one should I use?

- Learning core Java or want something quick: start with the **console app**.
- Want a real, usable system in a browser: use the **web app**.

## License

See [LICENSE](LICENSE).

## Author

Hariom Kumar
