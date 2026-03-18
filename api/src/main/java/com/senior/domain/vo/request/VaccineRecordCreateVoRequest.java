package com.senior.domain.vo.request;

import com.senior.domain.model.VaccineRecordDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 疫苗接种 CreateVoRequest对象，表名vaccine_record
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class VaccineRecordCreateVoRequest extends VaccineRecordDo {

}
