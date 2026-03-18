package com.senior.domain.model;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.senior.common.base.BaseDo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 体重预警记录对象，表名 weight_alert
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class WeightAlertDo implements BaseDo {

    /** 主键 */
    @ApiModelProperty(value = "主键")
    @ExcelProperty(value = "主键", order = 1)
    private Long id;

    /** 牲畜ID */
    @ApiModelProperty(value = "牲畜ID")
    @ExcelIgnore
    private Long animalsId;

    /** 牲畜名称 */
    @ApiModelProperty(value = "牲畜名称")
    @ExcelProperty(value = "牲畜名称", order = 2)
    private String animalsName;

    /** 生长阶段 */
    @ApiModelProperty(value = "生长阶段")
    @ExcelProperty(value = "生长阶段", order = 3)
    private Integer growthStage;

    /** 上次体重 */
    @ApiModelProperty(value = "上次体重")
    @ExcelProperty(value = "上次体重", order = 4)
    private Double previousWeight;

    /** 当前体重 */
    @ApiModelProperty(value = "当前体重")
    @ExcelProperty(value = "当前体重", order = 5)
    private Double currentWeight;

    /** 体重变化 */
    @ApiModelProperty(value = "体重变化")
    @ExcelProperty(value = "体重变化", order = 6)
    private Double weightChange;

    /** 阈值 */
    @ApiModelProperty(value = "阈值")
    @ExcelProperty(value = "阈值", order = 7)
    private Double threshold;

    /** 预警时间 */
    @ApiModelProperty(value = "预警时间")
    @ExcelIgnore
    private Long alertTime;

    /** 是否已读 0未读 1已读 */
    @ApiModelProperty(value = "是否已读")
    @ExcelIgnore
    private Integer isRead;

    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    @ExcelIgnore
    private Long createTime;
}
