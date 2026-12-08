"""End-to-end check against a running UniClean (python3 scripts/smoke_test.py http://localhost:8080)."""
import http.cookiejar, re, sys, urllib.parse, urllib.request, uuid

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
failures = []


class NoRaise(urllib.request.HTTPErrorProcessor):
    """Follows redirects as usual, but returns 4xx/5xx responses instead of raising."""
    def http_response(self, request, response):
        if 300 <= response.status < 400:
            return super().http_response(request, response)
        return response
    https_response = http_response


def client():
    jar = http.cookiejar.CookieJar()
    return urllib.request.build_opener(urllib.request.HTTPCookieProcessor(jar), NoRaise)


def get(op, path):
    r = op.open(BASE + path)
    return r.status, r.read().decode("utf-8", "replace"), r.headers


def csrf(html):
    m = re.search(r'name="_csrf" value="([0-9a-f]+)"', html)
    return m.group(1) if m else ""


def post(op, path, data, token):
    body = urllib.parse.urlencode({**data, "_csrf": token}).encode()
    r = op.open(urllib.request.Request(BASE + path, data=body))
    return r.status, r.read().decode("utf-8", "replace")


def upload(op, path, fields, filename, content, token):
    b = uuid.uuid4().hex
    parts = []
    for k, v in fields.items():
        parts.append(f'--{b}\r\nContent-Disposition: form-data; name="{k}"\r\n\r\n{v}\r\n')
    parts.append(f'--{b}\r\nContent-Disposition: form-data; name="file"; filename="{filename}"\r\nContent-Type: text/csv\r\n\r\n{content}\r\n--{b}--\r\n')
    req = urllib.request.Request(BASE + path + "?_csrf=" + token, data="".join(parts).encode(),
                                 headers={"Content-Type": f"multipart/form-data; boundary={b}"})
    r = op.open(req)
    return r.status, r.read().decode("utf-8", "replace")


def check(name, cond, detail=""):
    print(("PASS " if cond else "FAIL ") + name + ("" if cond else f"  -> {detail[-600:]}"))
    if not cond:
        failures.append(name)


def login(user, password):
    op = client()
    _, html, _ = get(op, "/login")
    status, html = post(op, "/login", {"username": user, "password": password}, csrf(html))
    return op, html


# Signing in
op, html = login("supervisor", "wrong-password")
check("wrong password is refused", "Incorrect username or password" in html, html)
sup, html = login("supervisor", "Supervisor123")
check("supervisor signs in to the dashboard", "Store dashboard" in html, html)

# Every page opens without an error
for path in ["/dashboard", "/materials", "/materials?status=low", "/materials/edit", "/materials/edit?id=1", "/materials/receive?id=1",
             "/suppliers", "/suppliers/edit?id=1", "/cleaners", "/cleaners/edit?id=1", "/issuances", "/issuances/new",
             "/reports/inventory", "/reports/low-stock", "/reports/history", "/reports/usage", "/import", "/users", "/account"]:
    status, body, _ = get(sup, path)
    check(f"GET {path} -> 200", status == 200 and "Exception" not in body and "Something went wrong" not in body, f"{status} {body}")

# Display: readable dates, spaces kept between values, UTF-8 text
_, page, _ = get(sup, "/issuances")
check("dates are formatted for people", re.search(r"\d\d [A-Z][a-z]{2} 20\d\d \d\d:\d\d", page) and not re.search(r"\d{4}-\d\d-\d\d \d\d:\d\d:\d\d", page), page)
_, page, _ = get(sup, "/issuances/new")
check("spaces between values are kept", re.search(r"\(\d+ bottle", page), page)
check("text is UTF-8", "UniClean · cleaning" in page, page[-400:])

status, body, headers = get(sup, "/reports/history?format=csv")
check("history report downloads as CSV", status == 200 and "text/csv" in headers.get("Content-Type", "") and "Material" in body, body)
status, body, _ = get(sup, "/import?template=materials")
check("import template downloads", body.startswith("name,unit"), body)

# Issuing: refuse more than in stock, accept a valid issue
_, page, _ = get(sup, "/issuances/new")
token = csrf(page)
stock = int(re.search(r'value="10" data-stock="(\d+)"', page).group(1))
status, body = post(sup, "/issuances/new", {"materialId": 10, "cleanerId": 1, "quantity": stock + 5}, token)
check("cannot issue more than is in stock", f"Only {stock} " in body and "you tried to issue" in body, body)
status, body = post(sup, "/issuances/new", {"materialId": 1, "cleanerId": 1, "quantity": 2, "notes": "smoke test"}, token)
check("a valid issue is recorded and stock goes down", "Issued 2 bottle of Floor detergent 5 L" in body, body)

# Receiving
status, body = post(sup, "/materials/receive", {"id": 10, "quantity": 12, "reference": "GRN-SMOKE"}, token)
check("receiving stock adds to the shelf", "12 received into stock" in body, body)

# Validation keeps what was typed
status, body = post(sup, "/suppliers/edit", {"name": "Bad Phone Co", "contactPerson": "X", "phone": "call me"}, token)
check("invalid input shows a message and keeps the form", "Enter a valid phone number" in body and "Bad Phone Co" in body, body)

# CSV import
csv_text = "name,unit,quantity_available,reorder_level,description,supplier\nSmoke polish,bottle,7,2,Test,CleanPro Distributors\nBroken row,,x,,,\n"
status, body = upload(sup, "/import", {"kind": "materials"}, "materials.csv", csv_text, token)
check("CSV import adds good rows and lists bad ones", "1 added" in body and "Row 3" in body, body)

# CSRF protection
status, body = post(sup, "/issuances/new", {"materialId": 1, "cleanerId": 1, "quantity": 1}, "forged")
check("a form without the right token is refused", status == 403, str(status))

# Registration and roles
name = "keeper" + uuid.uuid4().hex[:6]
op = client()
_, page, _ = get(op, "/register")
status, body = post(op, "/register", {"username": name, "email": name + "@example.com", "password": "weak", "confirm": "weak"}, csrf(page))
check("weak passwords are refused", "at least 8 characters" in body, body)
status, body = post(op, "/register", {"username": name, "email": name + "@example.com", "password": "Keeper12345", "confirm": "Keeper12345"}, csrf(page))
check("a new storekeeper can register", "storekeeper account is ready" in body, body)
status, body, _ = get(op, "/users")
check("storekeepers cannot open the users page", status == 403, str(status))
status, body, _ = get(op, "/reports/usage")
check("storekeepers cannot open the usage report", status == 403, str(status))
status, body, _ = get(client(), "/materials")
check("signed-out visitors are sent to sign in", "Sign in" in body, body)

print(f"\n{len(failures)} failed" if failures else "\nAll smoke tests passed")
sys.exit(1 if failures else 0)
