package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.senior.common.kits.PreconditionsKits;
import com.senior.dao.FodderDao;
import com.senior.domain.vo.request.FodderCreateVoRequest;
import com.senior.domain.vo.request.FodderQueryVoRequest;
import com.senior.domain.vo.request.FodderUpdateVoRequest;
import com.senior.domain.vo.response.FodderQueryVoResponse;
import com.senior.service.FodderService;

import lombok.extern.slf4j.Slf4j;

/**
 * 饲料 service接口实现类
 */
@Slf4j
@Service
public class FodderServiceImpl implements FodderService {
    public static final int SUCCESS = 1;

    @Resource
    private FodderDao dao;

    @Transactional
    @Override
    public boolean create(FodderCreateVoRequest request) {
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
    public boolean updateById(FodderUpdateVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.updateById(request) == SUCCESS;
    }

    @Override
    public FodderQueryVoResponse getById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return dao.getById(id);
    }

    @Override
    public List<FodderQueryVoResponse> getByIds(List<Long> ids) {
        if (ids == null || ids.size() == 0) {
            return Lists.newArrayList();
        }
        return dao.getByIds(ids);
    }

    @Override
    public List<FodderQueryVoResponse> queryList(FodderQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryList(request);
    }

    @Override
    public List<FodderQueryVoResponse> groupBy(FodderQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.groupBy(request);
    }

    @Override
    public long queryCount(FodderQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryCount(request);
    }

}
