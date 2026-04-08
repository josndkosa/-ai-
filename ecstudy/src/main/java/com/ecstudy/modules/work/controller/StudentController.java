package com.ecstudy.modules.work.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ecstudy.modules.work.entity.Users;
import com.ecstudy.modules.work.entity.UserInfo;
import com.ecstudy.modules.work.service.UsersService;
import com.ecstudy.modules.work.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import java.util.*;

@RestController
@RequestMapping("/tcms/student")
public class StudentController {
    @Autowired
    private UsersService usersService;
    @Autowired
    private UserInfoService userInfoService;

    // 页面跳转
    @GetMapping("/list")
    public ModelAndView listPage() {
        return new ModelAndView("/tcms/student/list");
    }

    @GetMapping("")
    public ModelAndView studentPage() {
        return new ModelAndView("/tcms/student/list");
    }

    // 学生表单页面
    @GetMapping("/form")
    public ModelAndView formPage(@RequestParam(required = false) Integer id, Model model) {
        if (id != null) {
            // 编辑模式 - 获取学生信息
            Users user = usersService.getById(id);
            UserInfo info = userInfoService.getById(id);
            
            // 合并用户信息为一个Map
            Map<String, Object> student = new HashMap<>();
            if (user != null) {
                student.put("userId", user.getUserId());
                student.put("username", user.getUsername());
                student.put("role", user.getRole());
                student.put("createdAt", user.getCreatedAt());
                student.put("status", user.getStatus());
                student.put("lastLogin", user.getLastLogin());
            }
            
            if (info != null) {
                student.put("name", info.getName());
                student.put("phoneNumber", info.getPhoneNumber());
                student.put("email", info.getEmail());
                student.put("age", info.getAge());
                student.put("educationLevel", info.getEducationLevel());
                student.put("address", info.getAddress());
                student.put("interests", info.getInterests());
                student.put("profession", info.getProfession());
                student.put("jobYears", info.getJobYears());
                student.put("skills", info.getSkills());
                student.put("targetPosition", info.getTargetPosition());
            }
            
            model.addAttribute("student", student);
        }
        
        return new ModelAndView("/tcms/student/form");
    }

    // 分页查询（只查学生）
    @PostMapping("/list")
    public Map<String, Object> list(@RequestParam(defaultValue = "1") int draw,
                                    @RequestParam(defaultValue = "0") int start,
                                    @RequestParam(defaultValue = "10") int length,
                                    @RequestParam(required = false) String username,
                                    @RequestParam(required = false) String name) {
        int page = start / length + 1;
        QueryWrapper<Users> wrapper = new QueryWrapper<>();
        
        if (username != null && !username.isEmpty()) wrapper.like("username", username);
        Page<Users> p = usersService.page(new Page<>(page, length), wrapper);
        // 联合查user_info
        List<Map<String, Object>> result = new ArrayList<>();
        for (Users u : p.getRecords()) {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", u.getUserId());
            map.put("username", u.getUsername());
            map.put("role", u.getRole());
            map.put("createdAt", u.getCreatedAt());
            map.put("status", u.getStatus());
            map.put("lastLogin", u.getLastLogin());
            // 默认值，防止DataTables报错
            map.put("name", "");
            map.put("phoneNumber", "");
            map.put("email", "");
            map.put("age", "");
            map.put("educationLevel", "");
            map.put("address", "");
            map.put("interests", "");
            map.put("profession", "");
            map.put("jobYears", "");
            map.put("skills", "");
            map.put("targetPosition", "");
            UserInfo info = userInfoService.getById(u.getUserId());
            if (info != null) {
                if(info.getName()!=null) map.put("name", info.getName());
                if(info.getPhoneNumber()!=null) map.put("phoneNumber", info.getPhoneNumber());
                if(info.getEmail()!=null) map.put("email", info.getEmail());
                if(info.getAge()!=null) map.put("age", info.getAge());
                if(info.getEducationLevel()!=null) map.put("educationLevel", info.getEducationLevel());
                if(info.getAddress()!=null) map.put("address", info.getAddress());
                if(info.getInterests()!=null) map.put("interests", info.getInterests());
                if(info.getProfession()!=null) map.put("profession", info.getProfession());
                if(info.getJobYears()!=null) map.put("jobYears", info.getJobYears());
                if(info.getSkills()!=null) map.put("skills", info.getSkills());
                if(info.getTargetPosition()!=null) map.put("targetPosition", info.getTargetPosition());
            }
            result.add(map);
        }
        return Map.of(
            "draw", draw,
            "recordsTotal", p.getTotal(),
            "recordsFiltered", p.getTotal(),
            "data", result
        );
    }

