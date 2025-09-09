package tests;

import org.testng.Assert;
import org.testng.annotations.Test;
import pages.CategoryPage;
import pages.HomePage;
import pages.ProductDetailsPage;
import testComponents.BaseTest;

import java.math.BigDecimal;

public class FitFormGranolaPriceTest extends BaseTest {

    @Test
    public void priceShouldMatchBetweenListAndDetails() {
        // Home
        HomePage home = new HomePage(driver);
        home.goTo();
        waitDocumentReady();
        Assert.assertTrue(home.isLoaded(), "Ho¬me not loaded");
        home.acceptCookies();

        // Category (Fit&Form)
        CategoryPage category = home.goToFitAndForm();
        category.verifyBasketEmpty();

        // Subcategory (Granola)
        category.openSubcategory("Granola");

        // Pick lowest price product and capture list price
        CategoryPage.ProductCard cheapest = category.getLowestPriceProduct();
        BigDecimal listPrice = cheapest.price;

        // Open details and verify price
        ProductDetailsPage details = category.openDetails(cheapest);
        Assert.assertTrue(details.isLoaded(), "Details page not loaded");

        BigDecimal detailsPrice = details.getDisplayedPrice();
        Assert.assertEquals(detailsPrice, listPrice, "Price mismatch");
    }
}
