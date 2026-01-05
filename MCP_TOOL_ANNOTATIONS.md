# MCP Tool Annotations in Spring AI 1.1.2

## Summary

In **Spring AI 1.1.2**, MCP server tools are NOT defined with `@Tool` or `@McpTool` annotations. Instead, they use the standard Spring Framework approach with `@Bean` and `@Description` annotations.

## The Correct Approach

### Tool Definition Pattern

```java
@Bean
@Description("Description of what the tool does")
public Function<RequestType, ResponseType> toolName() {
    return request -> {
        // Tool implementation
        return response;
    };
}
```

### Complete Example

```java
@Configuration
public class McpServerConfig {

    @Bean
    @Description("Add two numbers together and return the result")
    public Function<CalculatorRequest, CalculatorResponse> calculator() {
        return request -> {
            double result = request.a() + request.b();
            return new CalculatorResponse(result, "Result: " + result);
        };
    }
    
    public record CalculatorRequest(
        @Description("The first number") double a,
        @Description("The second number") double b
    ) {}
    
    public record CalculatorResponse(
        @Description("The sum") double result,
        @Description("Message") String message
    ) {}
}
```

## How It Works

1. **Spring AI MCP Server Starter** (`spring-ai-starter-mcp-server`) automatically discovers all `Function<?, ?>` beans
2. The `@Description` annotation provides metadata about the tool and its parameters
3. MCP Server exposes these functions as tools via SSE endpoint (`/mcp/sse`)
4. MCP Clients can discover and call these tools

## Why Not @Tool or @McpTool?

These annotations **do not exist** in Spring AI 1.1.2's MCP implementation. The framework uses:

- **`@Bean`** - Standard Spring annotation to register the function
- **`@Description`** - Standard Spring annotation (from `org.springframework.context.annotation.Description`)

This is a Spring-native approach that doesn't require custom MCP-specific annotations.

## Tool Discovery Process

```
1. Spring Boot starts
2. MCP Server Starter scans for @Bean functions
3. Functions with @Description are registered as MCP tools
4. Tool metadata (name, description, parameters) extracted from:
   - Bean name → Tool name
   - @Description on bean → Tool description
   - @Description on record params → Parameter descriptions
5. Tools exposed via SSE at /mcp/sse endpoint
```

## Parameter Descriptions

You can add descriptions to function parameters using `@Description` on record fields:

```java
public record MyRequest(
    @Description("Description of first param") String param1,
    @Description("Description of second param") int param2
) {}
```

## Tool Naming

The tool name is derived from:
1. The bean method name (e.g., `calculator()` → tool name "calculator")
2. Or explicitly via `@Bean(name = "customName")`

## Verification

To verify your tools are registered, check the MCP Server logs on startup. You should see the tools being registered by the MCP autoconfiguration.

## Alternative: Class-Based Tools

You can also define tools as separate classes:

```java
@Component
public class CalculatorTool implements Function<CalculatorRequest, CalculatorResponse> {
    
    @Override
    @Description("Add two numbers")
    public CalculatorResponse apply(CalculatorRequest request) {
        double result = request.a() + request.b();
        return new CalculatorResponse(result, "Success");
    }
}
```

Spring will automatically discover this as a bean and register it as an MCP tool.

## Important Notes

1. **No @Tool annotation exists** in Spring AI 1.1.2
2. Use `@Bean` + `@Description` for function-based tools
3. Use `@Component` + `@Description` for class-based tools
4. The `@Description` annotation is from Spring Framework, not Spring AI
5. Tool names come from bean names
6. Parameter descriptions use `@Description` on record fields

## When @Tool Might Appear

In future versions of Spring AI or in different contexts (like direct function calling with OpenAI), you might see `@Tool` or similar annotations. But for **MCP Server in Spring AI 1.1.2**, the pattern is:

**`@Bean` + `@Description` + `Function<Request, Response>`**

---

## Current Implementation

Our MCP server now has three properly annotated tools:

1. **calculator** - Adds two numbers
2. **getWeather** - Returns weather for cities
3. **processText** - Text transformations

All using the `@Bean` + `@Description` pattern that Spring AI 1.1.2's MCP server expects.

