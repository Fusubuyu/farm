package com.senior.domain.vo.response;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.senior.domain.model.VaccineRecordDo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 疫苗接种 QueryVoResponse 对象
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class VaccineRecordQueryVoResponse extends VaccineRecordDo {
    @ExcelIgnore
    private Integer count;
    @ExcelIgnore
    private String date;

    /**
     * 关联表 (animals 的 name 字段)
     */
    @ExcelProperty(value = "牲畜", order = 4)
    private String animalsName;

    @ExcelIgnore
    private List<ImageQueryVoResponse> imageList = new ArrayList<>();

    @ExcelProperty(value = "创建时间", order = 8)
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeDate;
    @ExcelProperty(value = "更新时间", order = 9)
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeDate;

    public Date getCreateTimeDate() {
        return Optional.ofNullable(getCreateTime()).map(Date::new).orElse(null);
    }

    public Date getUpdateTimeDate() {
        return Optional.ofNullable(getUpdateTime()).map(Date::new).orElse(null);
    }

}
