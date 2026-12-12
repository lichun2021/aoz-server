package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWEnterWildMap;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareSkill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

import java.util.Objects;

/**
 * TODO 跨服远征
 */
public class EWEnterWildMapCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWEnterWildMap.Response> clazz = RPCEWEnterWildMap.Response.class;

    private RPCEWEnterWildMap.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWEnterWildMap.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWEnterWildMap-res:" + response);
        if (this.response.success) {
            long userId = this.response.innerReq.userId;

            CommonResponse.updateUserSimpleView(userId);
            if (this.response.troops != null) {
                CommonResponse.getUpdate(userId).troops = this.response.troops;
            }
            if (this.response.rallyTroops != null) {
                CommonResponse.getUpdate(userId).rallyTroops = this.response.rallyTroops;
            }
            if (this.response.allianceBattles != null) {
                CommonResponse.getUpdate(userId).allianceBattles = this.response.allianceBattles;
            }
            if (this.response.watcher != null) {
                CommonResponse.getUpdate(userId).watcher = this.response.watcher;
            }
            if (this.response.innerReq.enterData != null && this.response.innerReq.enterData.warId != null && this.response.x != null && this.response.y != null) {
                AccountExtService.instance.updateExpeditionWar(userId, this.response.innerReq.enterData.warId, this.response.x, this.response.y);
            }
            ExpeditionWarService.instance.updateItem(userId);
            sendUpdateUserMsg(this.response.userId, this.response.userData, this.response.sid);
            UserInfo user = AccountService.instance.getUserInfo(userId);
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
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
