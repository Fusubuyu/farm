package com.senior.service;

import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.springframework.web.multipart.MultipartFile;

import com.senior.domain.vo.response.ImageQueryVoResponse;

/**
 * 图片(Image) service接口
 */
public interface ImageService {

    /**
     * 插入一条数据
     *
     * @param request
     * @return
     */
    boolean create(ImageQueryVoResponse request);

    /**
     * 图片转为base64
     *
     * @param file
     * @param request
     * @return
     */
    String convertToBase64(MultipartFile file, HttpServletRequest request);

    /**
     * 根据id删除
     *
     * @param id
     * @return
     */
    boolean deleteById(Long id);

    /**
     * 根据id更新一条数据
     *
     * @param request
     * @return
     */
    boolean updateById(ImageQueryVoResponse request);

    /**
     * 根据id查询
     *
     * @param id
     * @return
     */
    ImageQueryVoResponse getById(Long id);

    /**
     * 根据id列表查询
     *
     * @param ids
     * @return
     */
    List<ImageQueryVoResponse> getByIds(List<Long> ids);

    /**
     * 根据条件查询数据列表
     *
     * @param request
     * @return
     */
    List<ImageQueryVoResponse> queryList(ImageQueryVoResponse request);

    /**
     * 根据条件查询数据并按时间聚合
     *
     * @param request
     * @return
     */
    List<ImageQueryVoResponse> groupBy(ImageQueryVoResponse request);

    /**
     * 根据条件查询数据条数
     *
     * @param request
     * @return
     */
    long queryCount(ImageQueryVoResponse request);

    /**
     * 根据ID列表查询 imageBo
     *
     * @param ids
     * @return
     */
    List<ImageQueryVoResponse> queryImages(List<Long> ids);

}
