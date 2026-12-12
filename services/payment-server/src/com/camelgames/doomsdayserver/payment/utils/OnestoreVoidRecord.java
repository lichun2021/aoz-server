package com.camelgames.doomsdayserver.payment.utils;

import java.util.Map;

public class OnestoreVoidRecord {
    public String purchaseId;
    public long purchaseTime;
    public long voidedTime;

    public OnestoreVoidRecord(Map m) {
        purchaseId = m.get("purchaseId").toString();
        purchaseTime = Long.parseLong(m.get("purchaseTime").toString());
        voidedTime = Long.parseLong(m.get("voidedTime").toString());
    }

    @Override
    public String toString() {
        return String.format("{\"purchaseId\": \"%s\", \"purchaseTime\": %d, \"voidedTime\": %d}", purchaseId, purchaseTime, voidedTime);
    }
}
