package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewMailProspelLevelChange extends MessageBase {
    @MessageField(name = "o_lv")
    public int oldLevel;
    @MessageField(name = "n_lv")
    public int newLevel;
    @MessageField(name = "o_effs")
    public List<Integer> oldEffectList;
    @MessageField(name = "new_effs")
    public List<Integer> newEffectList;
}
