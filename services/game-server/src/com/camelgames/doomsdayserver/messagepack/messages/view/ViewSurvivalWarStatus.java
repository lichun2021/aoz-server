package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.tools.Time;

public class ViewSurvivalWarStatus extends MessageBase {

    /**
     * 1.报名前(默认)
     * 
     * 2.报名中 已报名 未报名
     * 
     * 3.匹配
     * 
     * 4.战斗准备 有战斗 无战斗
     * 
     * 5.战斗中 有战斗 无战斗
     * 
     * 6.战斗结束 有战斗 无战斗
     */
    @MessageField(name = "s")
    public Integer status;

    @MessageField(name = "t")
    public Integer timeLeft;

    @MessageField(name = "et", client = false)
    public Integer endTime;

    @MessageField(name = "swi", client = false)
    public Long survivalWarId;

    @MessageField(name = "wt", client = false)
    public Long warTime;

    @MessageField(name = "sci", client = false)
    public Long survivalConfId;

    @MessageField(name = "sw_s")
    public long survivalWarSeason;

    @MessageField(name = "sw_l")
    public long survivalWarLoop;

    public static ViewSurvivalWarStatus of(int status, long endTime, long warTime, Long survivalWarId, Long survivalConfId, long survivalWarSeason, long survivalWarLoop) {
        ViewSurvivalWarStatus view = new ViewSurvivalWarStatus();
        view.status = status;
        view.endTime = (int) (endTime / Time.Second);
        view.timeLeft = (int) ((endTime - Time.nowLong()) / Time.Second);
        view.survivalWarId = survivalWarId;
        view.survivalConfId = survivalConfId;
        view.warTime = warTime;
        view.survivalWarSeason = survivalWarSeason;
        view.survivalWarLoop = survivalWarLoop;
        return view;
    }

}
