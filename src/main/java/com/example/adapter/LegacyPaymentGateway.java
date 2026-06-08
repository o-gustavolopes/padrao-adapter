package com.example.adapter;

import java.util.ArrayList;
import java.util.List;

public class LegacyPaymentGateway {

    private final String merchantKey;
    private final List<String> log = new ArrayList<>();
    private boolean sessionOpen = false;

    public LegacyPaymentGateway(String merchantKey) {
        this.merchantKey = merchantKey;
    }

    public void openSession(String merchantKey) {
        if (!this.merchantKey.equals(merchantKey)) {
            throw new IllegalStateException("merchantKey inválida");
        }
        sessionOpen = true;
        log.add("openSession");
    }

    public void closeSession() {
        sessionOpen = false;
        log.add("closeSession");
    }

    public String[] sendTransaction(long amountInCents, int currencyCode, String destination) {
        if (!sessionOpen) {
            return new String[] {"ERR", "session-not-open"};
        }
        if (amountInCents <= 0) {
            return new String[] {"ERR", "amount-must-be-positive"};
        }
        if (destination == null || destination.isEmpty()) {
            return new String[] {"ERR", "missing-destination"};
        }
        if (currencyCode != 986 && currencyCode != 840) {
            return new String[] {"ERR", "unsupported-currency"};
        }
        String txId = "LEG-" + System.nanoTime();
        log.add("tx amount=" + amountInCents + " cur=" + currencyCode + " to=" + destination);
        return new String[] {"OK", txId};
    }

    public List<String> getLog() {
        return new ArrayList<>(log);
    }

    public boolean isSessionOpen() { return sessionOpen; }
}
