package com.senior.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.senior.domain.vo.request.VaccineRecordCreateVoRequest;
import com.senior.domain.vo.request.VaccineRecordQueryVoRequest;
import com.senior.domain.vo.request.VaccineRecordUpdateVoRequest;
import com.senior.domain.vo.response.VaccineRecordQueryVoResponse;

/**
 * 疫苗接种 Dao 接口
 */
public interface VaccineRecordDao {

    /**
     * 插入一条数据
     *
     * @param model
     * @return
     */
    int insert(VaccineRecordCreateVoRequest model);

    /**
     * 根据id删除
     *
     * @param id
     * @return
     */
    int deleteById(Long id);

    /**
     * 根据id集合批量删除
     *
     * @param ids
     * @return
     */
    int deleteByIds(List<Long> ids);

    /**
     * 根据id更新一条数据
     *
     * @param record
     * @return
     */
    int updateById(VaccineRecordUpdateVoRequest record);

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
    List<VaccineRecordQueryVoResponse> getByIds(@Param("ids") List<Long> ids);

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
