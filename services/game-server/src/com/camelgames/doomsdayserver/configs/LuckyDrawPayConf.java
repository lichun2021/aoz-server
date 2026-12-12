package com.camelgames.doomsdayserver.configs;

public class LuckyDrawPayConf extends PaymentConf{
    private int num; // 代币数量
    private String icon;
    private int visible;
    private int count;
    private int discount;

    public LuckyDrawPayConf() {}

    public LuckyDrawPayConf(Row row, int index) {
        super(row, index);
        num = row.getInt("num");
        icon = row.getString("icon");
        visible = row.getInt("visible");
        count = row.getInt("count");
        discount = row.getInt("discount");
    }

    public int getNum() {
        return num;
    }

    public String getIcon() {
        return icon;
    }

    public int getVisible() {
        return visible;
    }

    public int getCount() {
        return count;
    }

    public int getDiscount() {
        return discount;
    }
}
