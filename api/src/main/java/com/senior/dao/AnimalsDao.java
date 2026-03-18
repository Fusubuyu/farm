package com.senior.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.senior.domain.vo.request.AnimalsCreateVoRequest;
import com.senior.domain.vo.request.AnimalsQueryVoRequest;
import com.senior.domain.vo.request.AnimalsUpdateVoRequest;
import com.senior.domain.vo.response.AnimalsQueryVoResponse;

/**
 * 牲畜档案 Dao 接口
 */
public interface AnimalsDao {

    /**
     * 插入一条数据
     *
     * @param model
     * @return
     */
    int insert(AnimalsCreateVoRequest model);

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
    int updateById(AnimalsUpdateVoRequest record);

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    AnimalsQueryVoResponse getById(Long id);

    /**
     * 根据id列表查询
     *
     * @param ids
     * @return
     */
    List<AnimalsQueryVoResponse> getByIds(@Param("ids") List<Long> ids);

    /**
     * 根据条件查询数据列表
     *
     * @param request
     * @return
     */
    List<AnimalsQueryVoResponse> queryList(AnimalsQueryVoRequest request);

    /**
     * 根据条件查询数据并按时间聚合
     *
     * @param request
     * @return
     */
    List<AnimalsQueryVoResponse> groupBy(AnimalsQueryVoRequest request);

    /**
     * 根据条件查询数据条数
     *
     * @param request
     * @return
     */
    long queryCount(AnimalsQueryVoRequest request);

}
