package com.senior.domain.vo.request;

import com.senior.domain.model.FodderRecordDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 饲料出入库 UpdateVoRequest 对象，表名 fodder_record
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class FodderRecordUpdateVoRequest extends FodderRecordDo {

}
