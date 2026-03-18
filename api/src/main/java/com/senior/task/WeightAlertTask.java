package com.senior.task;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Resource;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.senior.domain.model.WeightAlertDo;
import com.senior.domain.model.WeightRecordDo;
import com.senior.domain.vo.request.AnimalsQueryVoRequest;
import com.senior.domain.vo.response.AnimalsQueryVoResponse;
import com.senior.service.AnimalsService;
import com.senior.service.GrowthStageConfigService;
import com.senior.service.WeightAlertService;
import com.senior.service.WeightRecordService;

import lombok.extern.slf4j.Slf4j;

/**
 * 体重预警监控定时任务
 * 每30秒执行一次，检测体重变化是否超过阈值
 */
@Component
@Slf4j
public class WeightAlertTask {

    @Resource
    private AnimalsService animalsService;

    @Resource
    private WeightRecordService weightRecordService;

    @Resource
    private GrowthStageConfigService growthStageConfigService;

    @Resource
    private WeightAlertService weightAlertService;

    // 记录上次检查的时间点，避免重复生成预警
    private Map<Long, Long> lastCheckTimeMap = new HashMap<>();

    /**
     * 定时任务：每30秒检查一次体重变化
     */
    @Scheduled(fixedRate = 30000)
    @Async
    public void checkWeightAlerts() {
        log.debug("开始执行体重预警检查任务...");
        
        try {
            // 查询所有牲畜
            AnimalsQueryVoRequest request = AnimalsQueryVoRequest.builder()
                    .pageNum(1)
                    .pageSize(10000)
                    .build();
            List<AnimalsQueryVoResponse> animals = animalsService.queryList(request);
            
            if (CollectionUtils.isEmpty(animals)) {
                log.debug("暂无牲畜数据，跳过检查");
                return;
            }

            List<WeightAlertDo> alerts = new ArrayList<>();
            long currentTime = System.currentTimeMillis();

            for (AnimalsQueryVoResponse animal : animals) {
                try {
                    WeightAlertDo alert = checkSingleAnimal(animal, currentTime);
                    if (alert != null) {
                        alerts.add(alert);
                    }
                } catch (Exception e) {
                    log.error("检查牲畜[{}]体重预警时出错: {}", animal.getId(), e.getMessage());
                }
            }

            // 批量保存预警记录
            if (CollectionUtils.isNotEmpty(alerts)) {
                weightAlertService.batchCreate(alerts);
                log.info("生成 {} 条体重变化预警", alerts.size());
            }

        } catch (Exception e) {
            log.error("体重预警检查任务执行失败", e);
        }
    }

    /**
     * 检查单个牲畜的体重变化
     */
    private WeightAlertDo checkSingleAnimal(AnimalsQueryVoResponse animal, long currentTime) {
        Long animalsId = animal.getId();
        
        // 获取最近两条体重记录
        List<WeightRecordDo> records = weightRecordService.queryRecentByAnimalsId(animalsId, 2);
        
        if (records == null || records.size() < 2) {
            // 记录不足两条，无法比较
            return null;
        }

        WeightRecordDo latest = records.get(0);
        WeightRecordDo previous = records.get(1);

        // 检查是否已经处理过这条最新记录
        Long lastCheckTime = lastCheckTimeMap.get(animalsId);
        if (lastCheckTime != null && lastCheckTime >= latest.getRecordTime()) {
            // 已经检查过，跳过
            return null;
        }

        // 计算体重变化
        double weightChange = Math.abs(latest.getWeight() - previous.getWeight());
        
        // 获取该生长阶段的告警阈值
        Integer growthStage = animal.getGrowthStage();
        Double threshold = growthStageConfigService.getAlertThresholdByStageCode(growthStage);

        // 判断是否超过阈值
        if (weightChange > threshold) {
            // 更新检查时间
            lastCheckTimeMap.put(animalsId, latest.getRecordTime());

            // 创建预警记录
            return WeightAlertDo.builder()
                    .animalsId(animalsId)
                    .animalsName(animal.getName())
                    .growthStage(growthStage)
                    .previousWeight(previous.getWeight())
                    .currentWeight(latest.getWeight())
                    .weightChange(weightChange)
                    .threshold(threshold)
                    .alertTime(currentTime)
                    .isRead(0)
                    .build();
        }

        return null;
    }
}
