package com.camelgames.doomsdayserver.payment.bean;

import java.security.PrivateKey;

public class IosVerifyConfig {
    private int id;
    //1:国际ios,2:cn ios
    private int iosType;
    private String kid;
    private String bundleId;
    private String issuerId;
    private String keyFile;
    private PrivateKey privateKey;


    public void setId(int id) {
        this.id = id;
    }

    public String getKid() {
        return kid;
    }

    public void setKid(String kid) {
        this.kid = kid;
    }

    public String getBundleId() {
        return bundleId;
    }

    public void setBundleId(String bundleId) {
        this.bundleId = bundleId;
    }

    public String getIssuerId() {
        return issuerId;
    }

    public void setIssuerId(String issuerId) {
        this.issuerId = issuerId;
    }

    public String getKeyFile() {
        return keyFile;
    }

    public void setKeyFile(String keyFile) {
        this.keyFile = keyFile;
    }

    public PrivateKey getPrivateKey() {
        return privateKey;
    }

    public void setPrivateKey(PrivateKey privateKey) {
        this.privateKey = privateKey;
    }

    public int getIosType() {
        return iosType;
    }

    public void setIosType(int iosType) {
        this.iosType = iosType;
    }


    public boolean isEqual(IosVerifyConfig config) {
        return this.kid.equals(config.getKid()) && this.bundleId.equals(config.getBundleId()) //
                && this.issuerId.equals(config.getIssuerId()) && this.keyFile.equals(config.getKeyFile())
                && this.iosType == config.getIosType();
    }
}
