package com.barber.ai.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "lmstudio")
@Data
public class LmStudioProperties {
    private String apiUrl = "http://localhost:1234/v1";
    private String modelName = "qwen2.5-1.5b-instruct";
    private int maxIterations = 3;
}
