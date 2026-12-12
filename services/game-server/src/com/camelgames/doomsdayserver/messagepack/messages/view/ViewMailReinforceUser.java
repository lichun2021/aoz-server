package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailReinforceUser extends MessageBase {

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "lvl")
    public Integer level;

    @MessageField(name = "nick")
    public String name;

    @MessageField(name = "soliders")
    public List<Integer> soliders;

    @MessageField(name = "soliders_i")
    public List<Integer> soliderIntervals;

    @MessageField(name = "sc")
    public Integer soliderTotalCount;

    @MessageField(name = "sci")
    public Integer soliderTotalCountInterval;

    @MessageField(name = "c_lvl")
    public Integer cityLevel;

    @MessageField(name = "pn")
    public String petName;

    @MessageField(name = "p")
    public List<Integer> pet;

    @MessageField(name = "ps")
    public List<Integer> petSkills;

    @MessageField(name = "bb")
    public List<Integer> badgeBuffs;

}
