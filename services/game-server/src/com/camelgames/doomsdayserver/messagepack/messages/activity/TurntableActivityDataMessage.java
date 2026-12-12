package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TurntableActivityDataMessage extends MessageBase {

    @MessageField(name = "id")
    public long id; // 奖池ID

    @MessageField(name = "need")
    public Reward need;

    @MessageField(name = "rwd")
    public List<Reward> rewards = Lists.newArrayList();

}
