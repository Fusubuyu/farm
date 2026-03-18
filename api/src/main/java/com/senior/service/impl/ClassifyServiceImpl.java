package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.senior.common.kits.PreconditionsKits;
import com.senior.dao.ClassifyDao;
import com.senior.domain.vo.request.ClassifyCreateVoRequest;
import com.senior.domain.vo.request.ClassifyQueryVoRequest;
import com.senior.domain.vo.request.ClassifyUpdateVoRequest;
import com.senior.domain.vo.response.ClassifyQueryVoResponse;
import com.senior.service.ClassifyService;

import lombok.extern.slf4j.Slf4j;

/**
 * 牲畜分类 service接口实现类
 */
@Slf4j
@Service
public class ClassifyServiceImpl implements ClassifyService {
    public static final int SUCCESS = 1;

    @Resource
    private ClassifyDao dao;

    @Transactional
    @Override
    public boolean create(ClassifyCreateVoRequest request) {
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
    public boolean updateById(ClassifyUpdateVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.updateById(request) == SUCCESS;
    }

    @Override
    public ClassifyQueryVoResponse getById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return dao.getById(id);
    }

    @Override
    public List<ClassifyQueryVoResponse> getByIds(List<Long> ids) {
        if (ids == null || ids.size() == 0) {
            return Lists.newArrayList();
        }
        return dao.getByIds(ids);
    }

    @Override
    public List<ClassifyQueryVoResponse> queryList(ClassifyQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryList(request);
    }

    @Override
    public List<ClassifyQueryVoResponse> groupBy(ClassifyQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.groupBy(request);
    }

    @Override
    public long queryCount(ClassifyQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryCount(request);
    }

}
