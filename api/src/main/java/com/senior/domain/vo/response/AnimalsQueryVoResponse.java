package com.senior.domain.vo.response;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.DateTimeFormat;
import com.senior.domain.model.AnimalsDo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 牲畜档案 QueryVoResponse 对象
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class AnimalsQueryVoResponse extends AnimalsDo {
    @ExcelIgnore
    private Integer count;
    @ExcelIgnore
    private String date;

    /**
     * 关联表 (classify 的 name 字段)
     */
    @ExcelProperty(value = "分类", order = 4)
    private String classifyName;

    /**
     * 关联表 (house 的 name 字段)
     */
    @ExcelProperty(value = "圈舍", order = 5)
    private String houseName;

    /** 状态;1:未接种疫苗,2:已接种疫苗 */
    @ExcelProperty(value = "状态", order = 6)
    private String statusMsg;
    
    /** 生长阶段描述 */
    @ExcelProperty(value = "生长阶段", order = 7)
    private String growthStageMsg;
    
    @ExcelIgnore
    private List<ImageQueryVoResponse> imageList = new ArrayList<>();
    @ExcelProperty(value = "创建时间", order = 10)
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date createTimeDate;
    @ExcelProperty(value = "更新时间", order = 11)
    @DateTimeFormat(value = "yyyy-MM-dd HH:mm:ss")
    private Date updateTimeDate;

    public String getStatusMsg() {
        String msg = "";
        if (this.getStatus() == null) {
            return msg;
        }
        switch (this.getStatus().toString()) {
            case "1":
                msg = "未接种疫苗";
                break;
            case "2":
                msg = "已接种疫苗";
                break;
            default:
                break;
        }
        return msg;
    }

    public String getGrowthStageMsg() {
        String msg = "";
        if (this.getGrowthStage() == null) {
            return msg;
        }
        switch (this.getGrowthStage()) {
            case 1:
                msg = "幼羊期";
                break;
            case 2:
                msg = "生长期";
                break;
            case 3:
                msg = "育肥期";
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
