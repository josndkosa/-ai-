package com.wwy.controller;

import com.wwy.common.Result;
import com.wwy.pojo.UserInfo;
import com.wwy.service.UserInfoService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class UserInfoController {
    // 定义有效的地址枚举值
    private static final Set<String> VALID_ADDRESSES = new HashSet<>(Arrays.asList("城市", "县城", "乡镇", "农村"));
    
    // 定义字段长度限制
    private static final int MAX_NAME_LENGTH = 30;
    private static final int MAX_PHONE_LENGTH = 20;
    private static final int MAX_EMAIL_LENGTH = 50;
    private static final int MAX_EDUCATION_LENGTH = 30;
    private static final int MAX_INTERESTS_LENGTH = 200;
    private static final int MAX_PROFESSION_LENGTH = 50;
    private static final int MAX_SKILLS_LENGTH = 500;
    private static final int MAX_TARGET_POSITION_LENGTH = 50;
    
    @Autowired
    private UserInfoService userInfoService;
    
    @GetMapping("/userinfo/{userId}")
    public Result getUserInfo(@PathVariable("userId") String userId)
    {
        List<UserInfo> list = userInfoService.getUserInfo(userId);
        return Result.success(list);
    }

    // 修改用户信息
    @PostMapping("/userinfo/update/{userId}")
    public Result updateUserInfo(@PathVariable("userId") String userId, @RequestBody UserInfo userInfo)
    {
        log.info("更新用户信息: userId={}, userInfo={}", userId, userInfo);

        // 验证字段长度
        try {
            // 验证address字段
            if (userInfo.getAddress() != null && !userInfo.getAddress().isEmpty()) {
                if (!VALID_ADDRESSES.contains(userInfo.getAddress())) {
                    log.error("无效的地址值: {}", userInfo.getAddress());
                    return Result.error("居住地只能是：城市、县城、乡镇、农村");
                }
            }
            
            // 验证其他字段长度
            if (userInfo.getName() != null && userInfo.getName().length() > MAX_NAME_LENGTH) {
                return Result.error("姓名长度不能超过" + MAX_NAME_LENGTH + "个字符");
            }
            
            if (userInfo.getPhoneNumber() != null && userInfo.getPhoneNumber().length() > MAX_PHONE_LENGTH) {
                return Result.error("手机号长度不能超过" + MAX_PHONE_LENGTH + "个字符");
            }
            
            if (userInfo.getEmail() != null && userInfo.getEmail().length() > MAX_EMAIL_LENGTH) {
                return Result.error("邮箱长度不能超过" + MAX_EMAIL_LENGTH + "个字符");
            }
            
            if (userInfo.getEducationLevel() != null && userInfo.getEducationLevel().length() > MAX_EDUCATION_LENGTH) {
                return Result.error("教育水平长度不能超过" + MAX_EDUCATION_LENGTH + "个字符");
            }
            
            if (userInfo.getInterests() != null && userInfo.getInterests().length() > MAX_INTERESTS_LENGTH) {
                return Result.error("兴趣爱好长度不能超过" + MAX_INTERESTS_LENGTH + "个字符");
            }
            
            if (userInfo.getProfession() != null && userInfo.getProfession().length() > MAX_PROFESSION_LENGTH) {
                return Result.error("职业长度不能超过" + MAX_PROFESSION_LENGTH + "个字符");
            }
            
            if (userInfo.getSkills() != null && userInfo.getSkills().length() > MAX_SKILLS_LENGTH) {
                return Result.error("技能长度不能超过" + MAX_SKILLS_LENGTH + "个字符");
            }
            
            if (userInfo.getTargetPosition() != null && userInfo.getTargetPosition().length() > MAX_TARGET_POSITION_LENGTH) {
                return Result.error("目标岗位长度不能超过" + MAX_TARGET_POSITION_LENGTH + "个字符");
            }
            
            // 确保userId与请求体中的userId一致
            int userIdInt = Integer.parseInt(userId);
            userInfo.setUserId(userIdInt);
        userInfoService.updateUserInfo(userInfo);
        return Result.success("更新成功");
        } catch (NumberFormatException e) {
            log.error("userId格式错误: {}", userId, e);
            return Result.error("用户ID格式错误");
        } catch (Exception e) {
            log.error("更新用户信息失败", e);
            String errorMsg = e.getMessage();
            if (errorMsg.contains("Data truncated for column")) {
                if (errorMsg.contains("address")) {
                    return Result.error("居住地值无效，只能是：城市、县城、乡镇、农村");
                }
                // 其他字段的截断错误
                return Result.error("输入的数据过长，请检查并修改");
            }
            return Result.error("更新失败: " + e.getMessage());
        }
    }

    // 更新用户头像URL
    @PostMapping("/userinfo/update-avatar/{userId}")
    public Result updateUserAvatar(@PathVariable("userId") String userId, @RequestBody Map<String, String> payload) {
        String avatarUrl = payload.get("avatarUrl");
        if (avatarUrl == null || avatarUrl.trim().isEmpty()) {
            return Result.error("头像URL不能为空");
        }
        
        try {
            int userIdInt = Integer.parseInt(userId);
            userInfoService.updateUserAvatar(userIdInt, avatarUrl);
            return Result.success("头像更新成功");
        } catch (NumberFormatException e) {
            log.error("userId格式错误: {}", userId, e);
            return Result.error("用户ID格式错误");
        } catch (Exception e) {
            log.error("更新用户头像失败", e);
            return Result.error("头像更新失败: " + e.getMessage());
        }
    }
}
