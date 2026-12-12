package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncTerriScore;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarDbToolManager;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Sets;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SWSyncAlliTerriScoreCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWSyncTerriScore.Response> clazz = RPCSWSyncTerriScore.Response.class;
    private RPCSWSyncTerriScore.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSyncTerriScore.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("SWSyncAlliTerriScoreCallbackEvent:" + response);
        if (this.response.success) {
            Map<Long, SurvivalUserInfo> userInfos = SurvivalWarDbToolManager.instance.findUserMap(this.response.warId);
            Set<Long> userIds = Sets.newHashSet();
            for (Long userId : userInfos.keySet()) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user.isLocalUser() && user.isOnline()) {
                    userIds.add(userId);
                }
            }
            WorldMessageManager.instance.send(userIds, response);
            LoggerService.debug("SWSyncAlliTerriScoreCallbackEvent userIds: {}", GameUtility.convertListToString(userIds));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }
}
