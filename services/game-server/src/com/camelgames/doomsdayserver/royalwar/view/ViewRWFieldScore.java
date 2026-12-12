package com.camelgames.doomsdayserver.royalwar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;

public class ViewRWFieldScore extends MessageBase {
    @MessageField(name = "f")
    public int field;

    @MessageField(name = "usar", comments = "当前阶段用户的积分、排名、晋级情况、是否已领取过奖励 四元组: userId, score, rank, upState")
    public List<Long> userScoreAndRank = Lists.newArrayList();

}
