package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUserRandomTask extends MessageBase {
   
    @MessageField(name = "tl")
    public int timeLeft;

    @MessageField(name = "rwid")
    public int rewardId;

    @MessageField(name = "rws")
    public int extStatus;

    @MessageField(name = "task")
    public List<ViewUserRandomTaskItem> taskList;
}
