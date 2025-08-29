package com.bajajfinserv.qualifier.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class WebhookResponse {
    @JsonProperty("webhookURL")
    private String webhookURL;

    @JsonProperty("accessToken")
    private String accessToken;
}