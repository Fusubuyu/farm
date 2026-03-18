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
import com.senior.domain.model.SysLoginInfo;
import com.senior.enums.BusinessType;
import com.senior.service.SysLoginInfoService;

/**
 * 系统访问记录
 *
 *
 */
@RestController
@RequestMapping("/monitor/logininfor")
public class SysLoginInfoController extends BaseController {
    @Resource
    private SysLoginInfoService loginInfoService;

    @PreAuthorize("@security.hasPermission('monitor:logininfor:list')")
    @GetMapping("/list")
    public TableDataInfo list(SysLoginInfo logininfor) {
        List<SysLoginInfo> list = loginInfoService.selectLogininforList(logininfor);
        long total = loginInfoService.selectLogininforCount(logininfor);
        return getDataTable(list, total);
    }

    @Log(title = "登录日志", businessType = BusinessType.EXPORT)
    @PreAuthorize("@security.hasPermission('monitor:logininfor:export')")
    @RequestMapping("/exportExcel")
    public void export(HttpServletResponse servletResponse, SysLoginInfo logininfor) throws IOException {
        List<SysLoginInfo> list = loginInfoService.selectLogininforList(logininfor);
        // 这里URLEncoder.encode可以防止中文乱码
        String fileName = URLEncoder.encode("登录日志数据表", "UTF-8").replace("\\+", "%20");
        setExcelResponse(servletResponse, fileName);
        WriteCellStyle style = new WriteCellStyle();
        // 设置字体并水平居中
        style.setHorizontalAlignment(HorizontalAlignment.CENTER);
        WriteFont font = new WriteFont();
        font.setFontName("宋体");
        font.setFontHeightInPoints((short) 14);
        style.setWriteFont(font);

        EasyExcel.write(servletResponse.getOutputStream(), SysLoginInfo.class)
                .registerWriteHandler(new SimpleColumnWidthStyleStrategy(25))
                .registerWriteHandler(new HorizontalCellStyleStrategy(new WriteCellStyle(), style))
                .sheet("数据")
                .doWrite(list);
    }

    @PreAuthorize("@security.hasPermission('monitor:logininfor:remove')")
    @Log(title = "登录日志", businessType = BusinessType.DELETE)
    @DeleteMapping("/{infoIds}")
    public HttpResult remove(@PathVariable Long[] infoIds) {
        return toAjax(loginInfoService.deleteLogininforByIds(infoIds));
    }

    @PreAuthorize("@security.hasPermission('monitor:logininfor:remove')")
    @Log(title = "登录日志", businessType = BusinessType.CLEAN)
    @DeleteMapping("/clean")
    public HttpResult clean() {
        loginInfoService.cleanLogininfor();
        return HttpResult.success();
    }
}
