package com.camelgames.robot.fsm2.model.fsm.event;

import cn.hutool.core.util.RandomUtil;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCStartMarch;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.service.ArmyService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

public class UserStartMarch extends UserCommand {

    public final Logger log = LoggerFactory.getLogger(UserStartMarch.class);

    private final int x;
    private final int y;
    private final int cate;
    private final List<Integer> soldiers;
    private Map<Integer, Integer> autoSoldiers = null;

    public UserStartMarch(int x, int y, int cate, List<Integer> soldiers) {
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
    public void exec(UserData user) {
        RPCStartMarch.Request request = new RPCStartMarch.Request();
        request.cate = this.cate;
        request.toX = this.x;
        request.toY = this.y;
        request.soldiers = (this.soldiers == null || this.soldiers.isEmpty()) ? prepareTroopSoldiers(user.getViewUser().army.soldiers, ArmyService.getTroopSoliderCountLimit(0)) : this.soldiers;
        request.automaticKillMonsterIndex = 0;
        request.portalAttack = false;
        request.to_dest = (long) RandomUtil.randomInt(0, 99999);
        user.getTcp().sendMessage(this, request);
    }
}
