package com.camelgames.doomsdayserver.survivalwar.replay;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

public class SurvivalWarReplayTroop implements Serializable {
    private static final long serialVersionUID = 1L;

    @JSONField(name = "uuid")
    public String replayUUID;

    @JSONField(name = "rt")
    public long replayTime;

    @JSONField(name = "uid")
    public long userId;
    @JSONField(name = "fn")
    public long from;
    @JSONField(name = "tn")
    public long to;
    @JSONField(name = "tl")
    public int timeLeft;

    @JSONField(name = "tt")
    public int totalTime;

    @JSONField(name = "w")
    public boolean withdraw;

    public long getReplayTime() {
        return replayTime;
    }

    public void setReplayTime(long replayTime) {
        this.replayTime = replayTime;
    }
}
