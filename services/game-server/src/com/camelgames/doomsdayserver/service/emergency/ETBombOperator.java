package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingNode;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.tools.Time;

import java.util.HashMap;
import java.util.Map;

public class ETBombOperator extends EmergencyTrainingNodeOperator {

    public ETBombOperator(UserEmergencyTrainingNode node) {
        this.node = node;
    }

    @Override
    public void challengeNode(RPCETChallengeNode.Response response) {
        Map<Long, Map<Integer, Integer>> surviveSoldierMap = new HashMap<>();
        Map<Long, Map<Integer, Integer>> killSoldierMap = new HashMap<>();
        Map<Long, Map<Integer, Integer>> woundSoldierMap = new HashMap<>();
        Map<Long, Map<Integer, Integer>> deadSoldierMap = new HashMap<>();
        deadSoldierMap.computeIfAbsent(-3l, k -> new HashMap<>(node.getSoldierMap()));
        EmergencyTrainingActivityService.instance.createBattleReport(node.getUserId(), node.getActivityId(), node.getStageId(), node.getNodeId(), node.getStar(), true,
                surviveSoldierMap, woundSoldierMap, deadSoldierMap, killSoldierMap, Time.nowInt(), 469827586, 0);
        this.node.clearSoldiers();
    }

    @Override
    public boolean isPassed() {
        return this.node.getSoldierMap().isEmpty();
    }
}
