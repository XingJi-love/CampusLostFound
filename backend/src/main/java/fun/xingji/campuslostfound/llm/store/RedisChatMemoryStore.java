package fun.xingji.campuslostfound.llm.store;

import cn.hutool.core.util.StrUtil;
import dev.langchain4j.data.message.ChatMessage;
import dev.langchain4j.data.message.ChatMessageDeserializer;
import dev.langchain4j.data.message.ChatMessageSerializer;
import dev.langchain4j.store.memory.chat.ChatMemoryStore;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 基于 Redis 的对话记忆存储实现。
 *
 * <p>langchain4j 通过 {@link ChatMemoryStore} 接口将多轮对话的内容
 * 持久化/读取，从而让 AI 服务具备“记忆”能力。本实现把每个会话
 * （以 memoryId 区分）的聊天消息序列化为 JSON 后存入 Redis 的
 * String 结构，并设置了过期时间，避免无限增长。
 *
 * <p>注册为 Spring 容器中的 Bean，名称为 {@code redisChatMemoryStore}，
 * 供 {@code LLMConfig} 中的 {@code ChatMemoryProvider} 调用。
 */
@Component("redisChatMemoryStore")
public class RedisChatMemoryStore implements ChatMemoryStore {

    /**
     * 对话记忆在 Redis 中的 key 前缀。
     * 完整 key 形如 {@code CHAT:STORE:<memoryId>}（例如 CHAT:STORE:USER111）。
     */
    private static final String CHAT_STORE_KEY = "CHAT:STORE:";

    /**
     * Spring Data Redis 提供的字符串操作模板，用于读写 String 类型的 value。
     * 通过构造器注入，保证依赖不可变且非空。
     */
    private final StringRedisTemplate stringRedisTemplate;

    public RedisChatMemoryStore(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /**
     * 根据会话 ID 读取该会话的全部聊天消息。
     *
     * @param memoryId 会话唯一标识（如用户 ID），Redis key 由前缀 + memoryId 组成
     * @return 反序列化后的聊天消息列表；若该会话尚无记录则返回空集合
     */
    @Override
    public List<ChatMessage> getMessages(Object memoryId) {
        // 拼接得到当前会话在 Redis 中的 key，并读取存储的 JSON 字符串
        String json = stringRedisTemplate.opsForValue().get(CHAT_STORE_KEY + memoryId);

        // 使用 Hutool 的 StrUtil 判断字符串是否为空（null 或空串）
        if (StrUtil.isEmpty(json)) {
            // 尚无任何对话记录，直接返回空集合
            return List.of();
        }
        // 存在记录，将 JSON 反序列化为 ChatMessage 列表后返回
        return ChatMessageDeserializer.messagesFromJson(json);
    }

    /**
     * 更新（覆盖写入）某个会话的聊天消息列表。
     *
     * @param memoryId 会话唯一标识
     * @param messages 当前会话的全部消息（通常为窗口内的最近若干条）
     */
    @Override
    public void updateMessages(Object memoryId, List<ChatMessage> messages) {
        // 拼接得到当前会话在 Redis 中的 key
        String key = CHAT_STORE_KEY + memoryId;

        // 将消息列表序列化为 JSON 后写入 Redis，并设置 2 小时过期时间，
        // 避免长期不活跃的会话数据无限堆积。
        stringRedisTemplate.opsForValue()
                .set(key, ChatMessageSerializer.messagesToJson(messages), 2, TimeUnit.HOURS);
    }

    /**
     * 删除某个会话的全部聊天记忆。
     *
     * @param memoryId 会话唯一标识
     */
    @Override
    public void deleteMessages(Object memoryId) {
        // 直接删除该会话对应的 Redis key
        stringRedisTemplate.delete(CHAT_STORE_KEY + memoryId);
    }
}
