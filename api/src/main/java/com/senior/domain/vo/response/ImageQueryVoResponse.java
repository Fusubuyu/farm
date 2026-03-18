package com.senior.domain.vo.response;

import com.senior.domain.model.ImageDo;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

/**
 * 图片(Image) QueryVoResponse
 */
@Data
@SuperBuilder
@NoArgsConstructor
public class ImageQueryVoResponse extends ImageDo {
    private Integer count;
    private String date;
    private String uid;
    private String url;

}
