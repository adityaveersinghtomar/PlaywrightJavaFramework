package pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;

public class EventsPage {

  Page page;

  public EventsPage(Page page) {
    this.page = page;

  }

  public void goTo() {
    page.locator("#nav-events").click();

  }

  public Locator waitforEventsToLoad() {
    Locator eventCards = page.getByTestId("event-card"); // Loc 1, Loc2, Loc3
    assertThat(eventCards.first()).isVisible();
    return eventCards;
  }

  public Locator findEventCards(String titleCard) {
    Locator eventCards = waitforEventsToLoad();
    Locator targetCards = eventCards.filter(new Locator.FilterOptions().setHasText(titleCard));
    assertThat(targetCards).isVisible();
    return targetCards;

  }

  public int getSteatsCount(Locator targetCard) {
    // assertThat(targetCard).isVisible();
    // Locator targetCard = findEventCards(titleCards);
    String seatsText = targetCard.getByText("seats").innerText();
    System.out.println(seatsText);
    int seatsNumBeforeBooking = Integer.parseInt(seatsText.split(" ")[0]);
    return seatsNumBeforeBooking;
  }

  public BookingFormPage proceedToBookingEvent(Locator targetCard) {
    // Locator targetCard = findEventCards(titleCard);
    targetCard.getByTestId("book-now-btn").click();
    return new BookingFormPage(page);

  }

}
