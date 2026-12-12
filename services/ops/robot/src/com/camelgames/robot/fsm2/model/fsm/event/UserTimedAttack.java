package com.camelgames.robot.fsm2.model.fsm.event;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartMarch;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import org.apache.commons.lang.math.RandomUtils;

import java.util.List;
import java.util.Random;

public class UserTimedAttack extends UserCommand {

    private final int x;
    private final int y;
    private final int cate;
    private final List<Integer> soldiers;

    public UserTimedAttack(int x, int y, int cate, List<Integer> soldiers) {
        this.x = x;
        this.y = y;
        this.cate = cate;
        this.soldiers = soldiers;
    }

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData data) {
        RPCStartMarch.Request request = new RPCStartMarch.Request();
        request.cate = this.cate;
        request.toX = this.x;
        request.toY = this.y;
        request.soldiers = soldiers;
        request.automaticKillMonsterIndex = 0;
        request.portalAttack = false;
        request.to_dest = RandomUtils.nextLong(new Random());
        data.getTcp().sendMessage(this, request);
    }
}
