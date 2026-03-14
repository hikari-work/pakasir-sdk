package com.yann.pakasir.model;

public enum PaymentMethod {
    QRIS("qris"),
    CIMB_NIAGA_VA("cimb_niaga_va"),
    BNI_VA("bni_va"),
    SAMPOERNA_VA("sampoerna_va"),
    BNC_VA("bnc_va"),
    MAYBANK_VA("maybank_va"),
    PERMATA_VA("permata_va"),
    ATM_BERSAMA_VA("atm_bersama_va"),
    ARTHA_GRAHA_VA("artha_graha_va"),
    BRI_VA("bri_va"),
    PAYPAL("paypal");

    private final String value;

    PaymentMethod(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }
}
