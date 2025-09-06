package com.indchat.integration;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.junit.jupiter.api.Order;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

@TestMethodOrder(OrderAnnotation.class)
public class SimpleIntegrationTestIT {

    private static final String API_BASE_URL = "http://localhost:8080";
    private static final String TEST_PHONE = "+919876543299";
    private static final String TEST_PASSWORD = "Password123!";
    private static final String TEST_NAME = "Integration Test User";

    private static String authToken;
    private static String userId;

    @BeforeAll
    static void setup() {
        RestAssured.baseURI = API_BASE_URL;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Order(1)
    public void testApiGatewayHealth() {
        given()
                .when()
                .get("/actuator/health")
                .then()
                .statusCode(anyOf(is(200), is(503))); // 503 is acceptable if services are still starting
    }

    @Test
    @Order(2)
    public void testUserRegistration() {
        // Step 1: Send OTP
        given()
                .contentType("application/json")
                .body(String.format("{\"phoneNumber\":\"%s\"}", TEST_PHONE))
                .when()
                .post("/auth/send-otp")
                .then()
                .statusCode(anyOf(is(200), is(204)));

        // Step 2: Register with OTP (using a mock OTP since we can't receive real SMS)
        Response registrationResponse = given()
                .contentType("application/json")
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"name\":\"%s\",\"otp\":\"123456\"}",
                        TEST_PHONE, TEST_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(anyOf(is(200), is(201)))
                .body("token", notNullValue())
                .body("userId", notNullValue())
                .extract()
                .response();

        authToken = registrationResponse.path("token");
        userId = registrationResponse.path("userId");

        assertNotNull(authToken, "Auth token should not be null");
        assertNotNull(userId, "User ID should not be null");
    }

    @Test
    @Order(3)
    public void testAuthenticatedRequest() {
        if (authToken == null) {
            fail("Auth token is null - previous test may have failed");
        }

        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/auth/me")
                .then()
                .statusCode(200)
                .body("id", equalTo(userId))
                .body("name", equalTo(TEST_NAME));
    }

    @Test
    @Order(4)
    public void testMessageService() {
        if (authToken == null) {
            fail("Auth token is null - cannot test message service");
        }

        // Try to get conversations (should return empty list for new user)
        given()
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/messages/conversations")
                .then()
                .statusCode(200);
    }

    @Test
    @Order(5)
    public void testPresenceService() {
        if (authToken == null) {
            fail("Auth token is null - cannot test presence service");
        }

        // Send heartbeat
        given()
                .contentType("application/json")
                .header("Authorization", "Bearer " + authToken)
                .when()
                .post("/presence/heartbeat")
                .then()
                .statusCode(anyOf(is(200), is(204)));
    }
}
