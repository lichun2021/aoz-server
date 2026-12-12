package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

/**
 * 当前赛季所有轮次的时间表
 */
public class ViewSurvivalWarSchedule extends MessageBase {
    @MessageField(name = "curr_r", comments = "当前轮次索引")
    public Integer currentRoundId;
    @MessageField(name = "view_r")
    public List<ViewSurvivalWarRoundInfo> viewRoundInfos;
}
