package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewHeroOfficer extends MessageBase {
    @MessageField(name = "gov")
    public List<Integer> governor;

    @MessageField(name = "strategy")
    public List<Integer> strategy;

    @MessageField(name = "fight")
    public List<Integer> fight;
    
    @MessageField(name = "training")
    public List<Integer> training;
}
