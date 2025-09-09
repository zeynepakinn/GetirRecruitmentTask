package utils;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

public class Helper {
    WebDriver driver;

    public Helper(WebDriver driver) {
        this.driver = driver;
    }

    public void clearAndSendKeys(WebElement el, String text) {
        el.clear();
        el.sendKeys(text);
    }
}
