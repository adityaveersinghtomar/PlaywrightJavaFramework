package tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.io.IOException;
import java.util.HashMap;

import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.assertions.LocatorAssertions;
import com.microsoft.playwright.options.AriaRole;

import pages.AdminEventsPage;
import pages.BookingFormPage;
import pages.DashboardPage;
import pages.EventsPage;
import pages.LoginPage;
import utils.DataProviderUtil;

public class FramworkBuildDataDrivenTest extends TestBase {

  @DataProvider(name = "eventBookingData")
  public Object[][] eventBookingData() throws IOException {
    return DataProviderUtil.getJsonDataToMap("src/test/resources/eventBookingData.json");

  }

  @Test(groups = {
      "framework" }, dataProvider = "eventBookingData", description = "Create Event -Book that event and verify if its booked")
  public void DemoTest(HashMap<String, String> data) {

    // String eventTitle = "Playwright Framwork Test";

    LoginPage loginPage = new LoginPage(page, base_url);
    DashboardPage dashboardPage = loginPage.LogintoApplication();
    dashboardPage.waitforEventsToLoad();

    // Step 1: Create event
    AdminEventsPage adminEventsPage = new AdminEventsPage(page);
    adminEventsPage.goTo();
    adminEventsPage.createEvent(
        // picking the values from json-> DataProviderUtil.java
        data.get("titlePrefix"),
        data.get("description"),
        data.get("city"),
        data.get("venue"),
        data.get("dateTime"),
        data.get("price"),
        data.get("totalSeats"));

    // Step 2: Check and book the created event

    EventsPage eventspage = new EventsPage(page);
    eventspage.goTo();
    Locator targetCard = eventspage.findEventCards(data.get("titlePrefix"));
    int seatsNumBeforeBooking = eventspage.getSteatsCount(targetCard);
    BookingFormPage bookingFormPage = eventspage.proceedToBookingEvent(targetCard);
    bookingFormPage.fillAndConfirm(
        data.get("fullName"),
        data.get("email"),
        data.get("phone"));

    // Confirm booking in My Bookings section
    String bookingRef = page.locator(".booking-ref").innerText();
    page.getByRole(AriaRole.LINK, new Page.GetByRoleOptions().setName("View My Bookings")).click();

    Locator bookingCards = page.locator("#booking-card");
    Locator targetBookingCards = bookingCards.filter(new Locator.FilterOptions().setHasText(bookingRef));
    assertThat(targetBookingCards).isVisible();

    // Verify seat count reduction after booking
    page.locator("#nav-events").click();
    page.waitForTimeout(1000);
    Locator eventCardsAfterBookingLocator = page.getByTestId("event-card");
    Locator targetCardAfterBooking = eventCardsAfterBookingLocator
        .filter(new Locator.FilterOptions().setHasText(data.get("titlePrefix")));
    assertThat(targetCardAfterBooking).isVisible(new LocatorAssertions.IsVisibleOptions().setTimeout(10000));

    String seatsTextAfterBooking = targetCardAfterBooking.getByText("seats").innerText();
    int seatsNumAfterBooking = Integer.parseInt(seatsTextAfterBooking.split(" ")[0]);
    Assert.assertTrue(seatsNumBeforeBooking > seatsNumAfterBooking);
  }

}
