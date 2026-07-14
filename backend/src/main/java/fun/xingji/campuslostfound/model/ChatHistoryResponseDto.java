package fun.xingji.campuslostfound.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 对话历史列表响应 DTO。
 *
 * <p>将后端 {@code chat_his_msg} 表按 chatId 分组聚合后的会话列表，
 * 字段与前端 {@code IHistoryItem} 类型对齐，支持多设备同步。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatHistoryResponseDto {

    /** 对话唯一标识（UUID 格式） */
    private String chatId;

    /** 该对话的所有消息列表 */
    private List<ChatMessageItem> messages;

    /** 更新日期，格式：yyyy-MM-dd */
    private String updateDate;

    /** 更新时间，格式：HH:mm */
    private String updateTime;

    /**
     * 该会话使用的模型标签（对应前端 ModelOption.label）。
     * <p>取自该会话最新一条 USER 消息的 model 字段。
     * 旧数据可能为 null，前端将 fallback 到当前选中模型。
     */
    private String model;

    /**
     * 会话最新消息的 id，用于排序。
     * <p>当 updateDate/updateTime 相同时（表无时间字段，均返回当前时间），
     * 按 latestMsgId 降序确保稳定排序——id 越大消息越新，会话应排在前面。
     */
    private Long latestMsgId;

    /**
     * 单条消息项。
     *
     * <p>对应前端 {@code IMessage} 结构，将数据库的 typeRole 映射为 from 字段。
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChatMessageItem {

        /** 消息角色："user" 或 "assistant" */
        private String from;

        /** 消息内容（文本或 JSON 对象） */
        private Object content;
    }
}
