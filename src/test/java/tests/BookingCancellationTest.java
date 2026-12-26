package tests;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.regex.Pattern;

import org.testng.SkipException;
import org.testng.annotations.Test;

import com.microsoft.playwright.Locator;

import pages.BookingDetailsPage;
import pages.DashboardPage;
import pages.LoginPage;
import pages.MyBookingsPage;

public class BookingCancellationTest extends TestBase {

  @Test(groups = { "destructive" }, description = "Cancel the explicitly selected first booking and verify its removal")
  public void cancelFirstBookingAndVerifyRemoval() {
    if (!Boolean.getBoolean("confirmBookingCancellation")) {
      throw new SkipException(
          "Cancellation is destructive. Re-run with -DconfirmBookingCancellation=true and an explicit -DbookingRef.");
    }

    String bookingReference = System.getProperty("bookingRef");
    if (bookingReference == null || bookingReference.isBlank()) {
      throw new IllegalArgumentException("Set -DbookingRef to the reference of the first booking you intend to cancel.");
    }

    LoginPage loginPage = new LoginPage(page, base_url);
    DashboardPage dashboardPage = loginPage.logIntoApplication(
        requiredEnvironmentVariable("EVENTHUB_USERNAME"),
        requiredEnvironmentVariable("EVENTHUB_PASSWORD"));
    dashboardPage.waitforEventsToLoad();

    MyBookingsPage myBookingsPage = dashboardPage.goToMyBookings();
    Locator firstBooking = myBookingsPage.firstBookingCard();
    assertThat(firstBooking).containsText(bookingReference);

    BookingDetailsPage bookingDetailsPage = myBookingsPage.viewDetails(firstBooking);
    bookingDetailsPage.assertLoaded(bookingReference);
    bookingDetailsPage.cancelBooking();

    assertThat(page).hasURL(Pattern.compile(".*/bookings$"));
    assertThat(page.getByText("Booking cancelled successfully")).isVisible();
    myBookingsPage.assertBookingIsAbsent(bookingReference);
  }

  private String requiredEnvironmentVariable(String name) {
    String value = System.getenv(name);
    if (value == null || value.isBlank()) {
      throw new IllegalArgumentException("Set the " + name + " environment variable before running this test.");
    }
    return value;
  }
}
