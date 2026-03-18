package com.senior.dao;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.senior.domain.vo.request.ClassifyCreateVoRequest;
import com.senior.domain.vo.request.ClassifyQueryVoRequest;
import com.senior.domain.vo.request.ClassifyUpdateVoRequest;
import com.senior.domain.vo.response.ClassifyQueryVoResponse;

/**
 * 牲畜分类 Dao 接口
 */
public interface ClassifyDao {

    /**
     * 插入一条数据
     *
     * @param model
     * @return
     */
    int insert(ClassifyCreateVoRequest model);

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
    int updateById(ClassifyUpdateVoRequest record);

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
    List<ClassifyQueryVoResponse> getByIds(@Param("ids") List<Long> ids);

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
