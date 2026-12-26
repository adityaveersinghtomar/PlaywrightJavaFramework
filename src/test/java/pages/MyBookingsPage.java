package pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class MyBookingsPage {

  private final Page page;

  public MyBookingsPage(Page page) {
    this.page = page;
  }

  public void waitForBookingsToLoad() {
    assertThat(page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("My Bookings"))).isVisible();
  }

  public Locator firstBookingCard() {
    Locator firstBooking = page.getByTestId("booking-card").first();
    assertThat(firstBooking).isVisible();
    return firstBooking;
  }

  public BookingDetailsPage viewDetails(Locator bookingCard) {
    bookingCard.getByRole(AriaRole.LINK,
        new Locator.GetByRoleOptions().setName("View Details")).click();
    return new BookingDetailsPage(page);
  }

  public void assertBookingIsAbsent(String bookingReference) {
    Locator matchingBookings = page.getByTestId("booking-card")
        .filter(new Locator.FilterOptions().setHasText(bookingReference));
    assertThat(matchingBookings).not().isVisible();
  }
}
