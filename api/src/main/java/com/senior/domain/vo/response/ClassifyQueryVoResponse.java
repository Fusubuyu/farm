package com.senior.domain.vo.response;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.senior.domain.model.ClassifyDo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 牲畜分类 QueryVoResponse 对象
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class ClassifyQueryVoResponse extends ClassifyDo {
    @ExcelIgnore
    private Integer count;
    @ExcelIgnore
    private String date;

    @ExcelIgnore
    private List<ImageQueryVoResponse> imageList = new ArrayList<>();

    @ExcelProperty(value = "创建时间", order = 6)
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeDate;
    @ExcelProperty(value = "更新时间", order = 7)
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeDate;

    public Date getCreateTimeDate() {
        return Optional.ofNullable(getCreateTime()).map(Date::new).orElse(null);
    }

    public Date getUpdateTimeDate() {
        return Optional.ofNullable(getUpdateTime()).map(Date::new).orElse(null);
    }

}
