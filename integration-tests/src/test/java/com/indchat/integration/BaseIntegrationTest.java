package com.indchat.integration;

import io.restassured.RestAssured;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.beans.factory.annotation.Value;

@SpringBootTest(classes = IntegrationTestApplication.class, webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("integration-test")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class BaseIntegrationTest {

    @Value("${api.gateway.base-url:http://localhost:8080}")
    protected String apiGatewayUrl;

    @BeforeAll
    static void beforeAll() {
        // Common setup for all tests
        System.setProperty("spring.profiles.active", "integration-test");
    }

    @BeforeEach
    void setUp() {
        RestAssured.baseURI = apiGatewayUrl;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    protected String getAuthToken(String phoneNumber, String password) {
        // Helper method for authentication
        String requestBody = String.format("{\"phoneNumber\":\"%s\",\"password\":\"%s\"}", phoneNumber, password);

        return RestAssured.given()
                .contentType("application/json")
                .body(requestBody)
                .when()
                .post("/auth/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    protected String registerUser(String phoneNumber, String password, String name) {
        // Helper method to register a new user for testing
        // Step 1: Send registration request
        String registrationBody = String.format(
                "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                phoneNumber, password, name);

        String otpId = RestAssured.given()
                .contentType("application/json")
                .body(registrationBody)
                .when()
                .post("/auth/register")
                .then()
                .statusCode(200)
                .extract()
                .path("otpId");

        // Step 2: Verify OTP (in test environment, we use "123456" as a fixed test OTP)
        String verifyBody = String.format(
                "{\"otpId\":\"%s\",\"otp\":\"123456\"}",
                otpId);

        return RestAssured.given()
                .contentType("application/json")
                .body(verifyBody)
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
}
