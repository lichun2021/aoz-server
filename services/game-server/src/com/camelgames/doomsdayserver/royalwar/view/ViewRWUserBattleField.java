package com.camelgames.doomsdayserver.royalwar.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewRWUserBattleField extends MessageBase {
    @MessageField(name = "curStatus", comments = "当前阶段")
    public Integer curStatus;

    @MessageField(name = "curStartTime", comments = "当前阶段开始时间")
    public Integer curStartTime;
    
    @MessageField(name = "curEndTime", comments = "当前阶段剩余时间")
    public Integer curEndTime;

    @MessageField(name = "score")
    public Long score;

    @MessageField(name = "rank")
    public Integer rank;
}
