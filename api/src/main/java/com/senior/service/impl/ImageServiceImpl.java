package com.senior.service.impl;

import java.io.IOException;
import java.io.InputStream;
import java.util.Base64;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import com.google.common.collect.Lists;
import com.senior.common.exception.BusinessRuntimeException;
import com.senior.common.kits.BeanCopierKits;
import com.senior.common.kits.PreconditionsKits;
import com.senior.dao.ImageDao;
import com.senior.domain.vo.response.ImageQueryVoResponse;
import com.senior.service.ImageService;

import lombok.extern.slf4j.Slf4j;

/**
 * 图片(Image) service接口实现类
 */
@Slf4j
@Service
public class ImageServiceImpl implements ImageService {
    public static final int SUCCESS = 1;

    @Resource
    private ImageDao imageDao;

    @Transactional
    @Override
    public boolean create(ImageQueryVoResponse request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        ImageQueryVoResponse model = BeanCopierKits.copyProperties(request, ImageQueryVoResponse.class);
        boolean result = imageDao.insert(model) == SUCCESS;
        request.setId(model.getId());
        return result;
    }

    @Override
    public String convertToBase64(MultipartFile file, HttpServletRequest request) {
        InputStream in = null;
        String format = "data:%s;base64,";
        try {
            if (request != null) {
                request.setCharacterEncoding("utf-8");
            }
            byte[] data = new byte[file.getInputStream().available()];
            in = file.getInputStream();
            in.read(data);
            String contentType = file.getContentType();
            PreconditionsKits.checkArgs(StringUtils.containsIgnoreCase(contentType, "image"), "只允许上传图片");
            String prefix = String.format(format, contentType);
            return prefix + Base64.getEncoder().encodeToString(data);
        } catch (Exception e) {
            log.error("图片转base64失败", e);
            throw new BusinessRuntimeException("图片转base64失败");
        } finally {
            if (in != null) {
                try {
                    in.close();
                } catch (IOException ignored) {
                }
            }
        }
    }

    @Transactional
    @Override
    public boolean deleteById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return imageDao.deleteById(id) == SUCCESS;
    }

    @Transactional
    @Override
    public boolean updateById(ImageQueryVoResponse request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return imageDao.updateById(BeanCopierKits.copyProperties(request, ImageQueryVoResponse.class)) == SUCCESS;
    }

    @Override
    public ImageQueryVoResponse getById(Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        return BeanCopierKits.copyProperties(imageDao.getById(id), ImageQueryVoResponse.class);
    }

    @Override
    public List<ImageQueryVoResponse> getByIds(List<Long> ids) {
        if (ids == null || ids.size() == 0) {
            return Lists.newArrayList();
        }
        return BeanCopierKits.copyProperties(imageDao.getByIds(ids), ImageQueryVoResponse.class);
    }

    @Override
    public List<ImageQueryVoResponse> queryList(ImageQueryVoResponse request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return imageDao.queryList(request);
    }

    @Override
    public List<ImageQueryVoResponse> groupBy(ImageQueryVoResponse request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return imageDao.groupBy(request);
    }

    @Override
    public long queryCount(ImageQueryVoResponse request) {
        PreconditionsKits.checkNotNull(request, "参数不能为空");
        return imageDao.queryCount(request);
    }

    @Override
    public List<ImageQueryVoResponse> queryImages(List<Long> ids) {
        PreconditionsKits.checkNotNull(ids, "ids不能为空");
        List<ImageQueryVoResponse> list = getByIds(ids);
        if (CollectionUtils.isEmpty(list)) {
            return Lists.newArrayList();
        }
        return list;
    }

}
