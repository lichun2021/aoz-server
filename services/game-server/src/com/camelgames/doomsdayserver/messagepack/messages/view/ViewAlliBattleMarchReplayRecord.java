package com.camelgames.doomsdayserver.messagepack.messages.view;

import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdateDataReplayRecord;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class ViewAlliBattleMarchReplayRecord extends MessageBase {
    @MessageField(name = "to")
    public Long toNode;

    @MessageField(name = "from")
    public Long fromNode;

    @MessageField(name = "tot")
    public Integer totalTime;

    @MessageField(name = "edt")
    public Integer endMarchTime;

    @MessageField(name = "id")
    public Long id;

    @MessageField(name = "user")
    public long user;

    @MessageField(name = "tl")
    public int timeleft;

    @MessageField(name = "wdr")
    public Boolean withdraw;

    public void copyFrom(ViewAlliBattleUpdateDataReplayRecord updateData) {
        this.toNode = updateData.toNode;
        this.fromNode = updateData.fromNode;
        this.totalTime = updateData.totalTime;
        this.endMarchTime = updateData.endMarchTime;
        this.id = updateData.id;
        this.user = updateData.user;
        this.timeleft = updateData.timeLeft;
        this.withdraw = updateData.withdraw;

    }
}
