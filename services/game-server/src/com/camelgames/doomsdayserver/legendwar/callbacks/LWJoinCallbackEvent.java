package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.legendwar.LegendService;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWJoin;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
//import com.camelgames.doomsdayserver.service.OpDailyService;
//import com.camelgames.doomsdayserver.service.OpDailyService.OpDailyEventType;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.google.common.collect.Lists;

public class LWJoinCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWJoin.Response> clazz = RPCLWJoin.Response.class;

    private RPCLWJoin.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWJoin.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWJoin-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            LegendService.instance.setFreeJoin(this.response.warId, userId, this.response.x, this.response.y);
            LegendService.instance.setFirstJoin(this.response.warId, userId);
            AccountExtService.instance.updateLegendWar(userId, this.response.warId, this.response.x, this.response.y);

            OperateLogService.instance.logBattle(userId, OperateBattleType.LegendWar);

            UserInfo user = AccountService.instance.getUserInfo(userId);

            this.response.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            this.response.commonResponse.getUpdate().setPosition(this.response.x, this.response.y);
            if (user.hasAlliance()) {
                AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(user.getAllianceId());
                this.response.commonResponse.getDelete().allianceBattles = Lists.newArrayList(allianceBattle.getAllTroopIds().keySet());
            }
            this.commitToSend(userId, this.response);
//            OpDailyService.instance.logEvent(user.getId(), OpDailyEventType.legendWar, 1);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
