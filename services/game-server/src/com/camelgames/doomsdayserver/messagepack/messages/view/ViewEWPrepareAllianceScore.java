package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewEWPrepareAllianceScore extends MessageBase {

    @MessageField(name = "p_l")
    public int prepareLevel;

    @MessageField(name = "ic")
    public String icon;

    @MessageField(name = "p_s_r")
    public int prepareScoreRequire;

    @MessageField(name = "p_b")
    public List<Integer> prepareBuff;

    @MessageField(name = "p_s")
    public List<Integer> prepareSkill;
}
