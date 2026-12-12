package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDonate;
import com.camelgames.robot.fsm2.constant.Constant;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;

public class UserDonate extends UserCommand {

    // 次数
    private int times = 0;
    // 数量
    private int count = 0;

    public UserDonate(int times, int count) {
        this.times = times;
        this.count = count;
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
        for (int i = 0; i < times; i++) {
            RPCDonate.Request request = new RPCDonate.Request();
            request.gid = Constant.GID_83886134.id();
            request.useMojo = false;
            request.count = count;
            user.getTcp().sendMessage(this, request);
        }
    }
}
