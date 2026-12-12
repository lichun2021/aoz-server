package com.camelgames.doomsdayserver.messagepack.messages.view.monopoly;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewMonopolyStage extends MessageBase {
    @MessageField(name = "p")
    public int point;
    @MessageField(name = "s")
    public int status;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "i_n")
    public Boolean isNew;

}
