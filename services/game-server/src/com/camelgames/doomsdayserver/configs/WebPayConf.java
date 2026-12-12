package com.camelgames.doomsdayserver.configs;

public class WebPayConf extends PaymentConf {
    protected int flame;
    protected int freeflame;
    protected boolean cn;

    public WebPayConf(Row row, boolean cn) {
        gid = row.getCellByName("gId").getInt(0);
        type = row.getCellByName("type").getInt(0);
        flame = row.getCellByName("flame").getInt(0);
        freeflame = row.getCellByName("freeflame").getInt(0);
        price = row.getCellByName("price").getFloat(0);
        rmbPrice = row.getCellByName("rmb_price").getFloat(0);
        this.cn = cn;
        this.paymentChannel = row.getCellByName("channel").getString();
    }

    public int getFlame() {
        return flame;
    }

    public int getFreeflame() {
        return freeflame;
    }

    public boolean isCn() {
        return cn;
    }
}
