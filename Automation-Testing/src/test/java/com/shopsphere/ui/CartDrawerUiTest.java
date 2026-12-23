package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;

public class CartDrawerUiTest extends BaseUiTest {

    @Test
    public void verifyCartDrawerOpensAndCloses() {

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        // Step 1: Open ShopSphere homepage
        driver.get("http://localhost:5173");

        // Step 2: Find and click cart button
        WebElement cartButton = wait.until(
                ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".cart-button")
                )
        );

        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", cartButton
        );

        // Step 3: Verify cart drawer is visible
        WebElement cartDrawer = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector(".cart-drawer")
                )
        );

        Assert.assertTrue(
                cartDrawer.isDisplayed(),
                "Cart drawer should open when the cart button is clicked"
        );

        // Step 4: Find close button
        WebElement closeButton = wait.until(
                ExpectedConditions.elementToBeClickable(
                        By.cssSelector(".cart-close")
                )
        );

        // Step 5: Close cart drawer
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].click();", closeButton
        );

        // Step 6: Verify drawer is closed
        wait.until(
                ExpectedConditions.invisibilityOfElementLocated(
                        By.cssSelector(".cart-drawer")
                )
        );

        Assert.assertTrue(
                driver.findElements(
                        By.cssSelector(".cart-drawer")
                ).isEmpty(),
                "Cart drawer should disappear after clicking close"
        );
    }
}