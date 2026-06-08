package com.example.adapter;

import java.util.Objects;

public final class PaymentResult {

    private final boolean success;
    private final String transactionId;
    private final String message;

    public PaymentResult(boolean success, String transactionId, String message) {
        this.success = success;
        this.transactionId = transactionId;
        this.message = message;
    }

    public boolean isSuccess()        { return success; }
    public String getTransactionId()  { return transactionId; }
    public String getMessage()        { return message; }

    @Override
    public String toString() {
        return "PaymentResult{success=" + success
                + ", txId=" + transactionId
                + ", msg='" + message + "'}";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PaymentResult)) return false;
        PaymentResult r = (PaymentResult) o;
        return success == r.success
                && Objects.equals(transactionId, r.transactionId)
                && Objects.equals(message, r.message);
    }

    @Override
    public int hashCode() { return Objects.hash(success, transactionId, message); }
}
