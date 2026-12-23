package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class CartUiTest extends BaseUiTest {

    @Test
    public void verifyProductCanBeAddedToCart() {

        driver.get("http://localhost:5173");

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        By productCardLocator =
                By.cssSelector(".product-card");

        WebElement productCard = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        productCardLocator
                )
        );

        WebElement cartCountElement = driver.findElement(
                By.cssSelector(".cart-count")
        );

        int initialCount = Integer.parseInt(
                cartCountElement.getText().trim()
        );

        // Hover over the product card
        Actions actions = new Actions(driver);
        actions.moveToElement(productCard).perform();

        // Wait until Add to Cart becomes visible
        WebElement addButton = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".quick-add")
                )
        );

        // Click Add to Cart
        wait.until(
                ExpectedConditions.elementToBeClickable(addButton)
        );

        addButton.click();

        // Wait for cart count to increase
        wait.until(driver -> {

            String count = driver.findElement(
                    By.cssSelector(".cart-count")
            ).getText().trim();

            return Integer.parseInt(count) > initialCount;
        });

        int updatedCount = Integer.parseInt(
                driver.findElement(
                        By.cssSelector(".cart-count")
                ).getText().trim()
        );

        System.out.println("Initial cart count: " + initialCount);
        System.out.println("Updated cart count: " + updatedCount);

        Assert.assertTrue(
                updatedCount > initialCount,
                "Cart count should increase after adding a product"
        );
    }
}