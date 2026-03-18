package com.senior.service;

import java.util.List;

import com.senior.domain.model.GrowthStageConfigDo;

/**
 * 生长阶段配置 Service 接口
 */
public interface GrowthStageConfigService {

    /**
     * 新增配置
     */
    boolean create(GrowthStageConfigDo record);

    /**
     * 删除配置
     */
    boolean deleteById(Long id);

    /**
     * 更新配置
     */
    boolean update(GrowthStageConfigDo record);

    /**
     * 根据ID查询
     */
    GrowthStageConfigDo getById(Long id);

    /**
     * 根据阶段代码查询
     */
    GrowthStageConfigDo getByStageCode(Integer stageCode);

    /**
     * 获取所有配置
     */
    List<GrowthStageConfigDo> getAll();

    /**
     * 根据阶段代码获取告警阈值
     */
    Double getAlertThresholdByStageCode(Integer stageCode);

    /**
     * 根据阶段代码获取阶段名称
     */
    String getStageNameByCode(Integer stageCode);

    /**
     * 根据体重获取对应的生长阶段代码
     * @param weight 体重
     * @return 生长阶段代码，如果没有匹配返回null
     */
    Integer getStageCodeByWeight(Double weight);

    /**
     * 根据体重获取对应的生长阶段配置
     * @param weight 体重
     * @return 生长阶段配置
     */
    GrowthStageConfigDo getStageByWeight(Double weight);
}
