package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewNpcTroop extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "name")
    public String name;
    @MessageField(name = "icon")
    public int icon;
    @MessageField(name = "eff")
    public List<Integer> effect;
    @MessageField(name = "t_g")
    public List<Integer> titanGid;
    @MessageField(name = "w_g")
    public Integer warplaneGid;
    @MessageField(name = "slds")
    public List<Integer> soldiers;
}
