package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.github.wxpay.sdk.WXPayConfig;

import java.io.InputStream;

public class WechatYuyiPayConf implements WXPayConfig {
    @Override
    public String getAppID() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("yuyi").getWxPayAppid();
    }

    @Override
    public InputStream getCertStream() {
        return null;
    }

    @Override
    public int getHttpConnectTimeoutMs() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("yuyi").getHttpConnectTimeoutMs();
    }

    @Override
    public int getHttpReadTimeoutMs() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("yuyi").getHttpReadTimeoutMs();
    }

    @Override
    public String getKey() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("yuyi").getWxPayKey();
    }

    @Override
    public String getMchID() {
        return ConfigManager.getInstance().getCnWxPayConfMap().get("yuyi").getWxPayMchId();
    }
}
