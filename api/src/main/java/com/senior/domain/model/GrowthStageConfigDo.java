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
 * 生长阶段配置对象，表名 growth_stage_config
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class GrowthStageConfigDo implements BaseDo {

    /** 主键 */
    @ApiModelProperty(value = "主键")
    @ExcelProperty(value = "主键", order = 1)
    private Long id;

    /** 阶段代码 */
    @ApiModelProperty(value = "阶段代码")
    @ExcelProperty(value = "阶段代码", order = 2)
    private Integer stageCode;

    /** 阶段名称 */
    @ApiModelProperty(value = "阶段名称")
    @ExcelProperty(value = "阶段名称", order = 3)
    private String stageName;

    /** 体重范围下限(公斤) - 用于判断生长阶段 */
    @ApiModelProperty(value = "体重范围下限(公斤)")
    @ExcelProperty(value = "体重下限", order = 4)
    private Double minWeight;

    /** 体重范围上限(公斤) - 用于判断生长阶段 */
    @ApiModelProperty(value = "体重范围上限(公斤)")
    @ExcelProperty(value = "体重上限", order = 5)
    private Double maxWeight;

    /** 体重告警阈值(公斤) - 体重变化超过此值则告警 */
    @ApiModelProperty(value = "体重告警阈值(公斤)")
    @ExcelProperty(value = "告警阈值", order = 6)
    private Double alertThreshold;

    /** 排序 */
    @ApiModelProperty(value = "排序")
    @ExcelProperty(value = "排序", order = 5)
    private Integer sortOrder;

    /** 备注 */
    @ApiModelProperty(value = "备注")
    @ExcelProperty(value = "备注", order = 6)
    private String description;

    /** 创建人 */
    @ApiModelProperty(value = "创建人")
    @ExcelIgnore
    private String createBy;

    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    @ExcelIgnore
    private Long createTime;

    /** 更新时间 */
    @ApiModelProperty(value = "更新时间")
    @ExcelIgnore
    private Long updateTime;
}
