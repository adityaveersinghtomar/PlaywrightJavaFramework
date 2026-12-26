package tests;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Properties;

import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.Tracing;

public class TestBase {

  Playwright playwright;
  Browser browser;
  Page page;
  BrowserContext context;
  String base_url;

  @BeforeMethod(alwaysRun = true)
  public void setup() throws IOException {
    Properties prop = new Properties();
    FileInputStream fis = new FileInputStream("src/test/resources/config.properties");
    prop.load(fis);
    String browserName = System.getProperty("browser") != null ? System.getProperty("browser")
        : prop.getProperty("browser"); // Java ternaory operator

    String envName = System.getProperty("env") != null ? System.getProperty("env")
        : prop.getProperty("env");

    // To run: mvn test -P Smoke -Dbrowser=chrome -Denv=qa
    // -Dbrowser=chrome/firefox or etc. It will override it what ever browser we
    // have given in config.properties
    // -Denv=qa: it will provide the environment to select

    // String browserName = prop.getProperty("browser");
    playwright = Playwright.create();

    if ("firefox".equals(browserName)) {
      browser = playwright.firefox().launch();
    } else if ("safari".equals(browserName)) {
      browser = playwright.webkit().launch();
    } else {
      browser = playwright.chromium().launch(new BrowserType.LaunchOptions().setHeadless(false));
    }

    context = browser.newContext();
    context.tracing().start(new Tracing.StartOptions()
        .setScreenshots(true)
        .setSnapshots(true)
        .setSources(true));
    page = context.newPage();
    page.setDefaultTimeout(5000); // For actions
    base_url = prop.getProperty(envName + ".base_url");
    page.navigate(base_url);
  }

  @AfterMethod(alwaysRun = true)
  public void tearDown() {
    context.tracing().stop(new Tracing.StopOptions()
        .setPath(Paths.get("trace.zip")));
    browser.close();
    playwright.close();
  }

}
