# CMPE 343 Project 1 – Roadmap

Due: **7 December 2026, 10:00** · Live demo: 9 and 16 December 2026 (B212)

## Structure
- `src/com/shop/model`   – User/Customer/Seller/Admin, Product, Cart, Order, Coupon, Rating
- `src/com/shop/dao`     – JDBC access (PreparedStatement only)
- `src/com/shop/service` – business rules (cart, payment, coupons, undo, statistics)
- `src/com/shop/ui`      – console menus, colors, ASCII animation
- `src/com/shop/util`    – password hashing, input validation, DB connection
- `sql/`                 – schema.sql, seed.sql, export
- `lib/`                 – mysql-connector-j jar
- `docs/`                – plan, Javadoc output, demo notes

## Steps
1. **Setup**: repo, DB (`cmpe343_proj1`), build/run scripts
2. **Schema + seed**: tables, 45 products (15 per category), cust/sell/admin users
3. **Infrastructure**: DB connection, PBKDF2 hashing, input reading/validation, colored console helpers
4. **Auth**: register, login, logout, role menus, name/surname header (Turkish characters)
5. **Products**: listing, search, sorting (asc/desc), categories
6. **Cart and purchase**: add/remove, VAT, shipping, COD, stock decrease
7. **Coupons and ratings**: one coupon per order (wheel/game), only buyers can rate
8. **Seller**: add/update/delete own products, sales history, statistics, seller application
9. **Admin**: approve/reject applications, view users/products, system-wide statistics
10. **Undo**: account settings (with confirmation) and admin actions
11. **Polish**: ASCII startup/shutdown animation, error handling (no crashes), extra features
12. **Submission**: Javadoc, SQL export, 8-minute video, **fill in README (`./scripts/check-readme.sh` must pass)**, zip

## Decisions (to be agreed with the group)
- Shipping fee and free-shipping threshold
- Coupon mechanism and usage rules
- Rating scale (1–5?) and average calculation
- Content of Seller/Admin statistics
- Which fields/actions are covered by undo

## Notes
- README.md must be written by the group members and must not be AI-generated (intentionally left unfilled).
- All files must be identical across the group.
- All project content (code, comments, docs, UI text) is in English.
