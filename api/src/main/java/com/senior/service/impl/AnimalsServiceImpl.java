package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.senior.common.kits.PreconditionsKits;
import com.senior.dao.AnimalsDao;
import com.senior.domain.vo.request.AnimalsCreateVoRequest;
import com.senior.domain.vo.request.AnimalsQueryVoRequest;
import com.senior.domain.vo.request.AnimalsUpdateVoRequest;
import com.senior.domain.vo.response.AnimalsQueryVoResponse;
import com.senior.service.AnimalsService;

import lombok.extern.slf4j.Slf4j;

/**
 * 牲畜档案 service接口实现类
 */
@Slf4j
@Service
public class AnimalsServiceImpl implements AnimalsService {
    public static final int SUCCESS = 1;

    @Resource
    private AnimalsDao dao;

    @Transactional
    @Override
    public boolean create(AnimalsCreateVoRequest request) {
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
    public boolean updateById(AnimalsUpdateVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.updateById(request) == SUCCESS;
    }

    @Override
    public AnimalsQueryVoResponse getById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return dao.getById(id);
    }

    @Override
    public List<AnimalsQueryVoResponse> getByIds(List<Long> ids) {
        if (ids == null || ids.size() == 0) {
            return Lists.newArrayList();
        }
        return dao.getByIds(ids);
    }

    @Override
    public List<AnimalsQueryVoResponse> queryList(AnimalsQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryList(request);
    }

    @Override
    public List<AnimalsQueryVoResponse> groupBy(AnimalsQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.groupBy(request);
    }

    @Override
    public long queryCount(AnimalsQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryCount(request);
    }

}
