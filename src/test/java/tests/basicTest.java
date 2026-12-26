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
import com.microsoft.playwright.Tracing;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.assertions.PlaywrightAssertions;
import com.microsoft.playwright.options.AriaRole;

public class basicTest {

  // Invoke browser-> Invoke Tab-> type URL
  // HeadMode-Headless

  // Global variable:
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

  // Default Auto Wait in Playwright:
  // Action-10000 (10 Sec)
  // Assertions- 5000 (5 Sec)

  @Test(description = "Create Event -Book that event and verify if its booked")
  public void DemoTest() {

    System.out.println(page.title());
    assertThat(page).hasTitle("EventHub — Discover & Book Events");

    page.getByPlaceholder("you@email.com").fill("aditya123@gmail.com");
    page.getByLabel("Password").fill("Aditya@123");
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();
    // page.pause();
    assertThat(page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();

    // Step 1: Create event
    page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");
    page.locator("#event-title-input").fill("QA Summit Aditya 1", new Locator.FillOptions().setTimeout(12000)); // Css
                                                                                                                // locator
                                                                                                                // by
                                                                                                                // #ID
    // page.locator(
    // ".w-full px-3 py-2 border border-gray-300 rounded-lg text-sm text-gray-900
    // placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-indigo-500
    // focus:border-transparent resize-none"); Not a good practice.
    page.locator("#admin-event-form textarea").fill("QA Summit"); // Css selector by Parent-> Child traversing
                                                                  // page.getByRole(AriaRole.BUTTON, new
                                                                  // Page.GetByRoleOptions().setName("Create
                                                                  // Event")).click();
    page.getByLabel("Category").selectOption("Concert");
    page.getByLabel("City").fill("Bareilly");
    page.getByLabel("Venue").fill("Test Venue");
    page.getByLabel("Event Date & Time").fill("2026-12-11T15:05");
    page.getByLabel("Price ($)").fill("120");
    page.getByLabel("Total Seats").fill("200");
    page.locator("#add-event-btn").click(); // Custom wait on the action
    // Event Created
    assertThat(page.getByText("Event Created!")).isVisible(); // 5 seconds auto-wait by default

    // Step 2: Check the created event
    page.locator("#nav-events").click();
    Locator eventCards = page.getByTestId("event-card"); // Loc 1, Loc2, Loc3
    System.out.println(eventCards.count());

    // Visibilty of the card we created
    Locator targetCard = eventCards.filter(new Locator.FilterOptions().setHasText("QA Summit Aditya 1"));
    assertThat(targetCard).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000)); // Like Explicit wait
                                                                                                  // of selenium(Wait on
                                                                                                  // particular
                                                                                                  // cond)ition
    String seatsText = targetCard.getByText("seats").innerText();
    System.out.println(seatsText);
    int seatsNumBeforeBooking = Integer.parseInt(seatsText.split(" ")[0]);

    // Clicked on Target Card book now CTA
    targetCard.getByTestId("book-now-btn").click();
    page.getByPlaceholder("Your full name").fill("Aditya Veer Singh");
    page.getByPlaceholder("you@email.com").fill("adi@gmail.com");
    page.locator("#phone").fill("9058755558");
    page.locator("#confirm-booking").click();

    // Confirming whether its booked E2E:
    assertThat(page.getByText("Your tickets are reserved.")).isVisible();
    String bookingRef = page.locator(".booking-ref").innerText(); // this will fetch the Booking ref ID
    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("View My Bookings")).click();

    // Confirm in My Booking section:

    Locator bookingCards = page.locator("#booking-card");
    Locator targetBookingCards = bookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
    assertThat(targetBookingCards).isVisible();

    // Seat count reduction check:
    page.locator("#nav-events").click();
    page.waitForTimeout(1000); // added in this env as seats might take 1 sec to reflect on UI due to server
                               // slowness
    Locator eventCardsAfterBookingLocator = page.getByTestId("event-card"); // Loc 1, Loc2, Loc3
    System.out.println(eventCardsAfterBookingLocator.count());
    Locator targetCardAfterBooking = eventCardsAfterBookingLocator
        .filter(new Locator.FilterOptions().setHasText("QA Summit Aditya 1"));
    assertThat(targetCardAfterBooking).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000)); // cond)ition
    String seatsTextAfterBooking = targetCardAfterBooking.getByText("seats").innerText();
    System.out.println(seatsTextAfterBooking);

    // Comparision between seats number before and after booking

    // "X seats available" is a string we need X to become a integer for comparision
    // operation in code
    int seatsNumAfterBooking = Integer.parseInt(seatsTextAfterBooking.split(" ")[0]);
    Assert.assertTrue(seatsNumBeforeBooking > seatsNumAfterBooking);

  }

  @AfterMethod 
  public void tearDown(){
    context.tracing().stop(new Tracing.StopOptions()
    .setPath(Paths.get("trace.zip")));
    browser.close();
    playwright.close();
  }

}
