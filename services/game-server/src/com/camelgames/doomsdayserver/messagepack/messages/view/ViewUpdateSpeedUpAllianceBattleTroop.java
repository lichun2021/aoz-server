package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewUpdateSpeedUpAllianceBattleTroop extends MessageBase {
    @MessageField(name = "id")
    public long id;
    @MessageField(name = "tleft")
    public Integer timeleft;
    @MessageField(name = "t_t")
    public Integer totalTime;
    @MessageField(name = "at")
    public Long arriveTime;

    public long watchUserId;
    public long watchAlliId;
}
