package fun.xingji.campuslostfound.sys.constant;

public class ConstantsKey {

    //失物招领，聊天key
    public static final String CHAT_HISTORY_STREAM = "CHAT:HISTORY:STREAM";
    public static final String  CHAT_GROUPNAME = "CHAT-GROUP";
    public static final String  CHAT_CONSUMERNAME = "CONSUMER-1";

    /** 已删除对话的chatId集合（Redis SortedSet），消费者写入MySQL前先检查此Set */
    public static final String DELETED_CHAT_IDS_SET = "CHAT:DELETED:CHATIDS";

    /** 已删除chatId的保留天数（超过此天数后自动清理）*/
    public static final int DELETED_CHAT_IDS_TTL_DAYS = 7;

    /** Redis Stream 中存储模型标签的字段名（对应前端 ModelOption.label） */
    public static final String STREAM_FIELD_MODEL_LABEL = "modelLabel";
}
