# CMPE 343 Project 1 – To-Do List

Due: **7 December 2026, 10:00** · Live demo: 9 and 16 December 2026 (B212)

## How to use this list
- Tasks are in the order they should be done. Anyone can take the next free one.
- Before starting, write your name after the task (`— @name`) and push that change, so nobody else picks it up.
- When finished, tick the box (`[x]`).
- Work on a branch (e.g. `feature/cart`) and merge into `main` when the task works.

## Structure
- `src/com/shop/model`   – User/Customer/Seller/Admin, Product, Cart, Order, Coupon, Rating
- `src/com/shop/dao`     – JDBC access (PreparedStatement only)
- `src/com/shop/service` – business rules (cart, payment, coupons, undo, statistics)
- `src/com/shop/ui`      – console menus, colors, ASCII animation
- `src/com/shop/util`    – password hashing, input validation, DB connection
- `sql/`                 – schema.sql, seed.sql, export
- `lib/`                 – mysql-connector-j jar
- `docs/`                – plan, Javadoc output, demo notes

## Done
- [x] Repo created, package structure, README skeleton with reminder, README check script
- [x] Database `cmpe343_proj1` created, `myuser` has access

## To do

### 1. Foundation
- [x] Build and run scripts (`scripts/build.sh`, `scripts/run.sh`, `scripts/setup-db.sh`)
- [x] `sql/schema.sql`: users, products, cart_items, orders, order_items, coupons, ratings, undo_log
- [x] `sql/seed.sql`: 45 products (15 per category), users `cust/cust`, `sell/sell`, `admin/admin` (hashed passwords)
- [x] DB connection class (`util/DatabaseConnection`, optional `config.local.properties`, clear error messages)
- [x] Password hashing (`util/PasswordUtil`, PBKDF2, same format as the seed data)
- [x] Input helper (`util/InputHelper`, `util/Validator`): reads int/decimal/string/yes-no/password, re-asks on invalid input
- [x] Console helper (`util/ConsoleUtil`): colors, headers, tables

### 2. Model
- [x] `User` (abstract), `Customer`, `Seller`, `Admin` (inheritance, polymorphic menu) — @yagmurclkn-hub
- [x] `Product` (+ category and condition enums), `CartItem`, `Order`, `OrderItem`, `Coupon`, `Rating` — @yagmurclkn-hub

### 3. Auth and menus
- [x] Register (validation: username, password rules, names with Turkish characters) — @dogukanfurat
- [x] Login with retry, logout — @dogukanfurat
- [x] Role-based main menu, user's name and surname shown at the top — @dogukanfurat

### 4. Products
- [x] List products by category - @spagettisosu
- [x] Search by name - @spagettisosu
- [x] Sort by price / rating / name, ascending or descending - @spagettisosu

### 5. Cart and purchase
- [x] Add to / remove from cart, show cart totals - @spagettisosu
- [x] Total calculation: price + VAT + shipping − coupon, free-shipping threshold - @spagettisosu
- [x] Checkout with Cash on Delivery in one DB transaction (stock check, stock decrease, order saved, cart cleared) - @spagettisosu
- [x] Purchase history for customers - @spagettisosu

### 6. Coupons and ratings
- [x] Coupon won after each purchase (wheel/game), percentage or fixed amount — @yagmurclkn-hub
- [x] Use a coupon at checkout — @yagmurclkn-hub
- [x] Rate a product only if bought; update the average rating — @yagmurclkn-hub

### 7. Seller
- [x] Apply to become a seller (status PENDING) — @zeyeceyildirim-dev
- [x] Add / update / delete own products only — @zeyeceyildirim-dev
- [x] View sales history of own products — @zeyeceyildirim-dev
- [x] View own statistics — @zeyeceyildirim-dev

### 8. Admin
- [x] Approve / reject seller applications — @zeyeceyildirim-dev
- [x] View all users and all products (read-only) — @zeyeceyildirim-dev
- [x] View system-wide statistics — @zeyeceyildirim-dev

### 9. Account settings and undo
- [x] Change account settings with confirmation — @zeyeceyildirim-dev
- [x] Undo account setting changes — @zeyeceyildirim-dev
- [x] Undo admin actions (own approvals/rejections) — @zeyeceyildirim-dev

### 10. Polish
- [x] ASCII animation at startup and shutdown — @zeyeceyildirim-dev
- [x] Go through every menu with invalid input (negative price, bad email, letters instead of numbers); app must never crash
- [ ] Extra features (optional, earns extra points)

### 11. Submission
- [x] Javadoc on every class and method, generate HTML (`scripts/javadoc.sh`, output in `docs/javadoc/`)
- [x] Export database to `.sql` (schema + data): `sql/cmpe343_proj1_export.sql`
- [ ] Record the screen video (max 8 minutes, all operations)
- [ ] Fill in README, then `./scripts/check-readme.sh` must pass
- [ ] Get the assistant's approval of the application
- [ ] Zip and upload by the due date (every member uploads the same files)

## Decisions to agree on
Suggested defaults in brackets; change them if the group prefers.
- [ ] Shipping fee and free-shipping threshold [50 TL, free above 500 TL]
- [ ] Coupon mechanism and usage rules [random 5–20% or 25–100 TL, one use; a fixed coupon needs goods of at least 5x its amount]
- [ ] Rating scale and average [integer 1–5, simple average]
- [ ] Seller statistics [total sales, revenue, best-selling product]
- [ ] Admin statistics [user count, total revenue, sales per category]
- [ ] What undo covers [account settings, admin approve/reject]

## Rules
- All project content (code, comments, docs, UI text) is in English.
- Every class and method has Javadoc.
- SQL only through PreparedStatement (no string concatenation).
- README.md is written by the group members, not AI-generated.
- All files must be identical across the group at submission.
