package com.barber.ai.mcp.tools;

import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class ToolRegistry {
    private final Map<String, McpTool> tools = new HashMap<>();

    public ToolRegistry(List<McpTool> toolList) {
        for (McpTool tool : toolList) {
            tools.put(tool.getName(), tool);
        }
    }

    public McpTool getTool(String name) {
        return tools.get(name);
    }

    public List<McpTool> getAllTools() {
        return List.copyOf(tools.values());
    }
}
