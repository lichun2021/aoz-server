package com.camelgames.doomsdayserver.survivalwar.replay;

import com.alibaba.fastjson.annotation.JSONField;

import java.io.Serializable;

public class SurvivalWarReplayOccupyNode implements Serializable {
    private static final long serialVersionUID = 1L;

    @JSONField(name = "oa")
    public long occupyAlli;
    @JSONField(name = "ot")
    public long occupyTime;
    @JSONField(name = "nid")
    public long nodeId;

}
