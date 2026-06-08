package com.example.adapter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class LegacyGatewayAdapter implements PaymentProcessor {

    private static final Map<String, Integer> CURRENCY_CODES;
    static {
        Map<String, Integer> m = new HashMap<>();
        m.put("BRL", 986);
        m.put("USD", 840);
        CURRENCY_CODES = Collections.unmodifiableMap(m);
    }

    private final LegacyPaymentGateway legacy;
    private final String merchantKey;

    public LegacyGatewayAdapter(LegacyPaymentGateway legacy, String merchantKey) {
        this.legacy = Objects.requireNonNull(legacy, "legacy");
        this.merchantKey = Objects.requireNonNull(merchantKey, "merchantKey");
    }

    @Override
    public PaymentResult pay(BigDecimal amount, String currency, String accountId) {
        if (amount == null) {
            return new PaymentResult(false, null, "amount-required");
        }
        if (amount.signum() <= 0) {
            return new PaymentResult(false, null, "amount-must-be-positive");
        }
        Integer code = CURRENCY_CODES.get(currency);
        if (code == null) {
            return new PaymentResult(false, null, "unsupported-currency: " + currency);
        }

        long cents = amount.setScale(2, RoundingMode.HALF_UP)
                .movePointRight(2)
                .longValueExact();

        legacy.openSession(merchantKey);
        try {
            String[] response = legacy.sendTransaction(cents, code, accountId);
            return translate(response);
        } finally {
            legacy.closeSession();
        }
    }

    private PaymentResult translate(String[] response) {
        if (response == null || response.length < 2) {
            return new PaymentResult(false, null, "invalid-legacy-response");
        }
        if ("OK".equals(response[0])) {
            return new PaymentResult(true, response[1], "approved");
        }
        return new PaymentResult(false, null, response[1]);
    }
}
