package com.camelgames.doomsdayserver.configs;

public class MojoPaymentConf extends PaymentConf {
    int mojo;
    int firstTimeMojo;
    String icon;
    int visibleMojo;
    int dailyCount;

    public MojoPaymentConf() {

    }

    public MojoPaymentConf(Row row, int index) {
        super(row, index);
        this.mojo = row.getCellByName("mojo").getInt();
        this.firstTimeMojo = row.getCellByName("firstTimeMojo").getInt();
        this.icon = row.getCellByName("icon").getString();
        this.visibleMojo = row.getCellByName("visible").getInt(0);
        this.dailyCount = row.getCellByName("daily_cout").getInt(0);
    }

    public int getMojo() {
        return mojo;
    }

    public int getFirstTimeMojo() {
        return firstTimeMojo;
    }

    public String getIcon() {
        return icon;
    }

    public int getVisibleMojo() {
        return visibleMojo;
    }

    public int getDailyCount() {
        return dailyCount;
    }

}
