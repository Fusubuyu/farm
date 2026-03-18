package com.senior.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.senior.domain.model.WeightRecordDo;

/**
 * 体重记录 Dao 接口
 */
public interface WeightRecordDao {

    /**
     * 插入一条数据
     *
     * @param record
     * @return
     */
    int insert(WeightRecordDo record);

    /**
     * 根据牲畜ID查询体重记录列表（按时间降序）
     *
     * @param animalsId
     * @return
     */
    List<WeightRecordDo> queryByAnimalsId(@Param("animalsId") Long animalsId);

    /**
     * 根据牲畜ID查询最近N条体重记录
     *
     * @param animalsId
     * @param limit
     * @return
     */
    List<WeightRecordDo> queryRecentByAnimalsId(@Param("animalsId") Long animalsId, @Param("limit") int limit);

    /**
     * 查询所有牲畜的最近两条体重记录
     *
     * @return
     */
    List<WeightRecordDo> queryAllRecentRecords();

}
