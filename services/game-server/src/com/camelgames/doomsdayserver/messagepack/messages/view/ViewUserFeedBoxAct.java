package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUserFeedBoxAct extends MessageBase {
    @MessageField(name = "lvl")
    public int level;

    @MessageField(name = "xp")
    public int xp;

    @MessageField(name = "mojo_lvl")
    public int unlockMojoLevel;
    
    @MessageField(name = "c_r_l")
    public List<Integer> canRewardLevel;
    
    @MessageField(name = "c_r_ul_l")
    public List<Integer> canRewardUnlockedLevel;
}
