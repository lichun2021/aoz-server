package com.camelgames.doomsdayserver.service;

// Only the unrelated multi-service aggregation is isolated. Exercise opening tips separately.
public class ActivityTipService {
    public static java.util.List<Long> getTips(long uid) {
        return com.camelgames.doomsdayserver.gameplay13885.FirstPurchaseKaidiService.instance.getKaiDiNewActTips(uid);
    }
}
