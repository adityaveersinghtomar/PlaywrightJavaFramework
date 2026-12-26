package pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class DashboardPage {

  Page page;

  public DashboardPage(Page page) // Constructor
  {

    this.page = page;
  }

  public void waitforEventsToLoad() {
    assertThat(page.getByRole(AriaRole.LINK,
        new Page.GetByRoleOptions().setName("Browse Events →"))).isVisible();
  }

  public MyBookingsPage goToMyBookings() {
    page.getByTestId("nav-bookings").click();
    MyBookingsPage myBookingsPage = new MyBookingsPage(page);
    myBookingsPage.waitForBookingsToLoad();
    return myBookingsPage;
  }

}
