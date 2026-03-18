package com.senior.controller.monitor;

import java.io.IOException;
import java.net.URLEncoder;
import java.util.List;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletResponse;

import org.apache.poi.ss.usermodel.HorizontalAlignment;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.write.metadata.style.WriteCellStyle;
import com.alibaba.excel.write.metadata.style.WriteFont;
import com.alibaba.excel.write.style.HorizontalCellStyleStrategy;
import com.alibaba.excel.write.style.column.SimpleColumnWidthStyleStrategy;
import com.senior.annotation.Log;
import com.senior.common.base.HttpResult;
import com.senior.common.base.TableDataInfo;
import com.senior.controller.BaseController;
import com.senior.domain.model.SysOpLog;
import com.senior.enums.BusinessType;
import com.senior.service.SysOperLogService;

/**
 * 操作日志记录
 *
 *
 */
@RestController
@RequestMapping("/monitor/operlog")
public class SysOperlogController extends BaseController {
    @Resource
    private SysOperLogService operLogService;

    @PreAuthorize("@security.hasPermission('monitor:operlog:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysOpLog operLog) {
        List<SysOpLog> list = operLogService.selectOperLogList(operLog);
        long count = operLogService.selectOperLogCount(operLog);
        return getDataTable(list, count);
    }

    @Log(title = "操作日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@security.hasPermission('monitor:operlog:export')")
    @RequestMapping("/exportExcel")
    public void export(HttpServletResponse servletResponse, SysOpLog operLog) throws IOException {
        List<SysOpLog> list = operLogService.selectOperLogList(operLog);
        // 这里URLEncoder.encode可以防止中文乱码
        String fileName = URLEncoder.encode("操作日志数据表", "UTF-8").replace("\\+", "%20");
        setExcelResponse(servletResponse, fileName);
        WriteCellStyle style = new WriteCellStyle();
        // 设置字体并水平居中
        style.setHorizontalAlignment(HorizontalAlignment.CENTER);
        WriteFont font = new WriteFont();
        font.setFontName("宋体");
        font.setFontHeightInPoints((short) 14);
        style.setWriteFont(font);

        EasyExcel.write(servletResponse.getOutputStream(), SysOpLog.class)
                .registerWriteHandler(new SimpleColumnWidthStyleStrategy(25))
                .registerWriteHandler(new HorizontalCellStyleStrategy(new WriteCellStyle(), style))
                .sheet("数据")
                .doWrite(list);
    }

    @Log(title = "操作日志", businessType = BusinessType.DELETE)
    @PreAuthorize("@security.hasPermission('monitor:operlog:remove')")
    @DeleteMapping("/{operIds}")
    public HttpResult remove(@PathVariable Long[] operIds) {
        return toAjax(operLogService.deleteOperLogByIds(operIds));
    }

    @Log(title = "操作日志", businessType = BusinessType.CLEAN)
    @PreAuthorize("@security.hasPermission('monitor:operlog:remove')")
    @DeleteMapping("/clean")
    public HttpResult clean() {
        operLogService.cleanOperLog();
        return HttpResult.success();
    }
}
