package com.camelgames.doomsdayserver.survivalwar.replay;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

public class SurvivalWarReplayBattleNode implements Serializable {
    private static final long serialVersionUID = 1L;
    @JSONField(name = "nid")
    public long nodeId;
    @JSONField(name = "st")
    public long battleStartTime;
    @JSONField(name = "et")
    public long battleEndTime;
    @JSONField(name = "a")
    public long atkAlli;
    @JSONField(name = "d")
    public long defAlli;
}
