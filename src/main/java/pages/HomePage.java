package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.Helper;
import utils.PropertiesReader;

import java.time.Duration;

public class HomePage {

    WebDriver driver;
    PropertiesReader propertiesReader = new PropertiesReader();
    Helper helper;


    By cookieAcceptBtn    = By.cssSelector("button[aria-label='Tümünü Kabul Et']");
    By fitAndFormCategoryButton = By.xpath("(//span[normalize-space()='Fit & Form'])[1]");
    By headerLoadedMarker = By.cssSelector("img[alt='Getir'], .header-logo, [data-testid='header-logo'], img[src*='logo']");

    public HomePage(WebDriver driver) {
        this.driver = driver;
        this.helper = new Helper(driver);
    }


    public void goTo() {
        driver.get(propertiesReader.getUrl());
    }


    public boolean isLoaded() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        wait.until(ExpectedConditions.visibilityOfElementLocated(headerLoadedMarker));
        return driver.getCurrentUrl().contains("getir.com");
    }

    public void acceptCookies() {
        driver.findElement(cookieAcceptBtn).click();
    }


    public void closeLocationPopup() {
        By locationPopup = By.cssSelector("button[data-testid='close-button']");
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(3));
        wait.until(ExpectedConditions.elementToBeClickable(locationPopup)).click();
    }

    public CategoryPage goToFitAndForm() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));
        WebElement fitFormButton = wait.until(ExpectedConditions.elementToBeClickable(fitAndFormCategoryButton));
        
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", fitFormButton);
        return new CategoryPage(driver);
    }
}
