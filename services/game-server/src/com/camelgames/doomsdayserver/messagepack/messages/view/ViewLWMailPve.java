package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewLWMailPve extends MessageBase {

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
    public int locLevel;
    @MessageField(name = "v22")
    public int nodeLoss;
    @MessageField(name = "v23")
    public int nodeLeftSolider;
    @MessageField(name = "v24")
    public String extRewards;
    @MessageField(name = "v25")
    public String firstKillRewards;
    @MessageField(name = "v30")
    public boolean visitSuccess;
    @MessageField(name = "v31")
    public int monsterLevel;
    @MessageField(name = "v32")
    public String attackerTechData;
    @MessageField(name = "v33")
    public int xp;
    @MessageField(name = "v34")
    public int petXp;
    @MessageField(name = "v35")
    public int pveChapterGid;
    @MessageField(name = "v36")
    public long legendReportId;
    @MessageField(name = "v37")
    public int legendServer;
    @MessageField(name = "v38")
    public long legendWarId;
    @MessageField(name = "v39")
    public int legendBattleServer;
    @MessageField(name = "v40")
    public String petXps;

    @MessageField(name = "v50")
    public int magicCrystalCur;
    @MessageField(name = "v51")
    public int magicCrystalMax;

}
