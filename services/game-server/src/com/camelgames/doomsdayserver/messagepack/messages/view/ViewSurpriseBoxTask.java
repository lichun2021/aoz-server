package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewSurpriseBoxTask extends MessageBase {

    @MessageField(name = "t_id")
    public int taskId;

    @MessageField(name = "t_t")
    public int taskType;

    @MessageField(name = "t_d")
    public String taskDesc;

    @MessageField(name = "r")
    public int requirement;

    @MessageField(name = "s_r")
    public List<Reward> showReward;

    @MessageField(name = "j_id")
    public int jumpId;

    @MessageField(name = "s")
    public int status;

    @MessageField(name = "c")
    public int count;

}
