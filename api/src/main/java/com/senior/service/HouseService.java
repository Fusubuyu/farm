package com.senior.service;

import java.util.List;

import com.senior.domain.vo.request.HouseCreateVoRequest;
import com.senior.domain.vo.request.HouseQueryVoRequest;
import com.senior.domain.vo.request.HouseUpdateVoRequest;
import com.senior.domain.vo.response.HouseQueryVoResponse;

/**
 * 圈舍 Service 接口
 */
public interface HouseService {

    /**
     * 插入一条数据
     *
     * @param request
     * @return
     */
    boolean create(HouseCreateVoRequest request);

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
    boolean updateById(HouseUpdateVoRequest request);

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    HouseQueryVoResponse getById(Long id);

    /**
     * 根据id列表查询
     *
     * @param ids
     * @return
     */
    List<HouseQueryVoResponse> getByIds(List<Long> ids);

    /**
     * 根据条件查询数据列表
     *
     * @param request
     * @return
     */
    List<HouseQueryVoResponse> queryList(HouseQueryVoRequest request);

    /**
     * 根据条件查询数据并按时间聚合
     *
     * @param request
     * @return
     */
    List<HouseQueryVoResponse> groupBy(HouseQueryVoRequest request);

    /**
     * 根据条件查询数据条数
     *
     * @param request
     * @return
     */
    long queryCount(HouseQueryVoRequest request);

}
