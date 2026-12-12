package com.camelgames.doomsdayserver.configs;

public class AOZCoinPaymentConf extends PaymentConf {
    int coin;
    String icon;
    int visibleMojo;

    public AOZCoinPaymentConf() {

    }

    public AOZCoinPaymentConf(Row row, int index) {
        super(row, index);
        this.coin = row.getCellByName("coin").getInt();
        this.icon = row.getCellByName("icon").getString();
        this.visibleMojo = row.getCellByName("visible").getInt(0);
    }

    public int getCoin() {
        return coin;
    }

    public String getIcon() {
        return icon;
    }

    public int getVisibleMojo() {
        return visibleMojo;
    }
}
