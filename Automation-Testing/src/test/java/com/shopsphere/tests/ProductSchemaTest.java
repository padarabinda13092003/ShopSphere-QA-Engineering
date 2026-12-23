package com.shopsphere.tests;

import com.shopsphere.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;

@Feature("JSON Schema Validation")
public class ProductSchemaTest extends BaseTest {

    private static final String PRODUCT_ID =
            "6b2306a3a834fc58f2b7dfb5";

    // Test 1: Validate all products response
    @Test(
            priority = 1,
            description = "Validate all products API response schema"
    )
    @Story("Product Listing Response Structure")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the GET products API response follows the expected JSON structure and data types.")
    public void verifyProductsResponseSchema() {

        given()
        .when()
            .get("/api/products")
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath(
                    "schemas/products-schema.json"
            ));

        System.out.println("Product JSON Schema Validation Passed!");
    }

    // Test 2: Validate individual product response
    @Test(
            priority = 2,
            description = "Validate individual product API response schema"
    )
    @Story("Individual Product Response Structure")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an individual product API response follows the expected JSON structure and data types.")
    public void verifySingleProductResponseSchema() {

        given()
        .when()
            .get("/api/products/" + PRODUCT_ID)
        .then()
            .statusCode(200)
            .body(matchesJsonSchemaInClasspath(
                    "schemas/single-product-schema.json"
            ));

        System.out.println("Single Product Schema Validation Passed!");
    }
}