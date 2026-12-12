package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class LotteryActivityDataMessage extends MessageBase {
    @MessageField(name = "id")
    public int id; // 抽奖id
    @MessageField(name = "item")
    public List<Reward> items = Lists.newArrayList();
    @MessageField(name = "rwd")
    public List<Reward> rewards = Lists.newArrayList(); // 获得资源gid
    @MessageField(name = "w", comments="奖品的权重")
    public List<int[]> weights = Lists.newArrayList();
}
