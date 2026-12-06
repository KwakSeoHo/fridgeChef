package com.fridgechef.recipe;

import com.anthropic.client.AnthropicClient;
import com.anthropic.client.okhttp.AnthropicOkHttpClient;
import com.fridgechef.common.constant.RecipePolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class ClaudeConfig {

    @Bean
    public AnthropicClient anthropicClient(@Value("${claude.api-key}") String apiKey) {
        return AnthropicOkHttpClient.builder()
                .apiKey(apiKey)
                .timeout(Duration.ofSeconds(RecipePolicy.API_TIMEOUT_SECONDS))
                .maxRetries(RecipePolicy.API_MAX_RETRIES)
                .build();
    }
}
