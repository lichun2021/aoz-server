package com.camelgames.doomsdayserver.service.skills.processor;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.AutomaticKillMonsterEnum;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.ServerEnums.SkillType;
import com.camelgames.doomsdayserver.bean.AutomaticKillMonster;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSendBackReinforce;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReinforceTroop;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AutomaticKMService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.TreasureService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.skills.SkillProcessor;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Sets;

public class RecallAllTroopProcessor extends SkillProcessor {

    private boolean needRecall(TroopInfo troopInfo) {
        if (troopInfo.getMarchType() == MarchType.crownMarch) {
            return false;
        }

        if (troopInfo.getStatus() == TroopStatus.waitingAttack || troopInfo.getStatus() == TroopStatus.battle) {
            return false;
        }

        if (troopInfo.getMarchType() == MarchType.rally || troopInfo.getMarchType() == MarchType.joinRally) {
            if (troopInfo.getStatus() == TroopStatus.rallying || troopInfo.isInRallyMarching()) {
                return false;
            }
        }
        return troopInfo.getStatus() == TroopStatus.marching || troopInfo.getStatus() == TroopStatus.stay;
    }

    @Override
    protected Object doUse(UserInfo user, UserSkill skill) {
        MapNodeManager.getInstance().lockAllRelatedNodesForRecallTroop(user.getId(), null);
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troops) {
            if (needRecall(troopInfo)) {
                if (TroopService.instance.isWithdraw(troopInfo)) {
                    TroopService.instance.speedUpTroop(troopInfo, 3000, 3000);
                } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.farm) {
                    long oldToNodeId = troopInfo.getToNodeId();
                    FarmService.instance.finishFarm(troopInfo, MarchTimeType.Second_3);
                    FarmService.instance.refresh(oldToNodeId);
                } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.farmHighEnergeOre) {
                    FarmService.instance.finishFarmHighEnergeOre(troopInfo, MarchTimeType.Second_3);
                } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.treasure) {
                    TreasureService.instance.finishFarm(troopInfo, MarchTimeType.Second_3);
                    TreasureService.instance.refresh(troopInfo.getToNodeId());
                } else if (troopInfo.getStatus() == TroopStatus.stay && troopInfo.getMarchType() == MarchType.reinforce) {
                    TroopService.instance.sendBackMarch(troopInfo.getUserId(), troopInfo.getId(), MarchTimeType.Second_3);

                    Set<Long> users = Sets.newHashSet();
                    MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
                    MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
                    if (fromNode != null) {
                        users.add(fromNode.getUserId());
                    }
                    if (toNode != null) {
                        users.add(toNode.getUserId());
                    }
                    users.remove(UserInfo.NO_USER);
                    users.remove(UserInfo.ADMIN_USER);
                    users.remove(UserInfo.NPC_USER);

                    for (long uid : users) {
                        RPCSendBackReinforce.Response msg = new RPCSendBackReinforce.Response();
                        List<ViewReinforceTroop> result = new ArrayList<ViewReinforceTroop>();
                        UserInfo tempUser = AccountService.instance.getUserInfo(uid);
                        result = CityService.instance.getReinforceTroops(tempUser);
                        msg.reinforce = result;
                        msg.success = true;
                        msg.error = RPCErrorType.Success.id();
                        WorldMessageManager.instance.send(uid, msg);
                    }
                } else {
                    TroopService.instance.withdraw(troopInfo, MarchTimeType.Second_3);
                }
            }
        }

        skill.inCD();
        SkillService.instance.update(skill);

        ScheduleEventManager.instance.submit(new FinishSkillEvent(user.getId(), skill.getState(), skill.getGid(), skill.getFinishTime()));
        
        AutomaticKillMonster akm = AutomaticKMService.instance.getAutomaticKillMonster(user.getId());
        if (akm != null && akm.getAutoState()==1) {
            akm.setAutoState(0);
            AutomaticKMService.instance.update(akm);
            AutomaticKMService.instance.fillAutomaticKillMonsterLog(user.getId(), AutomaticKillMonsterEnum.skill.id());
            CommonResponse.getUpdate(user.getId()).stopAutomaticKillMonster = true;    
        }
        
        return null;
    }

    @Override
    public SkillType type() {
        return SkillType.RecallAllTroop;
    }

}
