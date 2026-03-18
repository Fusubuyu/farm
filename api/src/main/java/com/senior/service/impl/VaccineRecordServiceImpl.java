package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.senior.common.kits.PreconditionsKits;
import com.senior.dao.VaccineRecordDao;
import com.senior.domain.vo.request.VaccineRecordCreateVoRequest;
import com.senior.domain.vo.request.VaccineRecordQueryVoRequest;
import com.senior.domain.vo.request.VaccineRecordUpdateVoRequest;
import com.senior.domain.vo.response.VaccineRecordQueryVoResponse;
import com.senior.service.VaccineRecordService;

import lombok.extern.slf4j.Slf4j;

/**
 * 疫苗接种 service接口实现类
 */
@Slf4j
@Service
public class VaccineRecordServiceImpl implements VaccineRecordService {
    public static final int SUCCESS = 1;

    @Resource
    private VaccineRecordDao dao;

    @Transactional
    @Override
    public boolean create(VaccineRecordCreateVoRequest request) {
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
    public boolean updateById(VaccineRecordUpdateVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.updateById(request) == SUCCESS;
    }

    @Override
    public VaccineRecordQueryVoResponse getById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return dao.getById(id);
    }

    @Override
    public List<VaccineRecordQueryVoResponse> getByIds(List<Long> ids) {
        if (ids == null || ids.size() == 0) {
            return Lists.newArrayList();
        }
        return dao.getByIds(ids);
    }

    @Override
    public List<VaccineRecordQueryVoResponse> queryList(VaccineRecordQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryList(request);
    }

    @Override
    public List<VaccineRecordQueryVoResponse> groupBy(VaccineRecordQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.groupBy(request);
    }

    @Override
    public long queryCount(VaccineRecordQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryCount(request);
    }

}
