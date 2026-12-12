package com.camelgames.doomsdayserver.bean.activity.cycle;

public class SubActivityOrder {
    private int id;
    // 为true时，从配里读取顺序倒序排序，为0时随机补充
    private boolean isOrder;
    private int days;

    public SubActivityOrder(int id, int day, boolean isOrder) {
        this.id = id;
        this.isOrder = isOrder;
        this.days = day;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public boolean isOrder() {
        return isOrder;
    }

    public void setOrder(boolean isOrder) {
        this.isOrder = isOrder;
    }

    public int getDays() {
        return days;
    }

    public void setDays(int days) {
        this.days = days;
    }

    public int getTime() {
        return this.days * 3600 * 24;
    }

}
