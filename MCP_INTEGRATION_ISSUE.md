# MCP Integration Issue Summary

## Current Status

✅ **Server Starting Successfully**: MCP Server starts on port 8080  
✅ **Client Starting Successfully**: MCP Client starts on port 8081  
❌ **MCP Tools Not Working**: OpenAI API rejects requests with `extra_body` parameter error

## The Problem

When the MCP client starter (`spring-ai-starter-mcp-client`) is included, Spring AI 1.1.2 automatically tries to integrate MCP tools with OpenAI by sending them in an `extra_body` parameter. However, OpenAI's API doesn't recognize this parameter and returns:

```json
{
  "error": {
    "message": "Unrecognized request argument supplied: extra_body",
    "type": "invalid_request_error"
  }
}
```

## Root Cause

Spring AI 1.1.2's MCP client integration uses `extra_body` to pass MCP tool information to OpenAI, but:

1. OpenAI's official API doesn't support `extra_body` parameter
2. The MCP integration in Spring AI 1.1.2 expects OpenAI to handle tools differently than it actually does
3. This is likely a version incompatibility or incomplete implementation in Spring AI 1.1.2

## Current Workaround

**MCP Client dependency has been commented out** in `mcp-client/pom.xml`:

```xml
<!--  MCP Client - causing extra_body error with OpenAI
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-client</artifactId>
</dependency>
-->
```

This allows the client to start and use OpenAI **without** MCP tool integration.

## What Works Now

✅ MCP Server runs and exposes tools via SSE  
✅ OpenAI ChatModel works for basic chat  
❌ MCP tools are NOT integrated with OpenAI  
❌ Calculator, Weather, and Text Processing tools are NOT available to the AI

## Possible Solutions

### Option 1: Wait for Spring AI Update
Spring AI may release a version that properly supports MCP with OpenAI without the `extra_body` issue.

### Option 2: Use SNAPSHOT Version (Already Tried)
- Spring AI `1.0.0-SNAPSHOT` has similar issues
- Dependencies are unstable and missing
- Not recommended for production

### Option 3: Custom MCP Integration
Manually implement the integration between MCP server tools and OpenAI function calling:
1. Fetch tools from MCP server
2. Convert them to OpenAI function definitions
3. Register them with OpenAI ChatModel using proper function calling API
4. Handle function call responses and execute via MCP server

### Option 4: Use Different AI Model
Some AI models might be better supported by Spring AI's MCP integration:
- Anthropic Claude
- Azure OpenAI (might have different API)
- Local models via Ollama

### Option 5: Use WebFlux MCP Client
The artifact `spring-ai-starter-mcp-client-webflux` exists in 1.1.2. This might work differently:
- Requires converting the application to use WebFlux
- May have different integration approach
- Worth investigating

## Recommended Next Steps

### Immediate: Test Basic OpenAI Without MCP
1. Verify OpenAI works without MCP client dependency ✅ (Done)
2. Confirm chat functionality works
3. Document that MCP integration is not yet working

### Short Term: Investigation Required
1. Check Spring AI GitHub issues for `extra_body` problems
2. Look for examples of MCP + OpenAI in Spring AI 1.1.2
3. Consider filing a bug report if this is unexpected behavior
4. Check if Azure OpenAI has different behavior

### Medium Term: Custom Implementation
If Spring AI doesn't fix this soon:
1. Implement manual MCP tool discovery from server
2. Convert MCP tools to OpenAI function schemas
3. Register functions with OpenAI using standard function calling
4. Handle tool execution by proxying to MCP server

## Configuration Files Status

### mcp-server/pom.xml
```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-mcp-server</artifactId>
</dependency>
```
✅ Server dependency works correctly

### mcp-client/pom.xml  
```xml
<dependency>
    <groupId>org.springframework.ai</groupId>
    <artifactId>spring-ai-starter-model-openai</artifactId>
</dependency>
<!-- MCP client commented out due to extra_body issue -->
```
⚠️ MCP client commented out

### Spring AI Version
```xml
<spring-ai.version>1.1.2</spring-ai.version>
```
✅ Using stable release 1.1.2

## Error Log Example

```
org.springframework.ai.retry.NonTransientAiException: HTTP 400 - {
  "error": {
    "message": "Unrecognized request argument supplied: extra_body",
    "type": "invalid_request_error",
    "param": null,
    "code": null
  }
}
  at org.springframework.ai.openai.api.OpenAiApi.chatCompletionEntity(OpenAiApi.java:214)
  at org.springframework.ai.openai.OpenAiChatModel.lambda$internalCall$1(OpenAiChatModel.java:200)
  at org.springframework.ai.openai.OpenAiChatModel.call(OpenAiChatModel.java:182)
```

## Project Status

| Component | Status | Notes |
|-----------|--------|-------|
| Build | ✅ Success | All modules compile |
| MCP Server | ✅ Running | Port 8080, SSE enabled |
| MCP Client | ✅ Running | Port 8081 |
| OpenAI Integration | ✅ Working | Basic chat only |
| MCP Tool Integration | ❌ Not Working | extra_body error |
| Tests | ❌ Failing | All tests fail due to MCP issue |

## Conclusion

The project successfully demonstrates a multi-module Spring Boot setup with MCP server and OpenAI client, but the automatic MCP tool integration is blocked by a compatibility issue between Spring AI 1.1.2's MCP implementation and OpenAI's API.

The MCP server works correctly and can expose tools via SSE. The OpenAI client works for basic chat. However, connecting them automatically via Spring AI's MCP client starter currently fails.

Further investigation or a Spring AI update is needed to resolve the `extra_body` parameter issue.

---
**Date**: January 5, 2026  
**Spring AI Version**: 1.1.2  
**Issue**: `extra_body` parameter rejected by OpenAI API

