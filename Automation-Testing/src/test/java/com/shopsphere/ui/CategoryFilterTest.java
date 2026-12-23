package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.List;

public class CategoryFilterTest extends BaseUiTest {

    @Test
    public void verifyElectronicsCategoryFilter() {

        driver.get("http://localhost:5173");

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(10));

        By electronicsLocator = By.xpath(
                "//button[contains(@class,'category-chip') and normalize-space()='Electronics']"
        );

        WebElement electronicsButton =
                wait.until(ExpectedConditions.presenceOfElementLocated(
                        electronicsLocator
                ));

        // Scroll button into the visible area
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block: 'center'});",
                electronicsButton
        );

        wait.until(ExpectedConditions.elementToBeClickable(
                electronicsLocator
        ));

        electronicsButton.click();

        // Verify category becomes active
        WebElement activeButton =
                wait.until(ExpectedConditions.presenceOfElementLocated(
                        By.cssSelector(".category-chip.active")
                ));

        Assert.assertEquals(
                activeButton.getText().trim(),
                "Electronics",
                "Electronics category should become active"
        );

        // Verify products are displayed
        List<WebElement> products =
                driver.findElements(By.cssSelector(".product-card"));

        System.out.println(
                "Electronics products displayed: " + products.size()
        );

        Assert.assertTrue(
                products.size() > 0,
                "Electronics category should display products"
        );
    }
}