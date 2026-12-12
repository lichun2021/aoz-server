package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ExchangeActivityDataMessage extends MessageBase {
    @MessageField(name = "id")
    public int id; // 兑换id
    @MessageField(name = "p")
    public Reward product; // 兑换目标item
    @MessageField(name = "rwd")
    public List<Reward> rewards = Lists.newArrayList(); // 需要材料
    @MessageField(name = "lm")
    public int limit; // 限制兑换数量
    @MessageField(name = "c")
    public int count; // 已经兑换
}
