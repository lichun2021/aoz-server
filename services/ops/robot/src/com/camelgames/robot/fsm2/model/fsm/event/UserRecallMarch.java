package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRecallMarch;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.rpc.RPCAction;

public class UserRecallMarch extends UserCommand {
    @Override
    public void exec() {
        
    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        if (user.getSwTroop() == null || user.getSwTroop().isEmpty()) {
            System.err.println("user " + user.getId() + " troop is null!");
        } else {
            for (ViewTroop troop : user.getSwTroop()) {
                if (troop.withdraw) {
                    continue;
                }
                RPCRecallMarch.Request request = new RPCRecallMarch.Request();
                request.troopId = troop.id;
                user.getTcp().sendMessage(null, request);
            }
        }
        // 此玩家的请求全部返回
        ResponseToSys toSys = new ResponseToSys(user.getId());
        user.getSysRef().tell(toSys, user.getSelf());
    }
}
