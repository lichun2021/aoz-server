package com.camelgames.doomsdayserver.sso.bean;

public class PCBundleUrl {
    private String region;
    private String url;
    private long size;

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public PCBundleUrl(String region, String url, long size) {
        this.region = region;
        this.url = url;
        this.size = size;
    }
}
