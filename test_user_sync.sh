#!/bin/bash

# Test script to verify auth-service to user-service synchronization
echo "🔍 Testing Auth-Service to User-Service Synchronization"
echo "======================================================="

# Configuration
API_GATEWAY_URL="http://localhost:8080"
AUTH_SERVICE_URL="http://localhost:8081"
USER_SERVICE_URL="http://localhost:8082"

# Test phone number (ensure it's unique for each test)
TEST_PHONE="+916361711$(date +%s | tail -c 4)"
TEST_NAME="Test User $(date +%s)"

echo "📱 Test Phone: $TEST_PHONE"
echo "👤 Test Name: $TEST_NAME"
echo ""

# Step 1: Send OTP
echo "📤 Step 1: Sending OTP..."
OTP_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$AUTH_SERVICE_URL/api/v1/auth/send-otp" \
  -H "Content-Type: application/json" \
  -d "{\"phoneNumber\": \"$TEST_PHONE\"}")

OTP_HTTP_CODE=$(echo "$OTP_RESPONSE" | tail -n1)
OTP_BODY=$(echo "$OTP_RESPONSE" | head -n -1)

if [ "$OTP_HTTP_CODE" = "200" ]; then
    echo "✅ OTP sent successfully"
    echo "📧 OTP: $OTP_BODY"
    OTP="$OTP_BODY"
else
    echo "❌ Failed to send OTP. HTTP Code: $OTP_HTTP_CODE"
    echo "Response: $OTP_BODY"
    exit 1
fi

echo ""

# Step 2: Register user
echo "📝 Step 2: Registering user..."
REGISTER_RESPONSE=$(curl -s -w "\n%{http_code}" -X POST "$AUTH_SERVICE_URL/api/v1/auth/register" \
  -H "Content-Type: application/json" \
  -d "{
    \"phoneNumber\": \"$TEST_PHONE\",
    \"name\": \"$TEST_NAME\",
    \"otp\": \"$OTP\"
  }")

REGISTER_HTTP_CODE=$(echo "$REGISTER_RESPONSE" | tail -n1)
REGISTER_BODY=$(echo "$REGISTER_RESPONSE" | head -n -1)

if [ "$REGISTER_HTTP_CODE" = "200" ]; then
    echo "✅ User registered successfully in auth-service"
    echo "📄 Response: $REGISTER_BODY"

    # Extract user ID and JWT token
    USER_ID=$(echo "$REGISTER_BODY" | grep -o '"id":"[^"]*"' | cut -d'"' -f4)
    JWT_TOKEN=$(echo "$REGISTER_BODY" | grep -o '"token":"[^"]*"' | cut -d'"' -f4)

    echo "🆔 User ID: $USER_ID"
    echo "🔑 JWT Token: ${JWT_TOKEN:0:50}..."
else
    echo "❌ Failed to register user. HTTP Code: $REGISTER_HTTP_CODE"
    echo "Response: $REGISTER_BODY"
    exit 1
fi

echo ""

# Step 3: Wait a moment for synchronization
echo "⏳ Step 3: Waiting for user synchronization..."
sleep 3

# Step 4: Check if user exists in user-service
echo "🔍 Step 4: Checking if user exists in user-service..."

# Try to get user by ID from user-service
USER_SERVICE_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$USER_SERVICE_URL/api/v1/users/$USER_ID" \
  -H "Authorization: Bearer $JWT_TOKEN")

USER_SERVICE_HTTP_CODE=$(echo "$USER_SERVICE_RESPONSE" | tail -n1)
USER_SERVICE_BODY=$(echo "$USER_SERVICE_RESPONSE" | head -n -1)

if [ "$USER_SERVICE_HTTP_CODE" = "200" ]; then
    echo "✅ User found in user-service!"
    echo "📄 User Service Response: $USER_SERVICE_BODY"
    echo ""
    echo "🎉 SUCCESS: Auth-service successfully synchronized user to user-service!"
else
    echo "❌ User NOT found in user-service. HTTP Code: $USER_SERVICE_HTTP_CODE"
    echo "Response: $USER_SERVICE_BODY"

    # Additional debugging: Check all users in user-service
    echo ""
    echo "🔍 Debug: Checking all users in user-service..."
    ALL_USERS_RESPONSE=$(curl -s -X GET "$USER_SERVICE_URL/api/v1/users/all")
    echo "All users: $ALL_USERS_RESPONSE"

    echo ""
    echo "❌ FAILURE: User synchronization is NOT working!"
fi

echo ""

# Step 5: Test user search functionality
echo "🔍 Step 5: Testing user search functionality..."
SEARCH_RESPONSE=$(curl -s -w "\n%{http_code}" -X GET "$USER_SERVICE_URL/api/v1/users/search?query=${TEST_PHONE}&limit=20" \
  -H "Authorization: Bearer $JWT_TOKEN")

SEARCH_HTTP_CODE=$(echo "$SEARCH_RESPONSE" | tail -n1)
SEARCH_BODY=$(echo "$SEARCH_RESPONSE" | head -n -1)

if [ "$SEARCH_HTTP_CODE" = "200" ]; then
    echo "✅ User search works!"
    echo "📄 Search Response: $SEARCH_BODY"

    # Check if our test user is in the search results
    if echo "$SEARCH_BODY" | grep -q "$TEST_PHONE"; then
        echo "✅ Test user found in search results!"
    else
        echo "⚠️ Test user NOT found in search results"
    fi
else
    echo "❌ User search failed. HTTP Code: $SEARCH_HTTP_CODE"
    echo "Response: $SEARCH_BODY"
fi

echo ""
echo "🏁 Test completed!"
echo "======================================================="
