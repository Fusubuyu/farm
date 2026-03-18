package com.senior.domain.model;

import com.alibaba.excel.annotation.ExcelProperty;
import com.senior.common.base.BaseDo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 体重记录对象，表名weight_record
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class WeightRecordDo implements BaseDo {

    /** 主键 */
    @ApiModelProperty(value = "主键")
    @ExcelProperty(value = "主键", order = 1)
    private Long id;

    /** 牲畜ID */
    @ApiModelProperty(value = "牲畜ID")
    @ExcelProperty(value = "牲畜ID", order = 2)
    private Long animalsId;

    /** 体重(公斤) */
    @ApiModelProperty(value = "体重(公斤)")
    @ExcelProperty(value = "体重(公斤)", order = 3)
    private Double weight;

    /** 记录时间 */
    @ApiModelProperty(value = "记录时间")
    @ExcelProperty(value = "记录时间", order = 4)
    private Long recordTime;

    /** 创建人 */
    @ApiModelProperty(value = "创建人")
    @ExcelProperty(value = "创建人", order = 5)
    private String createBy;

    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    @ExcelProperty(value = "创建时间", order = 6)
    private Long createTime;

}
