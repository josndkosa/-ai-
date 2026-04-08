package com.wwy.utils;

import com.wwy.common.Result;
import io.github.briqt.spark4j.SparkClient;
import io.github.briqt.spark4j.constant.SparkApiVersion;
import io.github.briqt.spark4j.model.SparkMessage;
import io.github.briqt.spark4j.model.SparkSyncChatResponse;
import io.github.briqt.spark4j.model.request.SparkRequest;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
@Slf4j
public class SparkManager {
    @Resource
    private SparkClient sparkClient;

    /**
     * AI生成问题的预设条件
     */
    public static final String PRECONDITION = "你是中国一名富有情感的大师，你会幽默风趣的回答问题，知无不答，答无不尽";

    /**
     * 会话历史列表，使用 Map 存储每个用户的会话历史
     */
    private final Map<String, List<SparkMessage>> userSessionMap = new ConcurrentHashMap<>();

    /**
     * 向星火AI发送请求
     *
     * @param content 用户输入的内容
     * @param userId  用户ID
     * @return AI的回复
     */
    public String sendMesToAIUseXingHuo(final String content, final String userId) {
        // 获取或创建用户会话历史
        List<SparkMessage> userHistoryMessages = userSessionMap.computeIfAbsent(userId, k -> new ArrayList<>());

        // 将当前用户消息添加到会话历史中
        userHistoryMessages.add(SparkMessage.userContent(content));

        // 构造消息列表，包括预设条件和会话历史
        List<SparkMessage> messages = new ArrayList<>();
        messages.add(SparkMessage.systemContent(PRECONDITION));
        messages.addAll(userHistoryMessages);

        // 构造请求
        SparkRequest sparkRequest = SparkRequest.builder()
                .messages(messages)
                .maxTokens(2048)
                .temperature(0.2)
                .apiVersion(SparkApiVersion.V3_5)
                .build();

        // 同步调用
        SparkSyncChatResponse chatResponse = sparkClient.chatSync(sparkRequest);
        String responseContent = chatResponse.getContent();
        log.info("星火AI返回的结果: {}", responseContent);

        // 将AI的回复添加到会话历史中
        userHistoryMessages.add(SparkMessage.assistantContent(responseContent));

        // 处理会话历史的长度，如果超过一定长度则删除最早的几条记录
        if (userHistoryMessages.size() > 5) {
            userHistoryMessages.subList(0, 3).clear();
        }

        return responseContent;
    }

    /**
     * 获取会话历史
     *
     * @param userId 用户ID
     * @return 会话历史列表
     */
    public List<SparkMessage> getHistoryMessages(final String userId) {
        return new ArrayList<>(userSessionMap.getOrDefault(userId, new ArrayList<>()));
    }



}
