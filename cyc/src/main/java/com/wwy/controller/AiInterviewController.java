package com.wwy.controller;

import com.wwy.common.Result;
import com.wwy.entity.AiInterviewSession;
import com.wwy.entity.AiInterviewQuestion;
import com.wwy.entity.AiInterviewAnswer;
import com.wwy.service.AiInterviewSessionService;
import com.wwy.service.AiInterviewQuestionService;
import com.wwy.service.AiInterviewAnswerService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.text.SimpleDateFormat;
import java.util.stream.Collectors;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.wwy.dto.AggregateReportRequest;
import com.qiniu.util.Auth;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@RestController
@RequestMapping("/api/ai-interview")
@CrossOrigin(origins = "*")
public class AiInterviewController {

    private static final Logger logger = LoggerFactory.getLogger(AiInterviewController.class);

    @Autowired
    private AiInterviewSessionService sessionService;
    @Autowired
    private AiInterviewQuestionService questionService;
    @Autowired
    private AiInterviewAnswerService answerService;
    @Autowired
    private com.wwy.controller.SparkController sparkController;

    // 1. 发起AI模拟面试，返回sessionId和题目列表
    @PostMapping("/start")
    public Result startInterview(@RequestBody Map<String, Object> params, @RequestHeader("userId") String userId) {
        String type = (String) params.get("type");
        String scenario = (String) params.get("scenario");
        String difficulty = (String) params.get("difficulty");
        AiInterviewSession session = new AiInterviewSession();
        session.setUserId(Long.valueOf(userId));
        session.setPosition(type);
        session.setScenario(scenario);
        session.setStartTime(new java.util.Date());
        session.setStatus("进行中");
        sessionService.save(session);

        // 拉题
        List<AiInterviewQuestion> questions = questionService.list(
            new QueryWrapper<AiInterviewQuestion>()
                .eq("type", type)
                .eq("scenario", scenario)
                .eq("difficulty", difficulty)
                .eq("status", "启用")
        );

        Map<String, Object> data = new HashMap<>();
        data.put("sessionId", session.getId());
        data.put("questions", questions);
        return Result.success(data);
    }

    // 2. 提交作答，保存AI分析结果
    @PostMapping("/submit-answer")
    public Result submitAnswer(@RequestBody Map<String, Object> params) {
        try {
            Long sessionId = params.get("sessionId") != null && !"null".equals(params.get("sessionId").toString())
                ? Long.valueOf(params.get("sessionId").toString()) : null;
            Long questionId = params.get("questionId") != null && !"null".equals(params.get("questionId").toString())
                ? Long.valueOf(params.get("questionId").toString()) : null;
        String question = params.get("question") != null ? params.get("question").toString() : null;
            String answerText = params.get("answerText") != null ? params.get("answerText").toString() : null;
            String videoUrl = params.get("videoUrl") != null ? params.get("videoUrl").toString() : null;
            String aiFeedback = params.get("aiFeedback") != null ? params.get("aiFeedback").toString() : null;
            String aiFollowup = params.get("aiFollowup") != null ? params.get("aiFollowup").toString() : null;
            String poseJson = params.get("poseJson") != null ? params.get("poseJson").toString() : null;
            String expressionJson = params.get("expressionJson") != null ? params.get("expressionJson").toString() : null;
            String evaluationJson = params.get("evaluationJson") != null ? params.get("evaluationJson").toString() : null;

        AiInterviewAnswer answer = new AiInterviewAnswer();
        answer.setSessionId(sessionId);
        answer.setQuestionId(questionId);
        answer.setQuestion(question);
        answer.setAnswerText(answerText);
        answer.setVideoUrl(videoUrl);
        answer.setAiFeedback(aiFeedback);
        answer.setAiFollowup(aiFollowup);
        answer.setPoseJson(poseJson);
        answer.setExpressionJson(expressionJson);
        answer.setEvaluationJson(evaluationJson);
        answer.setCreatedAt(new Date());
        answerService.save(answer);

        return Result.success(answer.getId());
        } catch (Exception e) {
            logger.error("submit-answer接口异常", e);
            return Result.error("提交作答失败，请稍后重试");
        }
    }

