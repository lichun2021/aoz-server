package com.camelgames.doomsdayserver.buildActivity.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewBuildActivityTaskPage extends MessageBase {
    @MessageField(name = "ts")
    public List<ViewBuildActivityTaskItem> tasks;
    @MessageField(name = "p")
    public Integer page;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "s", comments = "0未开启，1开启，1待领取，2已领取")
    public Integer status;
}
