#!/bin/bash

# Test script to demonstrate the fixed UUID handling in user-service
# This script creates test users with specific UUIDs to verify the fix

echo "🧪 Testing User Service UUID Handling Fix"
echo "========================================"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

USER_SERVICE_URL="http://localhost:8082"

# Test UUIDs from auth service
TEST_USER_1_ID="550e8400-e29b-41d4-a716-446655440001"
TEST_USER_2_ID="550e8400-e29b-41d4-a716-446655440002"
TEST_USER_3_ID="550e8400-e29b-41d4-a716-446655440003"

echo -e "${YELLOW}Creating test users with specific UUIDs from auth service...${NC}"

# Test User 1: John Doe
echo "Creating User 1: John Doe (+1234567890)"
RESPONSE_1=$(curl -s -X POST "${USER_SERVICE_URL}/api/v1/users/create-from-auth" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer dummy-token" \
  -d '{
    "userId": "'${TEST_USER_1_ID}'",
    "phoneNumber": "+1234567890",
    "name": "John Doe"
  }')

if [ $? -eq 0 ]; then
  echo -e "${GREEN}✓ User 1 created successfully${NC}"
  echo "Response: $RESPONSE_1"
else
  echo -e "${RED}✗ Failed to create User 1${NC}"
fi

echo ""

# Test User 2: Jane Smith
echo "Creating User 2: Jane Smith (+1987654321)"
RESPONSE_2=$(curl -s -X POST "${USER_SERVICE_URL}/api/v1/users/create-from-auth" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer dummy-token" \
  -d '{
    "userId": "'${TEST_USER_2_ID}'",
    "phoneNumber": "+1987654321",
    "name": "Jane Smith"
  }')

if [ $? -eq 0 ]; then
  echo -e "${GREEN}✓ User 2 created successfully${NC}"
  echo "Response: $RESPONSE_2"
else
  echo -e "${RED}✗ Failed to create User 2${NC}"
fi

echo ""

# Test User 3: Bob Johnson
echo "Creating User 3: Bob Johnson (+1555123456)"
RESPONSE_3=$(curl -s -X POST "${USER_SERVICE_URL}/api/v1/users/create-from-auth" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer dummy-token" \
  -d '{
    "userId": "'${TEST_USER_3_ID}'",
    "phoneNumber": "+1555123456",
    "name": "Bob Johnson"
  }')

if [ $? -eq 0 ]; then
  echo -e "${GREEN}✓ User 3 created successfully${NC}"
  echo "Response: $RESPONSE_3"
else
  echo -e "${RED}✗ Failed to create User 3${NC}"
fi

echo ""
echo -e "${YELLOW}Testing user search functionality...${NC}"

# Test search by name
echo "Searching for 'John':"
curl -s -X GET "${USER_SERVICE_URL}/api/v1/users/search?query=John&limit=10" \
  -H "Authorization: Bearer dummy-token" | jq '.'

echo ""

echo "Searching for 'Jane':"
curl -s -X GET "${USER_SERVICE_URL}/api/v1/users/search?query=Jane&limit=10" \
  -H "Authorization: Bearer dummy-token" | jq '.'

echo ""

echo "Searching for 'Bob':"
curl -s -X GET "${USER_SERVICE_URL}/api/v1/users/search?query=Bob&limit=10" \
  -H "Authorization: Bearer dummy-token" | jq '.'

echo ""
echo -e "${YELLOW}Getting all users to verify creation...${NC}"
curl -s -X GET "${USER_SERVICE_URL}/api/v1/users/all" \
  -H "Authorization: Bearer dummy-token" | jq '.'

echo ""
echo -e "${GREEN}Test completed! Check the responses above to verify:${NC}"
echo "1. Users were created with specific UUIDs from auth service"
echo "2. No UUID conflicts occurred"
echo "3. Search functionality works with the created users"
echo "4. Users can be retrieved by their auth service UUIDs"
