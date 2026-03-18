package com.senior.domain.vo.request;

import com.senior.domain.model.FodderDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 饲料 UpdateVoRequest 对象，表名 fodder
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class FodderUpdateVoRequest extends FodderDo {

}
