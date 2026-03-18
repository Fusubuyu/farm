package com.senior.domain.vo.request;

import com.senior.domain.model.ClassifyDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 牲畜分类 CreateVoRequest对象，表名classify
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class ClassifyCreateVoRequest extends ClassifyDo {

}
