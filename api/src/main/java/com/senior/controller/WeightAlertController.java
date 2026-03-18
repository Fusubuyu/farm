package com.senior.controller;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.senior.common.Result;
import com.senior.domain.model.WeightAlertDo;
import com.senior.service.WeightAlertService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

/**
 * 体重预警 Controller
 */
@Api(tags = "体重预警接口")
@RestController
@Slf4j
@RequestMapping("/weightAlert")
public class WeightAlertController extends AbstractController {

    @Resource
    private WeightAlertService weightAlertService;

    @ApiOperation(value = "获取未读预警列表", notes = "获取所有未读的体重预警")
    @GetMapping("/unread")
    public Result<List<WeightAlertDo>> getUnreadAlerts() {
        List<WeightAlertDo> alerts = weightAlertService.getUnreadAlerts();
        return Result.ok(alerts);
    }

    @ApiOperation(value = "获取最近预警列表", notes = "获取最近的体重预警记录")
    @GetMapping("/recent")
    public Result<List<WeightAlertDo>> getRecentAlerts(@RequestParam(value = "limit", defaultValue = "50") Integer limit) {
        List<WeightAlertDo> alerts = weightAlertService.getRecentAlerts(limit);
        return Result.ok(alerts);
    }

    @ApiOperation(value = "获取未读数量", notes = "获取未读预警数量")
    @GetMapping("/unreadCount")
    public Result<Map<String, Object>> getUnreadCount() {
        int count = weightAlertService.countUnread();
        Map<String, Object> result = new HashMap<>();
        result.put("count", count);
        return Result.ok(result);
    }

    @ApiOperation(value = "标记已读", notes = "标记指定预警为已读")
    @PostMapping("/{id}/read")
    public Result<Boolean> markRead(@PathVariable("id") Long id) {
        boolean success = weightAlertService.markRead(id);
        return success ? Result.ok(Boolean.TRUE) : Result.error("标记失败");
    }

    @ApiOperation(value = "标记全部已读", notes = "将所有未读预警标记为已读")
    @PostMapping("/readAll")
    public Result<Boolean> markAllRead() {
        boolean success = weightAlertService.markAllRead();
        return success ? Result.ok(Boolean.TRUE) : Result.error("标记失败");
    }
}
