package com.senior.service.impl;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.google.common.collect.Lists;
import com.senior.common.kits.PreconditionsKits;
import com.senior.dao.HouseDao;
import com.senior.domain.vo.request.HouseCreateVoRequest;
import com.senior.domain.vo.request.HouseQueryVoRequest;
import com.senior.domain.vo.request.HouseUpdateVoRequest;
import com.senior.domain.vo.response.HouseQueryVoResponse;
import com.senior.service.HouseService;

import lombok.extern.slf4j.Slf4j;

/**
 * 圈舍 service接口实现类
 */
@Slf4j
@Service
public class HouseServiceImpl implements HouseService {
    public static final int SUCCESS = 1;

    @Resource
    private HouseDao dao;

    @Transactional
    @Override
    public boolean create(HouseCreateVoRequest request) {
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
    public boolean updateById(HouseUpdateVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.updateById(request) == SUCCESS;
    }

    @Override
    public HouseQueryVoResponse getById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return dao.getById(id);
    }

    @Override
    public List<HouseQueryVoResponse> getByIds(List<Long> ids) {
        if (ids == null || ids.size() == 0) {
            return Lists.newArrayList();
        }
        return dao.getByIds(ids);
    }

    @Override
    public List<HouseQueryVoResponse> queryList(HouseQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryList(request);
    }

    @Override
    public List<HouseQueryVoResponse> groupBy(HouseQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.groupBy(request);
    }

    @Override
    public long queryCount(HouseQueryVoRequest request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return dao.queryCount(request);
    }

}
