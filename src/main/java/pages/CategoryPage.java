package pages;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import utils.PriceUtils;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class CategoryPage {

    WebDriver driver;

    public CategoryPage(WebDriver driver) {
        this.driver = driver;
    }

    public void openSubcategory(String subcat) {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(15));

        By subcategoryLink = By.xpath("//a[contains(., '" + subcat + "')]");
        WebElement granolaLink = wait.until(ExpectedConditions.elementToBeClickable(subcategoryLink));

        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", granolaLink);

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Granola section'ına scroll edildi");
    }

    public void verifyBasketEmpty() {
        try {
            System.out.println("Sepet kontrolü başlatılıyor...");
            List<WebElement> emptyBasketElements = driver.findElements(By.cssSelector("[data-testid='empty']"));

            if (!emptyBasketElements.isEmpty()) {
                System.out.println("✓ Sepet kontrolü: Sepet boş");
                return;
            }

            List<WebElement> basketProducts = driver.findElements(By.cssSelector("[data-testid='header-basket']"));

            if (!basketProducts.isEmpty()) {
                throw new RuntimeException("Sepet boş değil - " + basketProducts.size() + " ürün bulundu, test devam edemez");
            }

            System.out.println("✓ Sepet kontrolü: Sepet boş");

        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("Sepet kontrol edilemedi", e);
        }
    }

    public ProductCard getLowestPriceProduct() {
        List<WebElement> allCards = driver.findElements(By.cssSelector("article.sc-c016d6c1-0.euLQar"));
        System.out.println("Sayfada toplam " + allCards.size() + " ürün kartı var");

        List<WebElement> granolaCards = new ArrayList<>();

        for (WebElement card : allCards) {
            try {
                List<WebElement> linkElements = card.findElements(By.cssSelector("a.style__Link-sc-__sc-1gkqffg-0.kIYNhX"));
                if (linkElements.isEmpty()) continue;

                String href = linkElements.get(0).getAttribute("href");
                if (href == null) continue;

                if (href.toLowerCase().contains("granola")) {
                    granolaCards.add(card);
                }
            } catch (Exception e) {
                continue;
            }
        }


        if (granolaCards.isEmpty()) {
            throw new NoSuchElementException("Granola ürünü bulunamadı");
        }

        ProductCard bestProduct = null;

        for (WebElement card : granolaCards) {
            List<WebElement> priceElements = card.findElements(
                    By.cssSelector("span.sc-c016d6c1-6.jmELbE")
            );

            List<WebElement> nameElements = card.findElements(
                    By.cssSelector("span.sc-c016d6c1-4.cESESG")
            );

            List<WebElement> linkElements = card.findElements(
                    By.cssSelector("a.style__Link-sc-__sc-1gkqffg-0.kIYNhX")
            );

            if (priceElements.isEmpty() || nameElements.isEmpty() || linkElements.isEmpty()) {
                continue;
            }

            WebElement priceElement = priceElements.get(priceElements.size() - 1);
            String priceText = priceElement.getText().trim();

            String name = nameElements.get(0).getText().trim();
            WebElement link = linkElements.get(0);
            String href = link.getAttribute("href");

            if (priceText.isEmpty() || name.isEmpty() || href == null) continue;

            BigDecimal price = PriceUtils.parse(priceText);

            ProductCard product = new ProductCard(card, name, price, link);
            if (bestProduct == null || product.price.compareTo(bestProduct.price) < 0) {
                bestProduct = product;
            }
        }

        if (bestProduct == null) {
            throw new NoSuchElementException("Granola section'ında geçerli ürün bulunamadı");
        }

        System.out.println("En ucuz Granola ürünü: " + bestProduct.name + " - " + bestProduct.price);
        return bestProduct;
    }

    public ProductDetailsPage openDetails(ProductCard product) {
        String productUrl = product.link.getAttribute("href");
        System.out.println("Ürün URL'sine gidiliyor: " + productUrl);
        driver.get(productUrl);
        return new ProductDetailsPage(driver);
    }

    public static class ProductCard {
        public WebElement root, link;
        public String name;
        public BigDecimal price;

        public ProductCard(WebElement root, String name, BigDecimal price, WebElement link) {
            this.root = root;
            this.name = name;
            this.price = price;
            this.link = link;
        }
    }
}