package com.camelgames.robot.fsm2.model.fsm.event.survivalwar;

import cn.hutool.core.util.RandomUtil;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWStartMarch;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.model.fsm.event.ResponseToSys;
import com.camelgames.robot.fsm2.model.fsm.event.UserCommand;
import com.camelgames.robot.service.ArmyService;
import com.google.common.collect.Maps;
import org.apache.commons.lang.math.RandomUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class UserSwStartMarch extends UserCommand {
    
    List<Integer> nodeId = Arrays.asList(1,2,3,4,5,6,7,8,12, 13, 16,57,58,59,46,53);
    // static Map<Long, List<Integer>> targetNodes = Maps.newHashMap();
    // static {
    //    
    // }
    
    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return null;
    }

    @Override
    public void exec(UserData user) {
        RPCSWStartMarch.Request request = new RPCSWStartMarch.Request();
        request.cate = 0;
        // id编号和点位看140配置表
        // a2 a5 g5 h3 s1
        // 2  5  59 69 73
        // b2 b5 g3 h2 s1
        // 11 14 57 68 73
        // c2 c5 g1 h1 s1
        // 20 23 55 67 73
        // e2 e5 g9 h5 s1
        // 38 41 63 71 73
        // f2 f5 g7 h4 s1
        // 47 50 61 70 73
        request.toNodeId = nodeId.get(RandomUtil.randomInt(0, nodeId.size()));
        try {
            request.soldiers = prepareTroopSoldiers(user.getViewSWUpdateUserData().army, 10000);
        } catch (Exception e) {
            request.soldiers = GameUtility.convertStringToList("33620005,100000,33620027,50000", Integer.class);
        }
        request.fighterId = 0l;
        user.getTcp().sendMessage(this, request);
        System.err.println("user " + user.getId() + " SwStartMarch");
    }
}
