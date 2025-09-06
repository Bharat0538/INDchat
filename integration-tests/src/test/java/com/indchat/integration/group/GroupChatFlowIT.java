package com.indchat.integration.group;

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
public class GroupChatFlowIT extends BaseIntegrationTest {

    private static final String ADMIN_PHONE = "+919876543212";
    private static final String ADMIN_PASSWORD = "Password123!";
    private static final String ADMIN_NAME = "Group Admin";

    private static final String MEMBER1_PHONE = "+919876543213";
    private static final String MEMBER1_PASSWORD = "Password123!";
    private static final String MEMBER1_NAME = "Group Member 1";

    private static final String MEMBER2_PHONE = "+919876543214";
    private static final String MEMBER2_PASSWORD = "Password123!";
    private static final String MEMBER2_NAME = "Group Member 2";

    private static String adminToken;
    private static String member1Token;
    private static String member2Token;
    private static String adminId;
    private static String member1Id;
    private static String member2Id;
    private static String groupId;

    @BeforeAll
    public void setupUsers() {
        // Register admin
        Response adminRegistration = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        ADMIN_PHONE, ADMIN_PASSWORD, ADMIN_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String adminOtpId = adminRegistration.path("otpId");

        Response adminVerification = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", adminOtpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        adminToken = adminVerification.path("token");
        adminId = adminVerification.path("userId");

        // Register member 1
        Response member1Registration = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        MEMBER1_PHONE, MEMBER1_PASSWORD, MEMBER1_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String member1OtpId = member1Registration.path("otpId");

        Response member1Verification = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", member1OtpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        member1Token = member1Verification.path("token");
        member1Id = member1Verification.path("userId");

        // Register member 2
        Response member2Registration = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        MEMBER2_PHONE, MEMBER2_PASSWORD, MEMBER2_NAME))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String member2OtpId = member2Registration.path("otpId");

        Response member2Verification = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", member2OtpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        member2Token = member2Verification.path("token");
        member2Id = member2Verification.path("userId");
    }

    @Test
    @Order(1)
    public void testCreateGroup() {
        // Admin creates a group
        String groupName = "Test Group";
        String groupDescription = "This is a test group for integration testing";

        Response groupResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + adminToken)
                .body(String.format(
                        "{\"name\":\"%s\",\"description\":\"%s\",\"memberIds\":[\"%s\",\"%s\"]}",
                        groupName, groupDescription, member1Id, member2Id))
                .when()
                .post("/groups")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("id", notNullValue())
                .body("name", equalTo(groupName))
                .body("description", equalTo(groupDescription))
                .body("adminId", equalTo(adminId))
                .body("members", hasSize(3)) // Admin + 2 members
                .extract()
                .response();

        groupId = groupResponse.path("id");
        assertThat(groupId).isNotEmpty();

        // Verify members include admin, member1, and member2
        List<Map<String, Object>> members = groupResponse.path("members");
        assertThat(members).hasSize(3);
        assertThat(members).extracting("id").containsExactlyInAnyOrder(adminId, member1Id, member2Id);
    }

    @Test
    @Order(2)
    public void testSendGroupMessage() {
        // Admin sends a message to the group
        String messageContent = "Welcome to the group!";

        Response messageResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + adminToken)
                .body(String.format(
                        "{\"groupId\":\"%s\",\"content\":\"%s\",\"type\":\"TEXT\"}",
                        groupId, messageContent))
                .when()
                .post("/groups/" + groupId + "/messages")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("id", notNullValue())
                .body("senderId", equalTo(adminId))
                .body("content", equalTo(messageContent))
                .extract()
                .response();

        String messageId = messageResponse.path("id");
        assertThat(messageId).isNotEmpty();
    }

    @Test
    @Order(3)
    public void testMemberReadsGroupMessages() {
        // Member 1 reads group messages
        Response messagesResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + member1Token)
                .when()
                .get("/groups/" + groupId + "/messages")
                .then()
                .statusCode(HttpStatus.OK.value())
                .body("messages", not(empty()))
                .extract()
                .response();

        List<Map<String, Object>> messages = messagesResponse.path("messages");
        assertThat(messages).isNotEmpty();

        // Verify the message content
        Map<String, Object> lastMessage = messages.get(messages.size() - 1);
        assertThat(lastMessage.get("senderId")).isEqualTo(adminId);
        assertThat(lastMessage.get("content")).isEqualTo("Welcome to the group!");
    }

    @Test
    @Order(4)
    public void testMemberRepliesInGroup() {
        // Member 1 sends a reply to the group
        String replyContent = "Thanks for adding me to the group!";

        Response replyResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + member1Token)
                .body(String.format(
                        "{\"groupId\":\"%s\",\"content\":\"%s\",\"type\":\"TEXT\"}",
                        groupId, replyContent))
                .when()
                .post("/groups/" + groupId + "/messages")
                .then()
                .statusCode(HttpStatus.CREATED.value())
                .body("content", equalTo(replyContent))
                .body("senderId", equalTo(member1Id))
                .extract()
                .response();

        String replyId = replyResponse.path("id");
        assertThat(replyId).isNotEmpty();
    }

    @Test
    @Order(5)
    public void testAddNewMemberToGroup() {
        // Register a new member
        String newMemberPhone = "+919876543215";
        String newMemberPassword = "Password123!";
        String newMemberName = "New Group Member";

        Response newMemberRegistration = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format(
                        "{\"phoneNumber\":\"%s\",\"password\":\"%s\",\"name\":\"%s\"}",
                        newMemberPhone, newMemberPassword, newMemberName))
                .when()
                .post("/auth/register")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String newMemberOtpId = newMemberRegistration.path("otpId");

        Response newMemberVerification = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .body(String.format("{\"otpId\":\"%s\",\"otp\":\"123456\"}", newMemberOtpId))
                .when()
                .post("/auth/verify-otp")
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        String newMemberId = newMemberVerification.path("userId");

        // Admin adds the new member to the group
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + adminToken)
                .body(String.format("{\"userId\":\"%s\"}", newMemberId))
                .when()
                .post("/groups/" + groupId + "/members")
                .then()
                .statusCode(HttpStatus.OK.value());

        // Verify the member was added
        Response groupResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/groups/" + groupId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        List<Map<String, Object>> members = groupResponse.path("members");
        assertThat(members).hasSize(4); // Now 4 members including the new one
        assertThat(members).extracting("id").contains(newMemberId);
    }

    @Test
    @Order(6)
    public void testRemoveMemberFromGroup() {
        // Admin removes member 2 from the group
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .delete("/groups/" + groupId + "/members/" + member2Id)
                .then()
                .statusCode(HttpStatus.OK.value());

        // Verify the member was removed
        Response groupResponse = given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + adminToken)
                .when()
                .get("/groups/" + groupId)
                .then()
                .statusCode(HttpStatus.OK.value())
                .extract()
                .response();

        List<Map<String, Object>> members = groupResponse.path("members");
        assertThat(members).hasSize(3); // Back to 3 members
        assertThat(members).extracting("id").doesNotContain(member2Id);
    }

    @Test
    @Order(7)
    public void testRemovedMemberCannotAccessGroup() {
        // Member 2 tries to access group messages after being removed
        given()
                .contentType(MediaType.APPLICATION_JSON_VALUE)
                .header("Authorization", "Bearer " + member2Token)
                .when()
                .get("/groups/" + groupId + "/messages")
                .then()
                .statusCode(HttpStatus.FORBIDDEN.value());
    }
}
