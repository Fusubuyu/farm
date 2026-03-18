package com.senior.controller.system;

import java.util.ArrayList;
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
import com.senior.controller.BaseController;
import com.senior.domain.model.SysDictData;
import com.senior.enums.BusinessType;
import com.senior.service.SysDictDataService;
import com.senior.service.SysDictTypeService;

/**
 * 数据字典信息
 *
 *
 */
@RestController
@RequestMapping("/system/dict/data")
public class SysDictDataController extends BaseController {
    @Resource
    private SysDictDataService dictDataService;

    @Resource
    private SysDictTypeService dictTypeService;

    @PreAuthorize("@security.hasPermission('system:dict:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysDictData dictData) {
        List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        long count = dictDataService.selectDictDataCount(dictData);
        return getDataTable(list, count);
    }

    @Log(title = "字典数据", businessType = BusinessType.EXPORT)
    @PreAuthorize("@security.hasPermission('system:dict:export')")
    @GetMapping("/export")
    public HttpResult export(SysDictData dictData) {
        // List<SysDictData> list = dictDataService.selectDictDataList(dictData);
        // ExcelUtil<SysDictData> util = new ExcelUtil<SysDictData>(SysDictData.class);
        // return util.exportExcel(list, "字典数据");
        return null;
    }

    /**
     * 查询字典数据详细
     */
    @PreAuthorize("@security.hasPermission('system:dict:query')")
    @GetMapping(value = "/{dictCode}")
    public HttpResult getInfo(@PathVariable Long dictCode) {
        return HttpResult.success(dictDataService.selectDictDataById(dictCode));
    }

    /**
     * 根据字典类型查询字典数据信息
     */
    @GetMapping(value = "/type/{dictType}")
    public HttpResult dictType(@PathVariable String dictType) {
        List<SysDictData> data = dictTypeService.selectDictDataByType(dictType);
        if (data == null) {
            data = new ArrayList<>();
        }
        return HttpResult.success(data);
    }

    /**
     * 新增字典类型
     */
    @PreAuthorize("@security.hasPermission('system:dict:add')")
    @Log(title = "字典数据", businessType = BusinessType.INSERT)
    @PostMapping
    public HttpResult add(@Validated @RequestBody SysDictData dict) {
        dict.setCreateBy(getUsername());
        return toAjax(dictDataService.insertDictData(dict));
    }

    /**
     * 修改保存字典类型
     */
    @PreAuthorize("@security.hasPermission('system:dict:edit')")
    @Log(title = "字典数据", businessType = BusinessType.UPDATE)
    @PutMapping
    public HttpResult edit(@Validated @RequestBody SysDictData dict) {
        dict.setUpdateBy(getUsername());
        return toAjax(dictDataService.updateDictData(dict));
    }

    /**
     * 删除字典类型
     */
    @PreAuthorize("@security.hasPermission('system:dict:remove')")
    @Log(title = "字典类型", businessType = BusinessType.DELETE)
    @DeleteMapping("/{dictCodes}")
    public HttpResult remove(@PathVariable Long[] dictCodes) {
        dictDataService.deleteDictDataByIds(dictCodes);
        return success();
    }
}
