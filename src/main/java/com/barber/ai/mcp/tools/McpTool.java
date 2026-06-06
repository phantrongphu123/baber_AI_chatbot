package com.barber.ai.mcp.tools;

public interface McpTool {
    String getName();
    String getDescription();
    String getParametersJsonSchema();
    String execute(String argumentsJson);
}
