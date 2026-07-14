package fun.xingji.campuslostfound.business.controller;

import fun.xingji.campuslostfound.business.service.BuzLostFoundService;
import fun.xingji.campuslostfound.model.ChatHistoryResponseDto;
import fun.xingji.campuslostfound.model.ChatResponseDto;
import jakarta.annotation.Resource;

import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 失物招领前端控制器。
 *
 * <p>对外暴露 RESTful 接口，接收用户自然语言输入，交由业务层完成意图分析、
 * 失物登记/招领登记/查询等处理，最终返回大模型生成的应答文本。
 *
 * <p>支持通过 {@code model} 参数选择底层 AI 模型：
 * <ul>
 *   <li>不传或传空 → 使用默认的通义千问 (qwen-max)</li>
 *   <li>传 "deepseek-v4-pro" → 使用 DeepSeek V4 Pro 模型（含深度思考内容）</li>
 * </ul>
 */
@RestController
public class LostFoundController {

    /**
     * 失物招领业务服务，封装了意图路由、数据持久化等核心逻辑。
     */
    @Resource
    private BuzLostFoundService buzLostFoundService;

    /**
     * 失物招领助手——用户自然语言聊天接口。
     *
     * @param sessionId   会话 Id，用于区分多用户/多会话，默认值为 USER111
     * @param userMessage 用户发送的聊天内容（自然语言问题描述）
     * @param model       可选，指定使用的模型名称；为空时使用默认的通义千问
     * @param modelLabel  可选，模型标签（对应前端 ModelOption.label），仅用于历史记录存储，不影响模型选择
     * @return 包含应答内容和推理内容的 JSON 对象（DeepSeek 模型含 reasoningContent）
     */
    @GetMapping("/help")
    public ChatResponseDto chat(
            @RequestParam(name = "sessionId", defaultValue = "USER111") String sessionId,
            @RequestParam(value = "chat") String userMessage,
            @RequestParam(value = "model", required = false, defaultValue = "") String model,
            @RequestParam(value = "modelLabel", required = false, defaultValue = "") String modelLabel)
    {
        return buzLostFoundService.doWithLostFound(sessionId, userMessage, model, modelLabel);
    }

    /**
     * 删除指定对话的所有聊天记录。
     *
     * @param chatId 对话唯一标识（UUID格式）
     */
    @DeleteMapping("/history/{chatId}")
    public void deleteHistory(@PathVariable("chatId") String chatId) {
        buzLostFoundService.deleteChatHistory(chatId);
    }

    /**
     * 获取所有对话历史列表。
     *
     * <p>从数据库 {@code chat_his_msg} 表查询并按 {@code chatId} 分组聚合，
     * 返回完整的会话历史列表，供前端展示"对话历史"页面。
     *
     * @return 对话历史列表，按更新时间倒序排列
     */
    @GetMapping("/history")
    public List<ChatHistoryResponseDto> getHistoryList() {
        return buzLostFoundService.getChatHistoryList();
    }
}
