package com.ecstudy.modules.work.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecstudy.common.util.UserInfoUtil;
import com.ecstudy.common.util.DictUtils;
import com.ecstudy.modules.sys.entity.ExternalUser;
import com.ecstudy.modules.sys.entity.User;
import com.ecstudy.modules.sys.mapper.ExternalUserMapper;
import com.ecstudy.modules.work.entity.AiInterviewSession;
import com.ecstudy.modules.work.entity.AiInterviewSessionQa;
import com.ecstudy.modules.work.service.AiInterviewSessionService;
import com.ecstudy.modules.work.service.AiInterviewSessionQaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/tcms/interviewSession")
public class AiInterviewSessionController {

    @Autowired
    private AiInterviewSessionService sessionService;

    @Autowired
    private AiInterviewSessionQaService qaService;
    
    @Autowired
    private ExternalUserMapper externalUserMapper;

    // 页面初始化
    @GetMapping("/list")
    public ModelAndView listPage() {
        return new ModelAndView("/tcms/interviewSession/list");
    }

    // 分页查询
    @PostMapping(value = "/list", produces = "application/json;charset=UTF-8")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") int page,
                                    @RequestParam(defaultValue = "10") int limit,
                                    @RequestParam(required = false) String position,
                                    @RequestParam(required = false) String status) {
        QueryWrapper<AiInterviewSession> wrapper = new QueryWrapper<>();
        
        // 获取当前用户
        User currentUser = UserInfoUtil.getUserInfo();
        
        // 获取用户角色
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        boolean isAdmin = authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        // 非管理员用户只能查看自己的记录
        if (!isAdmin && currentUser != null) {
            // 查询external_user_id
            ExternalUser externalUser = externalUserMapper.selectOne(
                new QueryWrapper<ExternalUser>().eq("user_id", currentUser.getId())
            );
            
            if (externalUser != null) {
                // 使用external_user_id作为查询条件，直接查询user_id字段
                wrapper.eq("user_id", externalUser.getExternalUserId().toString());
            } else {
                // 找不到映射关系时，使用内部user_id
                wrapper.eq("user_id", currentUser.getId());
            }
        }
        // 管理员不做任何限制，可以查看所有记录
        
        if (position != null && !position.isEmpty()) wrapper.like("position", position);
        if (status != null && !status.isEmpty()) wrapper.eq("status", status);
        wrapper.orderByDesc("start_time");
        Page<AiInterviewSession> p = sessionService.page(new Page<>(page, limit), wrapper);
        
        // 使用字典翻译数据
        List<AiInterviewSession> records = p.getRecords();
        records.forEach(this::translateDictFields);
        
        return Map.of(
            "code", 0,
            "msg", "",
            "count", p.getTotal(),
            "data", records
        );
    }

    // 详情
    @GetMapping(value = "/detail/{id}", produces = "application/json;charset=UTF-8")
    public AiInterviewSession detail(@PathVariable Long id) {
        // 获取当前用户
        User currentUser = UserInfoUtil.getUserInfo();
        
        // 获取用户角色
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        boolean isAdmin = authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        // 获取请求的面试会话
        AiInterviewSession session = sessionService.getById(id);
        
        // 只对非管理员用户进行限制
        if (session != null && !isAdmin && currentUser != null) {
            // 查询external_user_id
            ExternalUser externalUser = externalUserMapper.selectOne(
                new QueryWrapper<ExternalUser>().eq("user_id", currentUser.getId())
            );
            
            if (externalUser != null) {
                // 检查是否是该用户的面试记录
                if (session.getUserId() != null && !externalUser.getExternalUserId().toString().equals(session.getUserId())) {
                    return null; // 无权限访问返回空
                }
            } else {
                // 如果找不到映射关系，还是使用原来的user_id检查
                if (!currentUser.getId().equals(session.getUserId())) {
                    return null; // 无权限访问返回空
                }
            }
        }
        
        // 翻译字典字段
        if (session != null) {
            translateDictFields(session);
        }
        
        return session;
    }

    // 问答详情列表
    @GetMapping(value = "/qaList", produces = "application/json;charset=UTF-8")
    public Map<String, Object> qaList(@RequestParam(required = true) Long session_id) {
        // 检查session_id是否为null
        if (session_id == null) {
            return Map.of(
                "code", 400,
                "msg", "缺少必要参数session_id",
                "data", null
            );
        }
        
        // 获取当前用户
        User currentUser = UserInfoUtil.getUserInfo();
        
        // 获取用户角色
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Collection<? extends GrantedAuthority> authorities = auth.getAuthorities();
        boolean isAdmin = authorities.stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        
        // 只对非管理员用户进行限制
        if (!isAdmin && currentUser != null) {
            // 查找面试会话
            AiInterviewSession session = sessionService.getById(session_id);
            
            // 查询external_user_id
            ExternalUser externalUser = externalUserMapper.selectOne(
                new QueryWrapper<ExternalUser>().eq("user_id", currentUser.getId())
            );
            
            // 检查是否是该用户的面试
            if (session == null) {
                return Map.of(
                    "code", 404,
                    "msg", "记录不存在",
                    "data", null
                );
            }
            
            // 权限检查
            boolean hasPermission = false;
            
            if (externalUser != null) {
                // 使用external_user_id检查
                hasPermission = externalUser.getExternalUserId().toString().equals(session.getUserId());
            } else {
                // 使用user_id检查
                hasPermission = currentUser.getId().equals(session.getUserId());
            }
            
            if (!hasPermission) {
                return Map.of(
                    "code", 403,
                    "msg", "无权访问此记录",
                    "data", null
                );
            }
        }
        
        List<AiInterviewSessionQa> qaList = qaService.lambdaQuery()
            .eq(AiInterviewSessionQa::getSessionId, session_id)
            .orderByAsc(AiInterviewSessionQa::getCreatedAt)
            .list();
        
        return Map.of(
            "code", 0,
            "msg", "",
            "data", qaList
        );
    }

    // 详情页页面跳转
    @GetMapping("/detail")
    public ModelAndView detailPage() {
        return new ModelAndView("/tcms/interviewSession/detail");
    }

    // 单题详情页页面跳转
    @GetMapping("/qaDetail")
    public ModelAndView qaDetailPage() {
        return new ModelAndView("/tcms/interviewSession/qaDetail");
    }
    
    /**
     * 翻译面试会话中的字典字段
     */
    private void translateDictFields(AiInterviewSession session) {
        if (session != null) {
            // 翻译岗位
            if (session.getPosition() != null) {
                String positionLabel = DictUtils.getDictLabel(session.getPosition(), "type", session.getPosition());
                session.setPosition(positionLabel);
            }
            
            // 翻译场景
            if (session.getScenario() != null) {
                String scenarioLabel = DictUtils.getDictLabel(session.getScenario(), "scenario", session.getScenario());
                session.setScenario(scenarioLabel);
            }
            
            // 翻译状态
            if (session.getStatus() != null) {
                String statusLabel = DictUtils.getDictLabel(session.getStatus(), "interview_status", session.getStatus());
                session.setStatus(statusLabel);
            }
        }
    }
} 