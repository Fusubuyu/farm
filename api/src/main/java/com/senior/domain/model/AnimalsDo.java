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
 * 牲畜档案对象 ，表名animals
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class AnimalsDo implements BaseDo {

    /** 主键 */
    @ApiModelProperty(value = "主键")
    @ExcelProperty(value = "主键", order = 1)
    private Long id;

    /** 编号 */
    @ApiModelProperty(value = "编号")
    @Length(max = 64, message = "genCode长度不能超过64")
    // @NotNull
    @ExcelProperty(value = "编号", order = 2)
    private String genCode;

    /** 名称 */
    @ApiModelProperty(value = "名称")
    @Length(max = 32, message = "name长度不能超过32")
    // @NotNull
    @ExcelProperty(value = "名称", order = 3)
    private String name;

    /** 分类 */
    @ApiModelProperty(value = "分类")
    // @NotNull
    @ExcelIgnore
    @ExcelProperty(value = "分类", order = 4)
    private Long classifyId;

    /** 圈舍 */
    @ApiModelProperty(value = "圈舍")
    // @NotNull
    @ExcelIgnore
    @ExcelProperty(value = "圈舍", order = 5)
    private Long houseId;

    /** 状态;1:未接种疫苗,2:已接种疫苗 */
    @ApiModelProperty(value = "状态;1:未接种疫苗,2:已接种疫苗")
    // @NotNull
    @ExcelIgnore
    @ExcelProperty(value = "状态;1:未接种疫苗,2:已接种疫苗", order = 6)
    private Long status;

    /** 生长阶段;1:幼羊期,2:生长期,3:育肥期 */
    @ApiModelProperty(value = "生长阶段;1:幼羊期,2:生长期,3:育肥期")
    @ExcelProperty(value = "生长阶段", order = 7)
    private Integer growthStage;

    /** 体重(公斤) */
    @ApiModelProperty(value = "体重(公斤)")
    @ExcelProperty(value = "体重(公斤)", order = 8)
    private Double weight;

    /** 照片 */
    @ApiModelProperty(value = "照片")
    @ExcelIgnore
    private List<Long> imageIds;

    /** 备注 */
    @ApiModelProperty(value = "备注")
    @ExcelProperty(value = "备注", order = 9)
    private String description;

    /** 创建人 */
    @ApiModelProperty(value = "创建人")
    @Length(max = 64, message = "createBy长度不能超过64")
    // @NotNull
    @ExcelProperty(value = "创建人", order = 10)
    private String createBy;

    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    // @NotNull
    @ExcelIgnore
    @ExcelProperty(value = "创建时间", order = 11)
    private Long createTime;

    /** 更新时间 */
    @ApiModelProperty(value = "更新时间")
    @ExcelIgnore
    @ExcelProperty(value = "更新时间", order = 12)
    private Long updateTime;

}
