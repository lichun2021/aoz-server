package com.camelgames.doomsdayserver.valleywar.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewAlliTroopInfo extends MessageBase {

    @MessageField(name = "userId")
    public Long userId;

    @MessageField(name = "name")
    public String name;

    @MessageField(name = "icon")
    public Long icon;

    @MessageField(name = "cus_icon")
    public Long customIcon;

    @MessageField(name = "i_box")
    public int iconBox;

    @MessageField(name = "joinTime")
    public Long joinTime = Time.nowLong();

    @MessageField(name = "c_soldiers", comments = "当前士兵")
    public List<Integer> curSoldiers;

    @MessageField(name = "k_soldiers", comments = "击杀士兵")
    public List<Integer> killSoldiers;

    @MessageField(name = "a_soldiers", comments = "所有士兵")
    public List<Integer> allSoldiers;

    @MessageField(name = "power", comments = "战力")
    public int power;

}
