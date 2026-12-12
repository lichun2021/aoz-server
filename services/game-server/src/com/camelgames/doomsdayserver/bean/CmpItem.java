package com.camelgames.doomsdayserver.bean;

/**
 * 用来给不方便修改的bean做一些简单的排序
 */
public class CmpItem {
    private long v0;
    private long v1;
    private long v2;
    private long v3;
    private long v4;

    public CmpItem() {

    }

    public CmpItem(long v0, long v1, long v2, long v3, long v4) {
        this.v0 = v0;
        this.v1 = v1;
        this.v2 = v2;
        this.v3 = v3;
        this.v4 = v4;
    }

    public long getV0() {
        return v0;
    }

    public void setV0(long v0) {
        this.v0 = v0;
    }

    public long getV1() {
        return v1;
    }

    public void setV1(long v1) {
        this.v1 = v1;
    }

    public long getV2() {
        return v2;
    }

    public void setV2(long v2) {
        this.v2 = v2;
    }

    public long getV3() {
        return v3;
    }

    public void setV3(long v3) {
        this.v3 = v3;
    }

    public long getV4() {
        return v4;
    }

    public void setV4(long v4) {
        this.v4 = v4;
    }
}
