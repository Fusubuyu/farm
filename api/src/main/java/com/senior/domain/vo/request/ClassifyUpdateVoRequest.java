package com.senior.domain.vo.request;

import com.senior.domain.model.ClassifyDo;

import io.swagger.annotations.ApiModel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 牲畜分类 UpdateVoRequest 对象，表名 classify
 */
@ApiModel
@Data
@SuperBuilder
@NoArgsConstructor
public class ClassifyUpdateVoRequest extends ClassifyDo {

}
