package com.shopsphere.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.shopsphere.utils.TestDataReader;
import org.testng.Assert;
import org.testng.annotations.Test;

public class NegativeTestDataTest {

    @Test
    public void verifyNegativePriceTestData() {

        JsonNode data = TestDataReader.readJson(
                "negative-test-data.json"
        );

        JsonNode product = data.get("productValidation")
                .get("negativePrice");

        Assert.assertNotNull(product);
        Assert.assertEquals(
                TestDataReader.getDouble(product, "price"),
                -500.0
        );

        System.out.println("Negative Price Test Data Loaded!");
    }

    @Test
    public void verifyZeroStockTestData() {

        JsonNode data = TestDataReader.readJson(
                "negative-test-data.json"
        );

        JsonNode product = data.get("productValidation")
                .get("zeroStock");

        Assert.assertNotNull(product);
        Assert.assertEquals(
                TestDataReader.getInt(product, "stock"),
                0
        );

        System.out.println("Zero Stock Test Data Loaded!");
    }

    @Test
    public void verifyInvalidRatingTestData() {

        JsonNode data = TestDataReader.readJson(
                "negative-test-data.json"
        );

        JsonNode product = data.get("productValidation")
                .get("invalidRating");

        Assert.assertNotNull(product);
        Assert.assertEquals(
                TestDataReader.getDouble(product, "rating"),
                6.0
        );

        System.out.println("Invalid Rating Test Data Loaded!");
    }
}