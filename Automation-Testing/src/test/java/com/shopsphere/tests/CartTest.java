package com.shopsphere.tests;

import com.shopsphere.base.BaseTest;
import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

@Feature("Shopping Cart Management")
public class CartTest extends BaseTest {

    private static final String TEST_EMAIL =
            "cartautomation" + System.currentTimeMillis() + "@shopsphere.com";

    private static final String TEST_PASSWORD =
            "ShopSphere@123";

    private static final String PRODUCT_ID =
            "6b2306a3a834fc58f2b7dfb5";

    private static String authToken;

    @BeforeClass
    public void authenticateCustomer() {

        Response registerResponse = registerTestCustomer();

        Assert.assertEquals(
                registerResponse.getStatusCode(),
                201,
                "Test customer registration failed"
        );

        Response loginResponse = loginTestCustomer();

        Assert.assertEquals(loginResponse.getStatusCode(), 200);

        authToken = loginResponse.jsonPath().getString("token");

        Assert.assertNotNull(authToken);

        System.out.println("Cart Test Customer Authenticated!");
    }

    @Step("Register a new customer for cart testing")
    public Response registerTestCustomer() {

        return given()
                .contentType("application/json")
                .body("{"
                        + "\"name\":\"Cart Automation Customer\","
                        + "\"email\":\"" + TEST_EMAIL + "\","
                        + "\"password\":\"" + TEST_PASSWORD + "\""
                        + "}")
                .when()
                    .post("/api/auth/register")
                .then()
                    .extract()
                    .response();
    }

    @Step("Authenticate cart test customer")
    public Response loginTestCustomer() {

        return given()
                .contentType("application/json")
                .body("{"
                        + "\"email\":\"" + TEST_EMAIL + "\","
                        + "\"password\":\"" + TEST_PASSWORD + "\""
                        + "}")
                .when()
                    .post("/api/auth/login")
                .then()
                    .extract()
                    .response();
    }

    // Test 1: Get empty cart
    @Test(priority = 1, description = "Retrieve an empty shopping cart")
    @Story("View Shopping Cart")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that a newly registered customer receives an empty cart.")
    public void verifyGetEmptyCart() {

        Response response = getCustomerCart();

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);
        Assert.assertEquals(response.jsonPath().getInt("data.totalItems"), 0);

        System.out.println("Get Empty Cart Test Passed!");
    }

    // Test 2: Add product to cart
    @Test(priority = 2, description = "Add a product to shopping cart")
    @Story("Add Products to Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an authenticated customer can add a valid product with a valid quantity.")
    public void verifyAddProductToCart() {

        Response response = addProductToCart(2);

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);

        Assert.assertEquals(
                response.jsonPath().getString("message"),
                "Product added to cart successfully"
        );

        System.out.println("Add Product to Cart Test Passed!");
    }

    // Test 3: Verify cart contents
    @Test(priority = 3, dependsOnMethods = "verifyAddProductToCart",
            description = "Verify shopping cart contents")
    @Story("View Shopping Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the cart contains the correct product and quantity after adding an item.")
    public void verifyCartContents() {

        Response response = getCustomerCart();

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("data.totalItems"), 2);

        Assert.assertEquals(
                response.jsonPath().getString("data.cart.items[0].product.name"),
                "Premium Digital Camera"
        );

        System.out.println("Cart Contents Test Passed!");
    }

    // Test 4: Update product quantity
    @Test(priority = 4, dependsOnMethods = "verifyAddProductToCart",
            description = "Update quantity of a cart product")
    @Story("Update Cart Quantity")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a customer can update the quantity of an existing cart product.")
    public void verifyUpdateCartQuantity() {

        Response response = updateCartQuantity(3);

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);

        Assert.assertEquals(
                response.jsonPath().getString("message"),
                "Cart quantity updated successfully"
        );

        System.out.println("Update Cart Quantity Test Passed!");
    }

    // Test 5: Reject zero quantity
    @Test(priority = 5, description = "Reject zero product quantity")
    @Story("Cart Input Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that the cart API rejects a product quantity of zero.")
    public void verifyZeroQuantityRejection() {

        Response response = addProductToCart(0);

        Assert.assertEquals(response.getStatusCode(), 400);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        System.out.println("Zero Quantity Validation Test Passed!");
    }

    // Test 6: Reject insufficient stock
    @Test(priority = 6, description = "Reject quantity exceeding available stock")
    @Story("Cart Stock Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the cart API rejects a quantity exceeding the available product stock.")
    public void verifyInsufficientStockRejection() {

        Response response = addProductToCart(100);

        Assert.assertEquals(response.getStatusCode(), 400);

        System.out.println("Insufficient Stock Test Passed!");
    }

    // Test 7: Remove product from cart
    @Test(priority = 7, dependsOnMethods = "verifyAddProductToCart",
            description = "Remove a product from shopping cart")
    @Story("Remove Products from Cart")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a customer can successfully remove an existing product from their cart.")
    public void verifyRemoveProductFromCart() {

        Response response = removeProductFromCart();

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);

        System.out.println("Remove Product from Cart Test Passed!");
    }

    // Test 8: Reject unauthenticated access
    @Test(priority = 8, description = "Reject unauthorized cart access")
    @Story("Cart Security")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify that unauthenticated users cannot access protected cart endpoints.")
    public void verifyUnauthorizedCartAccess() {

        Response response =
                given()
                .when()
                    .get("/api/cart")
                .then()
                    .extract()
                    .response();

        Assert.assertEquals(response.getStatusCode(), 401);

        System.out.println("Unauthorized Cart Access Test Passed!");
    }

    // Reusable cart GET request
    @Step("Retrieve authenticated customer's shopping cart")
    public Response getCustomerCart() {

        return given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                    .get("/api/cart")
                .then()
                    .extract()
                    .response();
    }

    // Reusable add-to-cart request
    @Step("Add product to cart with quantity {quantity}")
    public Response addProductToCart(int quantity) {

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

    // Reusable update-cart request
    @Step("Update cart product quantity to {quantity}")
    public Response updateCartQuantity(int quantity) {

        return given()
                .header("Authorization", "Bearer " + authToken)
                .contentType("application/json")
                .body("{\"quantity\":" + quantity + "}")
                .when()
                    .put("/api/cart/update/" + PRODUCT_ID)
                .then()
                    .extract()
                    .response();
    }

    // Reusable remove-from-cart request
    @Step("Remove product from shopping cart")
    public Response removeProductFromCart() {

        return given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                    .delete("/api/cart/remove/" + PRODUCT_ID)
                .then()
                    .extract()
                    .response();
    }
}