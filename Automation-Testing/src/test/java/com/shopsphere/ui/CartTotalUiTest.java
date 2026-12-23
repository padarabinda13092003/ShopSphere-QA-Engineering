package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class CartTotalUiTest extends BaseUiTest {

    private int extractPrice(String priceText) {
        String digits = priceText.replaceAll("[^0-9]", "");
        return Integer.parseInt(digits);
    }

    @Test
    public void verifyCartTotalCalculation() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        // Step 1: Open ShopSphere
        driver.get("http://localhost:5173");

        // Step 2: Wait for product cards
        wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".product-card")
                )
        );

        List<WebElement> products =
                driver.findElements(By.cssSelector(".product-card"));

        Assert.assertTrue(
                products.size() >= 2,
                "At least two products should be available"
        );

        // Step 3: Read the first product price
        int firstPrice = extractPrice(
                products.get(0)
                        .findElement(By.cssSelector(".price strong"))
                        .getText()
        );

        // Step 4: Add first product to cart
        new Actions(driver)
                .moveToElement(products.get(0))
                .perform();

        products.get(0)
                .findElement(By.cssSelector(".quick-add"))
                .click();

        // Step 5: Read the second product price
        int secondPrice = extractPrice(
                products.get(1)
                        .findElement(By.cssSelector(".price strong"))
                        .getText()
        );

        // Step 6: Add second product to cart
        new Actions(driver)
                .moveToElement(products.get(1))
                .perform();

        products.get(1)
                .findElement(By.cssSelector(".quick-add"))
                .click();

        // Step 7: Verify cart count
        wait.until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector(".cart-count"), "2"
                )
        );

        // Step 8: Calculate expected total
        int expectedTotal = firstPrice + secondPrice;

        // Step 9: Open cart drawer
        WebElement cartButton = driver.findElement(
                By.cssSelector(".cart-button")
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", cartButton
        );

        // Step 10: Read displayed cart total
        WebElement totalElement = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".cart-total")
                )
        );

        int actualTotal = extractPrice(totalElement.getText());

        // Step 11: Verify total calculation
        Assert.assertEquals(
                actualTotal,
                expectedTotal,
                "Cart total should equal the sum of both product prices"
        );
    }
}