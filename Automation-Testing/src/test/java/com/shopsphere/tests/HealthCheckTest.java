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
import org.testng.annotations.Test;

import static io.restassured.RestAssured.given;

@Feature("API Health Monitoring")
public class HealthCheckTest extends BaseTest {

    @Test(description = "Verify ShopSphere API health endpoint")
    @Story("API Availability")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify that the ShopSphere backend API is running and returns a successful health response.")
    public void verifyHealthCheckAPI() {

        Response response = sendHealthCheckRequest();

        verifyHttpStatus(response);

        verifyApiSuccess(response);

        verifyResponseMessage(response);

        System.out.println("Health Check API Test Passed!");
    }

    @Step("Send GET request to /api/health")
    public Response sendHealthCheckRequest() {

        return given()
                .when()
                    .get("/api/health")
                .then()
                    .extract()
                    .response();
    }

    @Step("Verify HTTP status code is 200")
    public void verifyHttpStatus(Response response) {

        Assert.assertEquals(response.getStatusCode(), 200);
    }

    @Step("Verify API success status is true")
    public void verifyApiSuccess(Response response) {

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                true
        );
    }

    @Step("Verify health check response message")
    public void verifyResponseMessage(Response response) {

        Assert.assertEquals(
                response.jsonPath().getString("message"),
                "ShopSphere API is running!"
        );
    }
}