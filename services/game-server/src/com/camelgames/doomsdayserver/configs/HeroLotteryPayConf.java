package com.camelgames.doomsdayserver.configs;

public class HeroLotteryPayConf extends PaymentConf {

    private final int coin;
    private final int count;

    public HeroLotteryPayConf(Row row, int index) {
        super(row, index);
        this.coin = row.getInt("coin");
        this.count = row.getInt("daily_count");
    }

    public int getCoin() {
        return coin;
    }

    public int getCount() {
        return count;
    }
}
