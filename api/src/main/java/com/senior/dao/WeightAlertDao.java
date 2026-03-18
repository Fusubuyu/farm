package com.senior.dao;

import java.util.List;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import com.senior.domain.model.WeightAlertDo;

/**
 * 体重预警记录 DAO
 */
@Mapper
public interface WeightAlertDao {

    /**
     * 新增
     */
    int insert(WeightAlertDo record);

    /**
     * 批量新增
     */
    int batchInsert(@Param("list") List<WeightAlertDo> list);

    /**
     * 根据ID删除
     */
    int deleteById(@Param("id") Long id);

    /**
     * 更新已读状态
     */
    int updateReadStatus(@Param("id") Long id, @Param("isRead") Integer isRead);

    /**
     * 标记全部已读
     */
    int markAllRead();

    /**
     * 根据ID查询
     */
    WeightAlertDo selectById(@Param("id") Long id);

    /**
     * 查询未读预警列表
     */
    List<WeightAlertDo> selectUnreadAlerts();

    /**
     * 查询最近的预警列表
     */
    List<WeightAlertDo> selectRecentAlerts(@Param("limit") Integer limit);

    /**
     * 查询未读预警数量
     */
    int countUnread();
}
