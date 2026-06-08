package com.example.adapter;

import java.math.BigDecimal;

public interface PaymentProcessor {

    PaymentResult pay(BigDecimal amount, String currency, String accountId);
}
