package com.senior.domain.vo.request;

import com.senior.domain.model.FodderRecordDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 饲料出入库 CreateVoRequest对象，表名fodder_record
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class FodderRecordCreateVoRequest extends FodderRecordDo {

}
