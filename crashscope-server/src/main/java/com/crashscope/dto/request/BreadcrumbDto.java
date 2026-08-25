package com.crashscope.dto.request;

import lombok.Data;
import java.util.Map;
import java.util.List;

@Data
public class BreadcrumbDto {
    private String step;
    private String timestamp;
    private String data;
}
