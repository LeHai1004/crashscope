package com.crashscope.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateAppRequest {
    @NotBlank(message = "Tên ứng dụng không được để trống")
    private String name;

    private String platform = "java";
    private String environment = "production";
}
