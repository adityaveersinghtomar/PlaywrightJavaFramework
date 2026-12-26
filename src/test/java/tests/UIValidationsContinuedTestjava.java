package tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.nio.file.Paths;

import org.testng.annotations.Test;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.FrameLocator;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.options.AriaRole;

public class UIValidationsContinuedTestjava {

  Playwright playwright;
  Page page;
  Browser browser;
  BrowserContext context;

  @BeforeMethod(alwaysRun = true)
  public void setUp() {
    playwright = Playwright.create();
    browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
    context = browser.newContext();
    context.tracing().start(new Tracing.StartOptions()
        .setScreenshots(true)
        .setSnapshots(true)
        .setSources(true));
    page = context.newPage();
    page.navigate("https://rahulshettyacademy.com/AutomationPractice/");
  }

  @Test(groups = { "smoke" })
  public void popupValidation() {
    assertThat(page.getByPlaceholder("Hide/Show Example")).isVisible();
    page.locator("#hide-textbox").click();
    assertThat(page.getByPlaceholder("Hide/Show Example")).isHidden();

    // To handle the pop up/dialog box:
    page.onDialog(dialog -> dialog.accept());
    // page.onDialog(dialog -> dialog.dismiss());
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Alert")).click();

    // Hover:
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Mouse Hover")).hover();
    // page.waitForTimeout(3000);
    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("Top")).click();

    // Frame:
    FrameLocator framePage = page.frameLocator("#courses-iframe");
    framePage.getByRole(AriaRole.LINK, new FrameLocator.GetByRoleOptions().setName("Learning paths")).click();
    String Text = framePage.locator(".inner-box h1").textContent();
    System.out.println(Text);
  }

  // Screenshots:
  @Test
  public void screenshotsTest() {
    // Page level ss
    page.screenshot(new Page.ScreenshotOptions().setPath(Paths.get("pagescreenshot.png")));

    // Component level screenshot
    Locator displayEditbox = page.getByPlaceholder("Hide/Show Example");
    displayEditbox.screenshot(new Locator.ScreenshotOptions().setPath(Paths.get("Editscreenshot.png")));

  }

  @AfterMethod(alwaysRun = true)
  public void tearDown() {
    context.tracing().stop(new Tracing.StopOptions()
        .setPath(Paths.get("ui-continued-trace.zip")));
    browser.close();
    playwright.close();
  }

}
