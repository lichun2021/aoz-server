package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingArmy;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.TrailHospitalConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.tools.Time;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

public class ETHospitalOperator extends EmergencyTrainingNodeOperator {

    private Integer nodeGid;

    public ETHospitalOperator() {
    }

    public ETHospitalOperator(Integer nodeGid) {
        this.nodeGid = nodeGid;
    }

    @Override
    public void challengeNode(Response response) {
        TrailHospitalConf conf;
        if (nodeGid == null) {
            ETNodeConf nodeConf = getNodeConf();
            conf = ConfigManager.getInstance().getTrailHospitalConfMap().get(nodeConf.getDataGid());
        } else {
            conf = ConfigManager.getInstance().getTrailHospitalConfMap().get(nodeGid);
        }
        double percent = conf.getRandomCurePercent();
        UserEmergencyTrainingArmy army = EmergencyTrainingArmyService.instance.findArmy(node.getUserId(), node.getActivityId());
        if (army.getWoundedMap().isEmpty()) {
            return;
        }
        int pop = WarriorConfManager.getInstance().getWarriorPopulation(army.getWoundedMap());
        int curePop = (int) (pop * percent);
        Map<Integer, Integer> cureMap = new HashMap<>();
        for (Entry<Integer, Integer> entry : army.getWoundedMap().entrySet()) {
            int gid = entry.getKey();
            int wound = entry.getValue();
            int wp = WarriorConfManager.getInstance().getWarriorPopulation(gid) * wound;
            int cure = Math.min(Math.max(1, (int) (((double) wp / pop) * curePop)), curePop);
            int cureCount = (int) (cure / WarriorConfManager.getInstance().getWarriorPopulation(gid));
            if (cureCount > 0) {
                cureMap.put(gid, cureCount);
            }
        }
        army.removeWoundeds(cureMap);
        army.addSoldiers(cureMap);
        EmergencyTrainingArmyService.instance.update(army);
        response.rewardSoldiers = GameUtility.convertMapToIntList(cureMap);
        response.soldiers = GameUtility.convertMapToIntList(army.getSoldierMap());
        response.wounded = GameUtility.convertMapToIntList(army.getWoundedMap());
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getConfById(node.getActivityId());
        int finishTime = EmergencyTrainingArmyService.instance.calcFinishTime(army.getWoundedMap(), activityConf.getRecruitWarriorTimeRate());
        response.finishCureTime = (int) ((army.getStartCureTime() + finishTime * Time.Second) / Time.Second);
        response.minCureTime = Math.min(response.finishCureTime, (int) ((army.getStartCureTime() + activityConf.getCureCollectPopulation() * Time.Second) / Time.Second));
        response.startCureTime = (int) (army.getStartCureTime() / Time.Second);
        EmergencyTrainingActivityManager.instance.updateCureSoldierTime(node.getUserId());
    }
}
