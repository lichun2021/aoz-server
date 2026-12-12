package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewWallInfo extends MessageBase {
    @MessageField(name = "hp")
    public Integer hp;
    @MessageField(name = "burn")
    public Boolean burning;
    @MessageField(name = "b_t")
    public Integer burningTimeLeft;
    @MessageField(name = "p_m")
    public List<Integer> puppetMap;
}
