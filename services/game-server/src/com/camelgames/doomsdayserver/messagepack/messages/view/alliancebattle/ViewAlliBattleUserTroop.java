package com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleUserTroop extends MessageBase {
    @MessageField(name = "sta")
    public int status;
    @MessageField(name = "tid")
    public long troopId;
    @MessageField(name = "fr_n")
    public long fromNode;
    @MessageField(name = "to_n")
    public long toNode;
    @MessageField(name = "tleft")
    public Integer timeleft;
    @MessageField(name = "t_t")
    public Integer totalTime;
    @MessageField(name = "b_army")
    public List<Integer> battle_army;
    @MessageField(name = "wdr")
    public Boolean withdraw;
    
    @MessageField(name = "ln")
    public long lastNodeId;
    
    @MessageField(name = "buffs")
    public List<Double> buffs;
    
    
    
    
}
