package com.yann.pakasir.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class WebhookPayload {

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("amount")
    private Long amount;

    @JsonProperty("status")
    private String status;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("payment_number")
    private String paymentNumber;

    @JsonProperty("qr_string")
    private String qrString;

    @JsonProperty("fee")
    private Long fee;

    @JsonProperty("total")
    private Long total;

    @JsonProperty("project")
    private String project;

    @JsonProperty("paid_at")
    private String paidAt;

    @JsonProperty("transaction_id")
    private String transactionId;

    public boolean isPaid() {
        return "paid".equalsIgnoreCase(status) || "success".equalsIgnoreCase(status);
    }
}
