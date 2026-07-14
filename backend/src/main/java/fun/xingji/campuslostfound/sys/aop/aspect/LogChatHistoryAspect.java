package fun.xingji.campuslostfound.sys.aop.aspect;

import com.fasterxml.jackson.databind.ObjectMapper;
import fun.xingji.campuslostfound.sys.constant.ConstantsKey;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Aspect
@Component
public class LogChatHistoryAspect {

    private final static String TYPE_ROLE_USER = "USER";
    private final static String TYPE_ROLE_AI = "AI";

    //public String doWithLostFound(String sessionId, String userMessage)
    @Around("@annotation(fun.xingji.campuslostfound.sys.aop.LogChatHistory)")
    public Object chatAround(ProceedingJoinPoint pjp) {

        try {
            // 获取业务方法的参数
            Object[] args = pjp.getArgs();
            if (args != null && args.length > 1) {
                String sessionId = (String) args[0];
                String message = (String) args[1];

                // 读取模型标签（新版本第 4 个参数；老版本无此参数时为 null）
                // 仅在 USER 消息记录中携带模型标签，AI 消息不重复存储
                String modelLabel = (args.length >= 4 && args[3] instanceof String)
                        ? (String) args[3] : null;

                // 记录到对话消息。 消息队列： 把session 和 message 存入到MQ
                //  当前项目是一个 消费生产者。 -- Redis Stream类型
                recordChatLog(sessionId, message, TYPE_ROLE_USER, modelLabel);
                //调用业务方法
                Object returnObject = pjp.proceed();
                // 使用 JSON 序列化而非 toString()，确保前端能正确解析内容
                String aiMessage;
                try {
                    aiMessage = new ObjectMapper().writeValueAsString(returnObject);
                } catch (Exception e) {
                    log.warn("AI响应JSON序列化失败，降级使用toString()", e);
                    aiMessage = returnObject.toString();
                }
                recordChatLog(sessionId, aiMessage, TYPE_ROLE_AI, modelLabel);

                return returnObject;
            } else {
                return pjp.proceed();
            }
        } catch (Throwable e) {
            log.error("聊天记录切面执行异常", e);
            throw new RuntimeException(e);
        }
    }


    @Resource
    private StringRedisTemplate stringRedisTemplate;

    // 记录到Redis
    private void recordChatLog(String sessionId, String message, String typeRole, String modelLabel) {

        java.util.HashMap<String, String> fields = new java.util.HashMap<>();
        fields.put("chatId", sessionId);
        fields.put("msg", message);
        fields.put("role", typeRole);
        if (modelLabel != null && !modelLabel.isEmpty()) {
            fields.put(ConstantsKey.STREAM_FIELD_MODEL_LABEL, modelLabel);
        }
        MapRecord<String, String, String> mapRecord = MapRecord.create(
                ConstantsKey.CHAT_HISTORY_STREAM,
                fields
        );
        stringRedisTemplate.opsForStream().add(mapRecord);
    }
}
