package com.senior.domain.vo.request;

import com.senior.domain.model.AnimalsDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 牲畜档案 CreateVoRequest对象，表名animals
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class AnimalsCreateVoRequest extends AnimalsDo {

}