    // 新增学生
    @PostMapping("/add")
    public Map<String, Object> add(@RequestBody Map<String, Object> param) {
        Users u = new Users();
        u.setUsername((String)param.get("username"));
        u.setPassword((String)param.get("password"));
        u.setRole("student");
        u.setCreatedAt(new Date());
        u.setStatus("active");
        usersService.save(u);
        UserInfo info = new UserInfo();
        info.setUserId(u.getUserId());
        info.setName((String)param.get("name"));
        info.setPhoneNumber((String)param.get("phoneNumber"));
        info.setEmail((String)param.get("email"));
        info.setAge(param.get("age")!=null ? Integer.valueOf(param.get("age").toString()) : null);
        info.setEducationLevel((String)param.get("educationLevel"));
        info.setAddress((String)param.get("address"));
        info.setInterests((String)param.get("interests"));
        info.setProfession((String)param.get("profession"));
        info.setJobYears(param.get("jobYears")!=null ? Integer.valueOf(param.get("jobYears").toString()) : null);
        info.setSkills((String)param.get("skills"));
        info.setTargetPosition((String)param.get("targetPosition"));
        userInfoService.save(info);
        return Map.of("code", 0, "msg", "新增成功");
    }

    // 修改学生
    @PostMapping("/update")
    public Map<String, Object> update(@RequestBody Map<String, Object> param) {
        Integer userId = (Integer)param.get("userId");
        Users u = usersService.getById(userId);
        if (u != null) {
            u.setUsername((String)param.get("username"));
            if(param.get("password")!=null) u.setPassword((String)param.get("password"));
            usersService.updateById(u);
        }
        UserInfo info = userInfoService.getById(userId);
        if (info != null) {
            info.setName((String)param.get("name"));
            info.setPhoneNumber((String)param.get("phoneNumber"));
            info.setEmail((String)param.get("email"));
            info.setAge(param.get("age")!=null ? Integer.valueOf(param.get("age").toString()) : null);
            info.setEducationLevel((String)param.get("educationLevel"));
            info.setAddress((String)param.get("address"));
            info.setInterests((String)param.get("interests"));
            info.setProfession((String)param.get("profession"));
            info.setJobYears(param.get("jobYears")!=null ? Integer.valueOf(param.get("jobYears").toString()) : null);
            info.setSkills((String)param.get("skills"));
            info.setTargetPosition((String)param.get("targetPosition"));
            userInfoService.updateById(info);
        }
        return Map.of("code", 0, "msg", "修改成功");
    }

    // 统一保存方法（新增或更新）
    @PostMapping("/save")
    public Map<String, Object> save(@RequestParam Map<String, Object> param) {
        // 判断是新增还是更新
        if (param.get("userId") != null && !param.get("userId").toString().isEmpty()) {
            // 更新现有学生
            Integer userId = Integer.valueOf(param.get("userId").toString());
            Users u = usersService.getById(userId);
            if (u != null) {
                u.setUsername((String)param.get("username"));
                if(param.get("password")!=null && !param.get("password").toString().isEmpty()) {
                    u.setPassword((String)param.get("password"));
                }
                usersService.updateById(u);
            }
            UserInfo info = userInfoService.getById(userId);
            if (info != null) {
                info.setName((String)param.get("name"));
                info.setPhoneNumber((String)param.get("phoneNumber"));
                info.setEmail((String)param.get("email"));
                info.setAge(param.get("age")!=null && !param.get("age").toString().isEmpty() ? 
                    Integer.valueOf(param.get("age").toString()) : null);
                info.setEducationLevel((String)param.get("educationLevel"));
                info.setAddress((String)param.get("address"));
                info.setInterests((String)param.get("interests"));
                info.setProfession((String)param.get("profession"));
                info.setJobYears(param.get("jobYears")!=null && !param.get("jobYears").toString().isEmpty() ? 
                    Integer.valueOf(param.get("jobYears").toString()) : null);
                info.setSkills((String)param.get("skills"));
                info.setTargetPosition((String)param.get("targetPosition"));
                userInfoService.updateById(info);
            }
            return Map.of("code", 0, "msg", "修改成功");
        } else {
            // 新增学生
            Users u = new Users();
            u.setUsername((String)param.get("username"));
            u.setPassword((String)param.get("password"));
            u.setRole("student");
            u.setCreatedAt(new Date());
            u.setStatus("active");
            usersService.save(u);
            UserInfo info = new UserInfo();
            info.setUserId(u.getUserId());
            info.setName((String)param.get("name"));
            info.setPhoneNumber((String)param.get("phoneNumber"));
            info.setEmail((String)param.get("email"));
            info.setAge(param.get("age")!=null && !param.get("age").toString().isEmpty() ? 
                Integer.valueOf(param.get("age").toString()) : null);
            info.setEducationLevel((String)param.get("educationLevel"));
            info.setAddress((String)param.get("address"));
            info.setInterests((String)param.get("interests"));
            info.setProfession((String)param.get("profession"));
            info.setJobYears(param.get("jobYears")!=null && !param.get("jobYears").toString().isEmpty() ? 
                Integer.valueOf(param.get("jobYears").toString()) : null);
            info.setSkills((String)param.get("skills"));
            info.setTargetPosition((String)param.get("targetPosition"));
            userInfoService.save(info);
            return Map.of("code", 0, "msg", "新增成功");
        }
    }

    // 删除学生
    @PostMapping("/delete")
    public Map<String, Object> delete(@RequestParam Integer userId) {
        usersService.removeById(userId);
        userInfoService.removeById(userId);
        return Map.of("code", 0, "msg", "删除成功");
    }
}
