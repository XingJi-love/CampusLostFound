package fun.xingji.campuslostfound.llm.aiservice;


import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;
import dev.langchain4j.service.spring.AiServiceWiringMode;
import fun.xingji.campuslostfound.model.FoundRegisterDto;

/**
 * DeepSeek 版招领服务。
 *
 * <p>基于 langchain4j 的 {@link AiService} 声明式 AI 接口，底层使用
 * {@code deepseekChatModel}（DeepSeek deepseek-v4-pro 模型）。
 *
 * <p>功能与 {@link FoundAssistant} 完全一致，仅底层模型不同。
 */
@AiService(wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "deepseekChatModel",
        chatMemoryProvider = "windowChatMemoryProvider")
public interface DeepSeekFoundAssistant extends FoundAssistant {

    /** 招领登记 */
    @SystemMessage(fromResource = "/prompt/sys/FoundRegister.md")
    FoundRegisterDto foundRegister(@MemoryId String sessionId, @UserMessage String userMessage);
}
