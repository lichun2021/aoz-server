package com.camelgames.robot.fsm2.model.fsm.event.unrivaledmonthlyactivity;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCMarshalUnrivaledMonthlyActivity;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;

public class UserMarshalUnrivaledMonthlyActivity extends UserCommand {
    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        RPCMarshalUnrivaledMonthlyActivity.Request request = new RPCMarshalUnrivaledMonthlyActivity.Request();
        request.hero1Gid = 218103810;
        user.getTcp().sendMessage(this, request);
        System.out.println("send RPCMarshalUnrivaledMonthlyActivity. userId: " + user.getId());
    }
}
