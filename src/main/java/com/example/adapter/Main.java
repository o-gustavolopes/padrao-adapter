package com.example.adapter;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class Main {

    static void checkout(PaymentProcessor processor, BigDecimal amount, String currency, String account) {
        PaymentResult result = processor.pay(amount, currency, account);
        System.out.println("  " + processor.getClass().getSimpleName() + " -> " + result);
    }

    public static void main(String[] args) {
        PaymentProcessor modern  = new ModernPaymentProcessor();
        PaymentProcessor adapted = new LegacyGatewayAdapter(
                new LegacyPaymentGateway("MERCHANT-42"), "MERCHANT-42");

        List<PaymentProcessor> processors = Arrays.asList(modern, adapted);

        System.out.println("=== Pagamentos via PaymentProcessor (moderno e legado lado a lado) ===");
        for (PaymentProcessor p : processors) {
            checkout(p, new BigDecimal("199.90"), "BRL", "acc-001");
        }

        System.out.println();
        System.out.println("=== Cenários de erro pelo adapter ===");
        checkout(adapted, new BigDecimal("50.00"),  "EUR", "acc-002");
        checkout(adapted, new BigDecimal("-1.00"),  "BRL", "acc-003");
        checkout(adapted, new BigDecimal("100.00"), "BRL", "");
    }
}
