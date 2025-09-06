package com.indchat.integration.presence;

import com.indchat.integration.BaseIntegrationTest;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.MethodOrderer.OrderAnnotation;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.stomp.StompFrameHandler;
import org.springframework.messaging.simp.stomp.StompHeaders;
import org.springframework.messaging.simp.stomp.StompSession;
import org.springframework.messaging.simp.stomp.StompSessionHandlerAdapter;
import org.springframework.web.socket.client.standard.StandardWebSocketClient;
import org.springframework.web.socket.messaging.WebSocketStompClient;
import org.springframework.web.socket.sockjs.client.SockJsClient;
import org.springframework.web.socket.sockjs.client.Transport;
import org.springframework.web.socket.sockjs.client.WebSocketTransport;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;

@TestMethodOrder(OrderAnnotation.class)
public class PresenceAndRealtimeIT extends BaseIntegrationTest {

    private static final String USER1_PHONE = "+919876543218";
    private static final String USER1_PASSWORD = "Password123!";
    private static final String USER1_NAME = "Realtime User 1";

    private static final String USER2_PHONE = "+919876543219";
    private static final String USER2_PASSWORD = "Password123!";
    private static final String USER2_NAME = "Realtime User 2";

    private static String user1Token;
    private static String user2Token;
    private static String user1Id;
    private static String user2Id;
    private static String conversationId;

    @BeforeAll
    public void setupUsers() {
        // Register user 1
        Response user1Registration = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        USER1_PHONE, USER1_PASSWORD, USER1_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String user1OtpId = user1Registration.path("otpId");

        Response user1Verification = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", user1OtpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        user1Token = user1Verification.path("token");
        user1Id = user1Verification.path("userId");

        // Register user 2
        Response user2Registration = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        USER2_PHONE, USER2_PASSWORD, USER2_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String user2OtpId = user2Registration.path("otpId");

        Response user2Verification = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", user2OtpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        user2Token = user2Verification.path("token");
        user2Id = user2Verification.path("userId");

        // Create a conversation between the users
        Response conversationResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + user1Token)
                .body(String.format("{\"participantIds\":[\"%s\"]}", user2Id))
                .when()
                .post("/messages/conversations")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .response();

