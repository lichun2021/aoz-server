package com.camelgames.doomsdayserver.payment.bean;

import com.camelgames.messages.view.ViewReceiptResult;

public class ReceiptResult {
    private String sourceOrderId;
    private String gameOrderId = null;
    private String itemId;
    private int status = 0;// 0:失败，1:成功, 2:订单已存在重复

    private String userIdSha256;
    private Long purchaseTime;

    private String uuid;
    private String appAccountToken;
    private Boolean alreadyConsume;

    public String getSourceOrderId() {
        return sourceOrderId;
    }

    public void setSourceOrderId(String sourceOrderId) {
        this.sourceOrderId = sourceOrderId;
    }

    public String getGameOrderId() {
        return gameOrderId;
    }

    public void setGameOrderId(String gameOrderId) {
        this.gameOrderId = gameOrderId;
    }

    public String getItemId() {
        return itemId;
    }

    public void setItemId(String itemId) {
        this.itemId = itemId;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getUserIdSha256() {
        return userIdSha256;
    }

    public void setUserIdSha256(String userIdSha256) {
        this.userIdSha256 = userIdSha256;
    }

    public Long getPurchaseTime() {
        return purchaseTime;
    }

    public void setPurchaseTime(Long purchaseTime) {
        this.purchaseTime = purchaseTime;
    }

    public String getUuid() {
        return uuid;
    }

    public void setUuid(String uuid) {
        this.uuid = uuid;
    }

    public void setAppAccountToken(String appAccountToken) {
        this.appAccountToken = appAccountToken;
    }

    public Boolean getAlreadyConsume() {
        return alreadyConsume;
    }

    public void setAlreadyConsume(Boolean alreadyConsume) {
        this.alreadyConsume = alreadyConsume;
    }

    public ViewReceiptResult toView() {
        ViewReceiptResult view = new ViewReceiptResult();
        view.gameOrderId = gameOrderId;
        view.sourceOrderId = sourceOrderId;
        view.itemId = itemId;
        view.status = status;
        view.userIdSha256 = userIdSha256;
        view.purchaseTime = purchaseTime;
        view.uuid = uuid;
        view.appAccountToken = appAccountToken;
        view.alreadyConsume = alreadyConsume;
        return view;
    }
}
