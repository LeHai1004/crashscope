package com.crashscope.sdk.model;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class Breadcrumb {
    private String step;
    private Instant timestamp;
    private String data;
}
