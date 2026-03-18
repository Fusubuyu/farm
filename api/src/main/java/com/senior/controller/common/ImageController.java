package com.senior.controller.common;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.senior.common.Result;
import com.senior.domain.vo.response.ImageQueryVoResponse;
import com.senior.service.ImageService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;

/**
 * 图片(Image) Controller
 */
@Api(tags = "图片接口}")
@RestController
@RequestMapping("/common")
public class ImageController {

    @Resource
    private ImageService imageService;

    @RequestMapping(value = "/upload")
    public Result<Long> upload(@RequestParam MultipartFile file, HttpServletRequest request) {
        String name = file.getOriginalFilename();
        String base64 = imageService.convertToBase64(file, request);
        ImageQueryVoResponse imageDo = ImageQueryVoResponse.builder().createTime(System.currentTimeMillis())
                .name(name)
                .data(base64).build();
        imageDo.setCreateTime(System.currentTimeMillis());
        imageDo.setName(name);
        imageService.create(imageDo);
        return Result.ok(imageDo.getId());
    }

    @ApiOperation(value = "删除接口", notes = "根据id删除目标数据")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority(T(com.senior.console.api.security.Authority).IMAGE_DELETE.name())")
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = imageService.deleteById(id);
        return success ? Result.ok(Boolean.TRUE) : Result.error("删除失败");
    }

}
