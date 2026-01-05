# MCP Spring Boot Multi-Module Project

A complete Spring Boot application demonstrating the Model Context Protocol (MCP) with OpenAI integration. The MCP Server exposes tools via SSE (Server-Sent Events), and the MCP Client uses OpenAI GPT-4 to intelligently call these tools.

## 🚀 Quick Start

```bash
# 1. Set your OpenAI API key
export OPENAI_API_KEY=sk-your-api-key-here

# 2. Start everything with one command
./start.sh

# 3. Test the system
./test.sh

# 4. Stop when done
./stop.sh
```

## 📋 Table of Contents

- [Architecture](#architecture)
- [Project Structure](#project-structure)
- [Prerequisites](#prerequisites)
- [Installation](#installation)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [API Endpoints](#api-endpoints)
- [MCP Tools](#mcp-tools)
- [Configuration](#configuration)
- [Adding New Tools](#adding-new-tools)
- [Troubleshooting](#troubleshooting)
- [Technologies](#technologies)

## 🏗️ Architecture

```
User Request → MCP Client (Port 8081) → OpenAI GPT-4
                     ↓                        ↓
              ChatController            Analyzes Request
                     ↓                        ↓
               ChatService              Calls MCP Tools
                     ↓                        ↓
                 MCP Client ← SSE → MCP Server (Port 8080)
                     ↓                        ↓
              Tool Execution            Returns Results
                     ↓                        ↓
              OpenAI Response ← JSON ← Formatted Response
```

### How It Works

1. User sends a message to the MCP Client REST API
2. ChatService forwards the message to OpenAI GPT-4
3. GPT-4 analyzes the message and determines if tools are needed
4. If needed, the MCP Client calls the MCP Server via SSE
5. MCP Server executes the tool and returns results
6. GPT-4 formulates a natural language response
7. Response is returned to the user

## 📁 Project Structure

```
mcp-parent/
├── pom.xml                                    # Parent POM
├── start.sh                                   # Start both services
├── stop.sh                                    # Stop both services
├── test.sh                                    # Test & demo script
├── postman-collection.json                    # Postman API tests
│
├── mcp-server/                                # MCP Server (Port 8080)
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/mcpserver/
│       │   ├── McpServerApplication.java
│       │   └── config/
│       │       └── McpServerConfig.java       # Tool definitions
│       └── resources/
│           └── application.properties
│
└── mcp-client/                                # MCP Client (Port 8081)
    ├── pom.xml
    └── src/main/
        ├── java/com/example/mcpclient/
        │   ├── McpClientApplication.java
        │   ├── config/
        │   │   └── McpClientConfig.java       # MCP client setup
        │   ├── service/
        │   │   └── ChatService.java           # OpenAI integration
        │   └── controller/
        │       └── ChatController.java        # REST API
        └── resources/
            └── application.properties
```

## ✅ Prerequisites

- **Java**: 17 or higher
- **Maven**: 3.6+
- **OpenAI API Key**: Get one from [OpenAI](https://platform.openai.com/api-keys)

Verify your setup:
```bash
java -version
mvn -version
```

## 📦 Installation

### 1. Clone or Navigate to Project

```bash
cd /path/to/mcp-parent
```

### 2. Set OpenAI API Key

**Option A: Environment Variable (Recommended)**
```bash
export OPENAI_API_KEY=sk-your-actual-api-key-here
```

**Option B: .env File**
```bash
cp .env.example .env
# Edit .env and add your API key
```

### 3. Build the Project

```bash
mvn clean install
```

## 🎯 Running the Application

### Option 1: Automated Start (Recommended)

```bash
./start.sh
```

This script will:
- ✅ Verify OPENAI_API_KEY is set
- ✅ Build both modules
- ✅ Start MCP Server (port 8080)
- ✅ Start MCP Client (port 8081)
- ✅ Wait for services to be ready
- ✅ Display status and next steps

### Option 2: Manual Start

**Terminal 1 - MCP Server:**
```bash
cd mcp-server
mvn spring-boot:run
```

**Terminal 2 - MCP Client:**
```bash
cd mcp-client
mvn spring-boot:run
```

### Option 3: Run as JAR Files

```bash
# Build JARs
mvn clean package

# Terminal 1
java -jar mcp-server/target/mcp-server-1.0.0-SNAPSHOT.jar

# Terminal 2
java -jar mcp-client/target/mcp-client-1.0.0-SNAPSHOT.jar
```

### Stopping the Application

```bash
./stop.sh
```

Or manually kill processes on ports 8080 and 8081.

## 🧪 Testing

### Automated Testing & Demo

```bash
./test.sh
```

This runs comprehensive tests including:
- Health checks for both services
- Calculator tool tests
- Weather tool tests
- Text processing tool tests
- Multiple tool usage in one request
- System prompt customization

### Manual Testing with curl

**1. Health Checks:**
```bash
# MCP Server
curl http://localhost:8080/actuator/health

# MCP Client
curl http://localhost:8081/api/chat/health
```

**2. Simple Chat:**
```bash
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is 25 + 37?"}'
```

**3. Weather Query:**
```bash
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is the weather in London?"}'
```

**4. Text Processing:**
```bash
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Convert HELLO WORLD to lowercase"}'
```

**5. Multiple Tools:**
```bash
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Add 50 and 25, then tell me the weather in Tokyo"}'
```

**6. With System Prompt:**
```bash
curl -X POST http://localhost:8081/api/chat/with-system-prompt \
  -H "Content-Type: application/json" \
  -d '{
    "message": "Calculate 50 + 75",
    "systemPrompt": "You are a math tutor. Explain calculations step by step."
  }'
```

### Postman Collection

Import `postman-collection.json` into Postman for a ready-to-use collection with:
- Health checks
- All tool examples
- System prompt examples
- Error scenarios

## 🔌 API Endpoints

### MCP Client (Port 8081)

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/chat` | Send a chat message |
| POST | `/api/chat/with-system-prompt` | Send a chat message with custom system prompt |
| GET | `/api/chat/health` | Health check |

**Request Body (POST /api/chat):**
```json
{
  "message": "Your message here"
}
```

**Request Body (POST /api/chat/with-system-prompt):**
```json
{
  "message": "Your message here",
  "systemPrompt": "Your system prompt here"
}
```

**Response:**
```json
{
  "response": "AI-generated response",
  "status": "success"
}
```

### MCP Server (Port 8080)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/mcp/sse` | SSE endpoint for MCP client |
| GET | `/actuator/health` | Health check |

## 🛠️ MCP Tools

The MCP Server provides three tools that GPT-4 can automatically use:

### 1. Calculator

**Purpose:** Adds two numbers

**Input:**
```json
{
  "a": 25.0,
  "b": 37.0
}
```

**Output:**
```json
{
  "result": 62.0,
  "message": "Successfully added 25.0 + 37.0"
}
```

**Example Query:** "What is 25 plus 37?"

### 2. Get Weather

**Purpose:** Returns weather information for supported cities

**Input:**
```json
{
  "city": "London"
}
```

**Output:**
```json
{
  "city": "London",
  "weather": "Cloudy, 15°C"
}
```

**Supported Cities:** London, New York, Tokyo, Paris

**Example Query:** "What's the weather in Tokyo?"

### 3. Process Text

**Purpose:** Performs text transformations

**Input:**
```json
{
  "text": "Hello World",
  "operation": "uppercase"
}
```

**Output:**
```json
{
  "result": "HELLO WORLD"
}
```

**Supported Operations:**
- `uppercase` - Convert to uppercase
- `lowercase` - Convert to lowercase
- `reverse` - Reverse the text
- `length` - Get text length

**Example Query:** "Convert 'hello' to uppercase"

## ⚙️ Configuration

### MCP Server Configuration

**File:** `mcp-server/src/main/resources/application.properties`

```properties
server.port=8080
spring.application.name=mcp-server

# MCP Server Configuration
spring.ai.mcp.server.transport=sse
spring.ai.mcp.server.sse.path=/mcp/sse

# Logging
logging.level.org.springframework.ai=DEBUG
logging.level.com.example.mcpserver=DEBUG
```

### MCP Client Configuration

**File:** `mcp-client/src/main/resources/application.properties`

```properties
server.port=8081
spring.application.name=mcp-client

# OpenAI Configuration
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-4
spring.ai.openai.chat.options.temperature=0.7

# MCP Client Configuration
spring.ai.mcp.client.transport=sse
spring.ai.mcp.client.sse.url=http://localhost:8080/mcp/sse

# Logging
logging.level.org.springframework.ai=DEBUG
logging.level.com.example.mcpclient=DEBUG
```

### Parent POM Configuration

**Spring Boot Version:** 3.4.1  
**Spring AI Version:** 1.0.0-SNAPSHOT  
**Java Version:** 17

## ➕ Adding New Tools

To add a new tool to the MCP Server:

### 1. Define Request/Response Records

In `McpServerConfig.java`:

```java
public record MyToolRequest(String input) {}
public record MyToolResponse(String output, String status) {}
```

### 2. Create Tool Bean

```java
@Bean
public Function<MyToolRequest, MyToolResponse> myTool() {
    return request -> {
        // Your tool logic here
        String result = processInput(request.input());
        return new MyToolResponse(result, "success");
    };
}
```

### 3. Restart the Server

The tool is automatically discovered by the MCP Client and made available to OpenAI GPT-4.

### Example: Currency Converter

```java
public record CurrencyRequest(double amount, String from, String to) {}
public record CurrencyResponse(double converted, String message) {}

@Bean
public Function<CurrencyRequest, CurrencyResponse> convertCurrency() {
    return request -> {
        // Simple conversion logic (use real API in production)
        Map<String, Double> rates = Map.of(
            "USD", 1.0,
            "EUR", 0.85,
            "GBP", 0.73
        );
        
        double inUsd = request.amount() / rates.get(request.from());
        double converted = inUsd * rates.get(request.to());
        
        return new CurrencyResponse(
            converted,
            String.format("Converted %.2f %s to %.2f %s", 
                request.amount(), request.from(), converted, request.to())
        );
    };
}
```

## 🔧 Troubleshooting

### Issue: Services won't start

**Check ports are available:**
```bash
lsof -i :8080
lsof -i :8081
```

**Kill processes if needed:**
```bash
./stop.sh
```

### Issue: Client can't connect to Server

- Ensure MCP Server started successfully
- Check server logs for errors
- Verify SSE endpoint: `curl http://localhost:8080/mcp/sse`
- Check firewall settings

### Issue: OpenAI API errors

**"API key not found":**
```bash
# Verify environment variable is set
echo $OPENAI_API_KEY
```

**"Insufficient quota":**
- Check your OpenAI account has credits
- Visit: https://platform.openai.com/account/usage

**"Model not found":**
- Ensure you have access to GPT-4
- Try changing to `gpt-3.5-turbo` in application.properties

### Issue: Build failures

**Clean and rebuild:**
```bash
mvn clean install -U
```

**Check Java version:**
```bash
java -version  # Should be 17+
```

**Check Maven settings:**
```bash
# Ensure Spring repositories are accessible
curl -I https://repo.spring.io/snapshot
```

### Issue: Tools not being called

- Check MCP Server logs for tool registration
- Verify client can connect to server
- Make your queries explicit: "Use the calculator to add 5 and 3"
- Check OpenAI API response for function calls in debug logs

## 🔍 Viewing Logs

**If using start.sh:**
```bash
tail -f server.log
tail -f client.log
```

**If running manually:**
Logs appear in the terminal where you ran `mvn spring-boot:run`

## 📚 Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| Spring Boot | 3.4.1 | Application framework |
| Spring AI | 1.0.0-SNAPSHOT | AI integrations |
| OpenAI API | GPT-4 | Language model |
| Maven | 3.6+ | Build tool |
| Java | 17 | Programming language |
| SSE | - | Real-time transport |
| Lombok | - | Reduce boilerplate |

### Key Dependencies

**MCP Server:**
- `spring-boot-starter-web`
- `spring-ai-starter-mcp-server` ⭐
- `spring-boot-starter-actuator`

**MCP Client:**
- `spring-boot-starter-web`
- `spring-ai-openai-spring-boot-starter`
- `spring-ai-spring-boot-autoconfigure` (required for OpenAI auto-configuration)
- `spring-ai-starter-mcp-client` ⭐
- `spring-boot-starter-actuator`

**Note:** MCP support requires Spring AI `1.0.0-SNAPSHOT` as it's not yet available in milestone releases.

## 📖 Additional Resources

- [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- [OpenAI API Documentation](https://platform.openai.com/docs/)
- [Model Context Protocol Specification](https://modelcontextprotocol.io/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)

## 📄 License

MIT

## 🤝 Contributing

Feel free to submit issues and enhancement requests!

---

**Project Status:** ✅ Production Ready

Built with ❤️ using Spring Boot and Spring AI

