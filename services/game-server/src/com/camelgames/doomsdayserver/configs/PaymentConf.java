package com.camelgames.doomsdayserver.configs;

import org.apache.commons.lang.StringUtils;

public class PaymentConf {
    protected int gid;
    protected String paymentChannel;
    protected String productId;
    protected float price;
    protected float rmbPrice;
    protected int type;
    protected int showTab = 1;
    protected int heroImageGid;
    protected int payType = 0; // 0:可以使用aoz币和现金购买 1：只能使用aoz币购买

    public int getGid() {
        return gid;
    }

    public String getPaymentChannel() {
        return paymentChannel;
    }

    public String getProductId() {
        return productId;
    }

    public float getPrice() {
        return price;
    }

    public static String getConfKey(int gid, String paymentChannel) {
        return gid + paymentChannel;
    }

    public PaymentConf() {

    }

    public String getConfKey() {
        return getConfKey(gid, paymentChannel);
    }

    public PaymentConf(Row row, int index) {
        String[] channels = row.getCellByName("channel").getString().split(",");
        String[] productIds = row.getCellByName("productId").getString().split(",");
        this.gid = row.getCellByName("gid").getInt();

        this.paymentChannel = channels[index];
        if (StringUtils.equals(this.paymentChannel, "google")) {
            this.paymentChannel = "camel_google";
        }
        this.productId = productIds[index];
        this.price = row.getCellByName("price").getFloat();
        this.rmbPrice = row.getCellByName("rmb_price").getFloat(0);
        this.type = row.getCellByName("type").getInt(0);
        this.showTab = row.getCellByName("show_tab").getInt(1);
        this.heroImageGid = row.getCellByName("heroImageGid").getInt(0);
        this.payType = row.getCellByName("pay_type").getInt(0);
    }

    public float getRmbPrice() {
        return rmbPrice;
    }

    public int getType() {
        return type;
    }

    public int getShowTab() {
        return showTab;
    }
    
    public int getHeroImageGid() {
        return heroImageGid;
    }

    public int getPayType() {
        return payType;
    }
}
