package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class CartRemovalUiTest extends BaseUiTest {

    @Test
    public void verifyProductCanBeRemovedFromCart() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        // Step 1: Open homepage
        driver.get("http://localhost:5173");

        // Step 2: Wait for product card
        WebElement productCard = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".product-card")
                )
        );

        // Step 3: Hover over product card
        new Actions(driver)
                .moveToElement(productCard)
                .perform();

        // Step 4: Click Add to Cart
        WebElement addButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        productCard.findElement(
                                By.cssSelector(".quick-add")
                        )
                )
        );

        addButton.click();

        // Step 5: Verify cart count is 1
        wait.until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector(".cart-count"), "1"
                )
        );

        // Step 6: Find cart button
        WebElement cartButton = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".cart-button")
                )
        );

        // Step 7: Open cart using JavaScript click
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", cartButton
        );

        // Step 8: Wait for cart drawer remove button
        WebElement removeButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".cart-remove")
                )
        );

        // Step 9: Remove product
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", removeButton
        );

        // Step 10: Verify cart count becomes zero
        wait.until(
                ExpectedConditions.textToBePresentInElementLocated(
                        By.cssSelector(".cart-count"), "0"
                )
        );

        String actualCartCount = driver.findElement(
                By.cssSelector(".cart-count")
        ).getText().trim();

        Assert.assertEquals(
                actualCartCount,
                "0",
                "Cart count should become zero after removing the product"
        );
    }
}