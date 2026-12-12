package com.camelgames.doomsdayserver.expeditionwar.callbacks;

import java.util.List;
import java.util.Map;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDataManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWEnd;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

/**
 * TODO 跨服远征
 */
public class EWSyncWarCallbackEvent extends EWCallbackEvent {

    public static Class<RPCEWSyncWar.Response> clazz = RPCEWSyncWar.Response.class;

    private RPCEWSyncWar.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCEWSyncWar.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCEWSyncWar-res:" + response);
        if (this.response.success) {
            ExpeditionWar war = ExpeditionWarDataManager.instance.findWar(this.response.warId);
            if (war == null) {
                war = new ExpeditionWar();
                fillWar(war);
                ExpeditionWarDataManager.instance.addWar(war);
            } else {
                fillWar(war);
            }
            List<Long> expeditionWarUsers = Lists.newArrayList();
            if (!war.inFight()) {
                expeditionWarUsers = AccountExtService.instance.queryExpeditionWarUserList();
                for (long userId : expeditionWarUsers) {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    AccountExtService.instance.updateExpeditionWar(userId, 0, 0, 0);
                    CommonResponse.updateUserSimpleView(userId);
                    CommonResponse.getUpdate(userId).setPosition(MapNode.idToX(user.getCityNodeId()), MapNode.idToY(user.getCityNodeId()));
                    if (this.response.allWarTroops != null) {
                        CommonResponse.get(userId).getMessage().getDelete().watcher = this.response.allWarTroops;
                        CommonResponse.get(userId).getMessage().getDelete().allianceBattles = this.response.allWarTroops;
                    }
                }
            }
            if (war.getWarStatus() != ExpeditionWarStatus.Cancel) {
                ExpeditionWarService.instance.syncAct();
            }

            pushGameOverMsg(expeditionWarUsers);
        }
    }

    private void fillWar(ExpeditionWar war) {
        war.setId(this.response.warId);
        war.setStartTime(this.response.startTime);
        war.setEndTime(this.response.endTime);
        war.setWarType(IdEnum.get(ExpeditionWarType.class, this.response.warType));
        war.setWarStatus(IdEnum.get(ExpeditionWarStatus.class, this.response.warStatus));
        war.setFight1(this.response.fight1);
        war.setFight1End(this.response.fight1End);
        war.setFight2(this.response.fight2);
        war.setFight2End(this.response.fight2End);
        war.setFight3(this.response.fight3);
        war.setFight3End(this.response.fight3End);
        war.setBattleServerId(this.response.battleServerId);
        war.setActivityId(this.response.activityId);
        war.setSeasonIdx(this.response.seasonIdx);
        war.setLoopIdx(this.response.loopIdx);
        war.setWinServer(this.response.winServerId);
        war.setCreateTime(this.response.createTime);
    }

    private void pushGameOverMsg(List<Long> legendWarUsers) {
        if (this.response.stage == null)
            return;
        Map<Long, Long> userScore = Maps.newHashMap();
        for (int idx = 0; idx < this.response.userScore.size(); idx += 2) {
            userScore.put(this.response.userScore.get(idx), this.response.userScore.get(idx + 1));
        }

        Map<Long, Long> alliScore = Maps.newHashMap();
        for (int idx = 0; idx < this.response.alliScore.size(); idx += 2) {
            alliScore.put(this.response.alliScore.get(idx), this.response.alliScore.get(idx + 1));
        }

        for (long userId : userScore.keySet()) {
            RPCLWEnd.Response end = new RPCLWEnd.Response();
            end.warType = ActivityType.ExpeditionWar.id();
            end.success = true;
            end.sid = 0;
            end.stage = this.response.stage;
            end.relamScore = this.response.relamScore;
            end.userScore = userScore.get(userId);
            end.alliScore = 0l;
            end.needRelogin = legendWarUsers.contains(userId);
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu.hasAlliance() && alliScore.containsKey(wu.getAllianceId())) {
                end.alliScore = alliScore.get(wu.getAllianceId());
            }
            WorldMessageManager.instance.send(userId, end);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.warId;
    }

}
