package com.camelgames.doomsdayserver.configs;

public class CnWxPayConf {
    private String wxPayAppid;
    private String wxPayMchId;
    private String wxPayKey;
    private String version;
    private int httpConnectTimeoutMs;
    private int httpReadTimeoutMs;


    public void init(Row row) {

        this.wxPayAppid = row.getCellByName("app_id").getString();
        this.wxPayMchId = row.getCellByName("mch_id").getString();
        this.wxPayKey = row.getCellByName("key").getString();
        this.version = row.getCellByName("version").getString();
        this.httpConnectTimeoutMs = row.getCellByName("http_connect_timeout_ms").getInt(3000);
        this.httpReadTimeoutMs = row.getCellByName("http_read_timeout_ms").getInt(3000);
    }

    public String getWxPayAppid() {
        return wxPayAppid;
    }

    public String getWxPayMchId() {
        return wxPayMchId;
    }

    public String getWxPayKey() {
        return wxPayKey;
    }

    public int getHttpConnectTimeoutMs() {
        return httpConnectTimeoutMs;
    }

    public int getHttpReadTimeoutMs() {
        return httpReadTimeoutMs;
    }

    public String getVersion() {
        return version;
    }
}
