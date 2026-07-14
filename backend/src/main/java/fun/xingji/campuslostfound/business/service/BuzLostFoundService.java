package fun.xingji.campuslostfound.business.service;

import fun.xingji.campuslostfound.model.ChatHistoryResponseDto;
import fun.xingji.campuslostfound.model.ChatResponseDto;

import java.util.List;

/**
 * 失物招领业务服务接口。
 *
 * <p>定义失物招领场景的核心业务方法，接收用户会话 ID 和自然语言输入，
 * 完成意图识别并返回 AI 生成的应答（含可选的深度思考内容）。
 */
public interface BuzLostFoundService {

    /**
     * 处理失物招领相关的用户意图。
     *
     * @param sessionId   会话唯一标识，用于区分不同用户的对话上下文及对话记忆隔离
     * @param userMessage 用户在聊天中发送的自然语言文本
     * @return 包含大模型应答内容的响应对象
     */
    ChatResponseDto doWithLostFound(String sessionId, String userMessage);

    /**
     * 处理失物招领相关的用户意图（支持指定模型）。
     *
     * @param sessionId   会话唯一标识
     * @param userMessage 用户在聊天中发送的自然语言文本
     * @param model       模型名称，如 "deepseek-v4-pro"；为 null 或空时使用默认模型（通义千问）
     * @return 包含应答内容和推理内容（DeepSeek 模型）的响应对象
     */
    ChatResponseDto doWithLostFound(String sessionId, String userMessage, String model);

    /**
     * 处理失物招领相关的用户意图（支持指定模型 + 模型标签存储）。
     *
     * @param sessionId   会话唯一标识
     * @param userMessage 用户在聊天中发送的自然语言文本
     * @param model       模型名称，如 "deepseek-v4-pro"；为 null 或空时使用默认模型（通义千问）
     * @param modelLabel  模型标签（对应前端 ModelOption.label），仅用于历史记录存储，不影响模型选择；可为 null/空
     * @return 包含应答内容和推理内容（DeepSeek 模型）的响应对象
     */
    ChatResponseDto doWithLostFound(String sessionId, String userMessage, String model, String modelLabel);

    /**
     * 删除指定对话的所有聊天历史记录。
     *
     * @param chatId 对话唯一标识
     */
    void deleteChatHistory(String chatId);

    /**
     * 获取所有对话历史列表（按 chatId 分组聚合）。
     *
     * <p>从 {@code chat_his_msg} 表查询所有消息记录，按 chatId 分组后聚合为会话列表，
     * 每个会话包含完整的消息数组和最新更新时间。
     *
     * @return 对话历史列表，按更新时间倒序排列
     */
    List<ChatHistoryResponseDto> getChatHistoryList();
}
