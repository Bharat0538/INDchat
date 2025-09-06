package com.indchat.integration.message;

import com.indchat.integration.BaseIntegrationTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(OrderAnnotation.class)
public class MessageFlowIT extends BaseIntegrationTest {

    private static final String SENDER_PHONE = "+919876543210";
    private static final String SENDER_PASSWORD = "Password123!";
    private static final String SENDER_NAME = "Sender User";

    private static final String RECEIVER_PHONE = "+919876543211";
    private static final String RECEIVER_PASSWORD = "Password123!";
    private static final String RECEIVER_NAME = "Receiver User";

    private static String senderToken;
    private static String receiverToken;
    private static String senderId;
    private static String receiverId;
    private static String conversationId;

    @BeforeAll
    public void setupUsers() {
        // Register and get tokens for both test users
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
    }

    @Test
    @Order(1)
    public void testCreateConversation() {
        // Sender creates a conversation with receiver
        Response conversationResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + senderToken)
                .body(String.format("{\"participantIds\":[\"%s\"]}", receiverId))
                .when()
                .post("/messages/conversations")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("id", notNullValue())
                .body("participants", hasSize(2))
                .extract()
                .response();

        conversationId = conversationResponse.path("id");
        assertThat(conversationId).isNotEmpty();

        // Verify participants include both sender and receiver
        List<Map<String, Object>> participants = conversationResponse.path("participants");
        assertThat(participants).hasSize(2);
        assertThat(participants).extracting("id").containsExactlyInAnyOrder(senderId, receiverId);
    }

    @Test
    @Order(2)
    public void testSendTextMessage() {
        // Sender sends a text message to the conversation
        String messageContent = "Hello, this is a test message!";

        Response messageResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + senderToken)
                .body(String.format(
                        "{\"conversationId\":\"%s\",\"content\":\"%s\",\"type\":\"TEXT\"}",
                        conversationId, messageContent))
                .when()
                .post("/messages")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("id", notNullValue())
                .body("senderId", equalTo(senderId))
                .body("content", equalTo(messageContent))
                .body("type", equalTo("TEXT"))
                .body("status", equalTo("SENT"))
                .extract()
                .response();

        String messageId = messageResponse.path("id");
        assertThat(messageId).isNotEmpty();
    }

    @Test
    @Order(3)
    public void testReceiverGetsMessages() {
        // Receiver gets messages from the conversation
        Response messagesResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + receiverToken)
                .when()
                .get("/messages/conversations/" + conversationId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("messages", not(empty()))
                .extract()
                .response();

        List<Map<String, Object>> messages = messagesResponse.path("messages");
        assertThat(messages).isNotEmpty();

        // Verify the message content
        Map<String, Object> lastMessage = messages.get(messages.size() - 1);
        assertThat(lastMessage.get("senderId")).isEqualTo(senderId);
        assertThat(lastMessage.get("content")).isEqualTo("Hello, this is a test message!");
    }

    @Test
    @Order(4)
    public void testMarkMessageAsRead() {
        // Get message ID
        Response messagesResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + receiverToken)
                .when()
                .get("/messages/conversations/" + conversationId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        List<Map<String, Object>> messages = messagesResponse.path("messages");
        String messageId = (String) messages.get(messages.size() - 1).get("id");

        // Receiver marks message as read
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + receiverToken)
                .body(String.format(
                        "{\"messageId\":\"%s\",\"conversationId\":\"%s\"}",
                        messageId, conversationId))
                .when()
                .post("/messages/read")
                .then()
                .statusCode(HttpStatus.OK.value());

        // Verify message is marked as read
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + senderToken)
                .when()
                .get("/messages/" + messageId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("status", equalTo("READ"));
    }

    @Test
    @Order(5)
    public void testReceiverReplies() {
        // Receiver sends a reply
        String replyContent = "Thanks for your message!";

        Response replyResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + receiverToken)
                .body(String.format(
                        "{\"conversationId\":\"%s\",\"content\":\"%s\",\"type\":\"TEXT\"}",
                        conversationId, replyContent))
                .when()
                .post("/messages")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("content", equalTo(replyContent))
                .body("senderId", equalTo(receiverId))
                .extract()
                .response();

        String replyId = replyResponse.path("id");
        assertThat(replyId).isNotEmpty();

        // Sender sees the reply
        Response conversationResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + senderToken)
                .when()
                .get("/messages/conversations/" + conversationId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        List<Map<String, Object>> messages = conversationResponse.path("messages");
        Map<String, Object> lastMessage = messages.get(messages.size() - 1);

        assertThat(lastMessage.get("content")).isEqualTo(replyContent);
        assertThat(lastMessage.get("senderId")).isEqualTo(receiverId);
    }
}
