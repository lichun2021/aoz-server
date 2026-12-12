package com.camelgames.doomsdayserver.configs;

public class STWarHospitalPayConf extends PaymentConf {
    private int coin; // 代币数量
    private String icon;
    private int visible;
    private int dailyCount;

    public STWarHospitalPayConf() {

    }

    public STWarHospitalPayConf(Row row, int index) {
        super(row, index);
        coin = row.getInt("num");
        icon = row.getString("icon");
        visible = row.getInt("visible");
        dailyCount = row.getInt("daily_cout");
    }

    public int getCoin() {
        return coin;
    }

    public String getIcon() {
        return icon;
    }

    public int getVisible() {
        return visible;
    }

    public int getDailyCount() {
        return dailyCount;
    }
}
