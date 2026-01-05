#!/bin/bash

echo "Stopping MCP servers..."

# Read PIDs from files if they exist
if [ -f .server.pid ]; then
    SERVER_PID=$(cat .server.pid)
    kill $SERVER_PID 2>/dev/null
    echo "Stopped MCP Server (PID: $SERVER_PID)"
    rm .server.pid
fi

if [ -f .client.pid ]; then
    CLIENT_PID=$(cat .client.pid)
    kill $CLIENT_PID 2>/dev/null
    echo "Stopped MCP Client (PID: $CLIENT_PID)"
    rm .client.pid
fi

# Fallback: kill by port
lsof -ti:8080 | xargs kill -9 2>/dev/null
lsof -ti:8081 | xargs kill -9 2>/dev/null

echo "All MCP servers stopped"

