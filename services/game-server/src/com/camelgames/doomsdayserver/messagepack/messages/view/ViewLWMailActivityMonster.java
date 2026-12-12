package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewLWMailActivityMonster extends MessageBase {

    @MessageField(name = "v1")
    public long id;
    @MessageField(name = "v2")
    public long userId;
    @MessageField(name = "v3")
    public long sender;
    @MessageField(name = "v4")
    public long receiver;
    @MessageField(name = "v5")
    public int mailType;
    @MessageField(name = "v6")
    public int sendTime = Time.nowInt();
    @MessageField(name = "v7")
    public long titleId;
    @MessageField(name = "v8")
    public long contentId;
    @MessageField(name = "v9")
    public String reward;
    @MessageField(name = "v10")
    public boolean win;
    @MessageField(name = "v11")
    public long playBackId;
    @MessageField(name = "v12")
    public int deathSolider;
    @MessageField(name = "v13")
    public int woundedSolider;
    @MessageField(name = "v14")
    public int killSolider;
    @MessageField(name = "v15")
    public int survivalSolider;
    @MessageField(name = "v16")
    public int totalPower;
    @MessageField(name = "v17")
    public int losePower;
    @MessageField(name = "v18")
    public int locGid;
    @MessageField(name = "sid")
    public int serverId;
    @MessageField(name = "v19")
    public int locX;
    @MessageField(name = "v20")
    public int locY;
    @MessageField(name = "v21")
    public int monsterLevel;
    @MessageField(name = "v22")
    public long bossLeftHp;
    @MessageField(name = "v23")
    public long bossTotalHp;
    @MessageField(name = "v24")
    public long dps;
    @MessageField(name = "v25")
    public long damagePersent;
    @MessageField(name = "26")
    public long legendReportId;
    @MessageField(name = "v27")
    public int legendServer;
    @MessageField(name = "v28")
    public long legendWarId;
    @MessageField(name = "v29")
    public int legendBattleServer;
    @MessageField(name = "v30")
    public int springBossPoint;
    @MessageField(name = "v31")
    public long worldBossPoint;
    @MessageField(name = "v32")
    public long wildBeastPoint = -1;
    @MessageField(name = "v33")
    public long wildBeastPointKill = -1;
}
