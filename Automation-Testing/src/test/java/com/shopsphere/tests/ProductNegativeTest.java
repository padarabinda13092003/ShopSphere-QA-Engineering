package com.shopsphere.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.shopsphere.base.BaseTest;
import com.shopsphere.utils.TestDataReader;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import io.restassured.response.Response;

import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

@Feature("Product Negative API Testing")
public class ProductNegativeTest extends BaseTest {

    private static final JsonNode TEST_DATA =
            TestDataReader.readJson("negative-test-data.json")
                    .get("productValidation");

    // 1. Negative Product Price
    @Test(priority = 1)
    @Story("Negative Price Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the API rejects a product with a negative price.")
    public void verifyNegativePrice() {

        JsonNode product = TEST_DATA.get("negativePrice");

        Response response = createProduct(product);

        Assert.assertEquals(response.getStatusCode(), 400);

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                false
        );

        System.out.println("Negative Price API Test Passed!");
    }

    // 2. Zero Stock Boundary
    @Test(priority = 2)
    @Story("Zero Stock Boundary Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that the API accepts a product with zero stock.")
    public void verifyZeroStock() {

        JsonNode product = TEST_DATA.get("zeroStock");

        Response response = createProduct(product);

        Assert.assertEquals(response.getStatusCode(), 201);

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                true
        );

        System.out.println("Zero Stock Boundary API Test Passed!");

        // Clean up the created test product
        String productId =
                response.jsonPath().getString("data._id");

        deleteTestProduct(productId);
    }

    // 3. Invalid Rating
    @Test(priority = 3)
    @Story("Invalid Rating Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the API rejects a product rating above 5.")
    public void verifyInvalidRating() {

        JsonNode product = TEST_DATA.get("invalidRating");

        Response response = createProduct(product);

        Assert.assertEquals(response.getStatusCode(), 400);

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                false
        );

        System.out.println("Invalid Rating API Test Passed!");
    }

    // Reusable product creation request
    private Response createProduct(JsonNode product) {

        return given()
                .contentType("application/json")
                .body(product.toString())
                .when()
                    .post("/api/products")
                .then()
                    .extract()
                    .response();
    }

    // Reusable cleanup request
    private void deleteTestProduct(String productId) {

        if (productId != null) {

            given()
                .when()
                    .delete("/api/products/" + productId)
                .then()
                    .statusCode(200);
        }
    }
}