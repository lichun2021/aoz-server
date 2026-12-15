package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import org.msgpack.annotation.Message;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

@Message
public class TimeLimitTaskGroupConf extends MessageBase {

    @MessageField(name = "g_r")
    public List<Reward> groupRewards = new ArrayList<Reward>();

    @MessageField(name = "t")
    public int time;

    @MessageField(name = "e_t")
    public int emphasizeTime;

    @MessageField(name = "t_t")
    public int taskType;
}
