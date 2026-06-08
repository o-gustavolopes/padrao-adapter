package com.example.adapter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ModernPaymentProcessor implements PaymentProcessor {

    private final List<String> log = new ArrayList<>();

    @Override
    public PaymentResult pay(BigDecimal amount, String currency, String accountId) {
        if (amount == null || amount.signum() <= 0) {
            return new PaymentResult(false, null, "amount-must-be-positive");
        }
        log.add("modern-pay " + amount + " " + currency + " -> " + accountId);
        return new PaymentResult(true, "MOD-" + System.nanoTime(), "approved");
    }

    public List<String> getLog() { return new ArrayList<>(log); }
}
