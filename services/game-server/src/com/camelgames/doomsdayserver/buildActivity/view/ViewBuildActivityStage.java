package com.camelgames.doomsdayserver.buildActivity.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewBuildActivityStage extends MessageBase {
    @MessageField(name = "scr")
    public int score;
    @MessageField(name = "st")
    public int status;
    @MessageField(name = "r")
    public List<Reward> rewards;
}
