package com.camelgames.doomsdayserver.survivalwar.callback;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWJoin;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.google.common.collect.Lists;

public class SWJoinCallbackEvent extends SWCallbackEvent {

    public static Class<RPCSWJoin.Response> clazz = RPCSWJoin.Response.class;

    private RPCSWJoin.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCSWJoin.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCSWJoin-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            AccountExtService.instance.updateSurvivalWar(userId, this.response.warId, this.response.survivalAlliNodeId);
            UserInfo user = AccountService.instance.getUserInfo(userId);

            this.response.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            if (user.hasAlliance()) {
                AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(user.getAllianceId());
                this.response.commonResponse.getDelete().allianceBattles = Lists.newArrayList(allianceBattle.getAllTroopIds().keySet());
            }
            this.commitToSend(userId, this.response);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
