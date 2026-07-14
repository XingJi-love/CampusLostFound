package fun.xingji.campuslostfound.llm.reasoning;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fun.xingji.campuslostfound.model.ChatResponseDto;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * DeepSeek 推理内容捕获服务。
 *
 * <p>通过直接调用 DeepSeek OpenAI 兼容接口的流式 API，
 * 捕获完整的 {@code reasoning_content}（深度思考过程）和 {@code content}（最终回答）。
 *
 * <p>此服务绕过 langchain4j 的 @AiService 抽象层，直接使用 HTTP 调用
 * 以确保能够获取 DeepSeek 特有的 reasoning_content 字段。
 */
@Slf4j
@Service
public class DeepSeekReasoningService {

    @Value("${deepseek.api-key}")
    private String apiKey;

    @Value("${deepseek.base-url}")
    private String baseUrl;

    @Value("${deepseek.model-name}")
    private String modelName;

    @Value("${deepseek.reasoning-effort:low}")
    private String reasoningEffort;

    private RestTemplate restTemplate;
    private ObjectMapper objectMapper;

    @PostConstruct
    public void init() {
        // 配置超时：连接5秒，读取120秒（DeepSeek推理可能较慢）
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(120_000);
        this.restTemplate = new RestTemplate(factory);
        this.objectMapper = new ObjectMapper();
        log.info("[DeepSeekReasoning] 初始化完成, baseUrl={}, modelName={}, reasoningEffort={}, apiKey={}***",
                baseUrl, modelName, reasoningEffort, apiKey != null && apiKey.length() > 8
                        ? apiKey.substring(0, 8) : "NULL_OR_EMPTY");
    }

    /**
     * 发送聊天请求并捕获推理内容和回答内容。
     *
     * @param userMessage 用户消息
     * @param systemPrompt 系统提示词（可选）
     * @return 包含 content 和 reasoningContent 的响应对象
     */
    public ChatResponseDto chatWithReasoning(String userMessage, String systemPrompt) {
        log.info("[DeepSeekReasoning] 开始请求，消息长度: {}, 系统提示词: {}", userMessage.length(),
                systemPrompt != null ? "有" : "无");

        try {
            // 构建请求体
            Map<String, Object> requestBody = new HashMap<>();
            requestBody.put("model", modelName);
            requestBody.put("stream", true);
            requestBody.put("reasoning_effort", reasoningEffort);

            // 构建消息列表
            List<Map<String, String>> messages = new ArrayList<>();

            if (systemPrompt != null && !systemPrompt.isEmpty()) {
                Map<String, String> systemMsg = new HashMap<>();
                systemMsg.put("role", "system");
                systemMsg.put("content", systemPrompt);
                messages.add(systemMsg);
            }

            Map<String, String> userMsg = new HashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);
            messages.add(userMsg);

            requestBody.put("messages", messages);

            // 设置请求头
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            HttpEntity<String> entity = new HttpEntity<>(
                    objectMapper.writeValueAsString(requestBody),
                    headers
            );

            // 发送流式请求
            String url = baseUrl + "/chat/completions";
            log.info("[DeepSeekReasoning] 发送请求到: {}", url);

            long startTime = System.currentTimeMillis();
            ResponseEntity<String> response = restTemplate.postForEntity(url, entity, String.class);
            long elapsed = System.currentTimeMillis() - startTime;

            log.info("[DeepSeekReasoning] 响应状态: {}, 耗时: {}ms, 响应体长度: {}",
                    response.getStatusCode(), elapsed,
                    response.getBody() != null ? response.getBody().length() : 0);

            // 解析 SSE 流式响应
            return parseSseresponse(response.getBody());

        } catch (Exception e) {
            log.error("[DeepSeekReasoning] 请求失败! 异常类型: {}, 消息: {}",
                    e.getClass().getSimpleName(), e.getMessage(), e);
            // 降级：返回错误信息作为普通回答
            return ChatResponseDto.of("推理服务异常: " + e.getMessage());
        }
    }

    /**
     * 解析 SSE 流式响应，提取 reasoning_content 和 content。
     */
    private ChatResponseDto parseSseresponse(String responseBody) {
        StringBuilder reasoningContent = new StringBuilder();
        StringBuilder content = new StringBuilder();

        if (responseBody == null || responseBody.isEmpty()) {
            return ChatResponseDto.of("");
        }

        // SSE 格式：每个事件以 "data: " 开头，以 "\n\n" 分隔
        String[] events = responseBody.split("\n\n");

        for (String event : events) {
            if (!event.startsWith("data: ")) {
                continue;
            }

            String data = event.substring(6).trim();

            // 结束标记
            if ("[DONE]".equals(data)) {
                break;
            }

            try {
                JsonNode root = objectMapper.readTree(data);
                JsonNode choices = root.path("choices");

                if (choices.isArray() && !choices.isEmpty()) {
                    JsonNode delta = choices.get(0).path("delta");

                    // 提取 reasoning_content（DeepSeek 深度思考内容）
                    if (delta.has("reasoning_content")) {
                        String rc = delta.get("reasoning_content").asText("");
                        reasoningContent.append(rc);
                    }

                    // 提取 content（最终回答内容）
                    if (delta.has("content")) {
                        String c = delta.get("content").asText("");
                        content.append(c);
                    }
                }
            } catch (Exception e) {
                log.warn("[DeepSeekReasoning] 解析SSE事件失败: {}", event, e);
            }
        }

        String resultContent = content.toString();
        String resultReasoning = reasoningContent.toString();

        log.info("[DeepSeekReasoning] 响应完成, content长度={}, reasoning长度={}",
                resultContent.length(), resultReasoning.length());

        return ChatResponseDto.of(resultContent, resultReasoning.isEmpty() ? null : resultReasoning);
    }
}
