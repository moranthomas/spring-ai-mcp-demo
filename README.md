# Java MCP Client ↔ Server Integration

A complete Spring Boot application demonstrating how a **Java MCP Client** calls tools on a **Java MCP Server** using OpenAI function calling and HTTP REST communication.

## 🎯 Quick Answer: Does the Client Call the Server?

**YES!** Here's the flow:

```
Your Request → MCP Client (8081) → OpenAI → Function Call Decision
                                                      ↓
                                            Function Bean Execution
                                                      ↓
                                              McpServerProxy (HTTP)
                                                      ↓
                                    POST http://localhost:8080/tools/*
                                                      ↓
                                        MCP Server (8080) → Tool Execution
                                                      ↓
                                            Result Returns to User
```

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- OpenAI API key

### Setup & Run

```bash
# 1. Set your OpenAI API key
export OPENAI_API_KEY=sk-your-api-key-here

# 2. Build the project
cd /path/to/spring-ai-mcp-demo
mvn clean install -DskipTests

# 3. Start both services
./start.sh

# 4. Test it!
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is the weather in London?"}'
```

---

## 📊 Architecture

### Ports
- **MCP Server**: `localhost:8080` (exposes tools via REST)
- **MCP Client**: `localhost:8081` (chat interface with OpenAI)

### Communication Flow

```
User Question: "What is the weather in London?"
       ↓
[MCP Client - Port 8081]
       ↓
ChatController → ChatService
       ↓
OpenAI API (with registered functions)
       ↓
OpenAI decides: "Call getWeather(city='London')"
       ↓
Spring AI executes Function Bean
       ↓
ManualMcpClientConfig.getWeather() → McpServerProxy
       ↓
HTTP POST to localhost:8080/tools/getWeather
       ↓
[MCP Server - Port 8080]
       ↓
ToolController → McpServerConfig.getWeather()
       ↓
Returns: {"city":"London","weather":"Cloudy, 15°C"}
       ↓
Result → OpenAI → Natural Language Response
       ↓
"The weather in London is currently cloudy, 15°C"
```

---

## 🔧 Available Tools

| Tool | Description | Example Question |
|------|-------------|------------------|
| `getCurrentDateTime` | Get current date/time | "What time is it?" |
| `calculator` | Add two numbers | "What is 123 plus 456?" |
| `getWeather` | Get weather for cities | "What's the weather in Tokyo?" |
| `processText` | Text transformations | "Convert HELLO to lowercase" |

---

## 🧪 Testing

### Natural Language Interface (Recommended)

Ask questions naturally - OpenAI decides which function to call:

```bash
# Weather query
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is the weather in London?"}'

# Calculator
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Add 50 and 75"}'

# Current time
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What time is it?"}'

# Text processing
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Make HELLO WORLD lowercase"}'
```

### Direct Server Calls (Bypass OpenAI)

Test the MCP Server directly:

```bash
# Weather
curl -X POST http://localhost:8080/tools/getWeather \
  -H "Content-Type: application/json" \
  -d '{"city": "London"}'

# Calculator
curl -X POST http://localhost:8080/tools/calculator \
  -H "Content-Type: application/json" \
  -d '{"a": 50, "b": 75}'

# Current DateTime
curl -X POST http://localhost:8080/tools/getCurrentDateTime

# List all tools
curl http://localhost:8080/tools/list
```

---

## 🔍 Verify It's Working

### Watch the Logs

When you make a request, you'll see these logs proving the client calls the server:

**MCP Client Logs:**
```
✅ ManualMcpClientConfig initialized with McpServerProxy
✅ ChatService initialized with chat model
✅ Available function beans: getCurrentDateTime, calculator, getWeather, processText
✅ 4 function beans registered - OpenAI can call MCP server tools!

... when request is made ...

INFO  → Sending to OpenAI (functions auto-registered)
INFO  🔧 getWeather function bean called by OpenAI! city=London    ← OpenAI called the function!
INFO  Calling MCP server getWeather for city: London               ← Proxy called server!
```

**MCP Server Logs:**
```
INFO  getWeather tool called for city: London                      ← Server received call!
```

### If You See These Logs = SUCCESS! ✅

The presence of all three log entries proves:
1. ✅ OpenAI called the function bean
2. ✅ Function bean called the proxy
3. ✅ Proxy called the MCP Server
4. ✅ **Client IS calling Server!**

---

## 📁 Project Structure

```
spring-ai-mcp-demo/
├── mcp-server/                          # MCP Server (Port 8080)
│   └── src/main/java/
│       └── com/example/mcpserver/
│           ├── config/
│           │   └── McpServerConfig.java      # Tool definitions
│           └── controller/
│               └── ToolController.java       # REST endpoints
│
├── mcp-client/                          # MCP Client (Port 8081)
│   └── src/main/java/
│       └── com/example/mcpclient/
│           ├── config/
│           │   └── ManualMcpClientConfig.java    # Function beans
│           ├── service/
│           │   ├── ChatService.java              # OpenAI integration
│           │   └── McpServerProxy.java           # HTTP client to server
│           └── controller/
│               └── ChatController.java           # REST API
│
├── start.sh                             # Start both services
├── stop.sh                              # Stop both services
└── test-natural-language.sh             # Test script
```

