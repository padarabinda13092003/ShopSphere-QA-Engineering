package com.shopsphere.tests;

import com.shopsphere.base.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class ProductSecurityTest extends BaseTest {

    private static final String PRODUCT_BODY = """
            {
                "name": "Security Automation Test",
                "description": "Testing product authorization",
                "price": 1000,
                "originalPrice": 1500,
                "category": "Electronics",
                "brand": "ShopSphere",
                "image": "https://example.com/test.jpg",
                "stock": 10,
                "rating": 4.5
            }
            """;

    @Test(priority = 1)
    public void customerCannotCreateProduct() {

        Response response =
                given()
                        .header("Content-Type", "application/json")
                        .body(PRODUCT_BODY)
                .when()
                        .post("/api/products");

        Assert.assertEquals(
                response.statusCode(),
                401,
                "Unauthenticated product creation should be rejected"
        );
    }

    @Test(priority = 2)
    public void unauthenticatedUserCannotUpdateProduct() {

        Response response =
                given()
                .when()
                        .put("/api/products/6b2306a3a834fc58f2b7dfb5");

        Assert.assertEquals(
                response.statusCode(),
                401,
                "Unauthenticated product update should be rejected"
        );
    }

    @Test(priority = 3)
    public void unauthenticatedUserCannotDeleteProduct() {

        Response response =
                given()
                .when()
                        .delete("/api/products/6b2306a3a834fc58f2b7dfb5");

        Assert.assertEquals(
                response.statusCode(),
                401,
                "Unauthenticated product deletion should be rejected"
        );
    }
}