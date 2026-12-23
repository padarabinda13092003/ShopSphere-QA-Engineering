package com.shopsphere.tests;

import com.fasterxml.jackson.databind.JsonNode;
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

import java.util.List;

import static io.restassured.RestAssured.given;

@Feature("Product API Management")
public class ProductTest extends BaseTest {

    // Load product API test data
    private static final JsonNode PRODUCT_DATA =
            TestDataReader.readJson("products.json").get("productApi");

    private static final String PRODUCT_ID =
            TestDataReader.getString(PRODUCT_DATA, "productId");

    private static final String EXPECTED_PRODUCT_NAME =
            TestDataReader.getString(PRODUCT_DATA, "expectedProductName");

    private static final String SEARCH_KEYWORD =
            TestDataReader.getString(PRODUCT_DATA, "searchKeyword");

    private static final String CATEGORY =
            TestDataReader.getString(PRODUCT_DATA, "category");

    private static final double MINIMUM_PRICE =
            TestDataReader.getDouble(PRODUCT_DATA, "minimumPrice");

    private static final double MAXIMUM_PRICE =
            TestDataReader.getDouble(PRODUCT_DATA, "maximumPrice");

    private static final String SORT_ORDER =
            TestDataReader.getString(PRODUCT_DATA, "sortOrder");

    private static final int PAGE =
            TestDataReader.getInt(PRODUCT_DATA, "page");

    private static final int LIMIT =
            TestDataReader.getInt(PRODUCT_DATA, "limit");

    private static final String INVALID_PRODUCT_ID =
            TestDataReader.getString(PRODUCT_DATA, "invalidProductId");

    private static final String NON_EXISTING_PRODUCT_ID =
            TestDataReader.getString(PRODUCT_DATA, "nonExistingProductId");


    // 1. Get All Products
    @Test(priority = 1, description = "Retrieve all active products")
    @Story("Product Listing")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the product API returns all available active products successfully.")
    public void verifyGetAllProducts() {

        Response response = getAllProducts();

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);
        Assert.assertTrue(response.jsonPath().getInt("count") > 0);