        conversationId = conversationResponse.path("id");
    }

    @Test
    @Order(1)
    public void testPresenceStatus() {
        // User 1 sends heartbeat to update presence
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + user1Token)
                .when()
                .post("/presence/heartbeat")
                .then()
                .statusCode(HttpStatus.OK.value());

        // User 2 checks User 1's status
        Response presenceResponse = given()
                .header("Authorization", "Bearer " + user2Token)
                .when()
                .get("/presence/status/" + user1Id)
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("userId", equalTo(user1Id))
                .body("status", equalTo("ONLINE"))
                .extract()
                .response();

        String status = presenceResponse.path("status");
        assertThat(status).isEqualTo("ONLINE");

        // Wait for presence to update
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    @Test
    @Order(2)
    public void testTypingIndicator() throws ExecutionException, InterruptedException, TimeoutException {
        // Set up WebSocket client for User 2 to receive typing notifications
        WebSocketStompClient stompClient = createWebSocketClient();
        StompSession session = connectToWebSocket(stompClient, user2Token);

        // Create a future to hold the received typing indicator
        CompletableFuture<Map<String, Object>> typingFuture = new CompletableFuture<>();

        // Subscribe to typing indicator channel
        session.subscribe("/topic/typing/" + conversationId, new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Map.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                @SuppressWarnings("unchecked")
                Map<String, Object> typingEvent = (Map<String, Object>) payload;
                typingFuture.complete(typingEvent);
            }
        });

        // User 1 sends typing indicator
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + user1Token)
                .body(String.format(
                        "{\"conversationId\":\"%s\",\"typing\":true}",
                        conversationId))
                .when()
                .post("/messages/typing")
                .then()
                .statusCode(HttpStatus.OK.value());

        // Wait for the typing indicator to be received
        Map<String, Object> typingEvent = typingFuture.get(5, TimeUnit.SECONDS);

        // Verify the typing indicator
        assertThat(typingEvent).containsKey("userId");
        assertThat(typingEvent).containsKey("conversationId");
        assertThat(typingEvent).containsKey("typing");
        assertThat(typingEvent.get("userId")).isEqualTo(user1Id);
        assertThat(typingEvent.get("conversationId")).isEqualTo(conversationId);
        assertThat(typingEvent.get("typing")).isEqualTo(true);

        // Clean up
        session.disconnect();
    }

    @Test
    @Order(3)
    public void testRealtimeMessageDelivery() throws ExecutionException, InterruptedException, TimeoutException {
        // Set up WebSocket client for User 2 to receive messages
        WebSocketStompClient stompClient = createWebSocketClient();
        StompSession session = connectToWebSocket(stompClient, user2Token);

        // Create a future to hold the received message
        CompletableFuture<Map<String, Object>> messageFuture = new CompletableFuture<>();

        // Subscribe to user's message queue
        session.subscribe("/user/queue/messages", new StompFrameHandler() {
            @Override
            public Type getPayloadType(StompHeaders headers) {
                return Map.class;
            }

            @Override
            public void handleFrame(StompHeaders headers, Object payload) {
                @SuppressWarnings("unchecked")
                Map<String, Object> message = (Map<String, Object>) payload;
                messageFuture.complete(message);
            }
        });

        // User 1 sends a message
        String messageContent = "Hello, this is a real-time test message!";

        Response messageResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + user1Token)
                .body(String.format(
                        "{\"conversationId\":\"%s\",\"content\":\"%s\",\"type\":\"TEXT\"}",
                        conversationId, messageContent))
                .when()
                .post("/messages")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .extract()
                .response();

        String messageId = messageResponse.path("id");

        // Wait for the message to be received via WebSocket
        Map<String, Object> receivedMessage = messageFuture.get(5, TimeUnit.SECONDS);

        // Verify the message
        assertThat(receivedMessage).containsKey("id");
        assertThat(receivedMessage).containsKey("senderId");
        assertThat(receivedMessage).containsKey("content");
        assertThat(receivedMessage.get("senderId")).isEqualTo(user1Id);
        assertThat(receivedMessage.get("content")).isEqualTo(messageContent);
        assertThat(receivedMessage.get("id")).isEqualTo(messageId);

        // Clean up
        session.disconnect();
    }

    @Test
    @Order(4)
    public void testLastSeenUpdates() {
        // User 1 checks User 2's initial status
        Response initialPresenceResponse = given()
                .header("Authorization", "Bearer " + user1Token)
                .when()
                .get("/presence/status/" + user2Id)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String initialLastSeen = initialPresenceResponse.path("lastSeen");

        // User 2 sends heartbeat to update last seen
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + user2Token)
                .when()
                .post("/presence/heartbeat")
                .then()
                .statusCode(HttpStatus.OK.value());

        // Wait a bit for the update
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        // User 1 checks User 2's updated status
        Response updatedPresenceResponse = given()
                .header("Authorization", "Bearer " + user1Token)
                .when()
                .get("/presence/status/" + user2Id)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String updatedLastSeen = updatedPresenceResponse.path("lastSeen");

        // Verify last seen was updated
        assertThat(updatedLastSeen).isNotEqualTo(initialLastSeen);
    }

    // Helper methods for WebSocket connection
    private WebSocketStompClient createWebSocketClient() {
        List<Transport> transports = new ArrayList<>();
        transports.add(new WebSocketTransport(new StandardWebSocketClient()));
        SockJsClient sockJsClient = new SockJsClient(transports);

        WebSocketStompClient stompClient = new WebSocketStompClient(sockJsClient);
        stompClient.setMessageConverter(new MappingJackson2MessageConverter());
        return stompClient;
    }

    private StompSession connectToWebSocket(WebSocketStompClient stompClient, String token)
            throws InterruptedException, ExecutionException, TimeoutException {

        String url = "ws://localhost:8086/ws";

        StompHeaders headers = new StompHeaders();
        headers.add("Authorization", "Bearer " + token);

        return stompClient.connect(
                url,
                new StompSessionHandlerAdapter() {},
                headers
        ).get(5, TimeUnit.SECONDS);
    }
}
