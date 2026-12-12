package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCAllianceRequestOperation;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDonate;
import com.camelgames.robot.fsm2.constant.Constant;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;

public class UserJoinAlliance extends UserCommand {

    private final long allianceId;

    public UserJoinAlliance(long allianceId) {
        this.allianceId = allianceId;
    }

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        RPCAllianceRequestOperation.Request request = new RPCAllianceRequestOperation.Request();
        request.allianceId = this.allianceId;
        request.type = GameEnums.AllianceRequestOperationType.join;
        request.userId = user.getId();
        user.getTcp().sendMessage(this, request);
    }
}
