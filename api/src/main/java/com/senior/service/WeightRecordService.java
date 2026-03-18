package com.senior.service;

import java.util.List;

import com.senior.domain.model.WeightRecordDo;

/**
 * 体重记录 Service 接口
 */
public interface WeightRecordService {

    /**
     * 插入一条数据
     *
     * @param record
     * @return
     */
    boolean create(WeightRecordDo record);

    /**
     * 根据牲畜ID查询体重记录列表
     *
     * @param animalsId
     * @return
     */
    List<WeightRecordDo> queryByAnimalsId(Long animalsId);

    /**
     * 根据牲畜ID查询最近N条体重记录
     *
     * @param animalsId
     * @param limit
     * @return
     */
    List<WeightRecordDo> queryRecentByAnimalsId(Long animalsId, int limit);

    /**
     * 查询所有牲畜的最近体重记录
     *
     * @return
     */
    List<WeightRecordDo> queryAllRecentRecords();

}
