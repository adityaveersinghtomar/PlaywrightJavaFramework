package pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;

public class AdminEventsPage {

  Page page;
  private static final String EVENT_TITLE_INPUT = "#event-title-input";
  private static final String DESCRIPTION_TEXTAREA = "#admin-event-form-textarea";
  private static final String CITY_LABEL = "city";
  private static final String VENUE_LABEL = "Venue";
  private static final String DATE_TIME_LABEL = "Event Date & Time";
  private static final String PRICE_LABEL = "Price ($)";
  private static final String TOTAL_SEATS_LABEL = "Total Seats";
  private static final String ADD_EVENT_BTN = "#add-event-btn";
  private static final String SUCCESS_TOAST = "Event Created!";

  public AdminEventsPage(Page page) { // Constructor
    this.page = page;
  }

  public void goTo() { // Method
    page.navigate("https://eventhub.rahulshettyacademy.com/admin/events");

  }

  public void createEvent(String title, String description, String city, String venue, String dateTime, String price,
      String totalSeat) {
    page.locator("#event-title-input").fill(title);
    page.locator("#admin-event-form textarea").fill(description);
    // page.getByLabel("Category").selectOption("Concert");
    page.getByLabel(CITY_LABEL).fill(city);
    page.getByLabel(VENUE_LABEL).fill(venue);
    page.getByLabel(DATE_TIME_LABEL).fill(dateTime);
    page.getByLabel(PRICE_LABEL).fill(price);
    page.getByLabel(TOTAL_SEATS_LABEL).fill(totalSeat);
    page.locator(ADD_EVENT_BTN).click();
    assertThat(page.getByText(SUCCESS_TOAST)).isVisible();

  }

}
