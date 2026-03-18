package com.senior.controller.system;

import java.util.List;

import javax.annotation.Resource;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.senior.annotation.Log;
import com.senior.common.base.HttpResult;
import com.senior.common.base.TableDataInfo;
import com.senior.constant.UserConstants;
import com.senior.controller.BaseController;
import com.senior.domain.model.SysDictType;
import com.senior.enums.BusinessType;
import com.senior.service.SysDictTypeService;

/**
 * 数据字典信息
 *
 *
 */
@RestController
@RequestMapping("/system/dict/type")
public class SysDictTypeController extends BaseController {
    @Resource
    private SysDictTypeService dictTypeService;

    @PreAuthorize("@security.hasPermission('system:dict:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysDictType dictType) {
        List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        long count = dictTypeService.selectDictTypeCount(dictType);
        return getDataTable(list, count);
    }

    @Log(title = "字典类型", businessType = BusinessType.EXPORT)
    @PreAuthorize("@security.hasPermission('system:dict:export')")
    @GetMapping("/export")
    public HttpResult export(SysDictType dictType) {
        // List<SysDictType> list = dictTypeService.selectDictTypeList(dictType);
        // ExcelUtil<SysDictType> util = new ExcelUtil<SysDictType>(SysDictType.class);
        // return util.exportExcel(list, "字典类型");
        return null;
    }

    /**
     * 查询字典类型详细
     */
    @PreAuthorize("@security.hasPermission('system:dict:query')")
    @GetMapping(value = "/{dictId}")
    public HttpResult getInfo(@PathVariable Long dictId) {
        return HttpResult.success(dictTypeService.selectDictTypeById(dictId));
    }

    /**
     * 新增字典类型
     */
    @PreAuthorize("@security.hasPermission('system:dict:add')")
    @Log(title = "字典类型", businessType = BusinessType.INSERT)
    @PostMapping
    public HttpResult add(@Validated @RequestBody SysDictType dict) {
        if (UserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict))) {
            return HttpResult.error("新增字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setCreateBy(getUsername());
        return toAjax(dictTypeService.insertDictType(dict));
    }

    /**
     * 修改字典类型
     */
    @PreAuthorize("@security.hasPermission('system:dict:edit')")
    @Log(title = "字典类型", businessType = BusinessType.UPDATE)
    @PutMapping
    public HttpResult edit(@Validated @RequestBody SysDictType dict) {
        if (UserConstants.NOT_UNIQUE.equals(dictTypeService.checkDictTypeUnique(dict))) {
            return HttpResult.error("修改字典'" + dict.getDictName() + "'失败，字典类型已存在");
        }
        dict.setUpdateBy(getUsername());
        return toAjax(dictTypeService.updateDictType(dict));
    }

    /**
     * 删除字典类型
     */
    @PreAuthorize("@security.hasPermission('system:dict:remove')")
    @Log(title = "字典类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dictIds}")
    public HttpResult remove(@PathVariable Long[] dictIds) {
        dictTypeService.deleteDictTypeByIds(dictIds);
        return success();
    }

    /**
     * 刷新字典缓存
     */
    @PreAuthorize("@security.hasPermission('system:dict:remove')")
    @Log(title = "字典类型", businessType = BusinessType.CLEAN)
    @DeleteMapping("/refreshCache")
    public HttpResult refreshCache() {
        dictTypeService.resetDictCache();
        return HttpResult.success();
    }

    /**
     * 获取字典选择框列表
     */
    @GetMapping("/optionselect")
    public HttpResult optionselect() {
        List<SysDictType> dictTypes = dictTypeService.selectDictTypeAll();
        return HttpResult.success(dictTypes);
    }
}
