package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.util.List;

public class ProductSearchTest extends BaseUiTest {

    @Test
    public void verifyProductSearch() {

        driver.get("http://localhost:5173");

        WebElement searchBox = driver.findElement(
                By.cssSelector("input[placeholder='Search products...']")
        );

        searchBox.sendKeys("Camera");

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException(e);
        }

        List<WebElement> products =
                driver.findElements(By.cssSelector(".product-card"));

        System.out.println("Search results: " + products.size());

        Assert.assertTrue(
                products.size() > 0,
                "Searching for Camera should display matching products"
        );

        for (WebElement product : products) {
            System.out.println(product.getText());
        }
    }
}