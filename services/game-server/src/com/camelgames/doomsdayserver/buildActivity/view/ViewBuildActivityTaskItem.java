package com.camelgames.doomsdayserver.buildActivity.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewBuildActivityTaskItem extends MessageBase {
    @MessageField(name = "id")
    public Integer id;
    @MessageField(name = "d")
    public String detail;
    @MessageField(name = "c")
    public Integer count;
    @MessageField(name = "t")
    public Integer target;
    @MessageField(name = "j")
    public Integer jump;
    @MessageField(name = "r")
    public List<Reward> rewards;
    @MessageField(name = "s", comments = "0未完成，1待领取，2已领取")
    public Integer status;
}
