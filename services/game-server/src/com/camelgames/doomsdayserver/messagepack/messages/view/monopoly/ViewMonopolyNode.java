package com.camelgames.doomsdayserver.messagepack.messages.view.monopoly;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewMonopolyNode extends MessageBase {
    @MessageField(name = "id")
    public int id;
    @MessageField(name = "t")
    public int type;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "task")
    public ViewMonopolyTask task;
}
