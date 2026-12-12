package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewLWMailSpyActive extends MessageBase {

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
    public int level;
    @MessageField(name = "v11")
    public int result;
    @MessageField(name = "v12")
    public long targetId;
    @MessageField(name = "v13")
    public long nodeId;
    @MessageField(name = "v14")
    public int nodeGid;
    @MessageField(name = "v15")
    public int nodeLevel;
    @MessageField(name = "v16")
    public String totalRes;
    @MessageField(name = "v17")
    public String unchargeRes;
    @MessageField(name = "v18")
    public int wallMax;
    @MessageField(name = "v19")
    public int wallCur;
    @MessageField(name = "v20")
    public String solider;
    @MessageField(name = "v21")
    public String puppet;
    @MessageField(name = "v22")
    public String academyTech;
    @MessageField(name = "v23")
    public String userTech;
    @MessageField(name = "v24")
    public String userEquip;
    @MessageField(name = "v25")
    public String reinforceUser;
    @MessageField(name = "v26")
    public String pet;
    @MessageField(name = "v27")
    public String petSkills;
    @MessageField(name = "v28")
    public String badgeBuffs;
    @MessageField(name = "v29")
    public String petName = "";
    @MessageField(name = "v30")
    public String targetInfo;
    @MessageField(name = "v31")
    public long legendReportId;
    @MessageField(name = "v32")
    public int legendServer;
    @MessageField(name = "v33")
    public long legendWarId;
    @MessageField(name = "v34")
    public int legendBattleServer;
    @MessageField(name = "sid")
    public int serverId;
    @MessageField(name = "v35")
    public int nodex;
    @MessageField(name = "v36")
    public int nodey;
    @MessageField(name = "v37")
    public String magics;
    @MessageField(name = "v38")
    public String artifacts;
    @MessageField(name = "v39")
    public String excellentEquips;
    @MessageField(name = "v40")
    public String statues;
    @MessageField(name = "v41")
    public String pet2;
    @MessageField(name = "v42")
    public String petSkills2;
    @MessageField(name = "v43")
    public String petName2 = "";
    
    @MessageField(name = "heros")
    public String heros;//玩家的英雄
    @MessageField(name = "equips")
    public String equips;//玩家的装备（带外设的）
    @MessageField(name = "titans")
    public String titans;//泰坦
    @MessageField(name = "matrix")
    public String matrix;
    @MessageField(name = "fighters")
    public String fighters;

}
