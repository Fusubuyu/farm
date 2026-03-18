package com.senior.domain.model;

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
 * 饲料出入库对象 ，表名fodder_record
 */
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class FodderRecordDo implements BaseDo {

    /** 主键 */
    @ApiModelProperty(value = "主键")
    @ExcelProperty(value = "主键", order = 1)
    private Long id;

    /** 出入库编号 */
    @ApiModelProperty(value = "出入库编号")
    @Length(max = 32, message = "genCode长度不能超过32")
    // @NotNull
    @ExcelProperty(value = "出入库编号", order = 2)
    private String genCode;

    /** 数量 */
    @ApiModelProperty(value = "数量")
    @ExcelProperty(value = "数量", order = 3)
    private Long amount;

    /** 饲料 */
    @ApiModelProperty(value = "饲料")
    // @NotNull
    @ExcelIgnore
    @ExcelProperty(value = "饲料", order = 3)
    private Long fodderId;

    /** 状态;1:入库单,2:出库单 */
    @ApiModelProperty(value = "状态;1:入库单,2:出库单")
    // @NotNull
    @ExcelIgnore
    @ExcelProperty(value = "状态;1:入库单,2:出库单", order = 4)
    private Long type;

    /** 备注 */
    @ApiModelProperty(value = "备注")
    @ExcelProperty(value = "备注", order = 5)
    private String description;

    /** 创建人 */
    @ApiModelProperty(value = "创建人")
    @Length(max = 64, message = "createBy长度不能超过64")
    // @NotNull
    @ExcelProperty(value = "创建人", order = 6)
    private String createBy;

    /** 创建时间 */
    @ApiModelProperty(value = "创建时间")
    // @NotNull
    @ExcelIgnore
    @ExcelProperty(value = "创建时间", order = 7)
    private Long createTime;

    /** 更新时间 */
    @ApiModelProperty(value = "更新时间")
    @ExcelIgnore
    @ExcelProperty(value = "更新时间", order = 8)
    private Long updateTime;

}
