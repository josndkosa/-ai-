package com.wwy.controller;

import com.wwy.pojo.Collect;
import com.wwy.result.Result;
import com.wwy.service.CollectService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/collect")
public class CollectController {

    private static final Logger logger = LoggerFactory.getLogger(CollectController.class);

    @Autowired
    private CollectService collectService;

    @PostMapping("/add")
    public Result addCollect(@RequestParam Long userId, @RequestParam Long bookId) {
        try {
            logger.info("Adding collect: userId={}, bookId={}", userId, bookId);
            int result = collectService.addCollect(userId, bookId);
            if (result > 0) {
                logger.info("Collect added successfully");
                return Result.success();
            } else {
                logger.warn("Failed to add collect");
                return Result.error("收藏失败");
            }
        } catch (Exception e) {
            logger.error("Error adding collect", e);
            return Result.error("收藏失败: " + e.getMessage());
        }
    }

    @PostMapping("/remove")
    public Result removeCollect(@RequestParam Long userId, @RequestParam Long bookId) {
        try {
            logger.info("Removing collect: userId={}, bookId={}", userId, bookId);
            int result = collectService.removeCollect(userId, bookId);
            if (result > 0) {
                logger.info("Collect removed successfully");
                return Result.success();
            } else {
                logger.warn("Failed to remove collect");
                return Result.error("取消收藏失败");
            }
        } catch (Exception e) {
            logger.error("Error removing collect", e);
            return Result.error("取消收藏失败: " + e.getMessage());
        }
    }

    @GetMapping("/check")
    public Result isCollected(@RequestParam Long userId, @RequestParam Long bookId) {
        try {
            logger.info("Checking collect status: userId={}, bookId={}", userId, bookId);
            boolean isCollected = collectService.isCollected(userId, bookId);
            return Result.success(isCollected);
        } catch (Exception e) {
            logger.error("Error checking collect status", e);
            return Result.error("检查收藏状态失败: " + e.getMessage());
        }
    }

    @GetMapping("/list")
    public Result getCollectList(@RequestParam Long userId) {
        try {
            logger.info("Getting collect list for userId={}", userId);
            List<Collect> collectList = collectService.getCollectList(userId);
            logger.info("Found {} collects for userId={}", collectList.size(), userId);
            return Result.success(collectList);
        } catch (Exception e) {
            logger.error("Error getting collect list", e);
            return Result.error("获取收藏列表失败: " + e.getMessage());
        }
    }
} 