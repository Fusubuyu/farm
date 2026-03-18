package com.senior.service.impl;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.PostConstruct;
import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import com.senior.dao.GrowthStageConfigDao;
import com.senior.domain.model.GrowthStageConfigDo;
import com.senior.service.GrowthStageConfigService;

import lombok.extern.slf4j.Slf4j;

/**
 * 生长阶段配置 Service 实现类
 */
@Service
@Slf4j
public class GrowthStageConfigServiceImpl implements GrowthStageConfigService {

    @Resource
    private GrowthStageConfigDao growthStageConfigDao;

    // 缓存配置数据
    private Map<Integer, GrowthStageConfigDo> configCache = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        refreshCache();
    }

    /**
     * 刷新缓存
     */
    public void refreshCache() {
        try {
            List<GrowthStageConfigDo> configs = growthStageConfigDao.selectAll();
            configCache.clear();
            for (GrowthStageConfigDo config : configs) {
                configCache.put(config.getStageCode(), config);
            }
            log.info("生长阶段配置缓存刷新完成，共 {} 条配置", configs.size());
        } catch (Exception e) {
            log.error("刷新生长阶段配置缓存失败", e);
        }
    }

    @Override
    public boolean create(GrowthStageConfigDo record) {
        long now = System.currentTimeMillis();
        record.setCreateTime(now);
        
        // 自动生成阶段代码
        if (record.getStageCode() == null) {
            Integer maxCode = growthStageConfigDao.selectMaxStageCode();
            record.setStageCode(maxCode + 1);
        }
        
        boolean success = growthStageConfigDao.insert(record) > 0;
        if (success) {
            refreshCache();
        }
        return success;
    }

    @Override
    public boolean deleteById(Long id) {
        boolean success = growthStageConfigDao.deleteById(id) > 0;
        if (success) {
            refreshCache();
        }
        return success;
    }

    @Override
    public boolean update(GrowthStageConfigDo record) {
        record.setUpdateTime(System.currentTimeMillis());
        boolean success = growthStageConfigDao.update(record) > 0;
        if (success) {
            refreshCache();
        }
        return success;
    }

    @Override
    public GrowthStageConfigDo getById(Long id) {
        return growthStageConfigDao.selectById(id);
    }

    @Override
    public GrowthStageConfigDo getByStageCode(Integer stageCode) {
        // 优先从缓存获取
        GrowthStageConfigDo config = configCache.get(stageCode);
        if (config == null) {
            config = growthStageConfigDao.selectByStageCode(stageCode);
            if (config != null) {
                configCache.put(stageCode, config);
            }
        }
        return config;
    }

    @Override
    public List<GrowthStageConfigDo> getAll() {
        return growthStageConfigDao.selectAll();
    }

    @Override
    public Double getAlertThresholdByStageCode(Integer stageCode) {
        GrowthStageConfigDo config = getByStageCode(stageCode);
        if (config != null && config.getAlertThreshold() != null) {
            return config.getAlertThreshold();
        }
        // 默认返回10公斤
        return 10.0;
    }

    @Override
    public String getStageNameByCode(Integer stageCode) {
        GrowthStageConfigDo config = getByStageCode(stageCode);
        if (config != null && config.getStageName() != null) {
            return config.getStageName();
        }
        return "未知阶段";
    }

    @Override
    public Integer getStageCodeByWeight(Double weight) {
        GrowthStageConfigDo config = getStageByWeight(weight);
        return config != null ? config.getStageCode() : null;
    }

    @Override
    public GrowthStageConfigDo getStageByWeight(Double weight) {
        if (weight == null) {
            return null;
        }
        // 优先从缓存中查找
        for (GrowthStageConfigDo config : configCache.values()) {
            if (config.getMinWeight() != null && config.getMaxWeight() != null) {
                if (weight >= config.getMinWeight() && weight <= config.getMaxWeight()) {
                    return config;
                }
            }
        }
        // 缓存未命中，从数据库查询
        return growthStageConfigDao.selectByWeight(weight);
    }
}
