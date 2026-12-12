package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewLWMailPvp extends MessageBase {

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
    public long playBackId;
    @MessageField(name = "sid")
    public int serverId;
    @MessageField(name = "v11")
    public int locX;
    @MessageField(name = "v12")
    public int locY;
    @MessageField(name = "v13")
    public long locUser;
    @MessageField(name = "v14")
    public int locGid;
    @MessageField(name = "v15")
    public int locLevel;
    @MessageField(name = "v16")
    public Long locAllianceId;
    @MessageField(name = "v17")
    public String locAllianceFlag;
    @MessageField(name = "v18")
    public String locAllianceShortName;
    @MessageField(name = "v19")
    public String locAllianceFullName;
    @MessageField(name = "v20")
    public int curHp;
    @MessageField(name = "v21")
    public int maxHp;
    @MessageField(name = "v22")
    public int burnTime;
    @MessageField(name = "v23")
    public boolean win;
    @MessageField(name = "v24")
    public String totalRes;
    @MessageField(name = "v25")
    public String attackers;
    @MessageField(name = "v26")
    public String defenders;
    @MessageField(name = "v27")
    public boolean quickFight;
    @MessageField(name = "v28")
    public boolean guardianShow;
    @MessageField(name = "v29")
    public int guardianXp;
    @MessageField(name = "v30")
    public int guardianType;
    @MessageField(name = "v31")
    public boolean sos;
    @MessageField(name = "v32")
    public int petXp = -1;
    @MessageField(name = "v33")
    public String locPvpUser;
    @MessageField(name = "v34")
    public long legendReportId;
    @MessageField(name = "v35")
    public int legendServer;
    @MessageField(name = "v36")
    public long legendWarId;
    @MessageField(name = "v37")
    public int legendBattleServer;
    @MessageField(name = "v38")
    public boolean legendTip;
    @MessageField(name = "v39")
    public int massacreCount;
    @MessageField(name = "v40")
    public String petXps;
    
    @MessageField(name = "v41")
    public long valleyWarId;
    @MessageField(name = "v42")
    public String valleyWarName;
    
    @MessageField(name = "v43")
    public long tkWarId;
    @MessageField(name = "v44")
    public String tkWarName;
    @MessageField(name = "r_w_id")
    public long royalWarId;
    @MessageField(name = "item_gid")
    public int itemGid;
    
    @MessageField(name = "s_w_id")
    public long survivalWarId;
    
    @MessageField(name = "s_n_id")
    public long survivalNodeId;
    
    @MessageField(name = "h_w_wts_u")
    public List<Long> heroWoundToSurvivedUsers;
    

}
