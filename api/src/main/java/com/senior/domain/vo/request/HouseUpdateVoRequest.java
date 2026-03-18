package com.senior.domain.vo.request;

import com.senior.domain.model.HouseDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 圈舍 UpdateVoRequest 对象，表名 house
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class HouseUpdateVoRequest extends HouseDo {

}
