/*
 * @(#) CurrentGridVoResponse.java 2020-12-19
 *
 * Copyright 2020 senior. All rights reserved.
 */

package com.senior.domain.vo.response;

import java.util.Map;

import com.senior.common.base.BaseVoResponse;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @author senior
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DataGridVoResponse implements BaseVoResponse {
    private Map<String, Object> hourlyOption;
    private Map<String, Object> dailyOption;
    private Map<String, Object> weeklyOption;
    private Map<String, Object> monthlyOption;
}
