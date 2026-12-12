package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingActivity;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailRandomEventConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;

public class ETRandomEventOperator extends EmergencyTrainingNodeOperator {
    @Override
    public void challengeNode(Response response) {
        ETNodeConf nodeConf = getNodeConf();
        UserEmergencyTrainingActivity userActivity = EmergencyTrainingActivityService.instance.findUserActivity(node.getUserId(), node.getActivityId());
        TrailRandomEventConf eventConf = EmergencyTrainingActivityService.instance.breakEvent(userActivity, node);
        int eventId = 0;
        if (eventConf == null) {
            eventConf = ConfigManager.getInstance().getTrailRandomEventConfMap().get(nodeConf.getDataGid());
            eventId = eventConf.getEventId(userActivity.getStageMiniSet(), node.getStageId());
            LoggerService.debug("user {} random et ETRandomEventOperator event id = {} stage {} node {}", node.getUserId(), eventId, node.getStageId(), node.getNodeId());
        } else {
            // 触发了保底机制
            eventId = eventConf.getEventId();
            LoggerService.debug("user {} random et ETRandomEventOperator break-event id = {} stage {} node {}", node.getUserId(), eventId, node.getStageId(), node.getNodeId());
        }
        EmergencyTrainingActivityService.instance.randomEvent(response, eventId, node, nodeConf, false);
    }
}
