package dev.flexmodel.apps.ai;

import dev.flexmodel.common.FlexmodelConfig;
import dev.langchain4j.model.chat.DisabledStreamingChatModel;
import dev.langchain4j.model.chat.StreamingChatModel;
import dev.langchain4j.model.chat.listener.ChatModelListener;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Any;
import jakarta.enterprise.inject.Instance;
import jakarta.enterprise.inject.Produces;
import jakarta.inject.Inject;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;

import java.time.Duration;

/**
 * 使用 Flexmodel 的可选配置创建流式模型，并启用 returnThinking，使 OpenAI 兼容供应商（如 DeepSeek reasoner）的
 * reasoning_content 解析为 {@code ChatEvent.PartialThinkingEvent}。
 * sendThinking 保持默认关闭：推理内容不回传供应商，避免其拒绝携带 reasoning 的请求。
 */
@ApplicationScoped
public class AiStreamingModelProducer {
  private static final String DEFAULT_BASE_URL = "https://api.openai.com/v1";

  // 与扩展默认装配一致，注入全部 ChatModelListener，保留指标与追踪能力。
  @Any
  @Inject
  Instance<ChatModelListener> listeners;

  @Inject
  FlexmodelConfig flexmodelConfig;

  @Produces
  public StreamingChatModel streamingChatModel() {
    Config config = ConfigProvider.getConfig();
    var ai = flexmodelConfig.ai();
    String apiKey = ai.configuredApiKey().orElse(null);
    if (apiKey == null) return new DisabledStreamingChatModel();
    var builder = OpenAiStreamingChatModel.builder()
      .baseUrl(ai.baseUrl().orElse(DEFAULT_BASE_URL))
      .apiKey(apiKey)
      .modelName(ai.model().orElse("gpt-4o-mini"))
      .temperature(config.getOptionalValue("quarkus.langchain4j.openai.chat-model.temperature", Double.class)
        .orElse(null))
      .timeout(config.getOptionalValue("quarkus.langchain4j.openai.timeout", Duration.class)
        .orElse(Duration.ofSeconds(60)))
      .logRequests(config.getOptionalValue("quarkus.langchain4j.log-requests", Boolean.class).orElse(false))
      .logResponses(config.getOptionalValue("quarkus.langchain4j.log-responses", Boolean.class).orElse(false))
      .listeners(listeners.stream().toList())
      .returnThinking(true);
    // 可选输出上限与思考投入度，与扩展 recorder 的装配行为一致；未配置不发送该字段。
    config.getOptionalValue("quarkus.langchain4j.openai.chat-model.max-tokens", Integer.class)
      .ifPresent(builder::maxTokens);
    config.getOptionalValue("quarkus.langchain4j.openai.chat-model.max-completion-tokens", Integer.class)
      .ifPresent(builder::maxCompletionTokens);
    config.getOptionalValue("quarkus.langchain4j.openai.chat-model.reasoning-effort", String.class)
      .ifPresent(builder::reasoningEffort);
    return builder.build();
  }
}
