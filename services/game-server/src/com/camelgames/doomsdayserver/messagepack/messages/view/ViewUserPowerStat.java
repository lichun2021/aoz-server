package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUserPowerStat extends MessageBase {

    @MessageField(name = "lp")
    public Integer lord;
    @MessageField(name = "tp")
    public Integer troop;
    @MessageField(name = "bp")
    public Integer building;
    @MessageField(name = "atp")
    public Integer academyTech;
    @MessageField(name = "dp")
    public Integer defence;
    @MessageField(name = "ep")
    public Integer equip;
    @MessageField(name = "pet")
    public Integer pet;
    @MessageField(name = "h")
    public Integer hero;
    @MessageField(name = "arm")
    public Integer armament;

    @MessageField(name = "z_g_p", comments = "生化基因带来的战斗力数值")
    public Integer zombieGenePower;
    
    @MessageField(name = "badge")
    public Integer badge;
    @MessageField(name = "deco")
    public Integer decorate;
    @MessageField(name = "fi")
    public Integer fighter;


}
