package com.senior.domain.model;

import java.io.Serializable;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 图片(Image) Do
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class ImageDo implements Serializable {

    /**
     * 主键
     */
    private Long id;

    /**
     * 图片base64
     */
    private String data;

    /**
     * 图片名称
     */
    private String name;

    /**
     * 创建时间
     */
    private Long createTime;

    /**
     * 修改时间
     */
    private Long updateTime;

}
