package com.senior.domain.vo.response;

import java.util.Date;
import java.util.Optional;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.senior.domain.model.FodderRecordDo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 饲料出入库 QueryVoResponse 对象
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class FodderRecordQueryVoResponse extends FodderRecordDo {
    @ExcelIgnore
    private Integer count;
    @ExcelIgnore
    private String date;

    /**
     * 关联表 (fodder 的 name 字段)
     */
    @ExcelProperty(value = "饲料", order = 3)
    private String fodderName;

    /** 状态;1:入库单,2:出库单 */
    @ExcelProperty(value = "状态", order = 4)
    private String typeMsg;
    @ExcelProperty(value = "创建时间", order = 7)
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeDate;
    @ExcelProperty(value = "更新时间", order = 8)
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeDate;

    public String getTypeMsg() {
        String msg = "";
        if (this.getType() == null) {
            return msg;
        }
        switch (this.getType().toString()) {
            case "1":
                msg = "入库单";
                break;
            case "2":
                msg = "出库单";
                break;
            default:
                break;
        }
        return msg;
    }

    public Date getCreateTimeDate() {
        return Optional.ofNullable(getCreateTime()).map(Date::new).orElse(null);
    }

    public Date getUpdateTimeDate() {
        return Optional.ofNullable(getUpdateTime()).map(Date::new).orElse(null);
    }

}
