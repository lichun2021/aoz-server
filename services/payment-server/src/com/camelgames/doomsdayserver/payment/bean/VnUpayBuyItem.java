package com.camelgames.doomsdayserver.payment.bean;

/**
 * @ClassName VnUpayBuyItem
 * @BelongPackage com.camelgames.doomsdayserver.payment.bean
 * @Description: 越南upay支付项内存缓存对象
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/2/25
 * @Version V1.1.0
 */
public class VnUpayBuyItem {

    private String sku;
    private int price;
    private float dollarPrice;

    public VnUpayBuyItem() {
    }

    public VnUpayBuyItem(String sku, int price, float dollarPrice) {
        this.sku = sku;
        this.price = price;
        this.dollarPrice = dollarPrice;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public float getDollarPrice() {
        return dollarPrice;
    }

    public void setDollarPrice(float dollarPrice) {
        this.dollarPrice = dollarPrice;
    }
}
