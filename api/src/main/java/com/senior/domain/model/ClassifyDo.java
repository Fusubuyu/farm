package com.senior.domain.model;

import java.util.List;

import org.hibernate.validator.constraints.Length;

import com.alibaba.excel.annotation.ExcelIgnore;
import com.alibaba.excel.annotation.ExcelProperty;
import com.senior.common.base.BaseDo;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 牲畜分类对象 ，表名classify
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class ClassifyDo implements BaseDo {

    /** 主键 */
    @ApiModelProperty(value = "主键")
    @ExcelProperty(value = "主键", order = 1)
    private Long id;

    /** 名称 */
    @ApiModelProperty(value = "名称")
    @Length(max = 32, message = "name长度不能超过32")
    // @NotNull
    @ExcelProperty(value = "名称", order = 2)
    private String name;

    /** 照片 */
    @ApiModelProperty(value = "照片")
    @ExcelIgnore
    private List<Long> imageIds;

    /** 备注 */
    @ApiModelProperty(value = "备注")
    @ExcelProperty(value = "备注", order = 4)
    private String description;

    /** 创建人 */
    @ApiModelProperty(value = "创建人")
    @Length(max = 64, message = "createBy长度不能超过64")
    // @NotNull
    @ExcelProperty(value = "创建人", order = 5)
    private String createBy;

    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    // @NotNull
    @ExcelIgnore
    @ExcelProperty(value = "创建时间", order = 6)
    private Long createTime;

    /** 更新时间 */
    @ApiModelProperty(value = "更新时间")
    @ExcelIgnore
    @ExcelProperty(value = "更新时间", order = 7)
    private Long updateTime;

}
