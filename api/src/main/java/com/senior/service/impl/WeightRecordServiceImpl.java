package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import com.senior.domain.model.GrowthStageConfigDo;
import com.senior.domain.vo.request.AnimalsUpdateVoRequest;
import com.senior.service.GrowthStageConfigService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.senior.dao.AnimalsDao;
import com.senior.dao.WeightRecordDao;
import com.senior.domain.model.AnimalsDo;
import com.senior.domain.model.WeightRecordDo;
import com.senior.service.WeightRecordService;

import lombok.extern.slf4j.Slf4j;

/**
 * 体重记录 Service 实现类
 */
@Service
@Slf4j
public class WeightRecordServiceImpl implements WeightRecordService {

    @Resource
    private WeightRecordDao weightRecordDao;

    @Resource
    private AnimalsDao animalsDao;

    @Resource
    private GrowthStageConfigService growthStageConfigService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean create(WeightRecordDo record) {
        long now = System.currentTimeMillis();
        record.setCreateTime(now);
        if (record.getRecordTime() == null) {
            record.setRecordTime(now);
        }
        boolean success = weightRecordDao.insert(record) > 0;
        
        // 同步更新牲畜档案的体重字段和生长阶段
        if (success && record.getAnimalsId() != null) {
            AnimalsUpdateVoRequest animals = new AnimalsUpdateVoRequest();
            animals.setId(record.getAnimalsId());
            animals.setWeight(record.getWeight());
            animals.setUpdateTime(now);
            
            // 根据体重自动判断并更新生长阶段
            Integer newGrowthStage = growthStageConfigService.getStageCodeByWeight(record.getWeight());
            if (newGrowthStage != null) {
                animals.setGrowthStage(newGrowthStage);
                log.info("牲畜[{}]体重更新为{}公斤，生长阶段自动更新为{}", 
                        record.getAnimalsId(), record.getWeight(), newGrowthStage);
            }
            
            animalsDao.updateById(animals);
        }
        
        return success;
    }

    @Override
    public List<WeightRecordDo> queryByAnimalsId(Long animalsId) {
        return weightRecordDao.queryByAnimalsId(animalsId);
    }

    @Override
    public List<WeightRecordDo> queryRecentByAnimalsId(Long animalsId, int limit) {
        return weightRecordDao.queryRecentByAnimalsId(animalsId, limit);
    }

    @Override
    public List<WeightRecordDo> queryAllRecentRecords() {
        return weightRecordDao.queryAllRecentRecords();
    }

}
