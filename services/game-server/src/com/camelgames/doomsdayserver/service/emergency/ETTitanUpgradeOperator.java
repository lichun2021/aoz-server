package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingTitan;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailTitanConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;

import java.util.List;
import java.util.stream.Collectors;

public class ETTitanUpgradeOperator extends EmergencyTrainingNodeOperator {
    @Override
    public void challengeNode(Response response) {
        ETNodeConf nodeConf = getNodeConf();
        int type = nodeConf.getDataGid();
        List<TrailTitanConf> confs = ConfigManager.getInstance().getTrailTitanConfMap().get(nodeConf.getDataGid());
        int maxGid = confs.get(confs.size() - 1).getId();
        UserEmergencyTrainingTitan titan = EmergencyTrainingArmyService.instance.getOrCreateTitan(node.getUserId(), node.getActivityId(), type);
        int upGid = 0;
        if (titan.getConfigGid() == 0) {
            upGid = confs.get(0).getId();
        } else if (titan.getConfigGid() != maxGid) {
            upGid = getNextConfigId(confs, titan.getConfigGid());
        }
        if (upGid > 0) {
            titan.setConfigGid(upGid);
            EmergencyTrainingArmyService.instance.update(titan);
            response.titanConfigId = upGid;
            EmergencyTrainingActivityService.instance.log(node.getUserId(), EmergencyTrainingLog.UPGRADE_TITAN, 1);

            List<UserEmergencyTrainingTitan> titans = EmergencyTrainingArmyService.instance.findTitans(node.getUserId(), node.getActivityId());
            response.titanConfigGid = titans.stream().map(UserEmergencyTrainingTitan::getConfigGid).collect(Collectors.toList());
        }
    }

    private int getNextConfigId(List<TrailTitanConf> confs, int id) {
        for (int i = 0; i < confs.size() - 1; i++) {
            TrailTitanConf conf = confs.get(i);
            if (conf.getId() == id) {
                return confs.get(i + 1).getId();
            }
        }
        return 0;
    }
}
