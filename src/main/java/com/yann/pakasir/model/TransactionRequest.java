package com.yann.pakasir.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TransactionRequest {

    @JsonProperty("project")
    private final String project;

    @JsonProperty("order_id")
    private final String orderId;

    @JsonProperty("amount")
    private final Long amount;

    @JsonProperty("api_key")
    private final String apiKey;
}