    /**
     * 提交快速模式的答题记录，标记为处理中状态
     */
    @PostMapping("/submit-answer-fast")
    public Result submitAnswerFast(@RequestBody Map<String, Object> params) {
        try {
            // 参数验证
            if (params == null) {
                return Result.error("参数不能为空");
            }
            
            Long sessionId = params.get("sessionId") != null && !"null".equals(params.get("sessionId").toString())
                ? Long.valueOf(params.get("sessionId").toString()) : null;
            Long questionId = params.get("questionId") != null && !"null".equals(params.get("questionId").toString())
                ? Long.valueOf(params.get("questionId").toString()) : null;
            String question = params.get("question") != null ? params.get("question").toString() : null;
            String videoUrl = params.get("videoUrl") != null ? params.get("videoUrl").toString() : null;
            String aiFeedback = params.get("aiFeedback") != null ? params.get("aiFeedback").toString() : null;
            String aiFollowup = params.get("aiFollowup") != null ? params.get("aiFollowup").toString() : null;
            boolean inProgress = params.containsKey("inProgress") ? (boolean) params.get("inProgress") : true;
            
            // 创建答案记录
            AiInterviewAnswer answer = new AiInterviewAnswer();
            answer.setSessionId(sessionId);
            answer.setQuestionId(questionId);
            answer.setQuestion(question);
            answer.setVideoUrl(videoUrl);
            answer.setAiFeedback(aiFeedback);
            answer.setAiFollowup(aiFollowup);
            answer.setCreatedAt(new Date());
            answer.setStatus(inProgress ? "处理中" : "已完成");
            
            // 保存记录
            answerService.save(answer);
            
            // 返回ID
            return Result.success(answer.getId());
        } catch (Exception e) {
            logger.error("submit-answer-fast接口异常", e);
            return Result.error("提交快速作答失败: " + e.getMessage());
        }
    }

    // 3. 查询历史面试列表 - 修改返回格式以适配前端
    @GetMapping("/history")
    public Result getHistory(@RequestHeader("userId") Long userId) {
        List<AiInterviewSession> sessions = sessionService.list(
            new QueryWrapper<AiInterviewSession>().eq("user_id", userId).orderByDesc("start_time")
        );
        
        // 直接返回session列表，以适配前端表格
        return Result.success(sessions);
    }

    // 4. 获取单个面试详情（包含answers）
    @GetMapping("/detail/{id}")
    public Result getDetail(@PathVariable("id") Long sessionId) {
        AiInterviewSession session = sessionService.getById(sessionId);
        if (session == null) {
            return Result.error("面试session不存在");
        }
        
        List<AiInterviewAnswer> answers = answerService.list(
            new QueryWrapper<AiInterviewAnswer>().eq("session_id", sessionId)
        );
        
        Map<String, Object> result = new HashMap<>();
        result.put("id", session.getId());
        result.put("userId", session.getUserId());
        result.put("position", session.getPosition());
        result.put("scenario", session.getScenario());
        result.put("startTime", session.getStartTime());
        result.put("endTime", session.getEndTime());
        result.put("status", session.getStatus());
        result.put("ai_feedback", session.getAiFeedback());
        result.put("answers", answers);
        
        return Result.success(result);
    }

    // 5. 统计AI面试总次数、进行中、已完成及其他统计数据
    @GetMapping("/statistics")
    public Result getStatistics(@RequestHeader("userId") Long userId) {
        int total = (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId));
        int ongoing = (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("status", "进行中"));
        int finished = (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("status", "已完成"));

