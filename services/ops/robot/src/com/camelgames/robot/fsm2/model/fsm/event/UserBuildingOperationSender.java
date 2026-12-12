package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCBuildingOperation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewBuilding;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;

import java.util.Comparator;

public class UserBuildingOperationSender extends UserCommand {
    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        RPCBuildingOperation.Request request = (RPCBuildingOperation.Request) user.nextRequest();
        if (request.id == 0L) {
            ViewBuilding targetBuilding = user.getViewUser().buildings.stream().filter(b -> b.gid == request.gid).sorted(Comparator.comparingInt(b -> b.level)).findFirst().orElse(null);
            if (targetBuilding != null) {
                request.id = targetBuilding.id;
            }
        }
        user.getTcp().sendMessage(this, request);
    }
}
