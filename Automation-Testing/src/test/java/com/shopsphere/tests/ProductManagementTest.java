package com.shopsphere.tests;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.shopsphere.base.BaseTest;
import com.shopsphere.utils.TestDataReader;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;
import io.qameta.allure.Step;

import io.restassured.response.Response;

import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

@Feature("Product CRUD Operations")
public class ProductManagementTest extends BaseTest {

    private static String productId;

    // Load product test data from external JSON file
    private static final JsonNode PRODUCT_TEST_DATA =
            TestDataReader.readJson("products.json");

    private static final JsonNode VALID_PRODUCT =
            PRODUCT_TEST_DATA.get("validProduct");

    // Generate a unique product name for every execution
    private static final String PRODUCT_NAME =
            TestDataReader.getString(VALID_PRODUCT, "name")
                    + " " + System.currentTimeMillis();

    // Convert JSON data into request body
    private static final String PRODUCT_BODY =
            ((ObjectNode) VALID_PRODUCT.deepCopy())
                    .put("name", PRODUCT_NAME)
                    .toString();


    // 1. Create Product
    @Test(priority = 1, description = "Create a new product")
    @Story("Create Product")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a valid product can be created successfully and a product ID is generated.")
    public void verifyCreateProduct() {

        Response response = createProduct(PRODUCT_BODY);

        Assert.assertEquals(response.getStatusCode(), 201);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);

        productId = response.jsonPath().getString("data._id");

        Assert.assertNotNull(productId);

        System.out.println("Create Product Test Passed!");
    }


    // 2. Missing Required Fields
    @Test(priority = 2, description = "Reject product with missing required fields")
    @Story("Product Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that product creation fails when required fields are missing.")
    public void verifyRejectProductWithMissingFields() {

        Response response = createProduct("{}");

        Assert.assertEquals(response.getStatusCode(), 400);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        System.out.println("Missing Required Fields Test Passed!");
    }


    // 3. Negative Price
    @Test(priority = 3, description = "Reject product with negative price")
    @Story("Product Price Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the product API rejects a negative product price.")
    public void verifyRejectNegativeProductPrice() {

        JsonNode invalidProduct =
                PRODUCT_TEST_DATA.get("invalidProduct");

        Response response = createProduct(invalidProduct.toString());

        Assert.assertEquals(response.getStatusCode(), 400);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        System.out.println("Negative Product Price Test Passed!");
    }


    // 4. Invalid Category
    @Test(priority = 4, description = "Reject product with invalid category")
    @Story("Product Category Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that the product API rejects categories outside the permitted category list.")
    public void verifyRejectInvalidCategory() {

        JsonNode invalidProduct =
                PRODUCT_TEST_DATA.get("invalidCategoryProduct");

        Response response = createProduct(invalidProduct.toString());

        Assert.assertEquals(response.getStatusCode(), 400);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        System.out.println("Invalid Category Test Passed!");
    }


    // 5. Update Product
    @Test(priority = 5, dependsOnMethods = "verifyCreateProduct",
            description = "Update an existing product")
    @Story("Update Product")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing product can be updated with valid product details.")
    public void verifyUpdateProduct() {

        String updateBody =
                "{"
                        + "\"name\":\"" + PRODUCT_NAME + " Updated\","
                        + "\"price\":25999,"
                        + "\"stock\":15"
                        + "}";

        Response response = updateProduct(updateBody);

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);
        Assert.assertEquals(response.jsonPath().getInt("data.price"), 25999);

        System.out.println("Update Product Test Passed!");
    }


    // 6. Invalid Product Update
    @Test(priority = 6, dependsOnMethods = "verifyUpdateProduct",
            description = "Reject invalid product update")
    @Story("Product Update Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the API rejects an update containing a negative product price.")
    public void verifyRejectInvalidProductUpdate() {

        String invalidUpdate = "{\"price\":-1000}";

        Response response = updateProduct(invalidUpdate);

        Assert.assertEquals(response.getStatusCode(), 400);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        System.out.println("Invalid Product Update Test Passed!");
    }


    // 7. Update Non-existing Product
    @Test(priority = 7, description = "Update a nonexistent product")
    @Story("Product Not Found")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that updating a nonexistent product returns HTTP 404.")
    public void verifyUpdateNonExistingProduct() {

        Response response =
                given()
                    .contentType("application/json")
                    .body("{\"price\":1000}")
                .when()
                    .put("/api/products/507f1f77bcf86cd799439011")
                .then()
                    .extract()
                    .response();

        Assert.assertEquals(response.getStatusCode(), 404);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        System.out.println("Update Non-Existing Product Test Passed!");
    }


    // 8. Delete Product
    @Test(priority = 8, dependsOnMethods = "verifyRejectInvalidProductUpdate",
            description = "Delete the created product")
    @Story("Delete Product")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an existing test product can be deleted successfully.")
    public void verifyDeleteProduct() {

        Response response = deleteProduct();

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);

        System.out.println("Delete Product Test Passed!");
    }


    // 9. Delete Already Deleted Product
    @Test(priority = 9, dependsOnMethods = "verifyDeleteProduct",
            description = "Reject deletion of an already deleted product")
    @Story("Product Deletion Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that attempting to delete an already deleted product returns HTTP 404.")
    public void verifyDeleteAlreadyDeletedProduct() {

        Response response = deleteProduct();

        Assert.assertEquals(response.getStatusCode(), 404);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        System.out.println("Delete Already Deleted Product Test Passed!");
    }


    // Reusable create request
    @Step("Send product creation request")
    public Response createProduct(String requestBody) {

        return given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                    .post("/api/products")
                .then()
                    .extract()
                    .response();
    }


    // Reusable update request
    @Step("Update product with ID: {productId}")
    public Response updateProduct(String requestBody) {

        return given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                    .put("/api/products/" + productId)
                .then()
                    .extract()
                    .response();
    }


    // Reusable delete request
    @Step("Delete product with ID: {productId}")
    public Response deleteProduct() {

        return given()
                .when()
                    .delete("/api/products/" + productId)
                .then()
                    .extract()
                    .response();
    }
}
