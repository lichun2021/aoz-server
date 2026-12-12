package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingArmy;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailSoldierConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;

import java.util.Map;

public class ETEnlargeTroopOperator extends EmergencyTrainingNodeOperator {

    private Integer nodeGid;

    public ETEnlargeTroopOperator() {}

    public ETEnlargeTroopOperator(Integer nodeGid) {
        this.nodeGid = nodeGid;
    }

    @Override
    public void challengeNode(Response response) {
        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
        TrailSoldierConf conf;
        if (nodeGid == null) {
            ETNodeConf nodeConf = getNodeConf();
            conf = ConfigManager.getInstance().getTrailSoldierConfMap().get(nodeConf.getDataGid());
        } else {
            conf = ConfigManager.getInstance().getTrailSoldierConfMap().get(nodeGid);
        }
        UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findUserActivity(node.getUserId(), node.getActivityId());
        Map<Integer, Integer> soldier = conf.randomSoldiers(userAct.getPreference() - 1);
        army.addSoldiers(soldier);
        EmergencyTrainingArmyService.instance.update(army);
        response.rewardSoldiers = GameUtility.convertMapToIntList(soldier);
    }
}
