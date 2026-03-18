package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.senior.common.kits.PreconditionsKits;
import com.senior.dao.FodderRecordDao;
import com.senior.domain.vo.request.FodderRecordCreateVoRequest;
import com.senior.domain.vo.request.FodderRecordQueryVoRequest;
import com.senior.domain.vo.request.FodderRecordUpdateVoRequest;
import com.senior.domain.vo.response.FodderRecordQueryVoResponse;
import com.senior.service.FodderRecordService;

import lombok.extern.slf4j.Slf4j;

/**
 * 饲料出入库 service接口实现类
 */
@Slf4j
@Service
public class FodderRecordServiceImpl implements FodderRecordService {
    public static final int SUCCESS = 1;

    @Resource
    private FodderRecordDao dao;

    @Transactional
    @Override
    public boolean create(FodderRecordCreateVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.insert(request) == SUCCESS;
    }

    @Transactional
    @Override
    public boolean deleteById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return dao.deleteById(id) == SUCCESS;
    }

    @Override
    public boolean deleteByIds(List<Long> ids) {
        PreconditionsKits.checkNotEmpty(ids, "ids不能为空");
        return dao.deleteByIds(ids) > 0;
    }

    @Transactional
    @Override
    public boolean updateById(FodderRecordUpdateVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.updateById(request) == SUCCESS;
    }

    @Override
    public FodderRecordQueryVoResponse getById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return dao.getById(id);
    }

    @Override
    public List<FodderRecordQueryVoResponse> getByIds(List<Long> ids) {
        if (ids == null || ids.size() == 0) {
            return Lists.newArrayList();
        }
        return dao.getByIds(ids);
    }

    @Override
    public List<FodderRecordQueryVoResponse> queryList(FodderRecordQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryList(request);
    }

    @Override
    public List<FodderRecordQueryVoResponse> groupBy(FodderRecordQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.groupBy(request);
    }

    @Override
    public long queryCount(FodderRecordQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryCount(request);
    }

}
