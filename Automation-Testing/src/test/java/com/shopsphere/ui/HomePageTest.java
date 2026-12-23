package com.shopsphere.ui;

import org.testng.Assert;
import org.testng.annotations.Test;

public class HomePageTest extends BaseUiTest {

    @Test
    public void verifyHomePageLoads() {

        String actualTitle = driver.getTitle();

        System.out.println("Page Title: " + actualTitle);

        Assert.assertFalse(
                actualTitle.isEmpty(),
                "Homepage title should not be empty"
        );

        Assert.assertTrue(
                driver.getCurrentUrl().contains("localhost:5173"),
                "ShopSphere homepage should open successfully"
        );
    }
}