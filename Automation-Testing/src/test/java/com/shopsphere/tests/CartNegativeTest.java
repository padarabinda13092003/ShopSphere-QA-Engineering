package com.shopsphere.tests;

import com.shopsphere.base.BaseTest;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import io.restassured.response.Response;

import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

@Feature("Shopping Cart Negative Testing")
public class CartNegativeTest extends BaseTest {

    private static final String PRODUCT_ID =
            "6b2306a3a834fc58f2b7dfb5";

    private static final String PASSWORD =
            "ShopSphere@123";

    private String authToken;

    @BeforeClass
    public void setupCustomer() {

        String email = "cartnegative"
                + System.currentTimeMillis()
                + "@shopsphere.com";

        Response registration = given()
                .contentType("application/json")
                .body("{"
                        + "\"name\":\"Cart Negative Tester\","
                        + "\"email\":\"" + email + "\","
                        + "\"password\":\"" + PASSWORD + "\""
                        + "}")
                .when()
                    .post("/api/auth/register")
                .then()
                    .extract()
                    .response();

        Assert.assertEquals(registration.getStatusCode(), 201);

        Response login = given()
                .contentType("application/json")
                .body("{"
                        + "\"email\":\"" + email + "\","
                        + "\"password\":\"" + PASSWORD + "\""
                        + "}")
                .when()
                    .post("/api/auth/login")
                .then()
                    .extract()
                    .response();

        Assert.assertEquals(login.getStatusCode(), 200);

        authToken = login.jsonPath().getString("token");

        Assert.assertNotNull(authToken);

        System.out.println("Cart Negative Test Customer Authenticated!");
    }

    // 1. Negative Quantity
    @Test(priority = 1)
    @Story("Negative Quantity Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that adding a product with negative quantity is rejected.")
    public void verifyNegativeQuantity() {

        Response response = addProduct(-5);

        Assert.assertEquals(response.getStatusCode(), 400);

        System.out.println("Negative Quantity Test Passed!");
    }

    // 2. Zero Quantity
    @Test(priority = 2)
    @Story("Zero Quantity Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that adding a product with zero quantity is rejected.")
    public void verifyZeroQuantity() {

        Response response = addProduct(0);

        Assert.assertEquals(response.getStatusCode(), 400);

        System.out.println("Zero Quantity Test Passed!");
    }

    // 3. Quantity Exceeding Stock
    @Test(priority = 3)
    @Story("Cart Stock Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the API rejects a quantity greater than available stock.")
    public void verifyQuantityExceedingStock() {

        Response response = addProduct(10000);

        Assert.assertEquals(response.getStatusCode(), 400);

        System.out.println("Excessive Quantity Test Passed!");
    }

    // 4. Invalid Cart Update Quantity
    @Test(priority = 4)
    @Story("Cart Update Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that updating a cart item with zero quantity is rejected.")
    public void verifyInvalidCartUpdate() {

        Response addResponse = addProduct(1);

        Assert.assertEquals(addResponse.getStatusCode(), 200);

        Response updateResponse = given()
                .header("Authorization", "Bearer " + authToken)
                .contentType("application/json")
                .body("{\"quantity\":0}")
                .when()
                    .put("/api/cart/update/" + PRODUCT_ID)
                .then()
                    .extract()
                    .response();

        Assert.assertEquals(updateResponse.getStatusCode(), 400);

        System.out.println("Invalid Cart Update Test Passed!");
    }

    // 5. Unauthorized Cart Access
    @Test(priority = 5)
    @Story("Cart Security Validation")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify that unauthenticated users cannot access the shopping cart.")
    public void verifyUnauthorizedCartAccess() {

        Response response = given()
                .when()
                    .get("/api/cart")
                .then()
                    .extract()
                    .response();

        Assert.assertEquals(response.getStatusCode(), 401);

        System.out.println("Unauthorized Cart Access Test Passed!");
    }

    // Reusable add-to-cart request
    private Response addProduct(int quantity) {

        return given()
                .header("Authorization", "Bearer " + authToken)
                .contentType("application/json")
                .body("{"
                        + "\"productId\":\"" + PRODUCT_ID + "\","
                        + "\"quantity\":" + quantity
                        + "}")
                .when()
                    .post("/api/cart/add")
                .then()
                    .extract()
                    .response();
    }
}