package com.platform.tmf620.exception;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TmfError {

    private String code;

    private String reason;

    private String message;

    private String status;

    @JsonProperty("@type")
    private String type;
}