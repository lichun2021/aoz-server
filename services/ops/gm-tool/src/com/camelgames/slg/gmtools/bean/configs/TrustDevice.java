package com.camelgames.slg.gmtools.bean.configs;

public class TrustDevice {
    String deviceId;
    String md5;
    String authorizeOperator;
    String deviceOwner;

    public String getDeviceId() {
        return deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getMd5() {
        return md5;
    }

    public void setMd5(String md5) {
        this.md5 = md5;
    }

    public String getAuthorizeOperator() {
        return authorizeOperator;
    }

    public void setAuthorizeOperator(String authorizeOperator) {
        this.authorizeOperator = authorizeOperator;
    }

    public String getDeviceOwner() {
        return deviceOwner;
    }

    public void setDeviceOwner(String deviceOwner) {
        this.deviceOwner = deviceOwner;
    }

}
