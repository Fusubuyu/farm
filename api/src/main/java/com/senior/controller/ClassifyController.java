package com.senior.controller;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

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
import com.senior.common.kits.PreconditionsKits;
import com.senior.domain.vo.request.ClassifyCreateVoRequest;
import com.senior.domain.vo.request.ClassifyQueryVoRequest;
import com.senior.domain.vo.request.ClassifyUpdateVoRequest;
import com.senior.domain.vo.response.ClassifyQueryVoResponse;
import com.senior.enums.BusinessType;
import com.senior.service.ClassifyService;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;

/**
 * 牲畜分类 controller
 */
@Api(tags = "牲畜分类接口}")
@RestController
@Slf4j
@RequestMapping("/classify")
public class ClassifyController extends AbstractController {

    @Resource
    private ClassifyService classifyService;

    @ApiOperation(value = "新增接口", notes = "根据接口参数新增一条数据")
    @PostMapping("")
    @PreAuthorize("@security.hasPermission('system:classify:add')")
    @Log(title = "牲畜分类", businessType = BusinessType.INSERT)
    public Result<Boolean> create(@Valid @RequestBody ClassifyCreateVoRequest request) {
        long nameCount = classifyService.queryCount(ClassifyQueryVoRequest.builder().name(request.getName()).build());
        PreconditionsKits.checkArgs(nameCount == 0, "名称不能重复");
        request.setCreateBy(getUsername());
        request.setCreateTime(System.currentTimeMillis());
        boolean success = classifyService.create(request);
        return success ? Result.ok(Boolean.TRUE) : Result.error("创建失败");
    }

    @ApiOperation(value = "删除接口", notes = "根据id删除目标数据")
    @DeleteMapping("/{id}")
    @PreAuthorize("@security.hasPermission('system:classify:remove')")
    @Log(title = "牲畜分类", businessType = BusinessType.DELETE)
    public Result<Boolean> delete(@PathVariable("id") Long id) {
        boolean success = classifyService.deleteById(id);
        return success ? Result.ok(Boolean.TRUE) : Result.error("删除失败");
    }

    @ApiOperation(value = "批量删除接口", notes = "根据id集合批量删除目标数据")
    @GetMapping("/batchDelete/{ids}")
    @PreAuthorize("@security.hasPermission('system:classify:remove')")
    @Log(title = "牲畜分类", businessType = BusinessType.DELETE)
    public Result<Boolean> batchDelete(@PathVariable("ids") List<Long> ids) {
        boolean success = classifyService.deleteByIds(ids);
        return success ? Result.ok(Boolean.TRUE) : Result.error("删除失败");
    }

    @ApiOperation(value = "修改接口", notes = "根据id修改目标数据")
    @PutMapping("/{id}")
    @PreAuthorize("@security.hasPermission('system:classify:edit')")
    @Log(title = "牲畜分类", businessType = BusinessType.UPDATE)
    public Result<Boolean> update(@PathVariable("id") Long id, @Valid @RequestBody ClassifyUpdateVoRequest request) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        List<ClassifyQueryVoResponse> nameList = classifyService
                .queryList(ClassifyQueryVoRequest.builder().name(request.getName()).build());
        // 数据库为空或者就是本次修改的数据
        PreconditionsKits.checkArgs(
                CollectionUtils.isEmpty(nameList) || nameList.get(0).getId().equals(request.getId()),
                "名称不能重复");
        request.setId(id);
        request.setUpdateTime(System.currentTimeMillis());
        boolean success = classifyService.updateById(request);
        return success ? Result.ok(Boolean.TRUE) : Result.error("修改失败");
    }

    @ApiOperation(value = "单条查询接口", notes = "根据id查询一条目标数据")
    @GetMapping("/{id}")
    // @PreAuthorize("@security.hasPermission('system:classify:query')")
    public Result<ClassifyQueryVoResponse> get(@PathVariable("id") Long id) {
        PreconditionsKits.checkNotNull(id, "id不能为空");
        ClassifyQueryVoResponse voResponse = classifyService.getById(id);
        fillFields(Lists.newArrayList(voResponse));
        return Result.ok(voResponse);
    }

    @ApiOperation(value = "分页查询接口", notes = "根据条件分页查询多条目标数据")
    @GetMapping("")
    // @PreAuthorize("@security.hasPermission('system:classify:list')")
    public Result<Page<ClassifyQueryVoResponse>> pageQuery(ClassifyQueryVoRequest request) {
        long count = classifyService.queryCount(request);
        if (count == 0) {
            return Result.ok(Page.empty());
        }
        List<ClassifyQueryVoResponse> voResponses = classifyService.queryList(request);
        fillFields(voResponses);
        return Result.ok(Page.fill(count, voResponses));
    }

    @ApiOperation(value = "导出接口", notes = "根据条件导出目标数据")
    @GetMapping(value = "/exportExcel")
    @Log(title = "牲畜分类", businessType = BusinessType.EXPORT)
    public void export(HttpServletResponse servletResponse,
            ClassifyQueryVoRequest request) throws IOException {
        request.setPageNum(1);
        // 最多导出10万的数据
        request.setPageSize(100000);
        List<ClassifyQueryVoResponse> voResponses = classifyService.queryList(request);
        fillFields(voResponses);

        // 这里URLEncoder.encode可以防止中文乱码
        String fileName = URLEncoder.encode("牲畜分类数据表", "UTF-8").replace("\\+", "%20");
        setExcelResponse(servletResponse, fileName);
        WriteCellStyle style = new WriteCellStyle();
        // 设置字体并水平居中
        style.setHorizontalAlignment(HorizontalAlignment.CENTER);
        WriteFont font = new WriteFont();
        font.setFontName("宋体");
        font.setFontHeightInPoints((short) 14);
        style.setWriteFont(font);

        EasyExcel.write(servletResponse.getOutputStream(), ClassifyQueryVoResponse.class)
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
    private void fillFields(List<ClassifyQueryVoResponse> voResponses) {
        for (ClassifyQueryVoResponse vo : voResponses) {
            if (CollectionUtils.isNotEmpty(vo.getImageIds())) {
                vo.setImageList(getImages(vo.getImageIds()));
            }
        }
    }
}
