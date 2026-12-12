package com.camelgames.doomsdayserver.messagepack.messages.view.survivalwar;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewSWMapNode extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "lv")
    public int level;
    @MessageField(name = "ib")
    public Boolean inBattle;
    @MessageField(name = "aib")
    public Boolean allianceInBattle;
    @MessageField(name = "bid")
    public Long battleId;
    @MessageField(name = "alli", comments = "占领的联盟id, 未占领是-1")
    public long alliance;
    @MessageField(name = "buff", comments = "gid,lefttime,...")
    public List<Integer> buffs;
    @MessageField(name = "def")
    public Integer defenders;
    @MessageField(name = "h_d")
    public Boolean hasDefend;
    @MessageField(name = "s_t")
    public Integer spyTime;
    @MessageField(name = "a_c")
    public Integer attackMarchingCount;
    @MessageField(name = "d_c")
    public Integer defenceMarchingCount;
}
