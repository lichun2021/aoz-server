package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PageShowShopExMessage extends MessageBase {
    @MessageField(name = "p_s",comments = "页签显示数")
    public Integer pageShow;
    @MessageField(name = "r_s", comments = "奖励列表")
    public List<Reward> rewards;
}
