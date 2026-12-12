package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewReviewPop extends MessageBase {
    @MessageField(name = "gid")
    public Integer gid;

    @MessageField(name = "desc")
    public String desc;

    @MessageField(name = "tres")
    public List<Integer> totalRes; // AttckVictory

    @MessageField(name = "sres")
    public List<Integer> selfRes; // AttckVictory

    @MessageField(name = "atks")
    public List<ViewMailBattleUser> attackers; // DefenceVictory

    @MessageField(name = "defs")
    public List<ViewMailBattleUser> defenders; // DefenceVictory

    @MessageField(name = "rewards")
    public List<Reward> rewards = Lists.newArrayList(); // FirstKillMonster,CityLevelUp
}
