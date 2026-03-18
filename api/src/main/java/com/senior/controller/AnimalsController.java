package com.senior.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;
import javax.validation.Valid;

import org.apache.commons.collections4.CollectionUtils;
import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.google.common.collect.Lists;
import com.senior.annotation.Log;
import com.senior.common.Page;
import com.senior.common.Result;
import com.senior.common.kits.DateTimeKits;
import com.senior.common.kits.PreconditionsKits;
import com.senior.domain.model.WeightRecordDo;
import com.senior.domain.vo.request.AnimalsCreateVoRequest;
import com.senior.domain.vo.request.AnimalsQueryVoRequest;
import com.senior.domain.vo.request.AnimalsUpdateVoRequest;
import com.senior.domain.vo.response.AnimalsQueryVoResponse;
import com.senior.enums.BusinessType;
import com.senior.service.AnimalsService;
import com.senior.service.WeightRecordService;
import com.senior.service.GrowthStageConfigService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

/**
 * 牲畜档案 controller
 */
@Api(tags = "牲畜档案接口}")
@RestController
@Slf4j
@RequestMapping("/animals")
public class AnimalsController extends AbstractController {

    @Resource
    private AnimalsService animalsService;

    @Resource
    private WeightRecordService weightRecordService;

    @Resource
    private GrowthStageConfigService growthStageConfigService;

    @ApiOperation(value = "新增接口", notes = "根据接口参数新增一条数据")
    @PostMapping("")
    @PreAuthorize("@security.hasPermission('system:animals:add')")
    @Log(title = "牲畜档案", businessType = BusinessType.INSERT)
    public Result<Boolean> create(@Valid @RequestBody AnimalsCreateVoRequest request) {
        long nameCount = animalsService.queryCount(AnimalsQueryVoRequest.builder().name(request.getName()).build());
        PreconditionsKits.checkArgs(nameCount == 0, "名称不能重复");
        request.setGenCode(DateTimeKits.genId("A"));
        request.setCreateBy(getUsername());
        request.setCreateTime(System.currentTimeMillis());
        boolean success = animalsService.create(request);
        return success ? Result.ok(Boolean.TRUE) : Result.error("创建失败");
    }

