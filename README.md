# UniClean: university cleaning store inventory and issuance

**A Java web application that runs a university's cleaning store: deliveries come in from suppliers, materials are issued to cleaners, stock can never be oversold, low stock is flagged before it runs out, and supervisors get four reports they can download as spreadsheets.**

**Live app:** https://uniclean.onrender.com/ (sign in as `supervisor` / `Supervisor123` or `storekeeper` / `Storekeeper123`; the free plan sleeps when idle, so the first visit can take about a minute).

It started as a four-person university group project, with authentication, CRUD and business-logic modules built separately. This version brings them together into one application, fills the gaps, and is tested end to end on every push.

🔗 **Project page with screenshots:** https://khoro2001.github.io/uniclean-inventory-system/

![Dashboard](docs/images/dashboard.png)

---

## What it does

| Area | Features |
|---|---|
| Accounts | Register, sign in with username or email, sign out, change password. Passwords are hashed with PBKDF2-SHA256 (210,000 rounds, salted). Sessions are renewed at sign-in and expire after an hour. |
| Roles | **Storekeepers** receive and issue stock, and manage materials, suppliers and cleaners. **Supervisors** can also delete records, open the issuance-history and usage reports, and promote or deactivate users. |
| Materials | Stock list with search, a low-stock filter and 30-day usage. Stock only changes through issuing or receiving, so every movement is on record. |
| Receiving | Book a delivery against a supplier with its delivery-note number; the last ten deliveries are shown. |
| Issuing | Issue to an active cleaner. The form shows what is on the shelf, and the server refuses anything above it. Issuing to or below the reorder level warns the storekeeper. |
| Dashboard | Counts, low-stock alerts with the supplier's phone number, units issued over the last 14 days and the latest issuances. |
| Reports | Inventory, low stock (with a suggested order quantity), issuance history (by date, cleaner, material and department) and material usage (by material and by department, with a 30-day rate). Each report downloads as CSV. |
| Importing | Load materials (as a stock list or a stock-take), suppliers or cleaners from a CSV file, with templates to download. Existing records are matched and updated, and rows with problems are listed instead of stopping the import. |

## The stock rules

Issuing runs in one database transaction that locks the material's row first (`SELECT … FOR UPDATE`), checks the cleaner is active and the stock is enough, deducts the stock and records the issuance. If two storekeepers issue the last items at the same moment, one waits for the other and then sees the true stock. A test fires 12 parallel issues at a material with 5 in stock: exactly 5 succeed and the stock ends at 0. The database backs this up with `CHECK (quantity_available >= 0)`.

Issuances and deliveries are never deleted. Materials with history cannot be deleted, and cleaners are deactivated rather than removed, so the reports stay complete.

## Security

- Every query is parameterised; nothing is built from user input.
- Every form carries a CSRF token, and a POST without the right one is refused.
- All user-supplied text is HTML-escaped in the pages.
- CSV downloads are protected against spreadsheet formula injection.
- Role checks happen in one servlet filter, so no page can forget them. The filter also sets `X-Frame-Options`, `X-Content-Type-Options` and `Referrer-Policy` headers.

## Tests

GitHub Actions runs on every push:
1. **Unit tests**: password hashing and rules, CSV parsing (quotes, commas, Excel's byte-order mark) and input validation.
2. **Database tests** against PostgreSQL 16: issuing deducts and records, refusing an over-issue changes nothing, inactive cleaners and zero quantities are refused, receiving adds stock, and parallel issues never oversell.
3. **End-to-end test**: the app is started and 35 checks are run over HTTP, covering sign-in, every page, issuing over and within stock, receiving, form validation, CSV import and export, CSRF rejection, registration rules and role restrictions.
4. **Screenshots**: the running app is photographed for this README and the project page.

## Tech stack

| Layer | Tools |
|---|---|
| Language | Java 21 |
| Web | Jakarta Servlet 6, JSP, JSTL (Jakarta EE 10), plain HTML and CSS, responsive down to phones |
| Database | PostgreSQL 16, JDBC with HikariCP connection pooling |
| Build and run | Maven, Jetty 12 (development), Tomcat 10.1 (Docker image) |
| Deployment | Docker, Docker Compose, Render blueprint (`render.yaml`) |
| Tests and CI | JUnit 5, Python end-to-end test, Playwright screenshots, GitHub Actions |

## Folder structure

```
uniclean-inventory-system/
├── src/main/java/za/uniclean/
│   ├── web/                    # servlets, the security filter and start-up
│   │   ├── AuthFilter.java     # sign-in, roles, CSRF, security headers
│   │   ├── AppListener.java    # creates tables and sample data on first start
│   │   ├── IssuanceServlet.java, MaterialServlet.java, ReportServlet.java, ImportServlet.java …
│   ├── dao/
│   │   ├── Inventory.java      # issuing and receiving, with row locking
│   │   └── Sql.java            # parameterised JDBC helper
│   └── util/                   # Db (pool), Passwords, Csv, Validation
├── src/main/resources/db/      # schema.sql and seed.sql
├── src/main/webapp/
│   ├── WEB-INF/views/          # JSP pages
│   └── assets/                 # CSS and icon
├── src/test/java/              # unit and database tests
├── scripts/                    # end-to-end test and screenshot script
├── docs/                       # project page (GitHub Pages)
├── Dockerfile, docker-compose.yml, render.yaml
└── .github/workflows/ci.yml
```

## Sample accounts

On first start the app creates the tables and a sample store (4 suppliers, 12 materials, 8 cleaners and three months of activity), with two accounts: `supervisor` / `Supervisor123` and `storekeeper` / `Storekeeper123`. Set `SEED_SAMPLE_DATA=false` to start with only the two accounts.
