package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewAlliMission extends MessageBase {

    @MessageField(name = "gid")
    public int gid;

    @MessageField(name = "c")
    public Long currentNum;

    @MessageField(name = "t1")
    public Long target1;

    @MessageField(name = "s1")
    public Integer status1;

    @MessageField(name = "r1")
    public List<Reward> reward1 = Lists.newArrayList();

    @MessageField(name = "t2")
    public Long target2;

    @MessageField(name = "s2")
    public Integer status2;

    @MessageField(name = "r2")
    public List<Reward> reward2 = Lists.newArrayList();

    @MessageField(name = "t3")
    public Long target3;

    @MessageField(name = "s3")
    public Integer status3;

    @MessageField(name = "r3")
    public List<Reward> reward3 = Lists.newArrayList();

}
