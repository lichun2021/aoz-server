package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

/**
 * 当前轮次的信息
 */
public class ViewSurvivalWarRoundInfo extends MessageBase {
    @MessageField(name = "id", comments = "轮次ID")
    public int id;
    @MessageField(name = "curr_season", comments = "当前赛季")
    public Integer currentSeason;
    @MessageField(name = "curr_s", comments = "当前阶段")
    public Integer currentStage;
    @MessageField(name = "stage", comments = "当前轮次的阶段信息")
    public List<ViewSurvivalWarStage> stageList;

    @Override
    public String toString() {
        return "ViewSurvivalWarRoundInfo{" +
                "轮次ID=" + id +
                ", 当前赛季=" + currentSeason +
                ", 当前阶段=" + currentStage +
                ", 当前轮次的阶段信息=" + stageList +
                '}';
    }
}
