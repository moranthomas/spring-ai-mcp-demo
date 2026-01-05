#!/bin/bash

echo "==================================="
echo "MCP Multi-Module Project Startup"
echo "==================================="
echo ""

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Check if OPENAI_API_KEY is set
if [ -z "$OPENAI_API_KEY" ]; then
    echo -e "${RED}Error: OPENAI_API_KEY environment variable is not set${NC}"
    echo ""
    echo "Please set your OpenAI API key:"
    echo -e "${YELLOW}export OPENAI_API_KEY=your-api-key-here${NC}"
    echo ""
    echo "Or create a .env file from .env.example:"
    echo -e "${YELLOW}cp .env.example .env${NC}"
    echo "Then edit .env with your API key"
    exit 1
fi

echo -e "${GREEN}✓ OPENAI_API_KEY is set${NC}"
echo ""

## Build the project
#echo -e "${BLUE}Building the project...${NC}"
#mvn clean install -DskipTests
#
#if [ $? -ne 0 ]; then
#    echo -e "${RED}Build failed!${NC}"
#    exit 1
#fi
#
#echo -e "${GREEN}✓ Build successful${NC}"
#echo ""

# Start servers
echo -e "${BLUE}Starting MCP Server on port 8080...${NC}"
cd mcp-server
mvn spring-boot:run > ../server.log 2>&1 &
SERVER_PID=$!
cd ..

echo -e "${GREEN}✓ MCP Server started (PID: $SERVER_PID)${NC}"
echo ""

# Wait for server to start
echo -e "${YELLOW}Waiting for MCP Server to be ready...${NC}"
sleep 10

# Check if server is up
MAX_RETRIES=30
RETRY_COUNT=0
while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
    if curl -s http://localhost:8080/actuator/health > /dev/null 2>&1; then
        echo -e "${GREEN}✓ MCP Server is ready${NC}"
        break
    fi
    sleep 1
    RETRY_COUNT=$((RETRY_COUNT + 1))
    echo -n "."
done

if [ $RETRY_COUNT -eq $MAX_RETRIES ]; then
    echo -e "${RED}MCP Server failed to start${NC}"
    kill $SERVER_PID
    exit 1
fi

echo ""
echo -e "${BLUE}Starting MCP Client on port 8081...${NC}"
cd mcp-client
mvn spring-boot:run > ../client.log 2>&1 &
CLIENT_PID=$!
cd ..

echo -e "${GREEN}✓ MCP Client started (PID: $CLIENT_PID)${NC}"
echo ""

# Wait for client to start
echo -e "${YELLOW}Waiting for MCP Client to be ready...${NC}"
sleep 10

RETRY_COUNT=0
while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
    if curl -s http://localhost:8081/api/chat/health > /dev/null 2>&1; then
        echo -e "${GREEN}✓ MCP Client is ready${NC}"
        break
    fi
    sleep 1
    RETRY_COUNT=$((RETRY_COUNT + 1))
    echo -n "."
done

if [ $RETRY_COUNT -eq $MAX_RETRIES ]; then
    echo -e "${RED}MCP Client failed to start${NC}"
    kill $SERVER_PID $CLIENT_PID
    exit 1
fi

echo ""
echo "==================================="
echo -e "${GREEN}Both servers are running!${NC}"
echo "==================================="
echo ""
echo "MCP Server: http://localhost:8080"
echo "MCP Client: http://localhost:8081"
echo ""
echo "Server PID: $SERVER_PID"
echo "Client PID: $CLIENT_PID"
echo ""
echo "Logs:"
echo "  Server: tail -f server.log"
echo "  Client: tail -f client.log"
echo ""
echo "To stop the servers:"
echo -e "${YELLOW}  ./stop.sh${NC}"
echo ""
echo "Test the setup with:"
echo -e "${YELLOW}  ./test.sh${NC}"
echo "  (use './test.sh --demo' for extended examples)"
echo ""

# Save PIDs to file for easy cleanup
echo "$SERVER_PID" > .server.pid
echo "$CLIENT_PID" > .client.pid

echo "PID files created: .server.pid, .client.pid"

