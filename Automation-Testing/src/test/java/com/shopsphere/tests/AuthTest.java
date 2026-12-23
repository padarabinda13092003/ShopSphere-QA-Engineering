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

import static io.restassured.RestAssured.given;

@Feature("User Authentication")
public class AuthTest extends BaseTest {

    // Load authentication test data from JSON
    private static final JsonNode AUTH_TEST_DATA =
            TestDataReader.readJson("auth.json");

    private static final JsonNode VALID_CUSTOMER =
            AUTH_TEST_DATA.get("validCustomer");

    private static final JsonNode INVALID_CUSTOMER =
            AUTH_TEST_DATA.get("invalidCustomer");

    private static final String TEST_NAME =
            TestDataReader.getString(VALID_CUSTOMER, "name");

    // Generate a unique email for every execution
    private static final String TEST_EMAIL =
            "automation" + System.currentTimeMillis()
                    + "@shopsphere.com";

    private static final String TEST_PASSWORD =
            TestDataReader.getString(VALID_CUSTOMER, "password");

    private static String authToken;


    // 1. User Registration
    @Test(priority = 1, description = "Register a new customer")
    @Story("User Registration")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that a new customer can successfully register with valid details.")
    public void verifyUserRegistration() {

        Response response = registerCustomer();

        verifyRegistrationResponse(response);

        System.out.println("User Registration Test Passed!");
    }


    @Step("Send registration request for a new customer")
    public Response registerCustomer() {

        String requestBody =
                "{"
                        + "\"name\":\"" + TEST_NAME + "\","
                        + "\"email\":\"" + TEST_EMAIL + "\","
                        + "\"password\":\"" + TEST_PASSWORD + "\""
                        + "}";

        return given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                    .post("/api/auth/register")
                .then()
                    .extract()
                    .response();
    }


    @Step("Verify successful customer registration")
    public void verifyRegistrationResponse(Response response) {

        Assert.assertEquals(response.getStatusCode(), 201);

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                true
        );
    }


    // 2. User Login
    @Test(priority = 2, dependsOnMethods = "verifyUserRegistration",
            description = "Login with valid customer credentials")
    @Story("User Login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify that a registered customer can log in and receive a valid JWT token.")
    public void verifyUserLogin() {

        Response response = loginCustomer(TEST_PASSWORD);

        verifyLoginResponse(response);
        extractAuthenticationToken(response);

        System.out.println("User Login Test Passed!");
    }


    @Step("Send login request with customer credentials")
    public Response loginCustomer(String password) {

        return given()
                .contentType("application/json")
                .body("{"
                        + "\"email\":\"" + TEST_EMAIL + "\","
                        + "\"password\":\"" + password + "\""
                        + "}")
                .when()
                    .post("/api/auth/login")
                .then()
                    .extract()
                    .response();
    }


    @Step("Verify successful login response")
    public void verifyLoginResponse(Response response) {

        Assert.assertEquals(response.getStatusCode(), 200);

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                true
        );
    }


    @Step("Extract JWT authentication token")
    public void extractAuthenticationToken(Response response) {

        authToken = response.jsonPath().getString("token");

        Assert.assertNotNull(
                authToken,
                "JWT token should be generated"
        );
    }


    // 3. Customer Profile
    @Test(priority = 3, dependsOnMethods = "verifyUserLogin",
            description = "Retrieve authenticated customer profile")
    @Story("Protected User Profile")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that an authenticated customer can access their profile and retrieve correct account details.")
    public void verifyUserProfile() {

        Response response = getCustomerProfile();

        verifyCustomerProfile(response);

        System.out.println("User Profile Test Passed!");
    }


    @Step("Send authenticated request to customer profile endpoint")
    public Response getCustomerProfile() {

        return given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                    .get("/api/auth/profile")
                .then()
                    .extract()
                    .response();
    }


    @Step("Verify customer profile information")
    public void verifyCustomerProfile(Response response) {

        Assert.assertEquals(response.getStatusCode(), 200);

        Assert.assertEquals(
                response.jsonPath().getString("user.email"),
                TEST_EMAIL
        );

        Assert.assertEquals(
                response.jsonPath().getString("user.name"),
                TEST_NAME
        );

        Assert.assertEquals(
                response.jsonPath().getString("user.role"),
                "customer"
        );
    }


    // 4. Invalid Login
    @Test(priority = 4, dependsOnMethods = "verifyUserLogin",
            description = "Reject login with an incorrect password")
    @Story("Invalid Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify that the authentication API rejects a login attempt with an incorrect password.")
    public void verifyInvalidLogin() {

        String incorrectPassword =
                TestDataReader.getString(
                        INVALID_CUSTOMER, "password"
                );

        Response response = loginCustomer(incorrectPassword);

        verifyInvalidLoginResponse(response);

        System.out.println("Invalid Login Test Passed!");
    }


    @Step("Verify incorrect password is rejected")
    public void verifyInvalidLoginResponse(Response response) {

        Assert.assertEquals(response.getStatusCode(), 401);

        Assert.assertEquals(
                response.jsonPath().getBoolean("success"),
                false
        );
    }
}
