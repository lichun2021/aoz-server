package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewZombiePetExploreReward extends MessageBase implements ArrayView {

    @MessageField(name = "gid")
    public Integer gid;
    
    @MessageField(name = "id")
    public Long id;
    
    @MessageField(name = "qu")
    public Integer quality;//对应奖励品质
    
    @MessageField(name = "rewards")
    public List<Reward> rewards;//奖励
    
    @MessageField(name = "time")
    public Integer time;


    @Override
    public Object getUniqueKey() {
        return id;
    }

}
