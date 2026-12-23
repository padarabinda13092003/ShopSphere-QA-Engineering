package com.shopsphere.ui;

import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.Select;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.testng.Assert;
import org.testng.annotations.Test;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ProductSortingTest extends BaseUiTest {

    @Test(priority = 1)
    public void verifyPriceLowToHighSorting() {

        driver.get("http://localhost:5173");

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement sortingDropdown = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("select[aria-label='Sort products']")
                )
        );

        Select sort = new Select(sortingDropdown);
        sort.selectByValue("low");

        wait.until(driver ->
                driver.findElements(
                        By.cssSelector(".product-card .price strong")
                ).size() > 0
        );

        List<Double> actualPrices = getProductPrices();

        List<Double> expectedPrices =
                new ArrayList<>(actualPrices);

        Collections.sort(expectedPrices);

        System.out.println("Low to high prices: " + actualPrices);

        Assert.assertEquals(
                actualPrices,
                expectedPrices,
                "Products should be sorted from lowest to highest price"
        );
    }

    @Test(priority = 2)
    public void verifyPriceHighToLowSorting() {

        driver.get("http://localhost:5173");

        WebDriverWait wait =
                new WebDriverWait(driver, Duration.ofSeconds(15));

        WebElement sortingDropdown = wait.until(
                ExpectedConditions.visibilityOfElementLocated(
                        By.cssSelector("select[aria-label='Sort products']")
                )
        );

        Select sort = new Select(sortingDropdown);
        sort.selectByValue("high");

        wait.until(driver ->
                driver.findElements(
                        By.cssSelector(".product-card .price strong")
                ).size() > 0
        );

        List<Double> actualPrices = getProductPrices();

        List<Double> expectedPrices =
                new ArrayList<>(actualPrices);

        expectedPrices.sort(Collections.reverseOrder());

        System.out.println("High to low prices: " + actualPrices);

        Assert.assertEquals(
                actualPrices,
                expectedPrices,
                "Products should be sorted from highest to lowest price"
        );
    }

    private List<Double> getProductPrices() {

        List<WebElement> priceElements =
                driver.findElements(
                        By.cssSelector(".product-card .price strong")
                );

        List<Double> prices = new ArrayList<>();

        for (WebElement element : priceElements) {

            String numericPrice =
                    element.getText().replaceAll("[^0-9.]", "");

            prices.add(Double.parseDouble(numericPrice));
        }

        return prices;
    }
}
