package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewSurvivalWarRound extends MessageBase {
    @MessageField(name = "pre_t", comments = "调时阶段")
    public Long previewTime;
    @MessageField(name = "p_t", comments = "准备阶段")
    public Long preparationTime;
    @MessageField(name = "w_t", comments = "比赛阶段")
    public Long warTime;
    @MessageField(name = "show_t", comments = "展示阶段")
    public Long showcaseTime;
    @MessageField(name = "e_t", comments = "本轮结束时间")
    public Long endTime;
}
