package com.indchat.integration.media;

import com.indchat.integration.BaseIntegrationTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(OrderAnnotation.class)
public class MediaSharingFlowIT extends BaseIntegrationTest {

    private static final String SENDER_PHONE = "+919876543216";
    private static final String SENDER_PASSWORD = "Password123!";
    private static final String SENDER_NAME = "Media Sender";

    private static final String RECEIVER_PHONE = "+919876543217";
    private static final String RECEIVER_PASSWORD = "Password123!";
    private static final String RECEIVER_NAME = "Media Receiver";

    private static String senderToken;
    private static String receiverToken;
    private static String senderId;
    private static String receiverId;
    private static String conversationId;
    private static String imageUploadId;
    private static String documentUploadId;
    private static Path testImagePath;
    private static Path testDocumentPath;

    @BeforeAll
    public void setupUsersAndTestFiles() throws IOException {
        // Register users (same as in MessageFlowIT)
        Response senderRegistration = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        SENDER_PHONE, SENDER_PASSWORD, SENDER_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String senderOtpId = senderRegistration.path("otpId");

        Response senderVerification = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", senderOtpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        senderToken = senderVerification.path("token");
        senderId = senderVerification.path("userId");

        // Register receiver
        Response receiverRegistration = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        RECEIVER_PHONE, RECEIVER_PASSWORD, RECEIVER_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String receiverOtpId = receiverRegistration.path("otpId");

        Response receiverVerification = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", receiverOtpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        receiverToken = receiverVerification.path("token");
        receiverId = receiverVerification.path("userId");

        // Create a conversation
        Response conversationResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + senderToken)
                .body(String.format("{\"participantIds\":[\"%s\"]}", receiverId))
                .when()
                .post("/messages/conversations")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .response();

        conversationId = conversationResponse.path("id");

        // Create test files
        testImagePath = Files.createTempFile("test-image", ".jpg");
        Files.write(testImagePath, "This is test image data".getBytes());

        testDocumentPath = Files.createTempFile("test-document", ".pdf");
        Files.write(testDocumentPath, "This is test document data".getBytes());
    }

    @Test
    @Order(1)
    public void testUploadImage() {
        // Upload test image to media service
        Response uploadResponse = given()
                .header("Authorization", "Bearer " + senderToken)
                .multiPart("file", testImagePath.toFile())
                .multiPart("type", "IMAGE")
                .when()
                .post("/media/upload")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("id", notNullValue())
                .body("url", notNullValue())
                .body("type", equalTo("IMAGE"))
                .extract()
                .response();

        imageUploadId = uploadResponse.path("id");
        String imageUrl = uploadResponse.path("url");

        assertThat(imageUploadId).isNotEmpty();
        assertThat(imageUrl).isNotEmpty();
    }

    @Test
    @Order(2)
    public void testSendImageMessage() {
        // Send a message with the uploaded image
        Response messageResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + senderToken)
                .body(String.format(
                        "{\"conversationId\":\"%s\",\"mediaId\":\"%s\",\"type\":\"IMAGE\"}",
                        conversationId, imageUploadId))
                .when()
                .post("/messages")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("id", notNullValue())
                .body("senderId", equalTo(senderId))
                .body("type", equalTo("IMAGE"))
                .body("mediaId", equalTo(imageUploadId))
                .extract()
                .response();

        String messageId = messageResponse.path("id");
        assertThat(messageId).isNotEmpty();
    }

    @Test
    @Order(3)
    public void testReceiverDownloadsImage() {
        // Receiver gets messages with the image
        Response messagesResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + receiverToken)
                .when()
                .get("/messages/conversations/" + conversationId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("messages", hasSize(greaterThan(0)))
                .extract()
                .response();

        // Get the image message
        String mediaId = messagesResponse.path("messages[-1].mediaId");

        // Download the image
        Response downloadResponse = given()
                .header("Authorization", "Bearer " + receiverToken)
                .when()
                .get("/media/download/" + mediaId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        byte[] downloadedData = downloadResponse.asByteArray();
        assertThat(downloadedData).isNotEmpty();
    }

    @Test
    @Order(4)
    public void testUploadDocument() {
        // Upload test document
        Response uploadResponse = given()
                .header("Authorization", "Bearer " + senderToken)
                .multiPart("file", testDocumentPath.toFile())
                .multiPart("type", "DOCUMENT")
                .when()
                .post("/media/upload")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("id", notNullValue())
                .body("url", notNullValue())
                .body("type", equalTo("DOCUMENT"))
                .extract()
                .response();

        documentUploadId = uploadResponse.path("id");
        String documentUrl = uploadResponse.path("url");

        assertThat(documentUploadId).isNotEmpty();
        assertThat(documentUrl).isNotEmpty();
    }

    @Test
    @Order(5)
    public void testSendDocumentMessage() {
        // Send a message with the uploaded document
        Response messageResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + senderToken)
                .body(String.format(
                        "{\"conversationId\":\"%s\",\"mediaId\":\"%s\",\"type\":\"DOCUMENT\"}",
                        conversationId, documentUploadId))
                .when()
                .post("/messages")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("id", notNullValue())
                .body("senderId", equalTo(senderId))
                .body("type", equalTo("DOCUMENT"))
                .body("mediaId", equalTo(documentUploadId))
                .extract()
                .response();

        String messageId = messageResponse.path("id");
        assertThat(messageId).isNotEmpty();
    }

    @Test
    @Order(6)
    public void testReceiverDownloadsDocument() {
        // Receiver gets messages with the document
        Response messagesResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + receiverToken)
                .when()
                .get("/messages/conversations/" + conversationId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        // Get the document message
        String mediaId = messagesResponse.path("messages[-1].mediaId");

        // Download the document
        Response downloadResponse = given()
                .header("Authorization", "Bearer " + receiverToken)
                .when()
                .get("/media/download/" + mediaId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        byte[] downloadedData = downloadResponse.asByteArray();
        assertThat(downloadedData).isNotEmpty();
    }
}