---

## 🛠️ How It Works

### MCP Server (Port 8080)

**1. Tool Definitions** (`McpServerConfig.java`):
```java
@Bean
@Description("Get the current weather for a specific city")
public Function<WeatherRequest, WeatherResponse> getWeather() {
    return request -> {
        String weather = switch (request.city().toLowerCase()) {
            case "london" -> "Cloudy, 15°C";
            case "tokyo" -> "Rainy, 18°C";
            // ...
        };
        return new WeatherResponse(request.city(), weather);
    };
}
```

**2. REST Endpoints** (`ToolController.java`):
```java
@PostMapping("/tools/getWeather")
public WeatherResponse getWeather(@RequestBody WeatherRequest request) {
    Function<WeatherRequest, WeatherResponse> bean = 
        applicationContext.getBean("getWeather");
    return bean.apply(request);
}
```

### MCP Client (Port 8081)

**1. HTTP Proxy** (`McpServerProxy.java`):
```java
public Map<String, Object> callGetWeather(String city) {
    return restClient.post()
        .uri("/tools/getWeather")
        .body(Map.of("city", city))
        .retrieve()
        .body(Map.class);
}
```

**2. Function Beans** (`ManualMcpClientConfig.java`):
```java
@Bean
@Description("Get the current weather for a specific city")
public Function<WeatherRequest, WeatherResponse> getWeather() {
    return request -> {
        log.info("🔧 getWeather function bean called by OpenAI!");
        Map<String, Object> result = mcpServerProxy.callGetWeather(request.city());
        return new WeatherResponse(
            (String) result.get("city"),
            (String) result.get("weather")
        );
    };
}
```

**3. Function Registration** (`application.properties`):
```properties
spring.ai.openai.chat.options.functions=getCurrentDateTime,calculator,getWeather,processText
```

**4. Chat Service** (`ChatService.java`):
```java
public String chat(String userMessage) {
    // Functions are auto-registered from application.properties
    Prompt prompt = new Prompt(new UserMessage(userMessage));
    ChatResponse response = chatModel.call(prompt);
    return response.getResult().getOutput().getText();
}
```

---

## ❓ Common Questions

### Q: How do I call the functions with curl?

**A:** You don't call them directly! Ask natural language questions:

```bash
# ✅ CORRECT - Natural language
curl -X POST http://localhost:8081/api/chat \
  -d '{"message": "What is the weather in London?"}'

# ❌ WRONG - You can't call function beans directly via client
# (But you CAN call server directly - see "Direct Server Calls" above)
```

### Q: Is the client actually calling the server?

**A:** YES! Check the logs for these three markers:
1. `🔧 function bean called by OpenAI!` (CLIENT)
2. `Calling MCP server` (CLIENT)
3. `tool called for` (SERVER)

### Q: Why HTTP REST instead of MCP protocol?

**A:** Spring AI 1.1.2 has an `extra_body` issue with OpenAI when using the native MCP SSE protocol. Our HTTP REST approach:
- ✅ Works perfectly with OpenAI
- ✅ No startup errors
- ✅ Easier to debug
- ✅ Still achieves the goal: client calls server

---

## 🔧 Adding New Tools

### Step 1: Define Tool on Server

In `mcp-server/config/McpServerConfig.java`:

```java
@Bean
@Description("Your tool description")
public Function<YourRequest, YourResponse> yourTool() {
    return request -> {
        // Implementation
        return new YourResponse(...);
    };
}

public record YourRequest(@Description("Param description") String param) {}
public record YourResponse(String result) {}
```

### Step 2: Add REST Endpoint

In `mcp-server/controller/ToolController.java`:

```java
@PostMapping("/tools/yourTool")
public YourResponse yourTool(@RequestBody YourRequest request) {
    Function<YourRequest, YourResponse> bean = 
        applicationContext.getBean("yourTool");
    return bean.apply(request);
}
```

### Step 3: Add Proxy Method

In `mcp-client/service/McpServerProxy.java`:

```java
public Map<String, Object> callYourTool(String param) {
    return restClient.post()
        .uri("/tools/yourTool")
        .body(Map.of("param", param))
        .retrieve()
        .body(Map.class);
}
```

### Step 4: Add Function Bean

In `mcp-client/config/ManualMcpClientConfig.java`:

```java
@Bean
@Description("Your tool description")
public Function<YourRequest, YourResponse> yourTool() {
    return request -> {
        Map<String, Object> result = mcpServerProxy.callYourTool(request.param());
        return new YourResponse((String) result.get("result"));
    };
}

public record YourRequest(@Description("Param description") String param) {}
public record YourResponse(String result) {}
```

