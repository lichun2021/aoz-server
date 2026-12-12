package com.camelgames.doomsdayserver.configs;

public class UraniumWishCardPayConf extends PaymentConf {
    private final int buyCount;
    
    public UraniumWishCardPayConf(Row row, int index) {
        super(row, index);
        this.buyCount = row.getInt("daily_count");
    }

    public int getBuyCount() {
        return buyCount;
    }
}
