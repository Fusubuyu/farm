package com.senior.service;

import java.util.List;

import com.senior.domain.vo.request.VaccineRecordCreateVoRequest;
import com.senior.domain.vo.request.VaccineRecordQueryVoRequest;
import com.senior.domain.vo.request.VaccineRecordUpdateVoRequest;
import com.senior.domain.vo.response.VaccineRecordQueryVoResponse;

/**
 * 疫苗接种 Service 接口
 */
public interface VaccineRecordService {

    /**
     * 插入一条数据
     *
     * @param request
     * @return
     */
    boolean create(VaccineRecordCreateVoRequest request);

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
    boolean updateById(VaccineRecordUpdateVoRequest request);

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    VaccineRecordQueryVoResponse getById(Long id);

    /**
     * 根据id列表查询
     *
     * @param ids
     * @return
     */
    List<VaccineRecordQueryVoResponse> getByIds(List<Long> ids);

    /**
     * 根据条件查询数据列表
     *
     * @param request
     * @return
     */
    List<VaccineRecordQueryVoResponse> queryList(VaccineRecordQueryVoRequest request);

    /**
     * 根据条件查询数据并按时间聚合
     *
     * @param request
     * @return
     */
    List<VaccineRecordQueryVoResponse> groupBy(VaccineRecordQueryVoRequest request);

    /**
     * 根据条件查询数据条数
     *
     * @param request
     * @return
     */
    long queryCount(VaccineRecordQueryVoRequest request);

}
