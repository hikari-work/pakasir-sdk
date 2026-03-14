package com.yann.pakasir.exception;

public class PakasirException extends RuntimeException {

    private final int statusCode;
    private final String responseBody;

    public PakasirException(String message) {
        super(message);
        this.statusCode = -1;
        this.responseBody = null;
    }

    public PakasirException(String message, int statusCode, String responseBody) {
        super(message);
        this.statusCode = statusCode;
        this.responseBody = responseBody;
    }

    public PakasirException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = -1;
        this.responseBody = null;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getResponseBody() {
        return responseBody;
    }
}
