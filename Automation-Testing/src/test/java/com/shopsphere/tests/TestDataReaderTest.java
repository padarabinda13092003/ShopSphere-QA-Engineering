package com.shopsphere.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.shopsphere.utils.TestDataReader;
import org.testng.Assert;
import org.testng.annotations.Test;

public class TestDataReaderTest {

    @Test
    public void verifyProductTestDataCanBeRead() {

        JsonNode productData =
                TestDataReader.readJson("products.json");

        JsonNode validProduct =
                productData.get("validProduct");

        Assert.assertNotNull(validProduct);
        Assert.assertEquals(
                TestDataReader.getString(validProduct, "name"),
                "Automation Test Product"
        );

        Assert.assertEquals(
                TestDataReader.getDouble(validProduct, "price"),
                2999.0
        );

        System.out.println("Product JSON data loaded successfully!");
    }

    @Test
    public void verifyAuthenticationTestDataCanBeRead() {

        JsonNode authData =
                TestDataReader.readJson("auth.json");

        JsonNode customer =
                authData.get("validCustomer");

        Assert.assertNotNull(customer);

        Assert.assertEquals(
                TestDataReader.getString(customer, "name"),
                "Automation Customer"
        );

        System.out.println("Authentication JSON data loaded successfully!");
    }
}