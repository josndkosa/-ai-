package com.ecstudy.modules.work.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecstudy.modules.work.entity.AiInterviewQuestion;
import com.ecstudy.modules.work.service.AiInterviewQuestionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import java.util.*;
import jakarta.servlet.http.HttpServletResponse;

@Controller
@RequestMapping("/tcms/interviewQuestion")
public class AiInterviewQuestionController {
    @Autowired
    private AiInterviewQuestionService questionService;

    // 页面跳转
    @GetMapping("/list")
    public ModelAndView listPage() {
        return new ModelAndView("/tcms/interviewSession/questionList");
    }

    // 分页查询
    @ResponseBody
    @PostMapping(value = "/list", produces = "application/json;charset=UTF-8")
    public Map<String, Object> list(
            @RequestParam(defaultValue = "1") int draw,
            @RequestParam(defaultValue = "0") int start,
            @RequestParam(defaultValue = "10") int length,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String scenario,
            @RequestParam(required = false) String difficulty,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String question,
            @RequestParam(required = false, defaultValue = "create_time") String orderColumn,
            @RequestParam(required = false, defaultValue = "desc") String orderDir
    ) {
        int page = start / length + 1;
        QueryWrapper<AiInterviewQuestion> wrapper = new QueryWrapper<>();
        if (type != null && !type.isEmpty()) wrapper.eq("type", type);
        if (scenario != null && !scenario.isEmpty()) wrapper.eq("scenario", scenario);
        if (difficulty != null && !difficulty.isEmpty()) wrapper.eq("difficulty", difficulty);
        if (status != null && !status.isEmpty()) wrapper.eq("status", status);
        if (question != null && !question.isEmpty()) wrapper.like("question", question);

        // 排序白名单，防止SQL注入
        Set<String> allowOrderCols = Set.of("id", "create_time");
        if (!allowOrderCols.contains(orderColumn)) {
            orderColumn = "create_time";
        }
        boolean isAsc = "asc".equalsIgnoreCase(orderDir);

        wrapper.orderBy(true, isAsc, orderColumn);

        Page<AiInterviewQuestion> p = questionService.page(new Page<>(page, length), wrapper);
        return Map.of(
            "draw", draw,
            "recordsTotal", p.getTotal(),
            "recordsFiltered", p.getTotal(),
            "data", p.getRecords()
        );
    }

    // 新增
    @ResponseBody
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody AiInterviewQuestion q) {
        questionService.save(q);
        return Map.of("code", 0, "msg", "新增成功");
    }

    // 修改
    @ResponseBody
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody AiInterviewQuestion q) {
        questionService.updateById(q);
        return Map.of("code", 0, "msg", "修改成功");
    }

    // 删除
    @ResponseBody
    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestParam Long id) {
        questionService.removeById(id);
        return Map.of("code", 0, "msg", "删除成功");
    }

    // 标签管理：获取所有标签
    @ResponseBody
    @GetMapping("/tags")
    public Map<String, Object> tags() {
        List<AiInterviewQuestion> list = questionService.list();
        Set<String> tags = new HashSet<>();
        for (AiInterviewQuestion q : list) {
            if (q.getAbilityTags() != null && !q.getAbilityTags().isEmpty()) {
                tags.addAll(Arrays.asList(q.getAbilityTags().split(",")));
            }
        }
        return Map.of("code", 0, "data", tags);
    }

    // 批量删除
    @ResponseBody
    @PostMapping("/batchDelete")
    public Map<String, Object> batchDelete(@RequestParam String ids) {
        List<Long> idList = Arrays.stream(ids.split(",")).map(Long::valueOf).toList();
        questionService.removeByIds(idList);
        return Map.of("code", 0, "msg", "批量删除成功");
    }

    // 批量导出Excel（简单返回CSV格式，实际可用POI等生成Excel）
    @PostMapping("/exportExcel")
    public void exportExcel(@RequestParam("ids") String ids, HttpServletResponse response) throws Exception {
        List<Long> idList = Arrays.stream(ids.split(",")).map(Long::valueOf).toList();
        List<AiInterviewQuestion> list = questionService.listByIds(idList);
        response.setContentType("text/csv;charset=UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename=questions.csv");
        StringBuilder sb = new StringBuilder();
        sb.append("ID,题目内容,类型,场景,难度,能力标签,知识点,来源,状态,创建时间\n");
        for (AiInterviewQuestion q : list) {
            sb.append(q.getId()).append(",")
              .append(q.getQuestion().replaceAll(",", "，")).append(",")
              .append(q.getType()).append(",")
              .append(q.getScenario()).append(",")
              .append(q.getDifficulty()).append(",")
              .append(q.getAbilityTags()).append(",")
              .append(q.getExpectedPoints()).append(",")
              .append(q.getSource()).append(",")
              .append(q.getStatus()).append(",")
              .append(q.getCreateTime()).append("\n");
        }
        response.getWriter().write(sb.toString());
    }
} 