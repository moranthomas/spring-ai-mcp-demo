#!/bin/bash

# Test MCP Client -> MCP Server Integration
# This tests that the Java MCP Client actually calls the Java MCP Server

echo "================================================"
echo "MCP Client -> Server Integration Test"
echo "================================================"
echo ""

# Check if servers are running
echo "Checking if services are running..."
SERVER_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/tools/list 2>/dev/null)
CLIENT_STATUS=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8081/api/chat/health 2>/dev/null)

if [ "$SERVER_STATUS" != "200" ]; then
    echo "❌ MCP Server (port 8080) is not running!"
    echo "   Start it with: cd mcp-server && mvn spring-boot:run"
    exit 1
fi

if [ "$CLIENT_STATUS" != "200" ]; then
    echo "❌ MCP Client (port 8081) is not running!"
    echo "   Start it with: cd mcp-client && mvn spring-boot:run"
    exit 1
fi

echo "✅ Both services are running"
echo ""

# Test 1: Direct MCP Server tool call
echo "================================================"
echo "Test 1: Direct MCP Server Tool Call"
echo "================================================"
echo "Calling MCP Server's getCurrentDateTime tool directly..."
curl -s -X POST http://localhost:8080/tools/getCurrentDateTime
echo ""
echo ""

# Test 2: MCP Client calls server via OpenAI
echo "================================================"
echo "Test 2: MCP Client -> OpenAI -> MCP Server"
echo "================================================"
echo "Asking: 'What time is it?'"
echo "This should trigger: Client -> OpenAI -> getCurrentDateTime tool -> MCP Server"
echo ""
curl -s -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What time is it?"}' | jq -r '.response'
echo ""
echo ""

# Test 3: Calculator tool
echo "================================================"
echo "Test 3: Calculator Tool (Client -> Server)"
echo "================================================"
echo "Asking: 'What is 123 plus 456?'"
echo ""
curl -s -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is 123 plus 456?"}' | jq -r '.response'
echo ""
echo ""

# Test 4: Weather tool
echo "================================================"
echo "Test 4: Weather Tool (Client -> Server)"
echo "================================================"
echo "Asking: 'What is the weather in London?'"
echo ""
curl -s -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is the weather in London?"}' | jq -r '.response'
echo ""
echo ""

# Test 5: Text processing tool
echo "================================================"
echo "Test 5: Text Processing Tool (Client -> Server)"
echo "================================================"
echo "Asking: 'Convert HELLO WORLD to lowercase'"
echo ""
curl -s -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Convert HELLO WORLD to lowercase"}' | jq -r '.response'
echo ""
echo ""

# Test 6: Multiple tools in one request
echo "================================================"
echo "Test 6: Multiple Tools in One Request"
echo "================================================"
echo "Asking: 'What time is it and what is the weather in Tokyo?'"
echo ""
curl -s -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What time is it and what is the weather in Tokyo?"}' | jq -r '.response'
echo ""
echo ""

echo "================================================"
echo "✅ Integration Tests Complete!"
echo "================================================"
echo ""
echo "Check the server logs to see the MCP Server receiving calls:"
echo "  - Look for 'Calculator tool called'"
echo "  - Look for 'getCurrentDateTime tool called'"
echo "  - Look for 'getWeather tool called'"
echo ""

