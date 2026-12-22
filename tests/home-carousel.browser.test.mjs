import assert from "node:assert/strict";
import test from "node:test";

// Set PLAYWRIGHT_MODULE to the Playwright module name or URL to run locally.
test(
  "keyboard users can select home carousel slides in both locales",
  { skip: !process.env.PLAYWRIGHT_MODULE },
  async (t) => {
    const { chromium } = await import(process.env.PLAYWRIGHT_MODULE);
    const browser = await chromium.launch({ channel: "chrome" });
    t.after(() => browser.close());
    const page = await browser.newPage();
    for (const file of ["showsideNew.html", "showsideNew_en.html"]) {
      const url = new URL(`../docs/.vuepress/public/html/${file}`, import.meta.url);
      await page.goto(url.href);
      await page.locator(".image-container").focus();
      const titles = page.locator(".item .title");
      const count = await titles.count();
      assert.ok(count > 1);
      for (let index = 0; index < count; index++) {
        await page.keyboard.press("Tab");
        assert.ok(
          await titles.nth(index).evaluate((el) => el === document.activeElement),
          `${file}: expected focus on slide ${index}`,
        );
        await page.keyboard.press(index % 2 ? "Space" : "Enter");
        for (const selector of [".item.active", "img.show"]) {
          assert.equal(
            await page.locator(selector).getAttribute("data-index"),
            String(index),
          );
        }
      }
    }
  },
);
