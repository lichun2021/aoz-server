package com.camelgames.doomsdayserver.messagepack.messages.view.monopoly;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewMonopolyTask extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "t")
    public int type;
    @MessageField(name = "tar")
    public int target;
    @MessageField(name = "c")
    public int count;
    @MessageField(name = "s")
    public int status;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "j")
    public int jump;
    @MessageField(name = "d")
    public String detail;
}
