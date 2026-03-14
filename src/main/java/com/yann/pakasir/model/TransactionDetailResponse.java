package com.yann.pakasir.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionDetailResponse {

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("payment_number")
    private String paymentNumber;

    @JsonProperty("qr_string")
    private String qrString;

    @JsonProperty("amount")
    private Long amount;

    @JsonProperty("fee")
    private Long fee;

    @JsonProperty("total")
    private Long total;

    @JsonProperty("paid_at")
    private String paidAt;

    @JsonProperty("expired_at")
    private String expiredAt;

    @JsonProperty("is_paid")
    private Boolean paid;

    @JsonProperty("is_expired")
    private Boolean expired;

    public boolean isPaid() {
        return Boolean.TRUE.equals(paid) || "paid".equalsIgnoreCase(status);
    }

    public boolean isExpired() {
        return Boolean.TRUE.equals(expired) || "expired".equalsIgnoreCase(status);
    }

    public boolean isPending() {
        return !isPaid() && !isExpired();
    }

    public String getPaymentCode() {
        return qrString != null ? qrString : paymentNumber;
    }
}
