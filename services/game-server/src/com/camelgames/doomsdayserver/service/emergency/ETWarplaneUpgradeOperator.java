package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingWarplane;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailWarplaneConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;

import java.util.List;

public class ETWarplaneUpgradeOperator extends EmergencyTrainingNodeOperator {
    @Override
    public void challengeNode(Response response) {
        ETNodeConf nodeConf = getNodeConf();
        int type = nodeConf.getDataGid();
        List<TrailWarplaneConf> confs = ConfigManager.getInstance().getTrailWarplaneConfs();
        int maxGid = confs.get(confs.size() - 1).getId();
        UserEmergencyTrainingWarplane warplane = EmergencyTrainingArmyService.instance.getOrCreateWarplane(node.getUserId(), node.getActivityId());
        int upGid = 0;
        if (warplane.getConfigGid() == 0) {
            upGid = confs.get(0).getId();
        } else if (warplane.getConfigGid() != maxGid) {
            upGid = getNextConfigId(confs, warplane.getConfigGid());
        }
        if (upGid > 0) {
            warplane.setConfigGid(upGid);
            EmergencyTrainingArmyService.instance.update(warplane);
            response.warplaneConfigId = upGid;
            EmergencyTrainingActivityService.instance.log(node.getUserId(), EmergencyTrainingLog.UPGRADE_WARPLANE, 1);
        }
    }

    private int getNextConfigId(List<TrailWarplaneConf> confs, int id) {
        for (int i = 0; i < confs.size() - 1; i++) {
            TrailWarplaneConf conf = confs.get(i);
            if (conf.getId() == id) {
                return confs.get(i + 1).getId();
            }
        }
        return 0;
    }
}
