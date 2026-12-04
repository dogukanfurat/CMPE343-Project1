# Development Guide

How to get the project running on your own machine and how we work together.
Task list: [PLAN.md](PLAN.md).

## First-time setup
1. Install JDK 25 (or newer) and MySQL 8. Check with `java -version` and `mysql --version`.
2. Clone the repository and open the project folder.
3. Create the database once, as the MySQL admin (this needs admin rights, `myuser` cannot do it):
   ```
   sudo mysql -e "CREATE DATABASE IF NOT EXISTS cmpe343_proj1 CHARACTER SET utf8mb4 COLLATE utf8mb4_turkish_ci; GRANT ALL PRIVILEGES ON cmpe343_proj1.* TO 'myuser'@'localhost'; FLUSH PRIVILEGES;"
   ```
   The `myuser` account (password `1234`) must exist; the course provides it.
   If your admin login differs, use `mysql -uroot -p -e "..."` instead.
4. Load the tables and test data: `./scripts/setup-db.sh`
5. Compile: `./scripts/build.sh`

## Scripts
| Script | What it does |
|---|---|
| `scripts/build.sh` | Compiles everything in `src/` into `out/` |
| `scripts/run.sh` | Builds, then starts `com.shop.Main` |
| `scripts/setup-db.sh` | Drops and recreates all tables, then loads `sql/seed.sql` |
| `scripts/check-readme.sh` | Fails while the README still has TODO/REMINDER lines |

Re-run `setup-db.sh` whenever `schema.sql` or `seed.sql` changes. It wipes the data in the tables.

## Test accounts
| Username | Password | Role |
|---|---|---|
| `cust` | `cust` | Customer |
| `sell` | `sell` | Seller |
| `admin` | `admin` | Admin |

## Different database settings
If your database uses other credentials, create `config.local.properties` in the project root
(it is ignored by git):
```
db.url=jdbc:mysql://localhost:3306/cmpe343_proj1?useUnicode=true&characterEncoding=UTF-8
db.user=myuser
db.password=1234
```

## Code layout
| Package | Responsibility |
|---|---|
| `com.shop.model` | Plain data classes (User, Customer, Seller, Admin, Product, Order, ...) |
| `com.shop.dao` | All SQL lives here, only through `PreparedStatement` |
| `com.shop.service` | Business rules (cart totals, stock checks, coupons, undo, statistics) |
| `com.shop.ui` | Menus and screens; call services, never SQL |
| `com.shop.util` | Helpers that already exist, reuse them instead of writing new ones |

Existing helpers:
- `DatabaseConnection.getConnection()`: a JDBC connection, close it with try-with-resources
- `PasswordUtil.hash(...)` / `verify(...)`: password hashing and checking
- `InputHelper`: `readInt`, `readOptionalInt`, `readOptionalDecimal` (Enter cancels), `readNonEmpty`, `readMatching`, `readYesNo`, `readPassword`; they re-ask on invalid input
- `Validator`: rules for usernames, names, passwords, e-mails, prices
- `ConsoleUtil`: colors, `success/error/warning/info`, `header`, `printTable`

## Working together
1. Pick the next free task in `PLAN.md`, write your name next to it, and push that change.
2. Create a branch: `git checkout -b feature/<short-name>`.
3. Commit small, with a clear title and a few bullet points of what changed.
4. When the task works, merge into `main` (pull first: `git pull origin main`) and tick the box in `PLAN.md`.
5. Do not edit someone else's task without asking them.

## Code rules
- Everything is in English: code, comments, Javadoc, UI text, commit messages.
- Every class and public method has Javadoc (the course checks it).
- SQL only through `PreparedStatement`. Never build SQL by joining strings.
- Invalid input must never crash the app: use `InputHelper` and `Validator`.
- Money is `BigDecimal`, never `double`.
- Do not commit passwords, `config.local.properties`, or build output (`out/`).
- `README.md` is written by the group members themselves, not generated.
