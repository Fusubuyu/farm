package com.senior.dao;

import java.util.List;

import com.senior.domain.model.SysOpLog;

/**
 * 操作日志 数据层
 *
 *
 */
public interface SysOpLogDao {
    /**
     * 新增操作日志
     *
     * @param opLog 操作日志对象
     */
    void insertOplog(SysOpLog opLog);

    /**
     * 查询系统操作日志集合
     *
     * @param opLog 操作日志对象
     * @return 操作日志集合
     */
    List<SysOpLog> selectOpLogList(SysOpLog opLog);

    long selectOpLogCount(SysOpLog opLog);

    /**
     * 批量删除系统操作日志
     *
     * @param opIds 需要删除的操作日志ID
     * @return 结果
     */
    int deleteOpLogByIds(Long[] opIds);

    /**
     * 查询操作日志详细
     *
     * @param opId 操作ID
     * @return 操作日志对象
     */
    SysOpLog selectOpLogById(Long opId);

    /**
     * 清空操作日志
     */
    void cleanOpLog();
}
