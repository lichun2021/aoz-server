package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewCrossUserEffect extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "bb")
    public List<Integer> buffBuildings;
    @MessageField(name = "vc")
    public List<Integer> viceCity;
}
