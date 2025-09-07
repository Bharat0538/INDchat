#!/bin/bash

# Auth Service JWT Testing Script
# This script demonstrates how to authenticate and access secured endpoints

BASE_URL="http://localhost:8081"
AUTH_URL="$BASE_URL/api/v1/auth"

echo "🔐 Testing Auth Service JWT Flow"
echo "=================================="

# Step 1: Send OTP (Public endpoint - no JWT needed)
echo "1. Sending OTP..."
curl -s -X POST "$AUTH_URL/send-otp" \
  -H "Content-Type: application/json" \
  -d '{"phoneNumber": "+1234567890"}' | jq '.'

echo -e "\n"

# Step 2: Register User (Public endpoint - no JWT needed)
echo "2. Registering user..."
REGISTER_RESPONSE=$(curl -s -X POST "$AUTH_URL/register" \
  -H "Content-Type: application/json" \
  -d '{
    "phoneNumber": "+1234567890",
    "otp": "123456",
    "name": "Test User",
    "profilePictureUrl": "https://example.com/avatar.jpg"
  }')

echo "$REGISTER_RESPONSE" | jq '.'

# Extract JWT token from response
JWT_TOKEN=$(echo "$REGISTER_RESPONSE" | jq -r '.token')
echo -e "\n📝 Extracted JWT Token: ${JWT_TOKEN:0:50}..."

echo -e "\n"

# Step 3: Access secured endpoint with JWT
echo "3. Accessing secured /me endpoint..."
curl -s -X GET "$AUTH_URL/me" \
  -H "Authorization: Bearer $JWT_TOKEN" | jq '.'

echo -e "\n"

# Step 4: Test accessing other secured services
echo "4. Testing other services with same JWT..."

# Test Message Service
echo "- Testing Message Service:"
curl -s -X GET "http://localhost:8083/api/v1/messages/chats" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -w "Status: %{http_code}\n" \
  -o /dev/null

# Test Group Service
echo "- Testing Group Service:"
curl -s -X GET "http://localhost:8084/api/v1/groups" \
  -H "Authorization: Bearer $JWT_TOKEN" \
  -w "Status: %{http_code}\n" \
  -o /dev/null

echo -e "\n✅ JWT Flow Test Complete!"
