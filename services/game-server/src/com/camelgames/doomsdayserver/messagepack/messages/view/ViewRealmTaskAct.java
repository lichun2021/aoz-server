package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewRealmTaskAct extends MessageBase {

    @MessageField(name = "dbid")
    public Long dbid;

    @MessageField(name = "id")
    public Integer id;

    @MessageField(name = "img")
    public String img;

    @MessageField(name = "t")
    public String title;

    @MessageField(name = "c_v")
    public Integer curValue;

    @MessageField(name = "t_c")
    public Integer tarGid;

    @MessageField(name = "t_l")
    public Integer tarLvl;

    @MessageField(name = "t_v")
    public Integer tarValue;

    @MessageField(name = "r")
    public List<Reward> rewards = Lists.newArrayList();

    @MessageField(name = "rwd")
    public Integer rewarded;

    @MessageField(name = "t_t")
    public Integer type;

    @MessageField(name = "jump", comments = "跳转的id，有可能为空")
    public Integer jump;

}
