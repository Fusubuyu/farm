package com.senior.service;

import java.util.List;

import com.senior.domain.vo.request.ClassifyCreateVoRequest;
import com.senior.domain.vo.request.ClassifyQueryVoRequest;
import com.senior.domain.vo.request.ClassifyUpdateVoRequest;
import com.senior.domain.vo.response.ClassifyQueryVoResponse;

/**
 * 牲畜分类 Service 接口
 */
public interface ClassifyService {

    /**
     * 插入一条数据
     *
     * @param request
     * @return
     */
    boolean create(ClassifyCreateVoRequest request);

    /**
     * 根据id删除
     *
     * @param id
     * @return
     */
    boolean deleteById(Long id);

    /**
     * 根据ID集合批量删除
     *
     * @param ids
     * @return
     */
    boolean deleteByIds(List<Long> ids);

    /**
     * 根据id更新一条数据
     *
     * @param request
     * @return
     */
    boolean updateById(ClassifyUpdateVoRequest request);

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    ClassifyQueryVoResponse getById(Long id);

    /**
     * 根据id列表查询
     *
     * @param ids
     * @return
     */
    List<ClassifyQueryVoResponse> getByIds(List<Long> ids);

    /**
     * 根据条件查询数据列表
     *
     * @param request
     * @return
     */
    List<ClassifyQueryVoResponse> queryList(ClassifyQueryVoRequest request);

    /**
     * 根据条件查询数据并按时间聚合
     *
     * @param request
     * @return
     */
    List<ClassifyQueryVoResponse> groupBy(ClassifyQueryVoRequest request);

    /**
     * 根据条件查询数据条数
     *
     * @param request
     * @return
     */
    long queryCount(ClassifyQueryVoRequest request);

}
