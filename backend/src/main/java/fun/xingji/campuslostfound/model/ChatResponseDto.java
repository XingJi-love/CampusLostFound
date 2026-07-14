package fun.xingji.campuslostfound.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 聊应响应 DTO。
 *
 * <p>包装大模型的回复内容，同时携带深度思考（reasoning_content）信息，
 * 供前端渲染可折叠的"思考过程"区域。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChatResponseDto {

    /** 大模型生成的最终回答内容（纯文本，不含思考过程） */
    private String content;

    /**
     * 深度思考内容（reasoning_content）。
     * <p>仅 DeepSeek 等支持推理的模型会返回此字段，
     * 其他模型或无思考时为空字符串或 null。
     */
    private String reasoningContent;

    /** 构造仅含内容的响应（非推理模型场景） */
    public static ChatResponseDto of(String content) {
        return new ChatResponseDto(content, null);
    }

    /** 构造包含推理内容的响应 */
    public static ChatResponseDto of(String content, String reasoningContent) {
        return new ChatResponseDto(content, reasoningContent);
    }
}
