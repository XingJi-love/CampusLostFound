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
 * 失物服务：事务管理角色。
 *
 * <p>基于 langchain4j 的 {@link AiService} 声明式 AI 接口。
 * langchain4j 会在运行时自动为该接口生成代理实现，无需手写调用代码。
 *
 * <p>当前配置使用：
 * <ul>
 *   <li>同步聊天模型 {@code qwenChatModel}（阿里云通义千问）</li>
 *   <li>窗口式聊天记忆提供者 {@code windowChatMemoryProvider}，
 *       底层是 Redis 持久化的 {@code RedisChatMemoryStore}，支持多轮对话上下文</li>
 *   <li>系统提示词从 classpath 资源文件 {@code /prompt/sys/LostRegister.md} 加载</li>
 * </ul>
 */
@AiService(
        wiringMode = AiServiceWiringMode.EXPLICIT,
        chatModel = "qwenChatModel", // 采用同步模式，指定通义千问聊天模型
        chatMemoryProvider = "windowChatMemoryProvider", // 指定持久化存储对象，维持多轮对话记忆
        tools = {"lostFoundTools"} // 指定工具的bean名称
)
public interface LostAssistant {

    /**
     * 意图分析：接收用户消息，大模型依据系统提示词分析用户意图。
     *
     * <p>系统提示词定义了四种意图：
     * <ol>
     *   <li>失物登记 —— 用户遗失了物品需要登记</li>
     *   <li>招领登记（找到失物登记）—— 用户捡到/发现了失物</li>
     *   <li>失物查询 —— 用户想查找失物相关信息</li>
     *   <li>其他 —— 与失物招领无关的闲聊或一般咨询</li>
     * </ol>
     *
     * <p>返回的 {@link IntentionDto} 中同时包含意图编号（intention）、大模型回复文本（response）、
     * 联系手机号（phone）等结构化字段。
     *
     * @param sessionId   会话 ID，用于区分不同用户的对话记忆；{@link MemoryId} 指其值决定
     *                    langchain4j 从哪个记忆窗口读取/写入聊天记录
     * @param userMessage 用户输入的自然语言内容；{@link UserMessage} 指其将作为本轮对话的用户消息
     * @return 包含意图分析结果、应答文本等信息的 DTO
     */
    @SystemMessage(fromResource = "/prompt/sys/LostRegister.md")
    IntentionDto intention(@MemoryId String sessionId, @UserMessage String userMessage);

    // 失物登记
    @SystemMessage(fromResource = "/prompt/sys/LostRegister.md")
    LostRegisterDto lostRegister(@MemoryId String sessionId, @UserMessage String userMessage);

    // 失物查询
    @SystemMessage(fromResource = "/prompt/sys/LostMatch.md")
    MatchResult lostQuery(@MemoryId String sessionId, @UserMessage String userMessage);
}
