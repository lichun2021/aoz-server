package com.camelgames.doomsdayserver.legendwar.callbacks;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.legendwar.LegendService;
import com.camelgames.doomsdayserver.legendwar.LegendWarDataManager;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarItemInfo;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWEnd;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncWar;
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

import java.util.List;
import java.util.Map;

public class LWSyncWarCallbackEvent extends LWCallbackEvent {

    public static Class<RPCLWSyncWar.Response> clazz = RPCLWSyncWar.Response.class;

    private RPCLWSyncWar.Response response;

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCLWSyncWar.Response) message;
    }

    @Override
    public void exec() {
        LoggerService.trace("RPCLWSyncWar-res:" + response);
        if (this.response.success) {
            LegendWar war = LegendWarDataManager.instance.getWarMap().get(this.response.warId);
            if (war == null) {
                war = new LegendWar();
                fillWar(war);
                LegendWarDataManager.instance.addWar(war);
            } else {
                fillWar(war);
            }
            List<Long> legendWarUsers = Lists.newArrayList();
            if (!war.inFight()) {
                legendWarUsers = AccountExtService.instance.queryLegendWarUserList();
                for (long userId : legendWarUsers) {
                    UserInfo user = AccountService.instance.getUserInfo(userId);
                    AccountExtService.instance.updateLegendWar(userId, 0, 0, 0);
                    CommonResponse.updateUserSimpleView(userId);
                    CommonResponse.getUpdate(userId).setPosition(MapNode.idToX(user.getCityNodeId()), MapNode.idToY(user.getCityNodeId()));
                    if (this.response.allWarTroops != null) {
                        CommonResponse.get(userId).getMessage().getDelete().watcher = this.response.allWarTroops;
                        CommonResponse.get(userId).getMessage().getDelete().allianceBattles = this.response.allWarTroops;
                    }
                    LegendWarItemInfo itemInfo = LegendService.instance.findItemInfo(userId, war.getId());
                    if (itemInfo != null) {
                        itemInfo.getItemBuy().clear();
                        LegendService.instance.update(itemInfo);
                    }
                }
            }
            LegendWarService.instance.syncAct();

            pushGameOverMsg(legendWarUsers);
        }
    }

    private void fillWar(LegendWar war) {
        war.setId(this.response.warId);
        war.setStartTime(this.response.startTime);
        war.setEndTime(this.response.endTime);
        war.setStatus(IdEnum.get(LegendWarStatus.class, this.response.status));
        war.setFight1(this.response.fight1);
        war.setFight1End(this.response.fight1End);
        war.setFight2(this.response.fight2);
        war.setFight2End(this.response.fight2End);
        war.setFight3(this.response.fight3);
        war.setFight3End(this.response.fight3End);
        war.setFight4(this.response.fight4);
        war.setFight4End(this.response.fight4End);
        war.setServers(this.response.servers);
        war.setBattleServerId(this.response.battleServerId);
        war.setActivityId(this.response.activityId);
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
            end.warType = ActivityType.LegendWar.id();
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
        return this.getClass().getSimpleName() + "_" + (this.response.warId == null ? "" : this.response.warId);
    }

}
