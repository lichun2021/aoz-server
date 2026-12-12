package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncTerriScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

import java.util.ArrayList;
import java.util.Set;
import java.util.UUID;

public class SWSyncTerriScoreCallback extends SWCallbackEvent {

    public static Class<RPCSWSyncTerriScore.Response> clazz = RPCSWSyncTerriScore.Response.class;

    private RPCSWSyncTerriScore.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWSyncTerriScore.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWSyncTerriScore-res:{}", response);
        for (ViewAlliance view : response.alliScore) {
            if (view.serverId == ConstantConfig.server_id) {
                Set<Long> member = AllianceService.instance.getAllianceMemberIdList(view.id);
                RPCSWSyncTerriScore.Response res = new RPCSWSyncTerriScore.Response();
                res.users = new ArrayList<Long>(member);
                res.success = true;
                res.sid = 0;
                res.warId = response.warId;
                res.alliScore = new ArrayList<>(response.alliScore);
                this.commitToSend(res);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + UUID.randomUUID().toString();
    }
}
