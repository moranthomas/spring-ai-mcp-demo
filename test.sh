#!/bin/bash

# MCP Project Test & Demo Script
# Tests functionality and demonstrates various MCP tool usages

BASE_URL="http://localhost:8081/api/chat"

echo "============================================"
echo "MCP Multi-Module Project - Test & Demo"
echo "============================================"
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
CYAN='\033[0;36m'
NC='\033[0m' # No Color

# Mode flag
DEMO_MODE=false
if [[ "$1" == "--demo" || "$1" == "-d" ]]; then
    DEMO_MODE=true
fi

# Function to make a chat request
chat() {
    local message="$1"
    echo -e "${BLUE}User: ${NC}$message"
    response=$(curl -s -X POST $BASE_URL \
        -H "Content-Type: application/json" \
        -d "{\"message\": \"$message\"}")
    echo -e "${GREEN}Assistant: ${NC}"
    echo "$response" | jq -r '.response' 2>/dev/null || echo "$response"
    echo ""

    if [ "$DEMO_MODE" = true ]; then
        sleep 2
    fi
}

# Check if servers are running
echo -e "${CYAN}Checking service health...${NC}"
echo ""

# Check MCP Server
echo -n "MCP Server (8080): "
if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Running${NC}"
else
    echo -e "${RED}✗ Not running${NC}"
    echo ""
    echo -e "${YELLOW}Please start the MCP Server first:${NC}"
    echo "  ./start.sh"
    echo "  OR"
    echo "  cd mcp-server && mvn spring-boot:run"
    exit 1
fi

# Check MCP Client
echo -n "MCP Client (8081): "
if curl -s http://localhost:8081/api/chat/health > /dev/null 2>&1; then
    echo -e "${GREEN}✓ Running${NC}"
else
    echo -e "${RED}✗ Not running${NC}"
    echo ""
    echo -e "${YELLOW}Please start the MCP Client first:${NC}"
    echo "  ./start.sh"
    echo "  OR"
    echo "  cd mcp-client && mvn spring-boot:run"
    exit 1
fi

echo ""
echo "============================================"
echo -e "${CYAN}Test Suite: MCP Tool Functionality${NC}"
echo "============================================"
echo ""

# Test 1: Calculator Tool
echo "----------------------------------------"
echo -e "${YELLOW}Test 1: Calculator Tool${NC}"
echo "----------------------------------------"
chat "Can you add 25 and 37 for me?"

if [ "$DEMO_MODE" = true ]; then
    chat "What is 123 plus 456?"
fi

# Test 2: Weather Tool
echo "----------------------------------------"
echo -e "${YELLOW}Test 2: Weather Tool${NC}"
echo "----------------------------------------"
chat "What is the weather in London?"

if [ "$DEMO_MODE" = true ]; then
    chat "Tell me about the weather in Tokyo"
fi

# Test 3: Text Processing Tool
echo "----------------------------------------"
echo -e "${YELLOW}Test 3: Text Processing Tool${NC}"
echo "----------------------------------------"
chat "Convert 'Hello World' to uppercase"

if [ "$DEMO_MODE" = true ]; then
    chat "What is the length of 'Spring AI MCP'?"
    chat "Reverse the text 'OpenAI'"
fi

# Test 4: Multiple Tools
echo "----------------------------------------"
echo -e "${YELLOW}Test 4: Multiple Tools in One Request${NC}"
echo "----------------------------------------"
chat "Add 50 and 25, then tell me the weather in Paris"

if [ "$DEMO_MODE" = true ]; then
    chat "Convert 'test' to uppercase and tell me its length"
fi

# Test 5: System Prompt (only in demo mode)
if [ "$DEMO_MODE" = true ]; then
    echo "----------------------------------------"
    echo -e "${YELLOW}Test 5: Using System Prompt${NC}"
    echo "----------------------------------------"
    echo -e "${BLUE}User: ${NC}Calculate 25 + 75"
    echo -e "${CYAN}System: ${NC}You are a math tutor. Explain calculations step by step."
    response=$(curl -s -X POST $BASE_URL/with-system-prompt \
        -H "Content-Type: application/json" \
        -d '{
            "message": "Calculate 25 + 75",
            "systemPrompt": "You are a math tutor. Always explain your calculations step by step."
        }')
    echo -e "${GREEN}Assistant: ${NC}"
    echo "$response" | jq -r '.response' 2>/dev/null || echo "$response"
    echo ""

    # Test 6: Complex Reasoning
    echo "----------------------------------------"
    echo -e "${YELLOW}Test 6: Complex Reasoning with Tools${NC}"
    echo "----------------------------------------"
    chat "I have 100 apples and buy 50 more. How many do I have? Then tell me the weather in New York."
fi

echo "============================================"
echo -e "${GREEN}✓ All tests completed successfully!${NC}"
echo "============================================"
echo ""

if [ "$DEMO_MODE" = false ]; then
    echo -e "${CYAN}Tip:${NC} Run with --demo flag for extended examples:"
    echo "  ./test.sh --demo"
    echo ""
fi

echo "Next steps:"
echo "  • View server logs: tail -f server.log"
echo "  • View client logs: tail -f client.log"
echo "  • Import postman-collection.json for more tests"
echo "  • Stop services: ./stop.sh"
echo ""

