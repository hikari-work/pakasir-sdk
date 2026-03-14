package com.yann.pakasir.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class TransactionResponse {

    @JsonProperty("status")
    private String status;

    @JsonProperty("message")
    private String message;

    @JsonProperty("order_id")
    private String orderId;

    @JsonProperty("payment_number")
    private String paymentNumber;

    @JsonProperty("payment_method")
    private String paymentMethod;

    @JsonProperty("amount")
    private Long amount;

    @JsonProperty("fee")
    private Long fee;

    @JsonProperty("total")
    private Long total;

    @JsonProperty("expired_at")
    private String expiredAt;

    @JsonProperty("qr_string")
    private String qrString;

    public boolean isSuccess() {
        return "success".equalsIgnoreCase(status) || "200".equals(status);
    }

    /** Returns QR string for QRIS, or virtual account number for VA methods */
    public String getPaymentCode() {
        return qrString != null ? qrString : paymentNumber;
    }
}
