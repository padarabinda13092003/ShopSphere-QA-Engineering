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

@Feature("Authentication Negative Testing")
public class AuthNegativeTest extends BaseTest {

    private static final JsonNode TEST_DATA =
            TestDataReader.readJson("auth.json")
                    .get("authenticationNegative");

    private static final String BASE_EMAIL =
            "automation" + System.currentTimeMillis()
                    + "@shopsphere.com";

    // 1. Incorrect Password
    @Test(priority = 1)
    @Story("Invalid Password")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that login fails with an incorrect password.")
    public void verifyWrongPassword() {

        Response response = login(
                BASE_EMAIL,
                TestDataReader.getString(TEST_DATA, "wrongPassword")
        );

        Assert.assertEquals(response.getStatusCode(), 401);

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                false
        );

        System.out.println("Wrong Password Test Passed!");
    }

    // 2. Empty Email
    @Test(priority = 2)
    @Story("Empty Email Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that login rejects an empty email address.")
    public void verifyEmptyEmail() {

        Response response = login(
                TestDataReader.getString(TEST_DATA, "emptyEmail"),
                "ShopSphere@123"
        );

        Assert.assertEquals(response.getStatusCode(), 400);

        System.out.println("Empty Email Test Passed!");
    }

    // 3. Empty Password
    @Test(priority = 3)
    @Story("Empty Password Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that login rejects an empty password.")
    public void verifyEmptyPassword() {

        Response response = login(
                BASE_EMAIL,
                TestDataReader.getString(TEST_DATA, "emptyPassword")
        );

        Assert.assertEquals(response.getStatusCode(), 400);

        System.out.println("Empty Password Test Passed!");
    }

    // 4. Invalid Email Format
    @Test(priority = 4)
    @Story("Email Format Validation")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify that login rejects an invalid email format.")
    public void verifyInvalidEmailFormat() {

        Response response = login(
                TestDataReader.getString(TEST_DATA, "invalidEmail"),
                "ShopSphere@123"
        );

        Assert.assertEquals(response.getStatusCode(), 401);

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                false
        );

        System.out.println("Invalid Email Format Test Passed!");
    }

    // 5. Missing Email
    @Test(priority = 5)
    @Story("Missing Email Validation")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that login rejects a request without an email field.")
    public void verifyMissingEmail() {

        Response response =
                given()
                    .contentType("application/json")
                    .body("{\"password\":\"ShopSphere@123\"}")
                .when()
                    .post("/api/auth/login")
                .then()
                    .extract()
                    .response();

        Assert.assertEquals(response.getStatusCode(), 400);

        System.out.println("Missing Email Test Passed!");
    }

    // Reusable login request
    private Response login(String email, String password) {

        return given()
                .contentType("application/json")
                .body("{"
                        + "\"email\":\"" + email + "\","
                        + "\"password\":\"" + password + "\""
                        + "}")
                .when()
                    .post("/api/auth/login")
                .then()
                    .extract()
                    .response();
    }
}