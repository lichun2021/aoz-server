package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import org.msgpack.annotation.Message;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

@Message
public class TimeLimitTaskConf extends MessageBase {

    @MessageField(name = "r_t")
    public int requireType;

    @MessageField(name = "t_i")
    public int taskId;

    @MessageField(name = "t_r")
    public List<Reward> taskRewards = new ArrayList<Reward>();

    @MessageField(name = "t_x")
    public String text = "";

    @MessageField(name = "t_g")
    public int targetGid;

    @MessageField(name = "t_l")
    public int targetLevel;

    @MessageField(name = "t_t")
    public int taskType;
}
