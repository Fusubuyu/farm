package com.senior.controller;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.senior.annotation.Log;
import com.senior.common.Result;
import com.senior.common.kits.PreconditionsKits;
import com.senior.domain.model.GrowthStageConfigDo;
import com.senior.enums.BusinessType;
import com.senior.service.GrowthStageConfigService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

/**
 * 生长阶段配置 Controller
 */
@Api(tags = "生长阶段配置接口")
@RestController
@Slf4j
@RequestMapping("/growthStageConfig")
public class GrowthStageConfigController extends AbstractController {

    @Resource
    private GrowthStageConfigService growthStageConfigService;

    @ApiOperation(value = "新增配置", notes = "新增生长阶段配置")
    @PostMapping("")
    @PreAuthorize("@security.hasPermission('system:animals:edit')")
    @Log(title = "生长阶段配置", businessType = BusinessType.INSERT)
    public Result<Boolean> create(@RequestBody GrowthStageConfigDo request) {
        PreconditionsKits.checkNotNull(request.getStageName(), "阶段名称不能为空");
        request.setCreateBy(getUsername());
        boolean success = growthStageConfigService.create(request);
        return success ? Result.ok(Boolean.TRUE) : Result.error("创建失败");
    }

    @ApiOperation(value = "删除配置", notes = "根据id删除配置")
    @DeleteMapping("/{id}")
    @PreAuthorize("@security.hasPermission('system:animals:edit')")
    @Log(title = "生长阶段配置", businessType = BusinessType.DELETE)
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = growthStageConfigService.deleteById(id);
        return success ? Result.ok(Boolean.TRUE) : Result.error("删除失败");
    }

    @ApiOperation(value = "修改配置", notes = "修改生长阶段配置")
    @PutMapping("/{id}")
    @PreAuthorize("@security.hasPermission('system:animals:edit')")
    @Log(title = "生长阶段配置", businessType = BusinessType.UPDATE)
    public Result<Boolean> update(@PathVariable("id") Long id, @RequestBody GrowthStageConfigDo request) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        request.setId(id);
        boolean success = growthStageConfigService.update(request);
        return success ? Result.ok(Boolean.TRUE) : Result.error("修改失败");
    }

    @ApiOperation(value = "查询单条配置", notes = "根据id查询配置")
    @GetMapping("/{id}")
    public Result<GrowthStageConfigDo> get(@PathVariable("id") Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        GrowthStageConfigDo config = growthStageConfigService.getById(id);
        return Result.ok(config);
    }

    @ApiOperation(value = "查询所有配置", notes = "获取所有生长阶段配置列表")
    @GetMapping("")
    public Result<List<GrowthStageConfigDo>> getAll() {
        List<GrowthStageConfigDo> configs = growthStageConfigService.getAll();
        return Result.ok(configs);
    }
}
