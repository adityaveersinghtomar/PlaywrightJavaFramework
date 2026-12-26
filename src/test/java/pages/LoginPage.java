package pages;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Page;
import com.microsoft.playwright.options.AriaRole;

public class LoginPage {

  Page page;
  String base_url;
  private static final String email_placeholder = "you@email.com";
  private static final String password_label = "Password";

  public LoginPage(Page page, String base_url) { // Constructor
    this.page = page;
    this.base_url = base_url;

  }

  public DashboardPage LogintoApplication() {
    return logIntoApplication("aditya123@gmail.com", "Aditya@123");
  }

  public DashboardPage logIntoApplication(String email, String password) {
    page.navigate(base_url);
    System.out.println(page.title());
    assertThat(page).hasTitle("EventHub — Discover & Book Events");

    page.getByPlaceholder(email_placeholder).fill(email);
    page.getByLabel(password_label).fill(password);
    page.getByRole(AriaRole.BUTTON, new Page.GetByRoleOptions().setName("Sign In")).click();

    DashboardPage dashboardPage = new DashboardPage(page);
    return dashboardPage;
  }

}
