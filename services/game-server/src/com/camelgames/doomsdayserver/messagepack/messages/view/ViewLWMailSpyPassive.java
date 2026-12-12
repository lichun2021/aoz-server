package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewLWMailSpyPassive extends MessageBase {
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
    public long attackerId;
    @MessageField(name = "v11")
    public long allianceId;
    @MessageField(name = "v12")
    public int attackerX;
    @MessageField(name = "v13")
    public int attackerY;
    @MessageField(name = "v14")
    public int atkSpyLvl;
    @MessageField(name = "v15")
    public int spyNode;
    @MessageField(name = "v16")
    public long nodeId;
    @MessageField(name = "v17")
    public String attackerInfo;
    @MessageField(name = "v18")
    public long legendReportId;
    @MessageField(name = "v19")
    public int legendServer;
    @MessageField(name = "v20")
    public long legendWarId;
    @MessageField(name = "v21")
    public int legendBattleServer;
    @MessageField(name = "v22")
    public int nodex;
    @MessageField(name = "v23")
    public int nodey;
}
