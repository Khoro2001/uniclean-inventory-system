"""Takes the README and project-page screenshots from a running UniClean."""
import sys
from playwright.sync_api import sync_playwright

BASE = sys.argv[1] if len(sys.argv) > 1 else "http://localhost:8080"
OUT = "docs/images/"

with sync_playwright() as p:
    b = p.chromium.launch()
    pg = b.new_page(viewport={"width": 1360, "height": 860})
    pg.goto(BASE + "/login")
    pg.screenshot(path=OUT + "login.png")
    pg.fill("input[name=username]", "supervisor")
    pg.fill("input[name=password]", "Supervisor123")
    pg.click("button:has-text('Sign in')")
    pg.wait_for_selector("text=Store dashboard")
    pg.screenshot(path=OUT + "dashboard.png", full_page=True)
    for name, path in [("materials", "/materials"), ("usage-report", "/reports/usage"), ("inventory-report", "/reports/inventory"), ("import", "/import")]:
        pg.goto(BASE + path)
        pg.screenshot(path=OUT + name + ".png", full_page=True)
    pg.goto(BASE + "/issuances/new")
    pg.select_option("select[name=materialId]", "3")
    pg.select_option("select[name=cleanerId]", index=1)
    pg.fill("input[name=quantity]", "1")
    pg.evaluate("document.querySelector('input[name=quantity]').removeAttribute('max')")
    pg.fill("input[name=quantity]", "500")
    pg.click("button:has-text('Issue')")
    pg.screenshot(path=OUT + "issue-refused.png")
    m = b.new_page(viewport={"width": 390, "height": 844}, device_scale_factor=2)
    m.context.add_cookies(pg.context.cookies())
    m.goto(BASE + "/dashboard")
    m.screenshot(path=OUT + "mobile-dashboard.png")
    b.close()
print("screenshots saved")
