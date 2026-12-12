package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWHealHospital;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareSkill;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;

import java.util.List;
import java.util.Objects;

/**
 * TODO 跨服远征
 */
public class EWHealHospitalCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWHealHospital.Response> clazz = RPCEWHealHospital.Response.class;

    private RPCEWHealHospital.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWHealHospital.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWHealHospital-res:" + response);
        if (this.response.success) {
            UserInfo user = AccountService.instance.getUserInfo(this.response.userId);
            List<Reward> costItems = RewardUtil.fromList(this.response.innerReq.costs);
            for (Reward r : costItems) {
                int costMojo = ItemService.instance.costItemOrMojo(user.getId(), r.getId(), r.getLevel(), r.getCount());
                ExpeditionWarService.instance.recordLog(user.getId(), r.getId(), r.getLevel(), r.getCount(), costMojo);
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
            this.sendUpdateUserMsg(this.response.userId, this.response.userData, this.response.sid);
//            if (this.response.realmTaskSpeedUpTime != null) {
//                UserRealmTaskService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
//                UserLongTermGoalService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
//                UserOpenRealmTaskService.instance.recordLog(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
//                BattlePassService.instance.recordAddCount(this.response.userId, RealmTaskType.SpeedUp, this.response.realmTaskSpeedUpTime / 60);
//            }
//            if (this.response.realmTaskHealSoldier != null) {
//                UserRealmTaskService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//                UserLongTermGoalService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//                UserOpenRealmTaskService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//                // BattlePassService.instance.recordHealTroopList(this.response.userId, this.response.realmTaskHealSoldier);
//            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + (this.response.userId == null ? "" : this.response.userId);
    }

}
