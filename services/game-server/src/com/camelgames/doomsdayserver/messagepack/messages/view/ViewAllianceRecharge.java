package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAllianceRecharge extends MessageBase {
    @MessageField(name = "id")
    public Long id;
    
    @MessageField(name = "s")
    public Integer state;
    @MessageField(name = "r_c")
    public Integer rechargeCount;
    @MessageField(name = "n_c")
    public Integer needCount;
    
    @MessageField(name = "r")
    public List<Reward> rewards;
    
}
