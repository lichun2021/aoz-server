package com.camelgames.robot.fsm2.model.fsm.event.unrivaledmonthlyactivity;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCStartUnrivaledMonthlyActivity;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;

public class UserStartUnrivaledMonthlyActivity extends UserCommand {

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        RPCStartUnrivaledMonthlyActivity.Request request = new RPCStartUnrivaledMonthlyActivity.Request();
        request.levelId = 1001;
        user.getTcp().sendMessage(this, request);
        System.out.println("send RPCStartUnrivaledMonthlyActivity. userId: " + user.getId());
    }
}
