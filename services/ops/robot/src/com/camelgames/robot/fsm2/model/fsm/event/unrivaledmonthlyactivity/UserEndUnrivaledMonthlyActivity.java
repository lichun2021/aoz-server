package com.camelgames.robot.fsm2.model.fsm.event.unrivaledmonthlyactivity;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.newminigame.RPCEndUnrivaledMonthlyActivity;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;
import com.google.common.hash.Hashing;

import java.nio.charset.StandardCharsets;

public class UserEndUnrivaledMonthlyActivity extends UserCommand {
    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        RPCEndUnrivaledMonthlyActivity.Request request = new RPCEndUnrivaledMonthlyActivity.Request();
        request.key = user.getUnrivaledStartKey();
        request.data = "{\"c_s\":200,\"u_i\":[]}";
        request.signature = Hashing.sha256().hashString(request.data, StandardCharsets.UTF_8).toString();
        user.getTcp().sendMessage(this, request);
        System.out.println("send RPCEndUnrivaledMonthlyActivity. userId: " + user.getId());
    }
}
