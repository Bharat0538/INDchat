package com.indchat.integration.auth;

import com.indchat.integration.BaseIntegrationTest;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(OrderAnnotation.class)
public class AuthenticationFlowIT extends BaseIntegrationTest {

    private static final String TEST_PHONE = "+919876543210";
    private static final String TEST_PASSWORD = "Password123!";
    private static final String TEST_NAME = "Test User";
    private static String authToken;
    private static String userId;

    @Test
    @Order(1)
    public void testUserRegistration() {
        // Step 1: Submit registration request
        Response registrationResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        TEST_PHONE, TEST_PASSWORD, TEST_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("otpId", notNullValue())
                .extract()
                .response();

        String otpId = registrationResponse.path("otpId");
        assertThat(otpId).isNotEmpty();

        // Step 2: Verify OTP (in test environment, we assume "123456" is the test OTP)
        Response otpVerificationResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", otpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("token", notNullValue())
                .body("userId", notNullValue())
                .extract()
                .response();

        authToken = otpVerificationResponse.path("token");
        userId = otpVerificationResponse.path("userId");

        assertThat(authToken).isNotEmpty();
        assertThat(userId).isNotEmpty();
    }

    @Test
    @Order(2)
    public void testUserLogin() {
        // Login with the registered user
        Response loginResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\"}",
                        TEST_PHONE, TEST_PASSWORD))
                .when()
                .post("/auth/login")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("token", notNullValue())
                .body("userId", equalTo(userId))
                .extract()
                .response();

        String loginToken = loginResponse.path("token");
        assertThat(loginToken).isNotEmpty();
    }

    @Test
    @Order(3)
    public void testAccessProtectedEndpointWithValidToken() {
        // Access a protected endpoint with the valid token
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + authToken)
                .when()
                .get("/users/profile")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("name", equalTo(TEST_NAME))
                .body("phoneNumber", equalTo(TEST_PHONE));
    }

    @Test
    @Order(4)
    public void testAccessProtectedEndpointWithInvalidToken() {
        // Access a protected endpoint with an invalid token
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer invalid-token")
                .when()
                .get("/users/profile")
                .then()
                .statusCode(HttpStatus.UNAUTHORIZED.value());
    }
}
