package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;

public class ProductDetailsPage {

    WebDriver driver;

    public ProductDetailsPage(WebDriver driver) {
        this.driver = driver;
    }

    public boolean isLoaded() {
        try {
            WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));


            wait.until(driver ->
                    ((org.openqa.selenium.JavascriptExecutor) driver)
                            .executeScript("return document.readyState").equals("complete"));


            String currentUrl = driver.getCurrentUrl().toLowerCase();
            boolean urlCheck = currentUrl.contains("urun") ||
                    currentUrl.contains("product") ||
                    currentUrl.contains("market");

            System.out.println("Product details page URL check: " + urlCheck + " (" + currentUrl + ")");


            List<WebElement> priceElements = driver.findElements(By.xpath("//span[contains(text(), '₺')]"));
            boolean priceExists = !priceElements.isEmpty();

            System.out.println("Price elements found: " + priceElements.size());

            return urlCheck && priceExists;

        } catch (Exception e) {
            System.err.println("Page load verification failed: " + e.getMessage());
            return false;
        }
    }

    public BigDecimal getDisplayedPrice() {
        try {
            List<WebElement> priceElements = driver.findElements(By.xpath("//span[contains(text(), '₺')]"));

            System.out.println("Found " + priceElements.size() + " price elements on details page");

            for (int i = 0; i < priceElements.size(); i++) {
                WebElement priceElement = priceElements.get(i);
                String priceText = priceElement.getText().trim();
                System.out.println("Price element " + i + ": " + priceText);
            }

            if (priceElements.isEmpty()) {
                throw new RuntimeException("No price elements found on product details page");
            }

            BigDecimal finalPrice = null;
            String finalPriceText = null;

            if (priceElements.size() >= 2) {

                WebElement lastPriceElement = priceElements.get(priceElements.size() - 1);
                finalPriceText = lastPriceElement.getText().trim();
                finalPrice = PriceUtils.parse(finalPriceText);
                System.out.println("Multiple prices found, using last one (discounted): " + finalPriceText + " -> " + finalPrice);
            } else {

                WebElement onlyPriceElement = priceElements.get(0);
                finalPriceText = onlyPriceElement.getText().trim();
                finalPrice = PriceUtils.parse(finalPriceText);
                System.out.println("Single price found: " + finalPriceText + " -> " + finalPrice);
            }


            if (finalPrice.compareTo(BigDecimal.ZERO) <= 0 || finalPrice.compareTo(new BigDecimal("10000")) > 0) {
                throw new RuntimeException("Price seems unrealistic: " + finalPrice);
            }

            System.out.println("Final selected price from details page: " + finalPriceText + " -> " + finalPrice);
            return finalPrice;

        } catch (Exception e) {
            System.err.println("Error getting price from details page: " + e.getMessage());
            throw new RuntimeException("Could not get price from details page", e);
        }
    }
}