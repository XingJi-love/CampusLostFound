package fun.xingji.campuslostfound.sys.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.memory.chat.ChatMemoryProvider;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.openai.OpenAiChatModel;
import dev.langchain4j.model.openai.OpenAiStreamingChatModel;
import fun.xingji.campuslostfound.llm.store.RedisChatMemoryStore;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * LLM（大模型）相关配置类。
 *
 * <p>本配置主要负责构建 langchain4j 的对话记忆提供者（{@link ChatMemoryProvider}），
 * 使每个会话都能拥有独立、可窗口截断、持久化到 Redis 的多轮对话记忆。
 */
@Configuration
public class LLMConfig {

    /**
     * 基于 Redis 的对话记忆存储实现，由 Spring 注入。
     * 负责将聊天消息读写到 Redis（见 {@link RedisChatMemoryStore}）
     */
    @Resource
    private RedisChatMemoryStore redisChatMemoryStore;

    /**
     * 注册一个“窗口式”对话记忆提供者 Bean，名称为 {@code windowChatMemoryProvider}。
     *
     * <p>{@link ChatMemoryProvider} 是一个函数式接口：每当 langchain4j 需要某个
     * 会话（chatId）的记忆时，会调用它来创建一个 {@link MessageWindowChatMemory}。
     * 窗口式记忆只保留最近 N 条消息，超出部分会被丢弃，从而控制上下文长度与 token 消耗。
     *
     * @return 根据 chatId 动态构建会话记忆的提供者
     */
    @Bean("windowChatMemoryProvider")
    public ChatMemoryProvider chatMemoryProvider() {
        return chatId -> MessageWindowChatMemory.builder()
                // 绑定当前会话 ID，确保不同会话的记忆相互隔离
                .id(chatId)
                // 窗口内最多保留 28 条消息（含用户、AI、系统消息）
                .maxMessages(28)
                // 使用 Redis 作为底层存储，实现记忆的持久化与跨重启保留
                .chatMemoryStore(redisChatMemoryStore)
                // 始终将系统提示词固定在消息列表第一位，防止被窗口裁剪掉
                .alwaysKeepSystemMessageFirst(true)
                .build();
    }

    /**
     * 注册 DeepSeek 聊天模型 Bean，名称为 {@code deepseekChatModel}。
     *
     * <p>DeepSeek API 兼容 OpenAI 接口格式，通过 {@link OpenAiChatModel} 创建，
     * 供 {@link fun.xingji.campuslostfound.llm.aiservice.DeepSeekLostAssistant} 和
     * {@link fun.xingji.campuslostfound.llm.aiservice.DeepSeekFoundAssistant} 使用。
     *
     * @param apiKey   DeepSeek API Key，从配置文件读取
     * @param baseUrl  DeepSeek API 基础地址
     * @param modelName 使用的模型名称
     * @return 配置好的 DeepSeek ChatModel 实例
     */
    @Bean("deepseekChatModel")
    public ChatModel deepseekChatModel(
            @Value("${deepseek.api-key}") String apiKey,
            @Value("${deepseek.base-url}") String baseUrl,
            @Value("${deepseek.model-name}") String modelName) {
        return OpenAiChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .build();
    }

    /**
     * 注册 DeepSeek 流式聊天模型 Bean，名称为 {@code deepseekStreamingChatModel}。
     *
     * <p>用于捕获深度思考（reasoning_content）内容。
     * 通过流式接口逐 token 读取响应，可获取完整的思考过程和最终回答。
     *
     * @param apiKey   DeepSeek API Key
     * @param baseUrl  DeepSeek API 基础地址
     * @param modelName 模型名称
     * @return 配置好的流式 ChatModel 实例
     */
    @Bean("deepseekStreamingChatModel")
    public OpenAiStreamingChatModel deepseekStreamingChatModel(
            @Value("${deepseek.api-key}") String apiKey,
            @Value("${deepseek.base-url}") String baseUrl,
            @Value("${deepseek.model-name}") String modelName) {
        return OpenAiStreamingChatModel.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .modelName(modelName)
                .logRequests(true)
                .logResponses(true)
                .build();
    }
}