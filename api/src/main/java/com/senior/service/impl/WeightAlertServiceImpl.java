package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.apache.commons.collections4.CollectionUtils;
import org.springframework.stereotype.Service;

import com.senior.dao.WeightAlertDao;
import com.senior.domain.model.WeightAlertDo;
import com.senior.service.WeightAlertService;

import lombok.extern.slf4j.Slf4j;

/**
 * 体重预警 Service 实现类
 */
@Service
@Slf4j
public class WeightAlertServiceImpl implements WeightAlertService {

    @Resource
    private WeightAlertDao weightAlertDao;

    @Override
    public boolean create(WeightAlertDo record) {
        long now = System.currentTimeMillis();
        record.setCreateTime(now);
        if (record.getAlertTime() == null) {
            record.setAlertTime(now);
        }
        if (record.getIsRead() == null) {
            record.setIsRead(0);
        }
        return weightAlertDao.insert(record) > 0;
    }

    @Override
    public boolean batchCreate(List<WeightAlertDo> list) {
        if (CollectionUtils.isEmpty(list)) {
            return true;
        }
        long now = System.currentTimeMillis();
        for (WeightAlertDo record : list) {
            record.setCreateTime(now);
            if (record.getAlertTime() == null) {
                record.setAlertTime(now);
            }
            if (record.getIsRead() == null) {
                record.setIsRead(0);
            }
        }
        return weightAlertDao.batchInsert(list) > 0;
    }

    @Override
    public boolean deleteById(Long id) {
        return weightAlertDao.deleteById(id) > 0;
    }

    @Override
    public boolean markRead(Long id) {
        return weightAlertDao.updateReadStatus(id, 1) > 0;
    }

    @Override
    public boolean markAllRead() {
        return weightAlertDao.markAllRead() >= 0;
    }

    @Override
    public List<WeightAlertDo> getUnreadAlerts() {
        return weightAlertDao.selectUnreadAlerts();
    }

    @Override
    public List<WeightAlertDo> getRecentAlerts(Integer limit) {
        return weightAlertDao.selectRecentAlerts(limit != null ? limit : 50);
    }

    @Override
    public int countUnread() {
        return weightAlertDao.countUnread();
    }
}
