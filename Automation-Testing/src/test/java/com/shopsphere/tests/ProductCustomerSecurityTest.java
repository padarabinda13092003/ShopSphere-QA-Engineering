package com.shopsphere.tests;

import com.shopsphere.base.BaseTest;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

public class ProductCustomerSecurityTest extends BaseTest {

    private String customerToken;

    private static final String PRODUCT_ID =
            "6b2306a3a834fc58f2b7dfb5";

    @BeforeClass
    public void loginAsCustomer() {

        String loginBody = """
                {
                    "email": "customer1@shopsphere.com",
                    "password": "ShopSphere@123"
                }
                """;

        Response response =
                given()
                        .header("Content-Type", "application/json")
                        .body(loginBody)
                .when()
                        .post("/api/auth/login");

        Assert.assertEquals(
                response.statusCode(),
                200,
                "Customer login should succeed"
        );

        customerToken = response.jsonPath().getString("token");

        Assert.assertNotNull(
                customerToken,
                "Customer JWT token should not be null"
        );
    }

    @Test(priority = 1)
    public void customerCannotCreateProduct() {

        String productBody = """
                {
                    "name": "Customer Security Test",
                    "description": "Testing customer permissions",
                    "price": 1000,
                    "originalPrice": 1500,
                    "category": "Electronics",
                    "brand": "ShopSphere",
                    "image": "https://example.com/test.jpg",
                    "stock": 10,
                    "rating": 4.5
                }
                """;

        Response response =
                given()
                        .header("Authorization", "Bearer " + customerToken)
                        .header("Content-Type", "application/json")
                        .body(productBody)
                .when()
                        .post("/api/products");

        Assert.assertEquals(
                response.statusCode(),
                403,
                "Customer should not create products"
        );
    }

    @Test(priority = 2)
    public void customerCannotUpdateProduct() {

        Response response =
                given()
                        .header("Authorization", "Bearer " + customerToken)
                        .header("Content-Type", "application/json")
                        .body("{\"price\": 2000}")
                .when()
                        .put("/api/products/" + PRODUCT_ID);

        Assert.assertEquals(
                response.statusCode(),
                403,
                "Customer should not update products"
        );
    }

    @Test(priority = 3)
    public void customerCannotDeleteProduct() {

        Response response =
                given()
                        .header("Authorization", "Bearer " + customerToken)
                .when()
                        .delete("/api/products/" + PRODUCT_ID);

        Assert.assertEquals(
                response.statusCode(),
                403,
                "Customer should not delete products"
        );
    }
}