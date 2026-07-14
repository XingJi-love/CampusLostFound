package fun.xingji.campuslostfound.persist.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

@Data
@TableName("chat_his_msg")
public class ChatHisMsg {
    @TableId(type = IdType.AUTO)
    private Integer id;
    private String chatId;
    private String message;
    private String typeRole;
    /**
     * 生成该消息所使用的模型标签（对应前端 ModelOption.label）。
     * <p>仅 USER 消息会写入此字段；AI 消息可留空。
     * 用于前端"对话历史"列表展示每条会话实际使用的模型。
     */
    private String model;
}