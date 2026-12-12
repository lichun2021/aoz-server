package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.GameEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

/**
 * 地格争夺战每一轮次下具体的阶段信息
 */
public class ViewSurvivalWarStage extends MessageBase {
    @MessageField(name = "id", comments = "阶段id")
    public int id;
    @MessageField(name = "s_time", comments = "阶段开始时间")
    public int startTime;
    @MessageField(name = "e_time", comments = "阶段结束时间")
    public int endTime;
    @MessageField(name = "fight_s_begin", comments = "战斗开始时间")
    public Integer fightStartTime;
    @MessageField(name = "fight_e_time", comments = "战斗结束时间")
    public Integer fightEndTime;

    @Override
    public String toString() {
        return "ViewSurvivalWarStage{" +
                "阶段=" + id +
                ", 开始=" + Time.formatDateTime1(startTime * Time.Second) +
                ", 结束=" + Time.formatDateTime1(endTime * Time.Second) +
                ", 战斗开始时间=" + (fightStartTime == null ? "null" : Time.formatDateTime1(fightStartTime * Time.Second)) +
                ", 战斗结束时间=" + (fightEndTime == null ? "null" : Time.formatDateTime1(fightEndTime * Time.Second)) +
                '}';
    }

    public static ViewSurvivalWarStage of(GameEnums.SurvivalWarRoundStage stage, long begin, long end) {
        return of(stage, begin, end, 0l, 0l);
    }

    public static ViewSurvivalWarStage of(GameEnums.SurvivalWarRoundStage stage, long begin, long end, long fightStartTime, long fightEndTime) {
        ViewSurvivalWarStage view = new ViewSurvivalWarStage();
        view.id = stage.id();
        view.startTime = (int) (begin / Time.Second);
        view.endTime = (int) (end / Time.Second);
        if (fightStartTime > 0l && fightEndTime > 0l) {
            view.fightStartTime = (int) (fightStartTime / Time.Second);
            view.fightEndTime = (int) (fightEndTime / Time.Second);
        }
        return view;
    }
}
