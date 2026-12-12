package com.camelgames.doomsdayserver.service;

public class AOZCoinPayService {
    
    public static final String payAOZCoin = "payflame";
    public static final String payDuplicate = "重复订单转换代币";
    public static final int payDuplicateGid = 9999;
    
    public static int getAOZCoinFromUsd(float usd) {
        return Math.round(usd * 100);
    }
    
    public static boolean isAOZPay(String source) {
        return payAOZCoin.equalsIgnoreCase(source);
    }
}
