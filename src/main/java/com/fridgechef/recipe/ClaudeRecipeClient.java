package com.fridgechef.recipe;

import com.anthropic.client.AnthropicClient;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.StructuredMessage;
import com.anthropic.models.messages.StructuredMessageCreateParams;
import com.fridgechef.common.constant.RecipePolicy;
import com.fridgechef.recipe.dto.RecipeRecommendResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Claude API 호출만 담당한다. (프롬프트 내용과 사용량 제한은 RecipeService에서 처리)
 * API 오류(AnthropicException)는 호출한 쪽에서 처리하도록 그대로 던진다.
 */
@Slf4j
@Component
public class ClaudeRecipeClient {

    private final AnthropicClient client;
    private final String model;

    public ClaudeRecipeClient(AnthropicClient client, @Value("${claude.model}") String model) {
        this.client = client;
        this.model = model;
    }

    public ClaudeRecipeResult requestRecipes(String systemPrompt, String userPrompt) {
        // outputConfig(클래스)를 지정하면 Claude가 RecipeRecommendResponse 형식의 JSON으로만 답하고,
        // SDK가 그 JSON을 객체로 바로 변환해 준다. (직접 문자열 파싱할 필요 없음)
        StructuredMessageCreateParams<RecipeRecommendResponse> params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(RecipePolicy.MAX_OUTPUT_TOKENS)
                .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.LOW).build())
                .outputConfig(RecipeRecommendResponse.class)
                .system(systemPrompt)
                .addUserMessage(userPrompt)
                .build();

        StructuredMessage<RecipeRecommendResponse> response = client.messages().create(params);
        long inputTokens = response.usage().inputTokens();
        long outputTokens = response.usage().outputTokens();
        return new ClaudeRecipeResult(extractRecommendation(response), inputTokens, outputTokens);
    }

    private RecipeRecommendResponse extractRecommendation(StructuredMessage<RecipeRecommendResponse> response) {
        // 거절(refusal)이나 길이 초과(max_tokens)로 끝나면 JSON이 완성되지 않으므로 결과 없음으로 처리한다.
        boolean finished = response.stopReason()
                .map(reason -> reason.equals(StopReason.END_TURN))
                .orElse(false);
        if (!finished) {
            log.warn("Claude 응답이 정상 종료되지 않음: {}", response.stopReason());
            return null;
        }
        return response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(textBlock -> textBlock.text())
                .findFirst()
                .orElse(null);
    }
}
