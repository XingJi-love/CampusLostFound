package fun.xingji.campuslostfound.business.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.PhoneUtil;
import fun.xingji.campuslostfound.business.service.BuzLostFoundService;
import fun.xingji.campuslostfound.llm.aiservice.DeepSeekFoundAssistant;
import fun.xingji.campuslostfound.llm.aiservice.DeepSeekLostAssistant;
import fun.xingji.campuslostfound.llm.aiservice.FoundAssistant;
import fun.xingji.campuslostfound.llm.aiservice.LostAssistant;
import fun.xingji.campuslostfound.llm.reasoning.DeepSeekReasoningService;
import fun.xingji.campuslostfound.llm.reasoning.QwenReasoningService;
import fun.xingji.campuslostfound.model.ChatHistoryResponseDto;
import fun.xingji.campuslostfound.model.ChatResponseDto;
import fun.xingji.campuslostfound.model.FoundRegisterDto;
import fun.xingji.campuslostfound.model.IntentionDto;
import fun.xingji.campuslostfound.model.LostRegisterDto;
import fun.xingji.campuslostfound.model.MatchResult;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import fun.xingji.campuslostfound.persist.domain.ChatHisMsg;
import fun.xingji.campuslostfound.persist.domain.FoundItem;
import fun.xingji.campuslostfound.persist.domain.LostItem;
import fun.xingji.campuslostfound.persist.mapper.ChatHisMsgMapper;
import fun.xingji.campuslostfound.persist.mapper.LostItemMapper;
import fun.xingji.campuslostfound.persist.mapper.foundItemMapper;
import fun.xingji.campuslostfound.sys.aop.LogChatHistory;
import fun.xingji.campuslostfound.sys.constant.ConstantsKey;
import fun.xingji.campuslostfound.sys.constant.FoundStatus;
import fun.xingji.campuslostfound.sys.constant.LostStatus;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;

import java.util.Collections;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 失物招领业务服务实现。
 *
 * <p>核心职责：接收用户聊天输入后，借助 langchain4j AI Service（{@link LostAssistant}）
 * 进行意图分析，然后根据分析结果（失物登记 / 招领登记 / 失物查询 / 确认归还 / 其他）路由到对应的
 * 业务分支处理。
 *
 * <p>对于 DeepSeek 模型，额外通过 {@link DeepSeekReasoningService} 捕获深度思考内容
 * （reasoning_content），供前端渲染可折叠的思考过程区域。
 *
 * <p>使用 Lombok {@link Slf4j} 注解自动生成日志对象，便于追踪每一次请求的处理流程。
 */
@Slf4j
@Service
public class BuzLostFoundServiceImpl implements BuzLostFoundService {

    /**
     * langchain4j 定义的失物助手 AI 服务接口，
     * 由 Spring 框架代理注入，负责调用大模型进行意图识别。
     */
    @Resource
    private LostAssistant lostAssistant;

    @Resource
    private FoundAssistant foundAssistant;

    /**
     * DeepSeek 版失物助手（使用 deepseek-v4-pro 模型）
     */
    @Resource
    private DeepSeekLostAssistant dsLostAssistant;

    /**
     * DeepSeek 版招领助手（使用 deepseek-v4-pro 模型）
     */
    @Resource
    private DeepSeekFoundAssistant dsFoundAssistant;

    @Resource
    private DeepSeekReasoningService deepSeekReasoningService;

    @Resource
    private QwenReasoningService qwenReasoningService;

    /**
     * DeepSeek 推理内容捕获服务（用于获取 reasoning_content）
     */
    /**
     * Qwen 推理内容捕获服务（用于获取 reasoning_content）
     */
    @Resource
    private foundItemMapper foundItemMapper;

    @Resource
    private LostItemMapper lostItemMapper;

    @Resource
    private ChatHisMsgMapper chatHisMsgMapper;

    @Resource
    private StringRedisTemplate stringRedisTemplate;


    // Aop环绕通知
    @LogChatHistory
    @Override
    public ChatResponseDto doWithLostFound(String sessionId, String userMessage) {
        return doWithLostFound(sessionId, userMessage, null);
    }