    @ApiOperation(value = "删除接口", notes = "根据id删除目标数据")
    @DeleteMapping("/{id}")
    @PreAuthorize("@security.hasPermission('system:animals:remove')")
    @Log(title = "牲畜档案", businessType = BusinessType.DELETE)
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = animalsService.deleteById(id);
        return success ? Result.ok(Boolean.TRUE) : Result.error("删除失败");
    }

    @ApiOperation(value = "批量删除接口", notes = "根据id集合批量删除目标数据")
    @GetMapping("/batchDelete/{ids}")
    @PreAuthorize("@security.hasPermission('system:animals:remove')")
    @Log(title = "牲畜档案", businessType = BusinessType.DELETE)
    public Result<Boolean> batchDelete(@PathVariable("ids") List<Long> ids) {
        boolean success = animalsService.deleteByIds(ids);
        return success ? Result.ok(Boolean.TRUE) : Result.error("删除失败");
    }

    @ApiOperation(value = "修改接口", notes = "根据id修改目标数据")
    @PutMapping("/{id}")
    @PreAuthorize("@security.hasPermission('system:animals:edit')")
    @Log(title = "牲畜档案", businessType = BusinessType.UPDATE)
    public Result<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody AnimalsUpdateVoRequest request) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        List<AnimalsQueryVoResponse> nameList = animalsService
                .queryList(AnimalsQueryVoRequest.builder().name(request.getName()).build());
        // 数据库为空或者就是本次修改的数据
        PreconditionsKits.checkArgs(
                CollectionUtils.isEmpty(nameList) || nameList.get(0).getId().equals(request.getId()),
                "名称不能重复");
        request.setId(id);
        request.setUpdateTime(System.currentTimeMillis());
        boolean success = animalsService.updateById(request);
        return success ? Result.ok(Boolean.TRUE) : Result.error("修改失败");
    }

    @ApiOperation(value = "单条查询接口", notes = "根据id查询一条目标数据")
    @GetMapping("/{id}")
    // @PreAuthorize("@security.hasPermission('system:animals:query')")
    public Result<AnimalsQueryVoResponse> get(@PathVariable("id") Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        AnimalsQueryVoResponse voResponse = animalsService.getById(id);
        fillFields(Lists.newArrayList(voResponse));
        return Result.ok(voResponse);
    }

    @ApiOperation(value = "分页查询接口", notes = "根据条件分页查询多条目标数据")
    @GetMapping("")
    // @PreAuthorize("@security.hasPermission('system:animals:list')")
    public Result<Page<AnimalsQueryVoResponse>> pageQuery(AnimalsQueryVoRequest request) {
        long count = animalsService.queryCount(request);
        if (count == 0) {
            return Result.ok(Page.empty());
        }
        List<AnimalsQueryVoResponse> voResponses = animalsService.queryList(request);
        fillFields(voResponses);
        return Result.ok(Page.fill(count, voResponses));
    }

    @ApiOperation(value = "导出接口", notes = "根据条件导出目标数据")
    @GetMapping(value = "/exportExcel")
    @Log(title = "牲畜档案", businessType = BusinessType.EXPORT)
    public void export(HttpServletResponse servletResponse,
            AnimalsQueryVoRequest request) throws IOException {
        request.setPageNum(1);
        // 最多导出10万的数据
        request.setPageSize(100000);
        List<AnimalsQueryVoResponse> voResponses = animalsService.queryList(request);
        fillFields(voResponses);

        // 这里URLEncoder.encode可以防止中文乱码
        String fileName = URLEncoder.encode("牲畜档案数据表", "UTF-8").replace("\\+", "%20");
        setExcelResponse(servletResponse, fileName);
        WriteCellStyle style = new WriteCellStyle();
        // 设置字体并水平居中
        style.setHorizontalAlignment(HorizontalAlignment.CENTER);
        WriteFont font = new WriteFont();
        font.setFontName("宋体");
        font.setFontHeightInPoints((short) 14);
        style.setWriteFont(font);

        EasyExcel.write(servletResponse.getOutputStream(), AnimalsQueryVoResponse.class)
                .registerWriteHandler(new SimpleColumnWidthStyleStrategy(25))
                .registerWriteHandler(new HorizontalCellStyleStrategy(new WriteCellStyle(), style))
                .sheet("数据")
                .doWrite(voResponses);

    }

    /**
     * 填充关联实体字段
     *
     * @param voResponses
     */
    private void fillFields(List<AnimalsQueryVoResponse> voResponses) {
        for (AnimalsQueryVoResponse vo : voResponses) {
            if (CollectionUtils.isNotEmpty(vo.getImageIds())) {
                vo.setImageList(getImages(vo.getImageIds()));
            }
        }
    }

    @ApiOperation(value = "添加体重记录", notes = "为指定牲畜添加体重记录")
    @PostMapping("/{id}/weight")
    @PreAuthorize("@security.hasPermission('system:animals:edit')")
    @Log(title = "牲畜档案", businessType = BusinessType.UPDATE)
    public Result<Boolean> addWeightRecord(@PathVariable("id") Long id, @RequestBody Map<String, Object> request) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        Double weight = Double.valueOf(request.get("weight").toString());
        PreconditionsKits.checkNotNull(weight, "体重不能为空");
        
        // 创建体重记录（Service层会同时更新牲畜档案的体重字段）
        WeightRecordDo record = WeightRecordDo.builder()
                .animalsId(id)
                .weight(weight)
                .recordTime(System.currentTimeMillis())
                .createBy(getUsername())
                .build();
        boolean success = weightRecordService.create(record);
        
        return success ? Result.ok(Boolean.TRUE) : Result.error("添加体重记录失败");
    }

    @ApiOperation(value = "获取体重曲线数据", notes = "获取指定牲畜的体重曲线图数据")
    @GetMapping("/{id}/weightChart")
    public Result<Map<String, Object>> getWeightChart(@PathVariable("id") Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        
        // 获取该牲畜的体重记录
        List<WeightRecordDo> records = weightRecordService.queryByAnimalsId(id);
        
        // 按时间正序排列（用于图表显示）
        List<WeightRecordDo> sortedRecords = records.stream()
                .sorted((a, b) -> Long.compare(a.getRecordTime(), b.getRecordTime()))
                .collect(Collectors.toList());
        
        // 准备图表数据
        List<String> dates = new ArrayList<>();
        List<Double> weights = new ArrayList<>();
        
        for (WeightRecordDo record : sortedRecords) {
            dates.add(DateTimeKits.format(record.getRecordTime(), "yyyy-MM-dd"));
            weights.add(record.getWeight());
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("dates", dates);
        result.put("weights", weights);
        
        // 获取牲畜信息用于显示阈值线
        AnimalsQueryVoResponse animal = animalsService.getById(id);
        if (animal != null) {
            // 从配置表获取告警阈值
            Double threshold = growthStageConfigService.getAlertThresholdByStageCode(animal.getGrowthStage());
            result.put("threshold", threshold);
            result.put("growthStage", animal.getGrowthStageMsg());
            result.put("animalName", animal.getName());
        }
        
        return Result.ok(result);
    }

    @ApiOperation(value = "获取体重记录列表", notes = "获取指定牲畜的体重记录列表")
    @GetMapping("/{id}/weightRecords")
    public Result<List<WeightRecordDo>> getWeightRecords(@PathVariable("id") Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        List<WeightRecordDo> records = weightRecordService.queryByAnimalsId(id);
        return Result.ok(records);
    }
}
