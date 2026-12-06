package com.fridgechef.recipe;

import com.anthropic.client.AnthropicClient;
import com.anthropic.errors.AnthropicException;
import com.anthropic.models.messages.MessageCreateParams;
import com.anthropic.models.messages.OutputConfig;
import com.anthropic.models.messages.StopReason;
import com.anthropic.models.messages.StructuredMessage;
import com.anthropic.models.messages.StructuredMessageCreateParams;
import com.fridgechef.common.exception.BusinessException;
import com.fridgechef.common.exception.ErrorCode;
import com.fridgechef.recipe.dto.RecipeRecommendResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Claude API 호출만 담당한다. (프롬프트 내용은 RecipeService에서 만든다)
 */
@Slf4j
@Component
public class ClaudeRecipeClient {

    private static final long MAX_TOKENS = 16000L;

    private final AnthropicClient client;
    private final String model;

    public ClaudeRecipeClient(AnthropicClient client, @Value("${claude.model}") String model) {
        this.client = client;
        this.model = model;
    }

    public RecipeRecommendResponse requestRecipes(String systemPrompt, String userPrompt) {
        // outputConfig(클래스)를 지정하면 Claude가 RecipeRecommendResponse 형식의 JSON으로만 답하고,
        // SDK가 그 JSON을 객체로 바로 변환해 준다. (직접 문자열 파싱할 필요 없음)
        StructuredMessageCreateParams<RecipeRecommendResponse> params = MessageCreateParams.builder()
                .model(model)
                .maxTokens(MAX_TOKENS)
                .outputConfig(OutputConfig.builder().effort(OutputConfig.Effort.LOW).build())
                .outputConfig(RecipeRecommendResponse.class)
                .system(systemPrompt)
                .addUserMessage(userPrompt)
                .build();

        try {
            StructuredMessage<RecipeRecommendResponse> response = client.messages().create(params);
            return extractResult(response);
        } catch (AnthropicException e) {
            log.error("Claude API 호출 실패", e);
            throw new BusinessException(ErrorCode.AI_ERROR, e);
        }
    }

    private RecipeRecommendResponse extractResult(StructuredMessage<RecipeRecommendResponse> response) {
        // 거절(refusal)이나 길이 초과로 끝나면 JSON이 완성되지 않으므로 실패로 처리한다.
        boolean finished = response.stopReason()
                .map(reason -> reason.equals(StopReason.END_TURN))
                .orElse(false);
        if (!finished) {
            log.warn("Claude 응답이 정상 종료되지 않음: {}", response.stopReason());
            throw new BusinessException(ErrorCode.AI_ERROR);
        }
        return response.content().stream()
                .flatMap(block -> block.text().stream())
                .map(textBlock -> textBlock.text())
                .findFirst()
                .orElseThrow(() -> new BusinessException(ErrorCode.AI_ERROR));
    }
}
