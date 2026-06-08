package com.example.adapter;

import static com.example.adapter.TestRunner.assertEquals;
import static com.example.adapter.TestRunner.assertFalse;
import static com.example.adapter.TestRunner.assertNotNull;
import static com.example.adapter.TestRunner.assertTrue;

import java.math.BigDecimal;
import java.util.List;

public class AdapterTests {

    private LegacyPaymentGateway gateway;
    private PaymentProcessor adapter;

    private void setup() {
        gateway = new LegacyPaymentGateway("MERCHANT-42");
        adapter = new LegacyGatewayAdapter(gateway, "MERCHANT-42");
    }

    public void testSuccessfulBrlPayment() {
        setup();
        PaymentResult r = adapter.pay(new BigDecimal("199.90"), "BRL", "acc-1");
        assertTrue(r.isSuccess(), "Deve ter sucesso");
        assertNotNull(r.getTransactionId(), "txId não pode ser nulo");
        assertTrue(r.getTransactionId().startsWith("LEG-"),
                "txId deve vir do gateway legado (prefixo LEG-)");
        assertEquals("approved", r.getMessage(), "Mensagem padrão de aprovação");
    }

    public void testAmountConvertedToCents() {
        setup();
        adapter.pay(new BigDecimal("199.90"), "BRL", "acc-1");
        List<String> log = gateway.getLog();
        boolean found = false;
        for (String line : log) {
            if (line.contains("amount=19990")) { found = true; break; }
        }
        assertTrue(found, "Gateway deve receber amount=19990 (centavos). Log: " + log);
    }

    public void testCurrencyCodesAreTranslated() {
        setup();
        adapter.pay(new BigDecimal("10.00"), "BRL", "acc");
        adapter.pay(new BigDecimal("10.00"), "USD", "acc");
        List<String> log = gateway.getLog();
        boolean brl = false, usd = false;
        for (String line : log) {
            if (line.contains("cur=986")) brl = true;
            if (line.contains("cur=840")) usd = true;
        }
        assertTrue(brl, "BRL -> 986");
        assertTrue(usd, "USD -> 840");
    }

    public void testUnsupportedCurrencyDoesNotCallGateway() {
        setup();
        PaymentResult r = adapter.pay(new BigDecimal("10.00"), "EUR", "acc");
        assertFalse(r.isSuccess(), "Deve falhar");
        assertTrue(r.getMessage().contains("unsupported-currency"),
                "Mensagem deve indicar moeda não suportada");
        assertTrue(gateway.getLog().isEmpty(), "Gateway nem deve ter sido chamado");
    }

    public void testNonPositiveAmountFails() {
        setup();
        PaymentResult r = adapter.pay(new BigDecimal("0.00"), "BRL", "acc");
        assertFalse(r.isSuccess(), "0.00 deve falhar");
        PaymentResult r2 = adapter.pay(new BigDecimal("-5.00"), "BRL", "acc");
        assertFalse(r2.isSuccess(), "-5.00 deve falhar");
        assertTrue(gateway.getLog().isEmpty(), "Gateway nem chamado");
    }

    public void testNullAmountIsHandled() {
        setup();
        PaymentResult r = adapter.pay(null, "BRL", "acc");
        assertFalse(r.isSuccess(), "Nulo deve falhar");
        assertEquals("amount-required", r.getMessage(), "Mensagem específica");
    }

    public void testGatewayFailureIsTranslated() {
        setup();
        PaymentResult r = adapter.pay(new BigDecimal("10.00"), "BRL", "");
        assertFalse(r.isSuccess(), "Destino vazio causa falha no gateway");
        assertTrue(r.getMessage().contains("missing-destination"),
                "Mensagem do gateway deve aparecer");
    }

    public void testSessionLifecycle() {
        setup();
        adapter.pay(new BigDecimal("10.00"), "BRL", "acc-1");
        assertFalse(gateway.isSessionOpen(), "Sessão deve estar fechada após o pagamento");
        List<String> log = gateway.getLog();
        assertTrue(log.contains("openSession"), "Deve ter aberto sessão");
        assertTrue(log.contains("closeSession"), "Deve ter fechado sessão");
    }

    public void testClientIsAgnosticOfImplementation() {
        setup();
        PaymentProcessor modern = new ModernPaymentProcessor();

        PaymentResult viaModern = modern.pay(new BigDecimal("10.00"), "BRL", "acc-1");
        PaymentResult viaAdapter = adapter.pay(new BigDecimal("10.00"), "BRL", "acc-1");

        assertTrue(viaModern.isSuccess(), "Moderno ok");
        assertTrue(viaAdapter.isSuccess(), "Adaptado ok");
        assertEquals("approved", viaModern.getMessage(), "Vocabulário comum");
        assertEquals("approved", viaAdapter.getMessage(), "Vocabulário comum");
    }

    public void testRoundingHalfUp() {
        setup();
        adapter.pay(new BigDecimal("10.005"), "BRL", "acc");
        boolean found = false;
        for (String line : gateway.getLog()) {
            if (line.contains("amount=1001")) { found = true; break; }
        }
        assertTrue(found, "10.005 deve virar 1001 centavos (HALF_UP). Log: " + gateway.getLog());
    }

    public static void main(String[] args) {
        int code = TestRunner.run(AdapterTests.class);
        System.exit(code);
    }
}
