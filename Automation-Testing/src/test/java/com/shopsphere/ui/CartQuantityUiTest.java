package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class CartQuantityUiTest extends BaseUiTest {

    @Test
    public void verifyAddingTwoProductsUpdatesCartCount() {

        driver.get("http://localhost:5173");

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        By productCardLocator =
                By.cssSelector(".product-card");

        List<WebElement> products = wait.until(
                ExpectedConditions.numberOfElementsToBeMoreThan(
                        productCardLocator, 1
                )
        );

        int initialCount = Integer.parseInt(
                driver.findElement(By.cssSelector(".cart-count"))
                        .getText().trim()
        );

        for (int i = 0; i < 2; i++) {

            WebElement productCard = driver.findElements(
                    productCardLocator
            ).get(i);

            new Actions(driver)
                    .moveToElement(productCard)
                    .perform();

            WebElement addButton = wait.until(
                    ExpectedConditions.visibilityOf(
                            productCard.findElement(
                                    By.cssSelector(".quick-add")
                            )
                    )
            );

            addButton.click();

            final int expectedCount = initialCount + i + 1;

            wait.until(driver -> Integer.parseInt(
                    driver.findElement(
                            By.cssSelector(".cart-count")
                    ).getText().trim()
            ) == expectedCount);
        }

        int finalCount = Integer.parseInt(
                driver.findElement(
                        By.cssSelector(".cart-count")
                ).getText().trim()
        );

        System.out.println("Initial cart count: " + initialCount);
        System.out.println("Final cart count: " + finalCount);

        Assert.assertEquals(
                finalCount,
                initialCount + 2,
                "Adding two products should increase cart count by two"
        );
    }
}