        System.out.println("Get All Products Test Passed!");
    }


    // 2. Get Product By ID
    @Test(priority = 2, description = "Retrieve product using product ID")
    @Story("Product Details")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a valid product ID returns the correct product information.")
    public void verifyGetProductById() {

        Response response = getProductById(PRODUCT_ID);

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), true);

        Assert.assertEquals(
                response.jsonPath().getString("data.name"),
                EXPECTED_PRODUCT_NAME
        );

        System.out.println("Get Product By ID Test Passed!");
    }


    // 3. Search Products
    @Test(priority = 3, description = "Search products by name")
    @Story("Product Search")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that searching for a keyword returns matching product names.")
    public void verifySearchProduct() {

        Response response = searchProducts(SEARCH_KEYWORD);

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertTrue(response.jsonPath().getInt("count") > 0);

        List<String> names = response.jsonPath().getList("data.name");

        Assert.assertTrue(
                names.stream().anyMatch(name ->
                        name.toLowerCase().contains(SEARCH_KEYWORD.toLowerCase()))
        );

        System.out.println("Product Search Test Passed!");
    }


    // 4. Category Filter
    @Test(priority = 4, description = "Filter products by category")
    @Story("Product Category Filtering")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that category filtering returns only products from the requested category.")
    public void verifyCategoryFilter() {

        Response response = filterProductsByCategory(CATEGORY);

        Assert.assertEquals(response.getStatusCode(), 200);

        List<String> categories =
                response.jsonPath().getList("data.category");

        Assert.assertTrue(categories.size() > 0);

        for (String category : categories) {
            Assert.assertEquals(category, CATEGORY);
        }

        System.out.println("Category Filter Test Passed!");
    }


    // 5. Price Filter
    @Test(priority = 5, description = "Filter products by price range")
    @Story("Product Price Filtering")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that filtered products fall within the configured price range.")
    public void verifyPriceFilter() {

        Response response =
                filterProductsByPrice(MINIMUM_PRICE, MAXIMUM_PRICE);

        Assert.assertEquals(response.getStatusCode(), 200);

        List<Number> prices = response.jsonPath().getList("data.price");

        Assert.assertTrue(prices.size() > 0);

        for (Number price : prices) {
            Assert.assertTrue(price.doubleValue() >= MINIMUM_PRICE);
            Assert.assertTrue(price.doubleValue() <= MAXIMUM_PRICE);
        }

        System.out.println("Price Filter Test Passed!");
    }


    // 6. Price Sorting
    @Test(priority = 6, description = "Sort products by ascending price")
    @Story("Product Sorting")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that products are arranged from lowest to highest price.")
    public void verifyPriceSortingAscending() {

        Response response = sortProductsByPriceAscending();

        Assert.assertEquals(response.getStatusCode(), 200);

        List<Number> prices = response.jsonPath().getList("data.price");

        Assert.assertTrue(prices.size() > 1);

        for (int i = 0; i < prices.size() - 1; i++) {
            Assert.assertTrue(
                    prices.get(i).doubleValue()
                            <= prices.get(i + 1).doubleValue(),
                    "Products are not sorted by ascending price"
            );
        }

        System.out.println("Price Sorting Test Passed!");
    }


    // 7. Pagination
    @Test(priority = 7, description = "Verify product pagination")
    @Story("Product Pagination")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that pagination returns the requested page and product limit.")
    public void verifyPagination() {

        Response response = getPaginatedProducts(PAGE, LIMIT);

        Assert.assertEquals(response.getStatusCode(), 200);
        Assert.assertEquals(response.jsonPath().getInt("currentPage"), PAGE);
        Assert.assertEquals(response.jsonPath().getInt("count"), LIMIT);

        System.out.println("Pagination Test Passed!");
    }


    // 8. Invalid Product ID
    @Test(priority = 8, description = "Reject invalid product ID")
    @Story("Product Input Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the API returns HTTP 400 when the product ID has an invalid format.")
    public void verifyInvalidProductId() {

        Response response = getProductById(INVALID_PRODUCT_ID);

        Assert.assertEquals(response.getStatusCode(), 400);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        Assert.assertEquals(
                response.jsonPath().getString("message"),
                "Invalid product ID"
        );

        System.out.println("Invalid Product ID Test Passed!");
    }


    // 9. Non-existing Product
    @Test(priority = 9, description = "Handle nonexistent product ID")
    @Story("Product Input Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that the API returns HTTP 404 when a valid-format product ID does not exist.")
    public void verifyNonExistingProduct() {

        Response response = getProductById(NON_EXISTING_PRODUCT_ID);

        Assert.assertEquals(response.getStatusCode(), 404);
        Assert.assertEquals(response.jsonPath().getBoolean("success"), false);

        Assert.assertEquals(
                response.jsonPath().getString("message"),
                "Product not found"
        );

        System.out.println("Non-Existing Product Test Passed!");
    }


    // Reusable API methods

    @Step("Retrieve all products")
    public Response getAllProducts() {

        return given()
                .when()
                    .get("/api/products")
                .then()
                    .extract()
                    .response();
    }


    @Step("Retrieve product using ID: {productId}")
    public Response getProductById(String productId) {

        return given()
                .when()
                    .get("/api/products/" + productId)
                .then()
                    .extract()
                    .response();
    }


    @Step("Search products using keyword: {keyword}")
    public Response searchProducts(String keyword) {

        return given()
                .queryParam("search", keyword)
                .when()
                    .get("/api/products")
                .then()
                    .extract()
                    .response();
    }


    @Step("Filter products by category: {category}")
    public Response filterProductsByCategory(String category) {

        return given()
                .queryParam("category", category)
                .when()
                    .get("/api/products")
                .then()
                    .extract()
                    .response();
    }


    @Step("Filter products between price {minPrice} and {maxPrice}")
    public Response filterProductsByPrice(
            double minPrice, double maxPrice) {

        return given()
                .queryParam("minPrice", minPrice)
                .queryParam("maxPrice", maxPrice)
                .when()
                    .get("/api/products")
                .then()
                    .extract()
                    .response();
    }


    @Step("Sort products by ascending price")
    public Response sortProductsByPriceAscending() {

        return given()
                .queryParam("sort", SORT_ORDER)
                .when()
                    .get("/api/products")
                .then()
                    .extract()
                    .response();
    }


    @Step("Retrieve products on page {page} with limit {limit}")
    public Response getPaginatedProducts(int page, int limit) {

        return given()
                .queryParam("page", page)
                .queryParam("limit", limit)
                .when()
                    .get("/api/products")
                .then()
                    .extract()
                    .response();
    }
}
