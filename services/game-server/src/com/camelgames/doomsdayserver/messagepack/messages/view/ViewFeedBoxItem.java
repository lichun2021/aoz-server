package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewFeedBoxItem extends MessageBase {

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "count")
    public int count;

    @MessageField(name = "exp")
    public int exp;

    @MessageField(name = "u_c_1")
    public int useCount1;

    @MessageField(name = "r_r_1")
    public List<Reward> randomRewards1 = Lists.newArrayList();
    
    @MessageField(name = "w_1")
    public List<Integer> weights1 = Lists.newArrayList();
    
    @MessageField(name = "u_c_2")
    public int useCount2;

    @MessageField(name = "r_r_2")
    public List<Reward> randomRewards2 = Lists.newArrayList();
    
    @MessageField(name = "w_2")
    public List<Integer> weights2 = Lists.newArrayList();

}
