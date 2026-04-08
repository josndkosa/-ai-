package com.wwy.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.wwy.common.CreateResponse;
import com.wwy.common.ProgressResponse;
import com.wwy.common.Result;
import com.wwy.dto.AggregateReportRequest;
import com.wwy.dto.AggregateReportResponse;
import com.wwy.dto.InterviewFeedbackRequest;
import com.wwy.dto.InterviewFeedbackResponse;
import com.wwy.entity.AiInterviewQuestion;
import com.wwy.service.AiInterviewQuestionService;
import com.wwy.utils.ApiClient;
import com.wwy.utils.PPTUtils;
import com.wwy.utils.SparkManager;
import io.github.briqt.spark4j.model.SparkMessage;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.regex.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class SparkController {

    @Resource
    private SparkManager sparkManager;

    @Resource
    private com.wwy.service.AiInterviewSessionService sessionService;

    @Resource
    private AiInterviewQuestionService questionService;

    @PostMapping("/send-message")
    public Result sendMessage(@RequestBody String userInput, @RequestHeader("userId") String userId) {
        String response = sparkManager.sendMesToAIUseXingHuo(userInput, userId);
        return Result.success(response);
    }

    @GetMapping("/get-history")
    public Result getHistory(@RequestHeader("userId") String userId) {
        List<SparkMessage> historyMessages = sparkManager.getHistoryMessages(userId);
        return Result.success(historyMessages);
    }

    @PostMapping("/create-ppt")
    public Result createPPT(@RequestBody String query, @RequestHeader("userId") String userId) {
        String appId = "3579998e";
        String secret = "ZDk0YmNiZGMzODBjMDA5ZTE3ODNlNWVk";
        long timestamp = System.currentTimeMillis() / 1000L;
        String ts = String.valueOf(timestamp);
        String signature = PPTUtils.getSignature(appId, secret, timestamp);

        ApiClient apiClient = new ApiClient("https://zwapi.xfyun.cn");

        try {
            // 创建 PPT
            String resp = PPTUtils.createPPT(apiClient, appId, ts, signature, query);
            System.out.println("响应数据: " + resp);

            CreateResponse createResponse = JSON.parseObject(resp, CreateResponse.class);
            if (createResponse.getCode() == 0) {
                String sid = createResponse.getData().getSid();

                // 检查进度并获取下载链接
                while (true) {
                    String progressResp = PPTUtils.checkProgress(apiClient, appId, ts, signature, sid);
                    System.out.println("Progress Response Data: " + progressResp);

                    ProgressResponse progressResponse = JSON.parseObject(progressResp, ProgressResponse.class);
                    if (progressResponse.getCode() == 0) {
                        int process = progressResponse.getData().getProcess();
                        if (process == 100) { // 假设进度为100表示完成
                            String downloadUrl = progressResponse.getData().getPptUrl();
                            if (downloadUrl != null && !downloadUrl.isEmpty()) {
                                return Result.success(downloadUrl);
                            } else {
                                return Result.error("Failed to get PPT download URL");
                            }
                        }
                    } else {
                        return Result.error(progressResponse.getDesc());
                    }

                    // 等待一段时间后再次检查
                    TimeUnit.SECONDS.sleep(5);
                }
            } else {
                return Result.error(createResponse.getDesc());
            }
        } catch (IOException e) {
            return Result.error("创建ppt失败: " + e.getMessage());
        } catch (InterruptedException e) {
            return Result.error("检查进度失败: " + e.getMessage());
        } catch (Exception e) {
            return Result.error("解析JSON响应失败: " + e.getMessage());
        }
    }

    @PostMapping("/interview/ai-feedback")
    public Result aiFeedback(@RequestBody InterviewFeedbackRequest req, @RequestHeader("userId") String userId) {
        // 新增：结合题库expected_points
        String expectedPointsText = "";
        if (req.getQuestionId() != null) {
            AiInterviewQuestion question = questionService.getById(req.getQuestionId());
            if (question != null && question.getExpectedPoints() != null) {
                try {
                    List<String> points = JSON.parseArray(question.getExpectedPoints(), String.class);
                    expectedPointsText = String.join("，", points);
                } catch (Exception ignore) {}
            }
        }
        String promptTemplate =
            "你是一名专业的面试官。请对下面的面试题和用户的答案进行点评，并结合本题的标准要点，指出用户回答中覆盖了哪些要点，遗漏了哪些要点，并给出具体提升建议。同时，评估回答是否遵循STAR结构（情景、任务、行动、结果），如果缺乏这种结构，请在评价中明确指出\"回答缺乏STAR结构\"。最后，请给出一个有针对性的追问（如没有可追问的内容请返回空字符串）。\n" +
            "面试题：%s\n标准要点：%s\n用户答案：%s\n请用如下JSON格式返回：{\\\"score\\\": 0-100, \\\"covered_points\\\": [\\\"...\\\"], \\\"missed_points\\\": [\\\"...\\\"], \\\"comment\\\": \\\"...\\\", \\\"advice\\\": \\\"...\\\", \\\"followup\\\": \\\"...\\\"}";
        String prompt = String.format(promptTemplate, req.getQuestion(), expectedPointsText, req.getAnswer());
        String aiResp = sparkManager.sendMesToAIUseXingHuo(prompt, userId);
        // 解析结构化AI返回
        Map<String, Object> result = new HashMap<>();
        try {
            Pattern p = Pattern.compile("\\{[\\s\\S]*?\\}");
            Matcher m = p.matcher(aiResp);
            String jsonStr = null;
            if (m.find()) {
                jsonStr = m.group();
            }
            if (jsonStr != null) {
                JSONObject obj = JSON.parseObject(jsonStr);
                result.put("score", obj.getDoubleValue("score"));
                result.put("covered_points", obj.getJSONArray("covered_points"));
                result.put("missed_points", obj.getJSONArray("missed_points"));
                result.put("comment", obj.getString("comment"));
                result.put("advice", obj.getString("advice"));
                // 新增 followup 字段解析
                result.put("followup", obj.getString("followup"));
            } else {
                result.put("comment", "AI点评暂不可用");
                result.put("followup", "");
            }
        } catch (Exception e) {
            result.put("comment", "AI点评暂不可用");
            result.put("followup", "");
        }
        return Result.success(result);
    }

    @PostMapping("/interview/aggregate-report")
    public Result aggregateReport(@RequestBody AggregateReportRequest req, @RequestHeader("userId") String userId) {
        String prompt = "你是一名专业的面试官，请根据以下多轮面试的能力分项数据（包括肢体、表情、语音等）评分范围1-100，所有能力项不得为0分，最低分为20分，分析用户的主要优势、短板，并针对短板给出个性化学习建议和推荐资源。特别注意评估回答是否遵循STAR结构（情景、任务、行动、结果），如果缺乏这种结构，请在劣势中明确指出\"回答缺乏STAR结构\"。"
            + "请用如下JSON格式返回："
            + "{\\\"totalScore\\\": 总分, "
            + "\\\"abilities\\\": {"
            + "\\\"专业知识水平\\\":分数, "
            + "\\\"技能匹配度\\\":分数, "
            + "\\\"语言表达能力\\\":分数, "
            + "\\\"逻辑思维能力\\\":分数, "
            + "\\\"创新能力\\\":分数, "
            + "\\\"应变抗压能力\\\":分数"
            + "}, "
            + "\\\"advantages\\\": \\\"主要优势\\\", "
            + "\\\"disadvantages\\\": \\\"主要劣势\\\", "
            + "\\\"advice\\\": \\\"个性化建议\\\", "
            + "\\\"recommendations\\\": [{\\\"title\\\": \\\"推荐资源标题\\\", \\\"url\\\": \\\"资源链接\\\"}]}\n"
            + "请严格按照 abilities 字段的这6个维度打分（0-100分）。\n"
            + "推荐资源必须是国内可访问的平台，优先推荐以下资源：\n"
            + "1. B站黑马程序员的教学视频（提供具体视频链接）\n"
            + "2. 中国大学MOOC（慕课）\n" 
            + "3. 极客时间\n"
            + "4. 掘金、CSDN等中文技术社区\n"
            + "5. 相关中文技术书籍\n"
            + "请确保所有推荐的链接都是国内可直接访问的，不要推荐需要科学上网的资源。\n"
            + "数据如下：" + com.alibaba.fastjson.JSON.toJSONString(req.getResults());

        String aiResp = sparkManager.sendMesToAIUseXingHuo(prompt, userId);

        // 新的JSON提取方式，去掉```json和```，直接trim
        String jsonStr = aiResp.replaceAll("```json", "").replaceAll("```", "").trim();
        if (jsonStr == null || jsonStr.isEmpty()) {
            System.out.println("[aggregate-report] 未能提取到jsonStr，AI原始返回: " + aiResp);
            jsonStr = "{\"totalScore\":0,\"abilities\":{},\"advantages\":\"AI分析暂不可用\",\"disadvantages\":\"\",\"advice\":\"\",\"recommendations\":[]}";
        }

        try {
            System.out.println("[aggregate-report] AI原始返回: " + aiResp);
            System.out.println("[aggregate-report] 清洗后的jsonStr: " + jsonStr);
            com.alibaba.fastjson.JSONObject obj = com.alibaba.fastjson.JSON.parseObject(jsonStr);
            System.out.println("[aggregate-report] 解析后的obj: " + obj);

            // 处理 abilities 字段
            Object abilitiesObj = obj.get("abilities");
            System.out.println("[aggregate-report] abilitiesObj类型: " + (abilitiesObj == null ? "null" : abilitiesObj.getClass().getName()));
            com.alibaba.fastjson.JSONObject abilitiesJson;
            if (abilitiesObj instanceof com.alibaba.fastjson.JSONObject) {
                abilitiesJson = (com.alibaba.fastjson.JSONObject) abilitiesObj;
            } else if (abilitiesObj instanceof String) {
                abilitiesJson = com.alibaba.fastjson.JSON.parseObject((String) abilitiesObj);
            } else {
                // 兜底：如果abilities缺失，创建默认对象
                abilitiesJson = new com.alibaba.fastjson.JSONObject();
                abilitiesJson.put("专业知识水平", 0);
                abilitiesJson.put("技能匹配度", 0);
                abilitiesJson.put("语言表达能力", 0);
                abilitiesJson.put("逻辑思维能力", 0);
                abilitiesJson.put("创新能力", 0);
                abilitiesJson.put("应变抗压能力", 0);
            }
            System.out.println("[aggregate-report] abilitiesJson: " + abilitiesJson);

            // 处理 totalScore
            Object totalScoreObj = obj.get("totalScore");
            System.out.println("[aggregate-report] totalScoreObj类型: " + (totalScoreObj == null ? "null" : totalScoreObj.getClass().getName()));
            double totalScore = 0;
            if (totalScoreObj instanceof Number) {
                totalScore = ((Number) totalScoreObj).doubleValue();
            } else if (totalScoreObj instanceof String) {
                try {
                    totalScore = Double.parseDouble((String) totalScoreObj);
                } catch (Exception ignore) {}
            }
            System.out.println("[aggregate-report] totalScore: " + totalScore);

            // 构建能力分数JSON
            JSONObject abilityScores = new JSONObject();
            abilityScores.put("totalScore", totalScore);
            abilityScores.put("abilities", abilitiesJson);
            String abilityScoresJson = abilityScores.toJSONString();

            // 获取建议
            String advice = obj.getString("advice");
            System.out.println("[aggregate-report] advice: " + advice);

            // 更新数据库
            if (req.getSessionId() != null) {
                com.wwy.entity.AiInterviewSession session = new com.wwy.entity.AiInterviewSession();
                session.setId(req.getSessionId());
                session.setAiAbilityScores(abilityScoresJson);
                session.setAiFeedback(advice);
                sessionService.updateById(session);
                System.out.println("[aggregate-report] 已更新session: " + req.getSessionId());
            }

            // 构建返回结果
            Map<String, Object> result = new HashMap<>();
            result.put("advantages", obj.getString("advantages"));
            result.put("disadvantages", obj.getString("disadvantages"));
            result.put("totalScore", totalScore);
            result.put("abilities", abilitiesJson);
            result.put("advice", advice);
            result.put("recommendations", obj.getJSONArray("recommendations"));
            
            System.out.println("[aggregate-report] 返回前端的result: " + result);
            return Result.success(result);
        } catch (Exception e) {
            System.out.println("[aggregate-report] 解析或写库异常: " + e.getMessage());
            e.printStackTrace();
            Map<String, Object> result = new HashMap<>();
            result.put("advantages", "AI分析暂不可用");
            result.put("disadvantages", "");
            result.put("totalScore", 0);
            result.put("abilities", new JSONObject());
            result.put("advice", "");
            result.put("recommendations", new ArrayList<>());
            return Result.success(result);
        }
    }
}