### Step 5: Register Function

In `mcp-client/resources/application.properties`:

```properties
spring.ai.openai.chat.options.functions=getCurrentDateTime,calculator,getWeather,processText,yourTool
```

### Step 6: Rebuild & Test

```bash
mvn clean package -DskipTests
./start.sh
```

---

## 🐛 Troubleshooting

### Issue: 404 Error on Client Startup

**Error:** `McpTransportException: Server Not Found. Status code:404`

**Fix:** The `spring-ai-starter-mcp-client` dependency must be commented out in `mcp-client/pom.xml`:

```xml
<!-- Commented out - we use REST/HTTP instead -->
<!--
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-client</artifactId>
</dependency>
-->
```

### Issue: OpenAI Not Calling Functions

**Check:**
1. Functions listed in `application.properties`?
2. OPENAI_API_KEY set? `echo $OPENAI_API_KEY`
3. Question clear enough? Try: "Use the getWeather tool for London"
4. See startup log: "4 function beans registered"?

### Issue: Server Not Receiving Calls

**Check:**
1. MCP Server running? `curl http://localhost:8080/tools/list`
2. Client logs show "Calling MCP server"?
3. Firewall blocking localhost connections?

### Issue: Functions Not Registered at Startup

**Look for this log:**
```
✅ 4 function beans registered - OpenAI can call MCP server tools!
```

**If missing:**
- Check `ManualMcpClientConfig` has `@Configuration`
- Check function methods have `@Bean` and `@Description`
- Rebuild: `mvn clean package`

---

## 📊 Configuration Files

### MCP Server (`mcp-server/src/main/resources/application.properties`)

```properties
server.port=8080
spring.application.name=mcp-server

# Logging
logging.level.org.springframework.ai=DEBUG
logging.level.com.example.mcpserver=DEBUG
```

### MCP Client (`mcp-client/src/main/resources/application.properties`)

```properties
server.port=8081
spring.application.name=mcp-client

# OpenAI Configuration
spring.ai.openai.api-key=${OPENAI_API_KEY}
spring.ai.openai.chat.options.model=gpt-4o
spring.ai.openai.chat.options.temperature=0.7
spring.ai.openai.chat.options.functions=getCurrentDateTime,calculator,getWeather,processText

# Logging
logging.level.org.springframework.ai=DEBUG
logging.level.com.example.mcpclient=DEBUG
```

---

## 🎯 Key Benefits

### ✅ Advantages of This Approach

- **Client calls server** - Achieves the core goal
- **Natural language interface** - Users ask questions normally
- **AI-powered routing** - OpenAI decides which tool to call
- **Separation of concerns** - Tools defined once on server
- **Easy to debug** - HTTP REST with clear logging
- **No MCP protocol issues** - Avoids Spring AI 1.1.2 limitations
- **Production ready** - Stable and reliable

### ⚠️ Limitations

- **Not using MCP SSE protocol** - Uses HTTP REST instead
- **Manual function registration** - Functions listed in properties
- **No dynamic discovery** - Can't auto-discover new server tools
- **Requires OpenAI** - Can't use without an AI model

---

## 🔄 Future: Native MCP Protocol

When Spring AI fixes the `extra_body` issue, you can migrate to native MCP:

1. Uncomment `spring-ai-starter-mcp-client` dependency
2. Remove `ToolController` (server) and `McpServerProxy` (client)
3. Remove `ManualMcpClientConfig` function beans
4. Add SSE configuration to `application.properties`
5. Let Spring AI auto-discover tools via MCP protocol

But for now, **HTTP REST works perfectly!**

---

## 📝 Scripts

### Start Both Services
```bash
./start.sh
```

### Stop Both Services
```bash
./stop.sh
```

### Test Natural Language Interface
```bash
./test-natural-language.sh
```

### Test Integration
```bash
./test-integration.sh
```

---

## 🎉 Summary

### ✅ Complete Working Integration

- **MCP Server** defines tools and exposes them via REST
- **MCP Client** provides natural language chat interface
- **OpenAI** decides which tools to call based on user questions
- **Function beans** proxy calls from client to server
- **HTTP REST** handles the communication
- **Logging** proves the complete flow

### 🚀 Start Using It

```bash
# 1. Set API key
export OPENAI_API_KEY=sk-your-key

# 2. Start services
./start.sh

# 3. Ask a question
curl -X POST http://localhost:8081/api/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "What is the weather in London?"}'

# 4. Watch the logs - you'll see the complete flow!
```

**Your Java MCP Client successfully calls your Java MCP Server!** 🎊

---

## 📚 Additional Resources

- Spring AI Documentation: https://docs.spring.io/spring-ai/reference/
- OpenAI Function Calling: https://platform.openai.com/docs/guides/function-calling
- Model Context Protocol: https://modelcontextprotocol.io/

---

**Questions? Issues? Check the logs - they tell the complete story!** 🔍

