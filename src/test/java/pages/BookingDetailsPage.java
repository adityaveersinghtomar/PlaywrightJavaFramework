package pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import java.util.regex.Pattern;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class BookingDetailsPage {

  private final Page page;

  public BookingDetailsPage(Page page) {
    this.page = page;
  }

  public void assertLoaded(String bookingReference) {
    assertThat(page).hasURL(Pattern.compile(".*/bookings/\\d+$"));
    assertThat(page.getByRole(AriaRole.HEADING,
        new Page.GetByRoleOptions().setName("Event Details"))).isVisible();
    assertThat(page.getByText(bookingReference).first()).isVisible();
  }

  public void cancelBooking() {
    page.getByRole(AriaRole.BUTTON,
        new Page.GetByRoleOptions().setName("Cancel Booking")).click();

    Locator confirmationDialog = page.getByRole(AriaRole.DIALOG,
        new Page.GetByRoleOptions().setName("Cancel this booking?"));
    assertThat(confirmationDialog).isVisible();
    assertThat(confirmationDialog).containsText("This cannot be undone.");
    confirmationDialog.getByTestId("confirm-dialog-yes").click();
  }
}
