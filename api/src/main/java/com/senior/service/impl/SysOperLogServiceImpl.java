package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;

import com.senior.dao.SysOpLogDao;
import com.senior.domain.model.SysOpLog;
import com.senior.service.SysOperLogService;

/**
 * 操作日志 服务层处理
 */
@Service
public class SysOperLogServiceImpl implements SysOperLogService {
    @Resource
    private SysOpLogDao operLogMapper;

    /**
     * 新增操作日志
     *
     * @param operLog 操作日志对象
     */
    @Override
    public void insertOperlog(SysOpLog operLog) {
        operLogMapper.insertOplog(operLog);
    }

    /**
     * 查询系统操作日志集合
     *
     * @param operLog 操作日志对象
     * @return 操作日志集合
     */
    @Override
    public List<SysOpLog> selectOperLogList(SysOpLog operLog) {
        return operLogMapper.selectOpLogList(operLog);
    }

    @Override
    public long selectOperLogCount(SysOpLog operLog) {
        return operLogMapper.selectOpLogCount(operLog);
    }

    /**
     * 批量删除系统操作日志
     *
     * @param operIds 需要删除的操作日志ID
     * @return 结果
     */
    @Override
    public int deleteOperLogByIds(Long[] operIds) {
        return operLogMapper.deleteOpLogByIds(operIds);
    }

    /**
     * 查询操作日志详细
     *
     * @param operId 操作ID
     * @return 操作日志对象
     */
    @Override
    public SysOpLog selectOperLogById(Long operId) {
        return operLogMapper.selectOpLogById(operId);
    }

    /**
     * 清空操作日志
     */
    @Override
    public void cleanOperLog() {
        operLogMapper.cleanOpLog();
    }
}
