package com.senior.service;

import java.util.List;

import com.senior.domain.vo.request.FodderCreateVoRequest;
import com.senior.domain.vo.request.FodderQueryVoRequest;
import com.senior.domain.vo.request.FodderUpdateVoRequest;
import com.senior.domain.vo.response.FodderQueryVoResponse;

/**
 * 饲料 Service 接口
 */
public interface FodderService {

    /**
     * 插入一条数据
     *
     * @param request
     * @return
     */
    boolean create(FodderCreateVoRequest request);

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
    boolean updateById(FodderUpdateVoRequest request);

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    FodderQueryVoResponse getById(Long id);

    /**
     * 根据id列表查询
     *
     * @param ids
     * @return
     */
    List<FodderQueryVoResponse> getByIds(List<Long> ids);

    /**
     * 根据条件查询数据列表
     *
     * @param request
     * @return
     */
    List<FodderQueryVoResponse> queryList(FodderQueryVoRequest request);

    /**
     * 根据条件查询数据并按时间聚合
     *
     * @param request
     * @return
     */
    List<FodderQueryVoResponse> groupBy(FodderQueryVoRequest request);

    /**
     * 根据条件查询数据条数
     *
     * @param request
     * @return
     */
    long queryCount(FodderQueryVoRequest request);

}
