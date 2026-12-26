package pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;

public class BookingFormPage {

  Page page;
  public static final String TICKET_COUNT_ID = "#ticket-count";
  public static final String FULL_NAME_LABEL = "Full Name";
  public static final String CUSTOMER_EMAIL_ID = "Email";
  public static final String PHONE_PLACEHOLDER = "#phone";
  public static final String CONFIRM_BTN = ".confirm-booking-btn";

  public BookingFormPage(Page page) {
    this.page = page;
  }

  public void fillAndConfirm(String fullName, String email, String phone) {

    page.getByPlaceholder(FULL_NAME_LABEL).fill(fullName);
    page.getByPlaceholder(CUSTOMER_EMAIL_ID).fill(email);
    page.locator(PHONE_PLACEHOLDER).fill(phone);
    page.locator(CONFIRM_BTN).click();
    // Confirming whether its booked E2E:
    assertThat(page.getByText("Your tickets are reserved.")).isVisible();
  }

}
