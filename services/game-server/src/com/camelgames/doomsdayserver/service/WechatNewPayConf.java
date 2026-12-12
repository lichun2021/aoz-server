package com.camelgames.doomsdayserver.service;

import java.io.InputStream;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.github.wxpay.sdk.WXPayConfig;

public class WechatNewPayConf implements WXPayConfig {

    @Override
    public String getAppID() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("new").getWxPayAppid();
    }

    @Override
    public InputStream getCertStream() {
        return null;
    }

    @Override
    public int getHttpConnectTimeoutMs() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("new").getHttpConnectTimeoutMs();
    }

    @Override
    public int getHttpReadTimeoutMs() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("new").getHttpReadTimeoutMs();
    }

    @Override
    public String getKey() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("new").getWxPayKey();
    }

    @Override
    public String getMchID() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("new").getWxPayMchId();
    }

}
