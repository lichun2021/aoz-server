package com.camelgames.doomsdayserver.bean.mail;

import java.io.Serializable;

import com.alibaba.fastjson.annotation.JSONField;

public class AlliVsSimple implements Serializable {

    private static final long serialVersionUID = -6046335111944522785L;

    @JSONField(name = "i")
    private long id = -1L;

    @JSONField(name = "f")
    private String fullName = "";

    @JSONField(name = "s")
    private String shortName = "";

    @JSONField(name = "l")
    private String flag = "";

    @JSONField(name = "sid")
    private int serverId = -1;

    @JSONField(name = "e")
    private boolean eliminate;

    public long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getShortName() {
        return shortName;
    }

    public String getFlag() {
        return flag;
    }

    public int getServerId() {
        return serverId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public boolean isEliminate() {
        return eliminate;
    }

    public void setEliminate(boolean eliminate) {
        this.eliminate = eliminate;
    }

}
