package tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.nio.file.Paths;

import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Route;
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

public class MockWebTest {

  Playwright playwright;
  Browser browser;
  Page page;
  BrowserContext context;

  @BeforeMethod
  public void setup() {
    playwright = Playwright.create();
    browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
    context = browser.newContext();
    context.tracing().start(new Tracing.StartOptions()
        .setScreenshots(true)
        .setSnapshots(true)
        .setSources(true));
    page = context.newPage();
    page.setDefaultTimeout(5000); // For actions
    page.navigate("https://eventhub.rahulshettyacademy.com/login");
    PlaywrightAssertions.setDefaultAssertionTimeout(7000); // Global assertion timeout 7 seconds
  }

  @Test(description = "sandbox banner is shown when 6 events are returned")
  public void mockRouteFulfil() {

    page.getByPlaceholder("you@email.com").fill("aditya123@gmail.com");
    page.getByLabel("Password").fill("Aditya@123");
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
    // page.pause();
    assertThat(page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();

    // Step 1: Create event from Amdin page

    // Route.fulfull():
    // Mocking response present in events.json
    page.route("**/api/events**", route -> route.fulfill(
        new Route.FulfillOptions().setPath(Paths.get("src/test/resources/events_6.json"))

    ));
    page.navigate("https://eventhub.rahulshettyacademy.com/events");
    // page.waitForTimeout(7000);
    Locator eventcards = page.getByTestId("event-card");
    assertThat(eventcards.first()).isVisible();
    Assert.assertEquals(eventcards.count(), 6);
    Assert.assertTrue(page.locator(".mx-1").first().isVisible(), "Sandbox banner is visible");

    page.route("**/api/events**", route -> route.fulfill(
        new Route.FulfillOptions().setPath(Paths.get("src/test/resources/events_4.json"))));
    page.navigate("https://eventhub.rahulshettyacademy.com/events");
    Locator eventcards1 = page.getByTestId("event-card");
    assertThat(eventcards1.first()).isVisible();
    Assert.assertEquals(eventcards1.count(), 4);
    Assert.assertTrue(page.locator(".mx-1").first().isHidden(), "Sandbox banner is visible");
  }


  //Run both the test separately
  
  @Test
  public void routeResumeTest() {
    // Mocking: Route.resume()
    page.getByPlaceholder("you@email.com").fill("aditya123@gmail.com");
    page.getByLabel("Password").fill("Aditya@123");
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();

    page.getByTestId("nav-bookings").click();
    page.route("**/api/booking**", route -> route.resume(
        new Route.ResumeOptions().setUrl("https://eventhub.rahulshettyacademy.com/api/bookings/101209")));
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("View Details")).first().click();

    assertThat(page.getByText("Booking not found")).isVisible();
  }

  @AfterMethod
  public void tearDown() {
    context.tracing().stop(new Tracing.StopOptions()
        .setPath(Paths.get("trace.zip")));
    browser.close();
    playwright.close();
  }
}