package com.senior.service;

import java.util.List;

import com.senior.domain.vo.request.FodderRecordCreateVoRequest;
import com.senior.domain.vo.request.FodderRecordQueryVoRequest;
import com.senior.domain.vo.request.FodderRecordUpdateVoRequest;
import com.senior.domain.vo.response.FodderRecordQueryVoResponse;

/**
 * 饲料出入库 Service 接口
 */
public interface FodderRecordService {

    /**
     * 插入一条数据
     *
     * @param request
     * @return
     */
    boolean create(FodderRecordCreateVoRequest request);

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
    boolean updateById(FodderRecordUpdateVoRequest request);

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    FodderRecordQueryVoResponse getById(Long id);

    /**
     * 根据id列表查询
     *
     * @param ids
     * @return
     */
    List<FodderRecordQueryVoResponse> getByIds(List<Long> ids);

    /**
     * 根据条件查询数据列表
     *
     * @param request
     * @return
     */
    List<FodderRecordQueryVoResponse> queryList(FodderRecordQueryVoRequest request);

    /**
     * 根据条件查询数据并按时间聚合
     *
     * @param request
     * @return
     */
    List<FodderRecordQueryVoResponse> groupBy(FodderRecordQueryVoRequest request);

    /**
     * 根据条件查询数据条数
     *
     * @param request
     * @return
     */
    long queryCount(FodderRecordQueryVoRequest request);

}