        // 统计类型分布
        Map<String, Integer> typeDist = new HashMap<>();
        typeDist.put("technical", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "technical")));
        typeDist.put("behavioral", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "behavioral")));
        typeDist.put("comprehensive", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "comprehensive")));
        typeDist.put("backend", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "backend")));
        typeDist.put("frontend", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "frontend")));
        typeDist.put("ai", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "ai")));

        // 能力分析：取最近5场已完成面试，聚合ai_ability_scores字段
        List<AiInterviewSession> lastSessions = sessionService.list(
            new QueryWrapper<AiInterviewSession>()
                .eq("user_id", userId)
                .eq("status", "已完成")
                .orderByDesc("end_time")
                .last("LIMIT 5")
        );
        Map<String, Double> abilitySum = new HashMap<>();
        Map<String, Integer> abilityCount = new HashMap<>();
        for (AiInterviewSession s : lastSessions) {
            String scoresJson = s.getAiAbilityScores();
            if (scoresJson == null || scoresJson.isEmpty()) continue;
            try {
                JSONObject obj = JSON.parseObject(scoresJson);
                JSONObject abilities = obj.getJSONObject("abilities");
                if (abilities != null) {
                    for (String key : abilities.keySet()) {
                        double val = abilities.getDoubleValue(key);
                        abilitySum.put(key, abilitySum.getOrDefault(key, 0.0) + val);
                        abilityCount.put(key, abilityCount.getOrDefault(key, 0) + 1);
                    }
                }
            } catch (Exception ignore) {}
        }
        Map<String, Double> avgAbilities = new HashMap<>();
        for (String key : abilitySum.keySet()) {
            avgAbilities.put(key, abilitySum.get(key) / abilityCount.get(key));
        }

        // 成长趋势：按月份聚合，取每月所有已完成面试的平均总分
        List<AiInterviewSession> allFinished = sessionService.list(
            new QueryWrapper<AiInterviewSession>()
                .eq("user_id", userId)
                .eq("status", "已完成")
                .orderByAsc("start_time")
        );
        SimpleDateFormat monthFormat = new SimpleDateFormat("MM月");
        Map<String, List<Double>> monthScores = new LinkedHashMap<>();
        for (AiInterviewSession s : allFinished) {
            String month = monthFormat.format(s.getStartTime());
            String scoresJson = s.getAiAbilityScores();
            if (scoresJson == null || scoresJson.isEmpty()) continue;
            try {
                JSONObject obj = JSON.parseObject(scoresJson);
                Double totalScore = obj.getDouble("totalScore");
                if (totalScore == null) continue;
                monthScores.computeIfAbsent(month, k -> new ArrayList<>()).add(totalScore);
            } catch (Exception ignore) {}
        }
        List<Map<String, Object>> progressTrend = new ArrayList<>();
        for (String month : monthScores.keySet()) {
            List<Double> scores = monthScores.get(month);
            double avg = scores.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
            Map<String, Object> m = new HashMap<>();
            m.put("month", month);
            m.put("score", avg);
            progressTrend.add(m);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("totalInterviews", total);
        data.put("ongoing", ongoing);
        data.put("finished", finished);
        data.put("typeDistribution", typeDist);
        data.put("skillsAnalysis", avgAbilities);
        data.put("progressTrend", progressTrend);
        return Result.success(data);
    }
    
    // 6. 单独获取类型分布
    @GetMapping("/type-distribution")
    public Result getTypeDistribution(@RequestHeader("userId") Long userId) {
        Map<String, Integer> typeDist = new HashMap<>();
        typeDist.put("technical", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "technical")));
        typeDist.put("behavioral", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "behavioral")));
        typeDist.put("comprehensive", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "comprehensive")));
        typeDist.put("backend", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "backend")));
        typeDist.put("frontend", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "frontend")));
        typeDist.put("ai", (int) sessionService.count(new QueryWrapper<AiInterviewSession>().eq("user_id", userId).eq("scenario", "ai")));
        
        return Result.success(typeDist);
    }
    
    // 7. 获取能力成长趋势
    @GetMapping("/growth-trend")
    public Result getGrowthTrend(@RequestHeader("userId") Long userId) {
        List<Map<String, Object>> progressTrend = getProgressTrendData(userId);
        return Result.success(progressTrend);
    }
    
    // 辅助方法：获取成长趋势数据
    private List<Map<String, Object>> getProgressTrendData(Long userId) {
        // 1. 查询用户所有已完成的session，按时间排序
        List<AiInterviewSession> sessions = sessionService.list(
            new QueryWrapper<AiInterviewSession>()
                .eq("user_id", userId)
                .eq("status", "已完成")
                .orderByAsc("start_time")
        );
        
        SimpleDateFormat monthFormat = new SimpleDateFormat("MM月");
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 如果没有数据，返回空列表
        if (sessions.isEmpty()) {
            return result;
        }
        
        // 按月份聚合
        Map<String, List<AiInterviewSession>> sessionsByMonth = sessions.stream()
            .collect(Collectors.groupingBy(session -> monthFormat.format(session.getStartTime())));
        
        // 2. 计算每月的综合得分
        for (Map.Entry<String, List<AiInterviewSession>> entry : sessionsByMonth.entrySet()) {
            String month = entry.getKey();
            List<AiInterviewSession> monthlySessions = entry.getValue();
            
            // 计算该月所有面试的平均能力得分
            double totalScore = 0.0;
            int count = 0;
            
            for (AiInterviewSession session : monthlySessions) {
                Map<String, Double> sessionScores = calculateSessionScore(session.getId());
                if (!sessionScores.isEmpty()) {
                    // 计算该次面试的平均分
                    double sessionAvg = sessionScores.values().stream()
                        .mapToDouble(Double::doubleValue)
                        .average()
                        .orElse(0.0);
                    
                    totalScore += sessionAvg;
                    count++;
                }
            }
            
            double monthlyAvg = count > 0 ? totalScore / count : 0.0;
            
            Map<String, Object> monthData = new HashMap<>();
            monthData.put("month", month);
            monthData.put("score", monthlyAvg);
            result.add(monthData);
        }
        
        return result;
    }
    
    // 辅助方法：计算一次面试的各项能力得分
    private Map<String, Double> calculateSessionScore(Long sessionId) {
        List<AiInterviewAnswer> answers = answerService.list(
            new QueryWrapper<AiInterviewAnswer>().eq("session_id", sessionId)
        );
        
        // 聚合分项分数
        Map<String, Double> abilitySum = new HashMap<>();
        Map<String, Integer> abilityCount = new HashMap<>();
        
        for (AiInterviewAnswer answer : answers) {
            // 解析JSON数据
            Map<String, Object> pose = parseJson(answer.getPoseJson());
            Map<String, Object> expr = parseJson(answer.getExpressionJson());
            Map<String, Object> eval = parseJson(answer.getEvaluationJson());
            
            // 累加各项分数
            addAbility(abilitySum, abilityCount, pose);
            addAbility(abilitySum, abilityCount, expr);
            
            // 处理evaluationJson中的特殊结构
            if (eval != null && eval.containsKey("scores")) {
                Map<String, Object> scores = (Map<String, Object>) eval.get("scores");
                if (scores != null) {
                    addAbility(abilitySum, abilityCount, scores);
                }
            }
        }
        
        // 计算平均分
        Map<String, Double> avgScores = new HashMap<>();
        for (String k : abilitySum.keySet()) {
            avgScores.put(k, abilitySum.get(k) / abilityCount.get(k));
        }
        
        return avgScores;
    }
    
    // 辅助方法：计算用户的综合能力分析
    private Map<String, Double> calculateSkillsAnalysis(Long userId) {
        // 1. 查询用户所有已完成的session
        List<AiInterviewSession> sessions = sessionService.list(
            new QueryWrapper<AiInterviewSession>()
                .eq("user_id", userId)
                .eq("status", "已完成")
        );
        
        // 2. 能力映射关系 - 将JSON中的键映射到前端需要的能力分类
        Map<String, String> abilityMapping = new HashMap<>();
        abilityMapping.put("eye_focus", "专注度");
        abilityMapping.put("posture_straight", "自信度");
        abilityMapping.put("pronunciation", "表达能力");
        abilityMapping.put("fluency", "表达能力");
        abilityMapping.put("rhythm", "表达能力");
        abilityMapping.put("integrity", "逻辑思维");
        abilityMapping.put("total", "综合能力");
        abilityMapping.put("serious", "专业度");
        abilityMapping.put("confused", "应变能力");
        
        // 3. 结果汇总
        Map<String, Double> result = new HashMap<>();
        result.put("专业知识", 0.0);
        result.put("表达能力", 0.0);
        result.put("逻辑思维", 0.0);
        result.put("应变能力", 0.0);
        result.put("自信度", 0.0);
        
        Map<String, Integer> counts = new HashMap<>();
        counts.put("专业知识", 0);
        counts.put("表达能力", 0);
        counts.put("逻辑思维", 0);
        counts.put("应变能力", 0);
        counts.put("自信度", 0);
        
        // 4. 汇总所有session的答案数据
        for (AiInterviewSession session : sessions) {
            List<AiInterviewAnswer> answers = answerService.list(
                new QueryWrapper<AiInterviewAnswer>().eq("session_id", session.getId())
            );
            
            for (AiInterviewAnswer answer : answers) {
                // 处理肢体分析数据
                Map<String, Object> pose = parseJson(answer.getPoseJson());
                for (Map.Entry<String, Object> entry : pose.entrySet()) {
                    if (entry.getValue() instanceof Number) {
                        String ability = abilityMapping.getOrDefault(entry.getKey(), null);
                        if (ability != null && result.containsKey(ability)) {
                            Double old = result.get(ability);
                            if (old == null) old = 0.0;
                            result.put(ability, old + ((Number) entry.getValue()).doubleValue());
                            counts.put(ability, counts.get(ability) + 1);
                        }
                    }
                }
                
                // 处理表情分析数据
                Map<String, Object> expr = parseJson(answer.getExpressionJson());
                for (Map.Entry<String, Object> entry : expr.entrySet()) {
                    if (entry.getValue() instanceof Number) {
                        String ability = abilityMapping.getOrDefault(entry.getKey(), null);
                        if (ability != null && result.containsKey(ability)) {
                            Double old = result.get(ability);
                            if (old == null) old = 0.0;
                            result.put(ability, old + ((Number) entry.getValue()).doubleValue());
                            counts.put(ability, counts.get(ability) + 1);
                        }
                    }
                }
                
                // 处理语音评测数据 - 需要处理特殊结构
                Map<String, Object> eval = parseJson(answer.getEvaluationJson());
                if (eval != null) {
                    // 直接的分数字段
                    for (Map.Entry<String, Object> entry : eval.entrySet()) {
                        if (entry.getValue() instanceof Number) {
                            String ability = abilityMapping.getOrDefault(entry.getKey(), null);
                            if (ability != null && result.containsKey(ability)) {
                                Double old = result.get(ability);
                                if (old == null) old = 0.0;
                                result.put(ability, old + ((Number) entry.getValue()).doubleValue() / 100.0); // 转换为0-1范围
                                counts.put(ability, counts.get(ability) + 1);
                            }
                        }
                    }
                    
                    // scores内部字段
                    if (eval.containsKey("scores")) {
                        Map<String, Object> scores = (Map<String, Object>) eval.get("scores");
                        if (scores != null) {
                            for (Map.Entry<String, Object> entry : scores.entrySet()) {
                                if (entry.getValue() instanceof Number) {
                                    String ability = abilityMapping.getOrDefault(entry.getKey(), null);
                                    if (ability != null && result.containsKey(ability)) {
                                        Double old = result.get(ability);
                                        if (old == null) old = 0.0;
                                        result.put(ability, old + ((Number) entry.getValue()).doubleValue() / 100.0); // 转换为0-1范围
                                        counts.put(ability, counts.get(ability) + 1);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        
        // 5. 计算平均值
        Map<String, Double> avgResults = new HashMap<>();
        for (String ability : result.keySet()) {
            Integer cnt = counts.get(ability);
            Double sum = result.get(ability);
            if (cnt != null && cnt > 0 && sum != null) {
                avgResults.put(ability, sum / cnt);
            } else {
                avgResults.put(ability, 0.5);
            }
        }
        
        return avgResults;
    }

    // 4. 完成面试，设置状态和结束时间
    @PostMapping("/finish-session")
    public Result finishSession(@RequestBody Map<String, Object> params) {
        Long sessionId = Long.valueOf(params.get("sessionId").toString());
        AiInterviewSession session = sessionService.getById(sessionId);
        if (session == null) {
            return Result.error("面试session不存在");
        }
        session.setStatus("已完成");
        session.setEndTime(new Date());
        sessionService.updateById(session);
        return Result.success(null);
    }

    // 工具方法：解析JSON字符串为Map
    private Map<String, Object> parseJson(String json) {
        if (json == null || json.trim().isEmpty()) return Collections.emptyMap();
        try {
            return JSON.parseObject(json, Map.class);
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    // 工具方法：累加分项分数
    private void addAbility(Map<String, Double> sum, Map<String, Integer> count, Map<String, Object> map) {
        if (map == null) return;
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if (entry.getValue() instanceof Number) {
                sum.put(entry.getKey(), sum.getOrDefault(entry.getKey(), 0.0) + ((Number) entry.getValue()).doubleValue());
                count.put(entry.getKey(), count.getOrDefault(entry.getKey(), 0) + 1);
            }
        }
    }

    // 获取题库选项（type、scenario、difficulty）
    @GetMapping("/question-options")
    public Result getQuestionOptions(@RequestParam(required = false) String type, @RequestParam(required = false) String scenario) {
        List<AiInterviewQuestion> all = questionService.list(new QueryWrapper<AiInterviewQuestion>().eq("status", "启用"));
        Set<String> types = new HashSet<>();
        Set<String> scenarios = new HashSet<>();
        Set<String> difficulties = new HashSet<>();
        for (AiInterviewQuestion q : all) {
            if (type == null) types.add(q.getType());
            if (type != null && type.equals(q.getType()) && scenario == null) scenarios.add(q.getScenario());
            if (type != null && scenario != null && type.equals(q.getType()) && scenario.equals(q.getScenario())) difficulties.add(q.getDifficulty());
        }
        Map<String, Object> data = new HashMap<>();
        if (type == null) data.put("types", types);
        if (type != null && scenario == null) data.put("scenarios", scenarios);
        if (type != null && scenario != null) data.put("difficulties", difficulties);
        return Result.success(data);
    }

    // 获取题目列表
    @GetMapping("/list")
    public Result getQuestions(@RequestParam String type, @RequestParam String scenario, @RequestParam String difficulty) {
        List<AiInterviewQuestion> questions = questionService.list(
            new QueryWrapper<AiInterviewQuestion>()
                .eq("type", type)
                .eq("scenario", scenario)
                .eq("difficulty", difficulty)
                .eq("status", "启用")
        );
        return Result.success(questions);
    }

    // 修改：面试报告聚合接口，前端只需传 sessionId
    @GetMapping("/report")
    public Result getReport(@RequestParam("sessionId") Long sessionId, @RequestHeader("userId") String userId) {
        try {
            // 1. 查询所有答题
            List<AiInterviewAnswer> answers = answerService.list(
                new QueryWrapper<AiInterviewAnswer>().eq("session_id", sessionId).orderByAsc("created_at")
            );
            
            // 2. 检查是否有处理中的答案
            boolean hasProcessingAnswers = answers.stream().anyMatch(a -> "处理中".equals(a.getStatus()));
            
            // 3. 分组：主答+追问，只包含已完成的答案进行分析
            List<Map<String, Object>> grouped = new ArrayList<>();
            Map<String, Object> lastMain = null;
            
            for (AiInterviewAnswer ans : answers) {
                // 添加处理状态
                boolean isProcessing = "处理中".equals(ans.getStatus());
                
                if (ans.getQuestionId() != null) {
                    lastMain = new HashMap<>();
                    lastMain.put("question", ans.getQuestion());
                    lastMain.put("answer", ans.getAnswerText());
                    lastMain.put("ai_feedback", ans.getAiFeedback());
                    lastMain.put("ai_followup", ans.getAiFollowup());
                    lastMain.put("status", ans.getStatus()); // 添加状态
                    
                    // 只有已完成的才添加分析数据
                    if (!isProcessing) {
                    lastMain.put("pose", parseJson(ans.getPoseJson()));
                    lastMain.put("expression", parseJson(ans.getExpressionJson()));
                    lastMain.put("evaluation", parseJson(ans.getEvaluationJson()));
                    } else {
                        lastMain.put("pose", Collections.emptyMap());
                        lastMain.put("expression", Collections.emptyMap());
                        lastMain.put("evaluation", Collections.emptyMap());
                    }
                    
                    lastMain.put("followups", new ArrayList<>());
                    grouped.add(lastMain);
                } else if (lastMain != null) {
                    List<Map<String, Object>> followups = (List<Map<String, Object>>) lastMain.get("followups");
                    Map<String, Object> f = new HashMap<>();
                    f.put("question", ans.getQuestion());
                    f.put("answer", ans.getAnswerText());
                    f.put("ai_feedback", ans.getAiFeedback());
                    f.put("status", ans.getStatus()); // 添加状态
                    
                    // 只有已完成的才添加分析数据
                    if (!isProcessing) {
                    f.put("pose", parseJson(ans.getPoseJson()));
                    f.put("expression", parseJson(ans.getExpressionJson()));
                    f.put("evaluation", parseJson(ans.getEvaluationJson()));
                    }
                    
                    followups.add(f);
                }
            }

            // 4. 只对已完成的答案进行聚合分析
            List<AggregateReportRequest.ResultItem> results = new ArrayList<>();
            for (AiInterviewAnswer ans : answers) {
                if (!"处理中".equals(ans.getStatus()) && ans.getAnswerText() != null && !ans.getAnswerText().isEmpty()) {
                AggregateReportRequest.ResultItem r = new AggregateReportRequest.ResultItem();
                r.setQuestion(ans.getQuestion());
                r.setPose(parseJson(ans.getPoseJson()));
                r.setExpression(parseJson(ans.getExpressionJson()));
                r.setEvaluation(parseJson(ans.getEvaluationJson()));
                r.setAsrText(ans.getAnswerText());
                r.setComment(ans.getAiFeedback());
                results.add(r);
                }
            }

            // 5. 调用聚合分析接口
            Map<String, Object> aggData;
            if (!results.isEmpty()) {
            com.wwy.dto.AggregateReportRequest req = new com.wwy.dto.AggregateReportRequest();
            req.setResults(results);
            req.setSessionId(sessionId);
            Result agg = sparkController.aggregateReport(req, userId);
                aggData = agg.getData() instanceof Map ? (Map<String, Object>) agg.getData() : new HashMap<>();
            } else {
                // 如果所有答案都在处理中，则返回空的分析结果
                aggData = new HashMap<>();
                aggData.put("abilities", new HashMap<>());
                aggData.put("totalScore", 0);
                aggData.put("advice", "分析中，请稍后查看...");
                aggData.put("advantages", "答案评测中，请稍后查看完整报告");
                aggData.put("disadvantages", "");
                aggData.put("recommendations", new ArrayList<>());
            }

            // 6. 组装返回，添加处理状态标志
            Map<String, Object> resp = new HashMap<>();
            resp.put("answers", grouped);
            resp.put("hasProcessingAnswers", hasProcessingAnswers);
            resp.putAll(aggData);

            // 7. 如果有已完成的答案，则更新session
            if (!results.isEmpty()) {
            JSONObject abilityJson = new JSONObject();
            abilityJson.put("abilities", aggData.get("abilities"));
            abilityJson.put("totalScore", aggData.get("totalScore"));
            JSONObject feedbackJson = new JSONObject();
            feedbackJson.put("advice", aggData.get("advice"));
            feedbackJson.put("advantages", aggData.get("advantages"));
            feedbackJson.put("disadvantages", aggData.get("disadvantages"));
            feedbackJson.put("recommendations", aggData.get("recommendations"));
            
            AiInterviewSession session = sessionService.getById(sessionId);
            session.setAiAbilityScores(abilityJson.toJSONString());
            session.setAiFeedback(feedbackJson.toJSONString());
            sessionService.updateById(session);
            }

            return Result.success(resp);
        } catch (Exception e) {
            logger.error("getReport接口异常", e);
            return Result.error("获取AI报告失败，请稍后重试");
        }
    }

    // 七牛云上传凭证接口
    @GetMapping("/qiniu/upload-token")
    public Map<String, String> getQiniuUploadToken() {
        // 替换为你的AK/SK/空间名/域名
        String ACCESS_KEY = "xx7oH4YLQ595GltQj3VvZ-zBt9oI7X7i_qLu51Nk";
        String SECRET_KEY = "WqQ54ibVDC4L9tzIKKDGPPX9rsV5Bq-y6GG8n3RB";
        String BUCKET = "ai213";
        String DOMAIN = "http://file.wangweiye.top";
        Auth auth = Auth.create(ACCESS_KEY, SECRET_KEY);
        String upToken = auth.uploadToken(BUCKET, null, 3600, null);
        Map<String, String> result = new HashMap<>();
        result.put("uploadToken", upToken);
        result.put("bucket", BUCKET);
        result.put("domain", DOMAIN);
        return result;
    }
} 