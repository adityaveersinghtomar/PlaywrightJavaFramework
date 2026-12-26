package tests;

import org.testng.annotations.Test;

import java.nio.file.Paths;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.options.AriaRole;

public class MoreUIValidationsTest {

  Playwright playwright;
  Page page;
  Browser browser;
  BrowserContext context;

  @BeforeMethod(alwaysRun = true)
  public void setUp() {
    playwright = Playwright.create();
    browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
    // Chrome Browser -Incognito browser -OTP: Playwright (engine) → Browser
    // (browser process) → BrowserContext (isolated incognito session) → Page (tab)
    context = browser.newContext(); // Creates Incognito Session 1context.storageState();

    // Traceviewer: Always start on Browser level, so initiallizing before page
    context.tracing().start(new Tracing.StartOptions()
        .setScreenshots(true)
        .setSnapshots(true)
        .setSources(true));

    page = context.newPage();
    page.navigate("https://rahulshettyacademy.com/loginpagePractise/");
  }

  @Test
  public void ChildWindowHandle() {
    Locator blinkingTexts = page.locator(".blinkingText");
    Page newpage = context.waitForPage(() -> blinkingTexts.first().click()); // Listner: Lambda expression to click on
                                                                             // first blinking text and parallely upon
                                                                             // clicking opening a new tab'
    newpage.waitForLoadState();
    String childText = newpage.locator(".red").textContent();
    Assert.assertNotNull(childText);
    // Please email us at "mentor@rahulshettyacademy.com" with below template to
    // receive response
    String emailID = childText.split("at ")[1].split(" ")[0]; // to fetch the email from child/new page
    // System.out.println(emailID);

    // Filling Main page form:

    // page: main/parent page
    // newpage: child tab
    page.getByLabel("Username:").fill(emailID);
    System.out.println(page.getByLabel("Username:").inputValue()); // To show the value we put in username by playwright
    page.waitForTimeout(3000);

  }

  @Test(groups = { "smoke" })
  public void UIControls() {
    Locator userRdBtn = page.getByRole(AriaRole.RADIO, new Page.GetByRoleOptions().setName(" User"));
    userRdBtn.click();

    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Okay")).click();
    Assert.assertTrue(userRdBtn.isChecked());
    // Locator checkboxTerms = page.locator("#terms").click();
    Locator checkboxTerms = page.getByRole(AriaRole.CHECKBOX, new Page.GetByRoleOptions().setName("I Agree to the "));
    checkboxTerms.click();

    checkboxTerms.check();
    Assert.assertTrue(checkboxTerms.isChecked());

    page.getByRole(AriaRole.COMBOBOX).selectOption("Teacher");
    page.waitForTimeout(3000);

  }

  @AfterMethod(alwaysRun = true)
  public void tearDown() {
    context.tracing().stop(new Tracing.StopOptions()
        .setPath(Paths.get("more-ui-trace.zip")));
    browser.close();
    playwright.close();
  }

}
