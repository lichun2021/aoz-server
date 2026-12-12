package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewEWPrepareUserTask extends MessageBase {

    @MessageField(name = "t_id")
    public int taskId;

    @MessageField(name = "g_i")
    public int groupId;

    @MessageField(name = "t_d")
    public String taskDesc;

    @MessageField(name = "t_t")
    public int taskType;

    @MessageField(name = "r")
    public Integer requirement;

    @MessageField(name = "p_l")
    public Integer paymentLevel;

    @MessageField(name = "s_r")
    public List<Reward> showReward;

    @MessageField(name = "j_id")
    public Integer jumpId;

    @MessageField(name = "ic")
    public String icon;

    @MessageField(name = "s")
    public int status;

    @MessageField(name = "c")
    public Integer count;

    @MessageField(name = "p_gid")
    public Integer paymentGid;
}
