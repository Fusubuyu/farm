package com.senior.service;

import java.util.List;

import com.senior.domain.model.WeightAlertDo;

/**
 * 体重预警 Service 接口
 */
public interface WeightAlertService {

    /**
     * 新增预警
     */
    boolean create(WeightAlertDo record);

    /**
     * 批量新增预警
     */
    boolean batchCreate(List<WeightAlertDo> list);

    /**
     * 删除预警
     */
    boolean deleteById(Long id);

    /**
     * 标记已读
     */
    boolean markRead(Long id);

    /**
     * 标记全部已读
     */
    boolean markAllRead();

    /**
     * 查询未读预警列表
     */
    List<WeightAlertDo> getUnreadAlerts();

    /**
     * 查询最近的预警列表
     */
    List<WeightAlertDo> getRecentAlerts(Integer limit);

    /**
     * 查询未读预警数量
     */
    int countUnread();
}
