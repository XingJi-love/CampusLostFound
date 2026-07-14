package fun.xingji.campuslostfound.llm.aiservice;


import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import fun.xingji.campuslostfound.model.IntentionDto;
import fun.xingji.campuslostfound.model.LostRegisterDto;
import fun.xingji.campuslostfound.model.MatchResult;

/**
 * DeepSeek 版失物服务。
 *
 * <p>基于 langchain4j 的 {@link AiService} 声明式 AI 接口，底层使用
 * {@code deepseekChatModel}（DeepSeek deepseek-v4-pro 模型）。
 *
 * <p>功能与 {@link LostAssistant} 完全一致，仅底层模型不同，
 * 提供用户选择不同大模型的能力。
 *
 * <p>当前配置使用：
 * <ul>
 *   <li>聊天模型 {@code deepseekChatModel}（DeepSeek V4 Pro）</li>
 *   <li>窗口式聊天记忆提供者 {@code windowChatMemoryProvider}</li>
 *   <li>系统提示词从 classpath 资源文件加载（与 Qwen 版共享同一套 prompt 模板）</li>
 * </ul>
 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "deepseekChatModel",
        chatMemoryProvider = "windowChatMemoryProvider",
        tools = {"lostFoundTools"}
)
public interface DeepSeekLostAssistant extends LostAssistant {

    /**
     * 意图分析：接收用户消息，DeepSeek 大模型分析用户意图。
     *
     * @param sessionId   会话 ID
     * @param userMessage 用户输入的自然语言内容
     * @return 包含意图分析结果、应答文本等信息的 DTO
     */
    @SystemMessage(fromResource = "/prompt/sys/LostRegister.md")
    IntentionDto intention(@MemoryId String sessionId, @UserMessage String userMessage);

    /** 失物登记 */
    @SystemMessage(fromResource = "/prompt/sys/LostRegister.md")
    LostRegisterDto lostRegister(@MemoryId String sessionId, @UserMessage String userMessage);

    /** 失物查询（匹配度分析） */
    @SystemMessage(fromResource = "/prompt/sys/LostMatch.md")
    MatchResult lostQuery(@MemoryId String sessionId, @UserMessage String userMessage);
}
