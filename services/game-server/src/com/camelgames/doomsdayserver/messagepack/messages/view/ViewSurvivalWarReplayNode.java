package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class ViewSurvivalWarReplayNode extends MessageBase  {
    @MessageField(name = "nid")
    public long nodeId;

    @MessageField(name = "baid")
    public Long baseAllianceId;

    @MessageField(name = "t_l", comments = "占领时间线,二元组:秒的offset,联盟id")
    public List<Long> occupyTimelines;

    @MessageField(name = "b_t_l", comments = "战斗时间线,四元组:战斗开始的秒的offset,战斗结束的秒的offset,攻击联盟,防守联盟 (-1表示怪)")
    public List<Long> battleTimelines;
}
