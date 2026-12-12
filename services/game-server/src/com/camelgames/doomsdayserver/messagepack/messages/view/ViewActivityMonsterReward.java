package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewActivityMonsterReward extends MessageBase {
    @MessageField(name = "k_rs")
    public List<List<Reward>> killedRewards;

    @MessageField(name = "lv_rs")
    public List<ViewActivityMonsterLevelReward> levelRewards;
}
