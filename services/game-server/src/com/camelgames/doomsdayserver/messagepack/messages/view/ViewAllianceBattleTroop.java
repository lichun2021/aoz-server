package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

public class ViewAllianceBattleTroop extends MessageBase implements ArrayView {
    @MessageField(name = "id")
    public long id;	
    @MessageField(name = "tleft")
    public Integer timeleft;
    @MessageField(name = "t_t")
    public Integer totalTime;
    @MessageField(name = "at")
    public Long arriveTime;
    @MessageField(name = "is_att")
    public boolean isAttacker;
    @MessageField(name = "sta")
    public Integer status;
    @MessageField(name = "from_x")
    public int fromX;
    @MessageField(name = "from_y")
    public int fromY;

    @MessageField(name = "to_x")
    public int toX;
    @MessageField(name = "to_y")
    public int toY;
    @MessageField(name = "from_sw_nid")
    public Long fromSWNodeId;
    @MessageField(name = "to_sw_nid")
    public Long toSWNodeId;
    @MessageField(name = "fnt")
    public Integer fromNodeType;
    @MessageField(name = "tnt")
    public Integer toNodeType;
    @MessageField(name = "tnl")
    public Integer toNodeLevel;
    @MessageField(name = "usr")
    public ViewUserSimple user;
    @MessageField(name = "ta_usr")
    public ViewUserSimple targetUser;
    @MessageField(name = "ta_ali")
    public ViewAlliance targetAlliance;
    @MessageField(name = "slds")
    public List<Integer> soldiers;
    @MessageField(name = "power")
    public Long power;
    @MessageField(name = "mt")
    public MarchType marchType;
    @MessageField(name = "r_tid")
    public long rallyLeaderTroopId;
    @MessageField(name = "m_rtc")
    public int maxRallyTroopCount;
    @MessageField(name = "m_rsc")
    public int maxRallySoldierCount;
    @MessageField(name = "m_dsc")
    public int maxDefenceSoldierCount;
    @Override
    public Object getUniqueKey() {
        return id;
    }
}
