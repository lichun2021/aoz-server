package com.camelgames.doomsdayserver.royalwar.callback;

import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.RoyalWarActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWJoin;
import com.camelgames.doomsdayserver.royalwar.RoyalService;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.RoyalWarActivityManager;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.google.common.collect.Lists;

public class RWJoinCallbackEvent extends RWCallbackEvent {

    public static Class<RPCRWJoin.Response> clazz = RPCRWJoin.Response.class;

    private RPCRWJoin.Response response;


    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCRWJoin.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCRWJoin-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            RoyalWar war = RoyalWarService.instance.getCurrentWar();
            if (this.response.innerReq.mojo > 0) {
                MapNodeManager.getInstance().lockUser(userId);
                UserInfo user = AccountService.instance.getUserInfo(userId);
                RewardService.getInstance().pay(user, GlobalType.mojo.id(), this.response.innerReq.mojo);
                
                RoyalWarService.instance.recordUseItemLog(userId, GlobalType.mojo.id(), 0, this.response.innerReq.mojo, this.response.innerReq.mojo, war.getStatus().id(), "RWJoin");
            }

            RoyalWarActivityConf curConf = RoyalWarActivityManager.instance.getCurActivityConf();
            if (curConf != null) {
                RoyalService.instance.refreshUserRoyalWarAct(userId, curConf.getId());
            }

            RoyalService.instance.setFirstJoin(this.response.warId, userId);
            AccountExtService.instance.updateRoyalWar(userId, this.response.warId, this.response.battleField, this.response.x, this.response.y);

            OperateLogService.instance.logBattle(userId, OperateBattleType.RoyalWar);

            UserInfo user = AccountService.instance.getUserInfo(userId);
            AccountExtService.instance.joinRoyalWar(userId);

            this.response.commonResponse.getUpdate().userInfo = ViewService.instance.createSimplestUserInfoView(userId);
            this.response.commonResponse.getUpdate().setPosition(this.response.x, this.response.y);
            if (user.hasAlliance()) {
                AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(user.getAllianceId());
                this.response.commonResponse.getDelete().allianceBattles = Lists.newArrayList(allianceBattle.getAllTroopIds().keySet());
            }
            this.commitToSend(userId, this.response);
//            OpDailyService.instance.logEvent(user.getId(), OpDailyEventType.royaleWar, 1);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }
}
