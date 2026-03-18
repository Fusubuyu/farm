package com.senior.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senior.domain.model.GrowthStageConfigDo;

/**
 * 生长阶段配置 DAO
 */
@Mapper
public interface GrowthStageConfigDao {

    /**
     * 新增
     */
    int insert(GrowthStageConfigDo record);

    /**
     * 根据ID删除
     */
    int deleteById(@Param("id") Long id);

    /**
     * 更新
     */
    int update(GrowthStageConfigDo record);

    /**
     * 根据ID查询
     */
    GrowthStageConfigDo selectById(@Param("id") Long id);

    /**
     * 根据阶段代码查询
     */
    GrowthStageConfigDo selectByStageCode(@Param("stageCode") Integer stageCode);

    /**
     * 查询所有配置
     */
    List<GrowthStageConfigDo> selectAll();

    /**
     * 查询最大阶段代码
     */
    Integer selectMaxStageCode();

    /**
     * 根据体重查询对应的生长阶段
     */
    GrowthStageConfigDo selectByWeight(@Param("weight") Double weight);
}
