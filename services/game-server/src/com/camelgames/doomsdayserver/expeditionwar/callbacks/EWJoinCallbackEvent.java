package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWJoin;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareSkill;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.AllianceBattle;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.google.common.collect.Lists;

import java.util.Objects;

/**
 * TODO 跨服远征
 */
public class EWJoinCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWJoin.Response> clazz = RPCEWJoin.Response.class;

    private RPCEWJoin.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWJoin.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.debug("RPCEWJoin-res:" + response.userId);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;
            AccountExtService.instance.updateExpeditionWar(userId, this.response.warId, this.response.x, this.response.y);

            UserInfo user = AccountService.instance.getUserInfo(userId);

            this.response.commonResponse.getUpdate().userInfo = ViewService.instance.createUserInfoView(userId);
            this.response.commonResponse.getUpdate().setPosition(this.response.x, this.response.y);
            if (user.hasAlliance()) {
                AllianceBattle allianceBattle = AllianceBattleManager.getInstance().getAllianceBattle(user.getAllianceId());
                this.response.commonResponse.getDelete().allianceBattles = Lists.newArrayList(allianceBattle.getAllTroopIds().keySet());
            }
            ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
            ViewEWPrepareSkill prepareSkill = this.response.userData.prepareSkill;
            if (user.hasAlliance()) {
                AllianceMember allianceMember = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
                if (Objects.nonNull(allianceMember) && allianceMember.getRank() >= ConstantConfig.alliance_member_rank4) {
                    int count = ExpeditionWarPrepareService.instance.getAllianceSkillTimes(user.getAllianceId(), war.getId());
                    prepareSkill.leftCount = count;
                    if (Objects.isNull(prepareSkill.status)) {
                        if (prepareSkill.leftCount > 0) {
                            prepareSkill.status = GameEnums.ExpeditionWarPrepareSkillStatus.CanUseSkill.id();
                        } else {
                            prepareSkill.status = GameEnums.ExpeditionWarPrepareSkillStatus.NoSkill.id();
                        }
                    }
                }
            }
            this.commitToSend(userId, this.response);
//            OpDailyService.instance.logEvent(user.getId(), OpDailyEventType.expeditionWar, 1);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
