package com.senior.domain.vo.request;

import com.senior.domain.model.VaccineRecordDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 疫苗接种 UpdateVoRequest 对象，表名 vaccine_record
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class VaccineRecordUpdateVoRequest extends VaccineRecordDo {

}
