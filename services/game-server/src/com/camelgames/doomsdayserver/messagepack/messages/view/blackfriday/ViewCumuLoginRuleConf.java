package com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewCumuLoginRuleConf extends MessageBase {

    @MessageField(name = "d", comments = "充值后的累登天数")
    public int days;

    @MessageField(name = "r_s", comments = "对应奖励")
    public List<Reward> rewards;

}