package fun.xingji.campuslostfound.sys.aop.aspect;

import fun.xingji.campuslostfound.persist.domain.ChatHisMsg;
import fun.xingji.campuslostfound.persist.mapper.ChatHisMsgMapper;
import fun.xingji.campuslostfound.sys.constant.ConstantsKey;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.connection.stream.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
public class ChatHistoryConsumer {

    @Resource
    private StringRedisTemplate stringRedisTemplate;


    // 启动创建消费组（只执行一次）
    @PostConstruct
    public void initGroup() {
        try {
            stringRedisTemplate.opsForStream().createGroup(ConstantsKey.CHAT_HISTORY_STREAM, ConstantsKey.CHAT_GROUPNAME);
        } catch (Exception e) {
            // 组已存在不报错
        }
    }


    // 轮询消费
    @Scheduled(fixedDelay = 1000)
    public void consumeChatMessage() {
        log.debug("=============begin read message");
        try {

            // > 表示只读取未分配给任何消费者的新消息
            StreamOffset<String> offset = StreamOffset.create(
                    ConstantsKey.CHAT_HISTORY_STREAM,
                    ReadOffset.from(">"));


            // 读取配置：阻塞2秒，一次最多读10条
            StreamReadOptions operations = StreamReadOptions.empty()
                    .block(Duration.ofSeconds(2))
                    .count(10);

            // 阻塞读取
            List<MapRecord<String, Object, Object>> records = stringRedisTemplate.opsForStream().read(
                    Consumer.from(ConstantsKey.CHAT_GROUPNAME, ConstantsKey.CHAT_CONSUMERNAME),
                    operations,
                    offset
            );

            for (MapRecord<String, Object, Object> record : records) {
                Map<Object, Object> body = record.getValue();
                // 检查该对话是否已被用户删除（防止幽灵数据）
                if (isChatIdDeleted((String) body.get("chatId"))) {
                    log.info("chatId={}已被删除，跳过MySQL写入", body.get("chatId"));
                    // 仍然ACK确认消费，避免消息重复读取
                    stringRedisTemplate.opsForStream().acknowledge(
                            ConstantsKey.CHAT_HISTORY_STREAM,
                            ConstantsKey.CHAT_GROUPNAME,
                            record.getId()
                    );
                    continue;
                }
                saveChatDb(body);
                // ACK确认消费，从pending队列移除
                stringRedisTemplate.opsForStream().acknowledge(
                        ConstantsKey.CHAT_HISTORY_STREAM,
                        ConstantsKey.CHAT_GROUPNAME,
                        record.getId()
                );
            }
        } catch (Exception e) {
            log.error("消费消息异常", e);
            try {
                TimeUnit.SECONDS.sleep(2);
            } catch (InterruptedException ex) {
                ex.printStackTrace();
            }
        }


    }

    //存储数据到数据库表
    @Resource
    private ChatHisMsgMapper chatHisMsgMapper;

    /**
     * 检查指定chatId是否已被用户删除。
     */
    private boolean isChatIdDeleted(String chatId) {
        try {
            // 使用 ZSCORE 检查 SortedSet 中是否存在该 chatId
            Double score = stringRedisTemplate.opsForZSet().score(
                    ConstantsKey.DELETED_CHAT_IDS_SET, chatId);
            return score != null;
        } catch (Exception e) {
            log.error("检查删除标记失败, chatId={}", chatId, e);
            return false; // 异常时默认不跳过，保证数据不丢失
        }
    }

    private void saveChatDb(Map<Object, Object> body) {
        try {
            ChatHisMsg chatHisMsg = new ChatHisMsg();
            chatHisMsg.setChatId((String) body.get("chatId"));
            chatHisMsg.setMessage((String) body.get("msg"));
            chatHisMsg.setTypeRole((String) body.get("role"));
            // 模型标签（可能为 null，对应老版本未携带此字段的消息）
            chatHisMsg.setModel((String) body.get(ConstantsKey.STREAM_FIELD_MODEL_LABEL));
            chatHisMsgMapper.insert(chatHisMsg);
        } catch (Exception e) {
            log.error("保存聊天记录到MySQL失败, chatId={}", body.get("chatId"), e);
        }
    }

    /**
     * 定期清理过期的已删除chatId。
     * 每天凌晨3点移除超过 DELETED_CHAT_IDS_TTL_DAYS 天的记录，防止内存无限增长。
     */
    @Scheduled(cron = "0 0 3 * * ?")
    public void cleanupExpiredDeletedChatIds() {
        try {
            long expireTimestamp = System.currentTimeMillis()
                    - (long) ConstantsKey.DELETED_CHAT_IDS_TTL_DAYS * 24 * 60 * 60 * 1000;
            Long removed = stringRedisTemplate.opsForZSet().removeRangeByScore(
                    ConstantsKey.DELETED_CHAT_IDS_SET,
                    0D,
                    (double) expireTimestamp
            );
            if (removed != null && removed > 0) {
                log.info("[定期清理] 已移除 {} 条过期删除标记", removed);
            }
        } catch (Exception e) {
            log.error("清理过期删除标记失败", e);
        }
    }

}
