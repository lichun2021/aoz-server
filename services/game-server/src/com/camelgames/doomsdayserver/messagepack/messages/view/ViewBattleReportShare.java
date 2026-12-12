package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewBattleReportShare extends MessageBase {
    @MessageField(name = "mid")
    public Long shareMailId;
    @MessageField(name = "t")
    public Integer shareType;
    @MessageField(name = "asn")
    public String otherAllianceShortName;
    @MessageField(name = "abg")
    public Integer otherBuildingGid;
    @MessageField(name = "un")
    public String otherUserName;
    @MessageField(name = "c_m")
    public Boolean crossMine; //是否是铀矿争夺战斗，只有在crossMine不为空并且crossMine=true的时候才是铀矿争夺的战斗
    @MessageField(name = "w")
    public Boolean win;
    @MessageField(name = "valley_wid")
    public Integer valleyNodeId;
    @MessageField(name = "tk_wid")
    public Integer tkNodeId;
    @MessageField(name = "royal_item_gid")
    public Integer royalItemGid;
    @MessageField(name = "sw_node_Id")
    public Integer swNodeId;
}