    /**
     * 判断是否为 DeepSeek 模型请求
     */
    private boolean isDeepSeek(String model) {
        return model != null && !model.isEmpty() && model.contains("deepseek");
    }

    // Aop环绕通知（支持模型选择）
    @LogChatHistory
    @Override
    public ChatResponseDto doWithLostFound(String sessionId, String userMessage, String model) {
        return doWithLostFound(sessionId, userMessage, model, null);
    }

    // Aop环绕通知（支持模型选择 + 模型标签存储）
    @LogChatHistory
    @Override
    public ChatResponseDto doWithLostFound(String sessionId, String userMessage, String model, String modelLabel) {
        log.info("===========>doWithLostFound开始, model={}, modelLabel={}=============", model, modelLabel);

        boolean deepSeekMode = isDeepSeek(model);
        log.info("[doWithLostFound] deepSeekMode={}, model参数={}", deepSeekMode, model);

        // 根据模型参数选择对应的 AiService 实例
        final LostAssistant la = deepSeekMode ? dsLostAssistant : lostAssistant;
        final FoundAssistant fa = deepSeekMode ? dsFoundAssistant : foundAssistant;

        // 根据模型类型捕获推理内容（深度思考）
        ChatResponseDto reasoningResult = null;
        if (deepSeekMode) {
            // DeepSeek 模式：使用 DeepSeek 推理服务
            try {
                log.info("[doWithLostFound] 开始调用 DeepSeekReasoningService...");
                reasoningResult = deepSeekReasoningService.chatWithReasoning(userMessage, null);
                log.info("[doWithLostFound] 推理内容捕获完成, reasoning长度={}",
                        reasoningResult != null && reasoningResult.getReasoningContent() != null
                                ? reasoningResult.getReasoningContent().length() : 0);
            } catch (Exception e) {
                log.error("[doWithLostFound] DeepSeek推理内容捕获失败! 异常: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            }
        } else {
            // Qwen 默认模式：使用 Qwen 推理服务
            try {
                log.info("[doWithLostFound] 开始调用 QwenReasoningService...");
                reasoningResult = qwenReasoningService.chatWithReasoning(userMessage, null);
                log.info("[doWithLostFound] Qwen推理内容捕获完成, reasoning长度={}",
                        reasoningResult != null && reasoningResult.getReasoningContent() != null
                                ? reasoningResult.getReasoningContent().length() : 0);
            } catch (Exception e) {
                log.error("[doWithLostFound] Qwen推理内容捕获失败! 异常: {} - {}", e.getClass().getSimpleName(), e.getMessage(), e);
            }
        }

        // 调用意图分析方法，传入 sessionId 与用户消息，获取意图分析结果
        IntentionDto intentionDto = la.intention(sessionId, userMessage);
        log.info("===========>doWithLostFound意图分析结果：{} ", intentionDto.getIntention());

        // 大模型应答结果
        String response = intentionDto.getResponse();
        log.info("===========>doWithLostFound意图LLM应答：{} ", response);

        // 判断分析结果：根据 intention 值进入不同的业务分支
        // null 安全处理：当 LLM 无法识别意图时（intention=null），默认走 case 4（其他）
        final int intention = intentionDto.getIntention() != null ? intentionDto.getIntention() : 4;
        switch (intention) {
            case 1:
                log.info("===========>doWithLostFound  1.失物登记 ");
                response = actionLostRegister(la, sessionId, userMessage, response);
                break;
            case 2:
                log.info("===========>doWithLostFound  2：招领登记（找到失物登记） ");
                response = actionFoundRegister(fa, sessionId, userMessage);
                break;
            case 3:
                log.info("===========>doWithLostFound  3：失物查询");
                response = queryMatchLostFound(la, sessionId, intentionDto.getPhone());
                break;
            case 5:
                log.info("===========>doWithLostFound  5：确认归还");
                response = confirmReturn(intentionDto.getPhone());
                break;
            case 4:
                log.info("===========>doWithLostFound  4：其他");
                break;
            default:
                log.info("===========>doWithLostFound default ");
        }

        // 构建响应：携带推理内容（如有），否则仅返回文本
        if (reasoningResult != null && reasoningResult.getReasoningContent() != null
                && !reasoningResult.getReasoningContent().isEmpty()) {
            log.info("[doWithLostFound] 最终响应将包含推理内容, reasoning长度={}",
                    reasoningResult.getReasoningContent().length());
            return ChatResponseDto.of(response, reasoningResult.getReasoningContent());
        }
        log.warn("[doWithLostFound] 最终响应不含推理内容, reasoningResult={}", reasoningResult);
        return ChatResponseDto.of(response);
    }


    /*
     失物登记
     */
    private String actionLostRegister(LostAssistant assistant, String sessionId, String userMessage, String response) {

        LostRegisterDto lostRegisterDto = assistant.lostRegister(sessionId, userMessage);

        String responseText = response;

        try {
            //判断 登记信息是否完成
            if (Boolean.TRUE.equals(lostRegisterDto.getCompleted())) {
                //区分是insert | update
                Long id = lostRegisterDto.getId();
                if (id != null) {
                    // 更新
                    LostItem lostItem = BeanUtil.copyProperties(lostRegisterDto, LostItem.class);
                    lostItemMapper.updateLostItem(lostItem);
                } else {
                    // 实现存储数据到MySQL lost_item
                    LostItem item = new LostItem();
                    item.setUsername(lostRegisterDto.getUsername());
                    item.setPhone(lostRegisterDto.getPhone());
                    item.setLostName(lostRegisterDto.getLostName());
                    item.setLostDateTime(lostRegisterDto.getLostDateTime());
                    item.setLostLocation(lostRegisterDto.getLostLocation());
                    item.setLostDescription(lostRegisterDto.getLostDescription());
                    item.setStatus(LostStatus.REGISTER);

                    // 将登记的失物信息插入lost_item表中
                    lostItemMapper.insert(item);
                }
                responseText = response + "\n\n 失物登记完成。";
            }
        } catch (Exception e) {
            e.printStackTrace();
            responseText = " 失物登记异常，请稍后重试";
        }
        return responseText;
    }


    /*
    招领登记
     */
    private String actionFoundRegister(FoundAssistant assistant, String sessionId, String userMessage) {
        // 与LLM对话
        FoundRegisterDto foundRegisterDto = assistant.foundRegister(sessionId, userMessage);
        // 大模型应答结果
        String responseText = foundRegisterDto.getResponse();
        try {
            if (foundRegisterDto.getCompleted()) {
                //创建招领登记记录
                FoundItem item = new FoundItem();
                item.setFinderName(foundRegisterDto.getFinderName());
                item.setFinderPhone(foundRegisterDto.getFinderPhone());
                item.setFoundName(foundRegisterDto.getFoundName());
                item.setFoundDateTime(foundRegisterDto.getFoundDateTime());
                item.setFoundLocation(foundRegisterDto.getFoundLocation());
                item.setFoundDescription(foundRegisterDto.getFoundDescription());
                item.setStatus(FoundStatus.REGISTER);

                // 将招领登记的相关信息插入到found_item表中
                foundItemMapper.insert(item);

                responseText = responseText + "\n\n招领信息登记完成";
            }
        } catch (Exception e) {
            e.printStackTrace();
            responseText = "\n 招领处理过程出现问题， 请稍后重试";
        }
        return responseText;
    }


    /*
    失物查询
     */
    private String queryMatchLostFound(LostAssistant assistant, String sessionId, String phone) {
        log.info("===================queryMatchLostFound失物查询功能开始============");
        if (!PhoneUtil.isPhone(phone)) {
            return "失物查询，必须提供失物人的手机号";
        }

        // 从 失物表 lost_item 查询 手机号的所有登记的失物信息
        List<LostItem> lostItems = lostItemMapper.selectByPhone(phone);
        //从 招领登记表， 查询登记的招领信息。
        List<FoundItem> foundItems = foundItemMapper.selectUnmatchedItems();

        if (lostItems.isEmpty() || foundItems.isEmpty()) {
            return "您的失物还没有找到";
        }
        String responseText = "";

        List<MatchResult> matchResults = new ArrayList<>();
        // 并行记录每个 MatchResult 对应的 (失物ID, 招领ID)，用于匹配成功后更新状态
        List<long[]> matchIdPairs = new ArrayList<>();
        for (LostItem lostItem : lostItems) {
            for (FoundItem foundItem : foundItems) {
                String prompt = String.format(
                        "请判断以下两个物品是否为同一物品，给出匹配度分数（0-1之间的小数）和匹配原因。\n\n" +
                                "失物信息：\n" +
                                "- 物品名称：%s\n" +
                                "- 丢失时间：%s\n" +
                                "- 丢失地点：%s\n" +
                                "- 物品特征：%s\n\n" +
                                "招领信息：\n" +
                                "- 物品名称：%s\n" +
                                "- 拾得时间：%s\n" +
                                "- 拾得地点：%s\n" +
                                "- 物品特征：%s\n" +
                                "- 拾得者姓名：%s\n" +
                                "- 拾得者电话：%s\n\n" +
                                "请以JSON格式返回，包含以下字段：matchScore(匹配度分数), matchReason(匹配原因)," +
                                "phone(失物人联系手机号), lostName(失物名称), response(大模型返回输出内容), foundPhone(拾得者手机号), foundName(拾得者姓名)",
                        lostItem.getLostName(), lostItem.getLostDateTime(),
                        lostItem.getLostLocation(), lostItem.getLostDescription(),
                        foundItem.getFoundName(), foundItem.getFoundDateTime(),
                        foundItem.getFoundLocation(), foundItem.getFoundDescription(),
                        foundItem.getFinderName(), foundItem.getFinderPhone()
                );

                try {
                    MatchResult matchResult = assistant.lostQuery(sessionId, prompt);
                    matchResults.add(matchResult);
                    matchIdPairs.add(new long[]{lostItem.getId(), foundItem.getId()});
                } catch (Exception e) {
                    e.printStackTrace();
                    responseText = "查询过程遇到问题，请稍后";
                    break;
                }
            }
        }

        // 根据matchResults 存储匹配对象， 判断哪些是匹配度高的记录
        StringBuffer buffer = new StringBuffer();
        for (int i = 0; i < matchResults.size(); i++) {
            MatchResult r = matchResults.get(i);
            if (r.getMatchScore() >= 0.5) {
                Long lostId = matchIdPairs.get(i)[0];
                Long foundId = matchIdPairs.get(i)[1];

                // 更新失物状态为"已找到"(1)
                LostItem lostUpdate = new LostItem();
                lostUpdate.setId(lostId);
                lostUpdate.setStatus(LostStatus.FOUND);
                lostItemMapper.updateLostItem(lostUpdate);

                // 更新招领状态为"已匹配"(1)
                FoundItem foundUpdate = new FoundItem();
                foundUpdate.setId(foundId);
                foundUpdate.setStatus(FoundStatus.MATCH);
                foundItemMapper.updateFoundItem(foundUpdate);

                log.info("[匹配成功] 失物id={} 状态→已找到, 招领id={} 状态→已匹配", lostId, foundId);

                // 输出LLM生成的详细匹配报告(response已包含完整计算过程)
                if (r.getResponse() != null && !r.getResponse().isBlank()) {
                    buffer.append(r.getResponse()).append("\n");
                } else {
                    // 兜底：如果LLM未生成详情，用字段拼装
                    buffer.append("找到匹配物品: ").append(r.getLostName())
                            .append(" (匹配度: ").append(String.format("%.2f", r.getMatchScore())).append(")")
                            .append("\n匹配原因: ").append(r.getMatchReason())
                            .append("\n招领者: ").append(r.getFoundName())
                            .append(", 联系电话: ").append(r.getFoundPhone())
                            .append("\n");
                }
            }
        }
        if (buffer.isEmpty()) {
            responseText = "暂未找到与您失物相匹配的招领信息";
        } else {
            responseText = buffer.toString();
        }
        return responseText;
    }


    /*
    确认归还
     */
    private String confirmReturn(String phone) {
        log.info("===================confirmReturn确认归还功能开始, phone={}============", phone);
        if (!PhoneUtil.isPhone(phone)) {
            return "确认归还需要提供失物登记时的手机号";
        }

        // 查询该手机号下已找到（status=1）的失物记录
        List<LostItem> matchedLostItems = lostItemMapper.selectMatchedByPhone(phone);

        if (matchedLostItems.isEmpty()) {
            return "未查询到您名下已匹配待归还的失物记录。请先进行失物查询匹配。";
        }

        // 将所有已匹配的失物标记为已归还(status=2)
        StringBuffer buffer = new StringBuffer();
        buffer.append("📋 **归还确认完成**\n\n");
        buffer.append("🎉 太好了！以下物品已成功完成归还：\n\n");
        for (LostItem lostItem : matchedLostItems) {
            // 更新失物状态为"已归还"(2)
            LostItem update = new LostItem();
            update.setId(lostItem.getId());
            update.setStatus(LostStatus.RETURN);
            lostItemMapper.updateLostItem(update);

            log.info("[确认归还] 失物id={} 状态→已归还, 物品={}", lostItem.getId(), lostItem.getLostName());

            // 同步更新配对的招领记录状态为"已归还"(2)，通过物品名+已匹配状态查找
            FoundItem matchedFound = null;
            List<FoundItem> matchedFounds = foundItemMapper.selectMatchedByNameAndStatus(
                    lostItem.getLostName(), FoundStatus.MATCH);
            for (FoundItem mf : matchedFounds) {
                FoundItem foundUpdate = new FoundItem();
                foundUpdate.setId(mf.getId());
                foundUpdate.setStatus(FoundStatus.RETURN);
                foundItemMapper.updateFoundItem(foundUpdate);
                log.info("[确认归还] 招领id={} 状态→已归还", mf.getId());
                if (matchedFound == null) {
                    matchedFound = mf;
                }
            }

            buffer.append("---\n");
            buffer.append("**物品名称**：").append(lostItem.getLostName()).append("\n");
            if (matchedFound != null) {
                buffer.append("**招领者**：").append(matchedFound.getFinderName()).append("\n");
            }
            buffer.append("**状态**：✅ 已归还\n\n");
        }
        buffer.append("感谢您使用校园失物招领服务！物品已安全回到您手中 🎁\n");
        buffer.append("如还有其他失物需要查询或登记，随时告诉我~");
        return buffer.toString();
    }

    @Override
    public void deleteChatHistory(String chatId) {
        log.info("===========>deleteChatHistory开始, chatId={}=============", chatId);

        // 1. 将chatId加入Redis SortedSet（消费者写入MySQL前会检查此Set，防止竞态幽灵数据）
        //    score=当前时间戳，支持按时间范围定期清理过期记录
        stringRedisTemplate.opsForZSet().add(ConstantsKey.DELETED_CHAT_IDS_SET, chatId, System.currentTimeMillis());
        log.info("===========>chatId={}已加入已删除防御Set=============", chatId);

        // 2. 删除MySQL记录
        int deleted = chatHisMsgMapper.delete(
                new LambdaQueryWrapper<ChatHisMsg>().eq(ChatHisMsg::getChatId, chatId));
        log.info("===========>deleteChatHistory完成, MySQL删除{}条记录=============", deleted);

        // 注: Redis Stream中的残留消息由消费者端的isChatIdDeleted()检查拦截，
        //     ACK确认后不会重复处理；Stream消息随MAXLEN策略自动清理。
    }

    @Override
    public List<ChatHistoryResponseDto> getChatHistoryList() {
        log.info("===========>getChatHistoryList开始=============");

        // 1. 查询所有聊天记录，按 id 倒序排列（最新的在前面）
        List<ChatHisMsg> allMessages = chatHisMsgMapper.selectList(
                new LambdaQueryWrapper<ChatHisMsg>()
                        .orderByDesc(ChatHisMsg::getId)
        );

        if (allMessages.isEmpty()) {
            log.info("===========>getChatHistoryList完成, 无历史记录=============");
            return new ArrayList<>();
        }

        // 2. 按 chatId 分组
        Map<String, List<ChatHisMsg>> groupedByChatId = allMessages.stream()
                .collect(Collectors.groupingBy(ChatHisMsg::getChatId));

        // 3. 聚合为 ChatHistoryResponseDto 列表
        List<ChatHistoryResponseDto> historyList = new ArrayList<>();
        for (Map.Entry<String, List<ChatHisMsg>> entry : groupedByChatId.entrySet()) {
            String chatId = entry.getKey();
            List<ChatHisMsg> messages = entry.getValue();

            // 当前messages为id降序(最新在前)，先提取最新消息的时间戳用于会话排序
            ChatHisMsg latestMsg = messages.get(0);
            String[] dateTimeParts = extractDateTime(latestMsg);

            // 反转为正序（最早在前），确保聊天时间线从上到下正确流动
            Collections.reverse(messages);

            // 将数据库消息映射为前端 IMessage 结构
            // 注意：AOP切面LogChatHistoryAspect中typeRole使用大写 "USER" / "AI"
            List<ChatHistoryResponseDto.ChatMessageItem> messageItems = messages.stream()
                    .map(msg -> {
                        // typeRole: "USER" 或 "assistant"（对应前端的 from 字段）
                        String from = "USER".equalsIgnoreCase(msg.getTypeRole()) ? "user" : "assistant";
                        return new ChatHistoryResponseDto.ChatMessageItem(from, msg.getMessage());
                    })
                    .toList();

            // 取该会话最新一条携带 model 字段的消息作为会话使用的模型标识
            // （USER 和 AI 消息都会写入相同 modelLabel，这里取最新非空的即可）
            String chatModel = messages.stream()
                    .filter(m -> m.getModel() != null && !m.getModel().isEmpty())
                    .map(ChatHisMsg::getModel)
                    .findFirst()
                    .orElse(null);

            historyList.add(new ChatHistoryResponseDto(
                    chatId,
                    messageItems,
                    dateTimeParts[0],  // updateDate (yyyy-MM-dd)
                    dateTimeParts[1],  // updateTime (HH:mm)
                    chatModel,         // model
                    latestMsg.getId().longValue()  // latestMsgId 用于稳定排序
            ));
        }

        // 4. 按更新时间倒序排列（最新的会话在前面）
        // 当时间相同时按 latestMsgId 降序确保稳定排序（id 越大 = 越新）
        historyList.sort((a, b) -> {
            int dateCompare = b.getUpdateDate().compareTo(a.getUpdateDate());
            if (dateCompare != 0) return dateCompare;
            int timeCompare = b.getUpdateTime().compareTo(a.getUpdateTime());
            if (timeCompare != 0) return timeCompare;
            return Long.compare(b.getLatestMsgId(), a.getLatestMsgId()); // id 大的排前面
        });

        log.info("===========>getChatHistoryList完成, 共{}个会话=============", historyList.size());
        return historyList;
    }

    /**
     * 从 ChatHisMsg 中提取日期和时间。
     *
     * <p>由于 chat_his_msg 表没有单独的时间字段，这里使用 id 排序后的相对顺序，
     * 实际项目中可根据业务需求调整时间提取逻辑。
     *
     * @param msg 聊天消息实体
     * @return 长度为 2 的字符串数组，[0]=日期 yyyy-MM-dd, [1]=时间 HH:mm
     */
    private String[] extractDateTime(ChatHisMsg msg) {
        // 默认使用当前时间；实际项目可扩展：在表增加 create_time 字段或从消息内容解析
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        return new String[]{
                now.toLocalDate().toString(),
                now.toLocalTime().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
        };
    }
}
