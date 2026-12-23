package com.shopsphere.base;

import io.restassured.RestAssured;
import org.testng.annotations.BeforeClass;

public class BaseTest {

    protected static final String BASE_URL = "http://localhost:5000";

    @BeforeClass
    public void setup() {

        // Configure the base URL for all API tests
        RestAssured.baseURI = BASE_URL;

        // Set common content type
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        System.out.println("==================================");
        System.out.println("ShopSphere API Automation Started");
        System.out.println("Base URL: " + BASE_URL);
        System.out.println("==================================");
    }
}