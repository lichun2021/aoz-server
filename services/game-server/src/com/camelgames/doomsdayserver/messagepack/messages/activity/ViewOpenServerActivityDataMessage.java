package com.camelgames.doomsdayserver.messagepack.messages.activity;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewOpenServerActivityDataMessage extends MessageBase {

    @MessageField(name = "g")
    public Integer group;

    @MessageField(name = "t1")
    public Integer target1;
    @MessageField(name = "p1")
    public Integer progress1;
    @MessageField(name = "s1")
    public Boolean star1;

    @MessageField(name = "t2")
    public Integer target2;
    @MessageField(name = "p2")
    public Integer progress2;
    @MessageField(name = "s2")
    public Boolean star2;

    @MessageField(name = "t3")
    public Integer target3;
    @MessageField(name = "p3")
    public Integer progress3;
    @MessageField(name = "s3")
    public Boolean star3;

    @MessageField(name = "r1")
    public List<Reward> reward1 = Lists.newArrayList();
    @MessageField(name = "r2")
    public List<Reward> reward2 = Lists.newArrayList();
    @MessageField(name = "r3")
    public List<Reward> reward3 = Lists.newArrayList();

}
