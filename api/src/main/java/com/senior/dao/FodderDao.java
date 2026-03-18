package com.senior.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.senior.domain.vo.request.FodderCreateVoRequest;
import com.senior.domain.vo.request.FodderQueryVoRequest;
import com.senior.domain.vo.request.FodderUpdateVoRequest;
import com.senior.domain.vo.response.FodderQueryVoResponse;

/**
 * 饲料 Dao 接口
 */
public interface FodderDao {

    /**
     * 插入一条数据
     *
     * @param model
     * @return
     */
    int insert(FodderCreateVoRequest model);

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
    int updateById(FodderUpdateVoRequest record);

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
    List<FodderQueryVoResponse> getByIds(@Param("ids") List<Long> ids);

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
