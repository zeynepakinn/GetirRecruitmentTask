package testComponents;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import utils.PropertiesReader;

import java.time.Duration;

public abstract class BaseTest {

    protected WebDriver driver;
    protected WebDriverWait wait;
    protected PropertiesReader cfg = new PropertiesReader();

    @BeforeMethod
    public void setUp() {
        String browser = System.getProperty("browser", "chrome");
        boolean headless = Boolean.parseBoolean(System.getProperty("headless", "false"));
        driver = DriverFactory.create(browser, headless);
        wait = new WebDriverWait(driver, Duration.ofSeconds(15));
    }

    protected void waitDocumentReady() {
        new WebDriverWait(driver, Duration.ofSeconds(20)).until(
                d -> ((JavascriptExecutor) d).executeScript("return document.readyState").equals("complete"));
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown() {
        if (driver != null) driver.quit();
    }
}
