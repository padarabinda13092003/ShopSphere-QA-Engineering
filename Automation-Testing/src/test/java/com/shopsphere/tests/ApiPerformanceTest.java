package com.shopsphere.tests;

import com.shopsphere.base.BaseTest;

import io.qameta.allure.Description;
import io.qameta.allure.Feature;
import io.qameta.allure.Severity;
import io.qameta.allure.SeverityLevel;
import io.qameta.allure.Story;

import io.restassured.response.Response;

import org.testng.Assert;
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

@Feature("API Performance Testing")
public class ApiPerformanceTest extends BaseTest {

    private static final long RESPONSE_TIME_LIMIT = 2000;

    // 1. Health API Response Time
    @Test(priority = 1)
    @Story("Health API Performance")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the health API responds within two seconds.")
    public void verifyHealthApiResponseTime() {

        Response response = given()
                .when()
                    .get("/api/health")
                .then()
                    .extract()
                    .response();

        long responseTime = response.getTime();

        Assert.assertEquals(response.getStatusCode(), 200);

        Assert.assertTrue(
                responseTime < RESPONSE_TIME_LIMIT,
                "Health API response time exceeded 2000 ms. Actual: "
                        + responseTime + " ms"
        );

        System.out.println(
                "Health API Response Time: " + responseTime + " ms"
        );
    }

    // 2. Product Listing Response Time
    @Test(priority = 2)
    @Story("Product Listing Performance")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the product listing API responds within two seconds.")
    public void verifyProductListingResponseTime() {

        Response response = given()
                .when()
                    .get("/api/products")
                .then()
                    .extract()
                    .response();

        long responseTime = response.getTime();

        Assert.assertEquals(response.getStatusCode(), 200);

        Assert.assertTrue(
                responseTime < RESPONSE_TIME_LIMIT,
                "Product API response time exceeded 2000 ms. Actual: "
                        + responseTime + " ms"
        );

        System.out.println(
                "Product Listing Response Time: " + responseTime + " ms"
        );
    }

    // 3. Product Search Response Time
    @Test(priority = 3)
    @Story("Product Search Performance")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that the product search API responds within two seconds.")
    public void verifyProductSearchResponseTime() {

        Response response = given()
                .queryParam("search", "Camera")
                .when()
                    .get("/api/products")
                .then()
                    .extract()
                    .response();

        long responseTime = response.getTime();

        Assert.assertEquals(response.getStatusCode(), 200);

        Assert.assertTrue(
                responseTime < RESPONSE_TIME_LIMIT,
                "Product search response time exceeded 2000 ms. Actual: "
                        + responseTime + " ms"
        );

        System.out.println(
                "Product Search Response Time: " + responseTime + " ms"
        );
    }
}