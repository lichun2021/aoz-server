package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingEffect;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailBuffConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;
import com.google.common.collect.Lists;

import java.util.List;

public class ETBuffOperator extends EmergencyTrainingNodeOperator {
    private final int[] rank = {0, 4};
    private Integer nodeGid;

    @Override
    public void challengeNode(Response response) {
        TrailBuffConf conf;
        if (nodeGid != null) {
            conf = ConfigManager.getInstance().getTrailBuffConfMap().get(this.nodeGid);
        } else {
            ETNodeConf nodeConf = getNodeConf();
            conf = ConfigManager.getInstance().getTrailBuffConfMap().get(nodeConf.getDataGid());
        }
        UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findUserActivity(node.getUserId(), node.getActivityId());
        int buffId = conf.getRandomBuff(userAct.getPreference() - 1);
        List<Integer> effects = ConfigManager.getInstance().getTrailBuffGroupConfMap().get(buffId).getEffect();
        UserEmergencyTrainingEffect effect = EmergencyTrainingArmyService.instance.getOrCreateEffect(node.getUserId(), node.getActivityId());
        effect.addPermanentBuff(effects, node);
        EmergencyTrainingArmyService.instance.update(effect);
        List<Integer> existId = Lists.newArrayList(buffId);
        List<Integer> showIds = Lists.newArrayList();
        for (int i = 0; i < rank.length; i++) {
            int showId = conf.getRandomBuff(userAct.getPreference() - 1, existId, rank[i]);
            existId.add(showId);
            showIds.add(showId);
        }
        response.buffGroupId = buffId;
        response.buffGroupShow = showIds;
        response.effects = effect.getPermanent();
    }

    public ETBuffOperator() {

    }

    public ETBuffOperator(int nodeGid) {
        this.nodeGid = nodeGid;
    }
}
