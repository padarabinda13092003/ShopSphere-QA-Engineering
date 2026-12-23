package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class ProductListingTest extends BaseUiTest {

    @Test
    public void verifyProductsAreDisplayed() {

        driver.get("http://localhost:5173");

        List<WebElement> products =
                driver.findElements(By.cssSelector(".product-card"));

        System.out.println("Products displayed: " + products.size());

        Assert.assertTrue(
                products.size() > 0,
                "At least one product should be displayed"
        );
    }
}