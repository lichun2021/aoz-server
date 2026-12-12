package com.camelgames.doomsdayserver.messagepack.messages.view.emergency;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;

import java.util.List;

public class ViewEmergencyMonster extends MessageBase {
    @MessageField(name = "u")
    public ViewUserSimple user;
    @MessageField(name = "s")
    public List<Integer> soldiers;
    @MessageField(name = "s_p")
    public long oriSoldierPop;
    @MessageField(name = "e")
    public List<Integer> effects;
    @MessageField(name = "t")
    public List<Integer> titanConfigGid; // titan等级技能组配置id
    @MessageField(name = "w")
    public Integer warplaneConfigGid; // 战机等级技能组配置id
    @MessageField(name = "star")
    public Integer star;
    @MessageField(name = "r_i_c")
    public Integer reduceItemCount;
    @MessageField(name = "s_power")
    public Integer showPower;
}
