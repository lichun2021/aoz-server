package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWAllianceInBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;

import java.util.Set;
import java.util.UUID;

public class SWSyncAllianceInBattleCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWAllianceInBattle.Response> clazz = RPCSWAllianceInBattle.Response.class;
    private RPCSWAllianceInBattle.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWAllianceInBattle.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("SWSyncAllianceInBattleCallbackEvent:" + response);
        long allianceId = response.allianceId;
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        for (long member : members) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(member);
            if (user != null && user.isLocalUser() && user.getSurvivalWarId() > 0) {
                WorldMessageManager.instance.send(user.getId(), response);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }
}
