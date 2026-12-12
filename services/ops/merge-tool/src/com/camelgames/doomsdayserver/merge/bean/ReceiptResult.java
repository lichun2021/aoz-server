package com.camelgames.doomsdayserver.merge.bean;

import com.camelgames.messages.view.ViewReceiptResult;

public class ReceiptResult {
    private String sourceOrderId;
    private String gameOrderId = null;
    private String itemId;
    private int status = 0;// 0:失败，1:成功, 2:订单已存在重复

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

    public ViewReceiptResult toView() {
        ViewReceiptResult view = new ViewReceiptResult();
        view.gameOrderId = gameOrderId;
        view.sourceOrderId = sourceOrderId;
        view.itemId = itemId;
        view.status = status;
        return view;
    }
}
