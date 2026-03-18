package com.senior.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.senior.domain.vo.request.FodderRecordCreateVoRequest;
import com.senior.domain.vo.request.FodderRecordQueryVoRequest;
import com.senior.domain.vo.request.FodderRecordUpdateVoRequest;
import com.senior.domain.vo.response.FodderRecordQueryVoResponse;

/**
 * 饲料出入库 Dao 接口
 */
public interface FodderRecordDao {

    /**
     * 插入一条数据
     *
     * @param model
     * @return
     */
    int insert(FodderRecordCreateVoRequest model);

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
    int updateById(FodderRecordUpdateVoRequest record);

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
    List<FodderRecordQueryVoResponse> getByIds(@Param("ids") List<Long> ids);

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
