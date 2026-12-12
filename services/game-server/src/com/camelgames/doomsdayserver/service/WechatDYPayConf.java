package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.github.wxpay.sdk.WXPayConfig;

import java.io.InputStream;

public class WechatDYPayConf implements WXPayConfig {
    @Override
    public String getAppID() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("douyin").getWxPayAppid();
    }

    @Override
    public InputStream getCertStream() {
        return null;
    }

    @Override
    public int getHttpConnectTimeoutMs() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("douyin").getHttpConnectTimeoutMs();
    }

    @Override
    public int getHttpReadTimeoutMs() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("douyin").getHttpReadTimeoutMs();
    }

    @Override
    public String getKey() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("douyin").getWxPayKey();
    }

    @Override
    public String getMchID() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("douyin").getWxPayMchId();
    }
}
