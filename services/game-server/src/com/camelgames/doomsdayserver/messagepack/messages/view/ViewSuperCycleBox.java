package com.camelgames.doomsdayserver.messagepack.messages.view;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityScorePoint;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class ViewSuperCycleBox extends MessageBase {

    @MessageField(name = "c_s")
    public Integer curStage = 1;

    @MessageField(name = "t_s")
    public Integer totalStage = 5;

    @Deprecated
    @MessageField(name = "s", comments = "废弃")
    public Long score;

    @Deprecated
    @MessageField(name = "c_r", comments = "废弃")
    public Long curRank = -1l;

    @Deprecated
    @MessageField(name = "t_r", comments = "废弃")
    public Long totalRank = -1l;

    @MessageField(name = "s1")
    public Integer score1; // 阶段1积分
    @MessageField(name = "r1")
    public List<Reward> reward1 = Lists.newArrayList(); // 阶段1奖励

    @MessageField(name = "s2")
    public Integer score2;
    @MessageField(name = "r2")
    public List<Reward> reward2 = Lists.newArrayList();

    @MessageField(name = "s3")
    public Integer score3;
    @MessageField(name = "r3")
    public List<Reward> reward3 = Lists.newArrayList();

    @MessageField(name = "s4")
    public Integer score4;
    @MessageField(name = "r4")
    public List<Reward> reward4 = Lists.newArrayList();

    @MessageField(name = "s5")
    public Integer score5;
    @MessageField(name = "r5")
    public List<Reward> reward5 = Lists.newArrayList();

    @MessageField(name = "points")
    public List<ActivityScorePoint> scorePoints = Lists.newArrayList(); // 积分

    @MessageField(name = "points_t")
    public Integer scorePointsType;

}
