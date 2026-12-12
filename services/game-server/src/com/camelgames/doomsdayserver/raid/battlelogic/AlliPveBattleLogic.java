package com.camelgames.doomsdayserver.raid.battlelogic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.BattleFieldBuffType;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPlayerDeadType;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldTroopType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlefield.DefaultBattleLogic;
import com.camelgames.doomsdayserver.battlefield.bean.BattleUnit;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMapNode;
import com.camelgames.doomsdayserver.battlefield.world.BattleFieldMarch;
import com.camelgames.doomsdayserver.battlefield.world.BattlefieldNodeBattle;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveNpcTroopExtra;
import com.camelgames.doomsdayserver.bean.alliraid.AlliPveTroopInfo;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.configs.AllianceRaidTroopConf;
import com.camelgames.doomsdayserver.configs.AllianceWarMapNodeConfManager;
import com.camelgames.doomsdayserver.configs.AllianceWarNodeConf;
import com.camelgames.doomsdayserver.configs.BattleFieldNodeConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleUpdataData;
import com.camelgames.doomsdayserver.raid.AlliancePveReplayService;
import com.camelgames.doomsdayserver.raid.AlliancePveWarService;
import com.camelgames.doomsdayserver.raid.AllianceRaidArmyService;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.raid.BattleFieldViewService;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveHeaderCaptureEvent;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveMarchFinishEvent;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveNodeBattleFinishEvent;
import com.camelgames.doomsdayserver.raid.schedule.AlliPveSpecialBuffRefreshEvent;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AlliPveTroopService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.world.WorldAlliPveWatcherManager;
import com.camelgames.doomsdayserver.world.WorldAllianceRaid;
import com.camelgames.doomsdayserver.world.WorldAllianceRaidManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AlliPveBattleLogic extends DefaultBattleLogic {
    public static AlliPveBattleLogic instance;

    public AlliPveBattleLogic() {
        instance = this;
    }

    public long getNodeId(long warId, int nodeConf) {
        WorldAllianceRaid war = WorldAllianceRaidManager.getInstance().getReadRaid(warId);
        if (war == null) {
            return 0;
        }
        return BattleFieldMapNode.toId(war.getId(), nodeConf, war.getMapIndex());
    }

    @Override
    protected long getMarchTime(long userId, long fromNodeId, long targetNodeId, Map<Integer, Integer> soldiers, MarchType marchType) {
        float marchSpeed = Float.MAX_VALUE;
        for (int type : soldiers.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(type);
            if (conf.getMoveSpeed() < marchSpeed) {
                marchSpeed = conf.getMoveSpeed();
            }
        }
        marchSpeed /= GlobalConf.instance.getMarchTimeSpeedRatio();
        BattleFieldMapNode mapNode = getReadNode(targetNodeId);
        AllianceRaid war = AllianceRaidService.instance.getRaidById(mapNode.getAllianceWarId());
        double distance = AllianceWarMapNodeConfManager.instance.distance(fromNodeId, targetNodeId, war.getCurrentMapindex());
        // float addRate = 0;
        // if (userId != UserInfo.NPC_USER) {
        // UserInfo user = AccountService.instance.getUserInfo(userId);
        // addRate += CityService.instance.getUserEffectValue(user,
        // TechEffectType.pveMarchSpeed) / ConstantConfig.base_percent_value;
        // marchSpeed *= (1 + addRate);
        //
        // }

        long marchTime = (long) ((Math.ceil(distance / marchSpeed)) * Time.Second);
        return marchTime;
    }

    @Override
    public void updateTroopUnit(BattleUnit troopUnit) {
        AlliPveTroopService.instance.update((AlliPveTroopInfo) troopUnit);
        if (troopUnit.getUserId() == UserInfo.NPC_USER) {
            return;
        }
        RequestContext.getAlliBattleUpdateUserData(troopUnit.getUserId()).usertroops = BattleFieldViewService.instance.createUserTroopView((AlliPveTroopInfo) troopUnit);
    }

    @Override
    protected void replayStartBattle(BattleFieldMapNode node, BattlefieldNodeBattle battle) {
        ViewAlliBattleUpdataData data = BattleFieldViewService.instance.createAlliBattleData(battle, false).updateData;
        AlliancePveReplayService.instance.createMessage(data, node.getAllianceWarId());
    }

    @Override
    protected void makeDefencersInBattle(BattleFieldMapNode node, BattlefieldNodeBattle battle) {
        for (long troopId : node.getDefendTroops().keySet()) {
            AlliPveTroopInfo troopInfo = AlliPveTroopService.instance.getAlliPveTroop(troopId);
            troopInfo.setTroopStatus(TroopStatus.battle);
            AlliPveTroopService.instance.update(troopInfo);
        }
    }

    @Override
    protected void replayJoinNewTroopToBattle(BattleFieldMapNode node, BattleUnit troopInfo) {
        AlliancePveReplayService.instance.createMessage(BattleFieldViewService.instance.createAddTroopUpdateData(node.getConfIndex(), troopInfo).updateData, troopInfo.getWarId());
    }

    @Override
    protected void sendUserJoinBattleMessage(BattleFieldMapNode node, BattleUnit troopUnit) {
        WorldMessageManager.instance.send(troopUnit.getUserId(), BattleFieldViewService.instance.createJoinBattleData(node.getId(), node.getBattleId()));
    }

    private int getArmyId(BattleData initBattleData, BattleUnit troopInfo) {
        long userId = troopInfo.getUserId();
        WorldUser user = WorldUserManager.getInstance().getUserRead(troopInfo.getUserId());
        int armyId = -1;
        for (BattleArmyData armyData : initBattleData.snapData.armies) {
            if (userId == UserInfo.NPC_USER) {
                if (armyData.getSourceId() == UserInfo.NPC_USER) {
                    armyId = armyData.getId();
                    break;
                }
            } else {
                if (armyData.getSourceId() == user.getAllianceId()) {
                    armyId = armyData.getId();
                    break;
                }
            }
        }
        return armyId;
    }

    @Override
    public BattleTroopData buildBattleTroopData(BattlefieldNodeBattle battle, BattleFieldMapNode mapNode, BattleUnit troopInfo) {
        long userId = troopInfo.getUserId();
        int armyId = getArmyId(battle.getCurrentBattleData(), troopInfo);
        int arrivedFrame = (int) Math.max(0, ((troopInfo.getEndMarchTime() - battle.getStartTime()) / ConstantConfig.battle_frame_time));
        TroopFormation formation = TroopFormation.createFloatNpcFormation(troopInfo.getUserId(), troopInfo.getFormationSoldiers());
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = troopInfo.getBattleUnitId();
        troopData.userId = troopInfo.getUserId();
        troopData.userView = createBattleDataUserView(troopInfo);
        troopData.armyId = armyId;
        if (userId != UserInfo.NPC_USER) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(troopInfo.getUserId());
            troopData.armySourceId = user.getAllianceId();
        } else {
            troopData.armySourceId = UserInfo.NPC_USER;
        }
        troopData.arriveTime = troopInfo.getEndMarchTime();
        troopData.arriveFrame = arrivedFrame;
        boolean isEnemy = isEnemy(mapNode, troopInfo.getUserId());
        troopData.isAttack = isEnemy;
        BattleFieldPosition pos = isEnemy ? BattleFieldPosition.bottom : BattleFieldPosition.top;
        formation.buildData(troopData, pos);
        return troopData;
    }

    @Override
    public BattleUnit getBattleUnit(Long trId) {
        return AlliPveTroopService.instance.getAlliPveTroop(trId);
    }

    @Override
    protected void replayLeaveNode(BattleFieldMapNode fromNode, BattleUnit troopUnit) {
        ViewAlliBattleUpdataData res = BattleFieldViewService.instance.createRemoveTroopMessage((int) fromNode.getConfIndex(), troopUnit.getBattleUnitId()).updateData;
        AlliancePveReplayService.instance.createMessage(res, fromNode.getAllianceWarId());

    }

    @Override
    protected void sendRemoveMarchFromNodeInBattle(BattleFieldMapNode node, BattleUnit troop) {
        if (node.getId() == troop.getToNodeId()) {
            AlliPveMarchingService.instance.sendInBattleRemoveTroop(node, troop);
        }

    }

    @Override
    protected void submitBattleFinishEvent(BattlefieldNodeBattle battle, boolean quickFight) {
        if (quickFight) {
            LoggerService.debug("start quickly battle{},threadName:{}", battle.getId(), Thread.currentThread().getName());
            AlliPveNodeBattleFinishEvent event = new AlliPveNodeBattleFinishEvent(battle, Time.nowLong());
            ScheduleEventManager.instance.submit(event);
        } else {
            AlliPveNodeBattleFinishEvent event = new AlliPveNodeBattleFinishEvent(battle, battle.getFinishTime());
            ScheduleEventManager.instance.submit(event);
        }
    }

    @Override
    protected void replayRemoveTroop(BattleFieldMapNode node, long userId) {
        ViewAlliBattleUpdataData res = BattleFieldViewService.instance.createRemoveTroopMessage(node.getConfIndex(), userId).updateData;
        AlliancePveReplayService.instance.createMessage(res, node.getAllianceWarId());

    }

    @Override
    protected void onEnterNode(BattleFieldMapNode node, BattleUnit troop) {
        if (troop.getTroopType() == BattleFieldTroopType.pve_npc) {
            // npc 进入节点,启动下次行动的定时器
            AlliPveNpcTroopExtra npcExtra = AlliPveTroopService.instance.getAlliPveExtra(troop.getBattleUnitId());
            AllianceRaidTroopConf raidTroopConf = BattleFieldNodeConfManager.instance.getRaidTroopById(npcExtra.getConfId());
            long nextMoveTime = npcExtra.getNextMoveTime();
            long newNextMoveTime = Time.nowLong() + raidTroopConf.getMoveInterval() * Time.Second;
            // 首次进入 如果还没有执行过自动移动,不设置nextTime
            if (npcExtra.getLastMoveTime() > 0) {
                if (newNextMoveTime > nextMoveTime) {
                    npcExtra.setNextMoveTime(newNextMoveTime);
                    AlliPveTroopService.instance.updateNpcExtra(npcExtra);
                }

            }
            AllianceWarNodeConf nodeConf = AllianceWarMapNodeConfManager.instance.getNodeConf(node.getMapIndex(), node.getConfIndex());
            if (nodeConf.isLeftHeader()) {
                // 攻占了玩家大本营
                ScheduleEventManager.instance.submit(new AlliPveHeaderCaptureEvent(false, node.getId(), node.getAllianceWarId()));
            }
        } else {
            AllianceWarNodeConf nodeConf = AllianceWarMapNodeConfManager.instance.getNodeConf(node.getMapIndex(), node.getConfIndex());
            if (nodeConf.isRightHeader()) {
                // 攻占了玩家大本营
                ScheduleEventManager.instance.submit(new AlliPveHeaderCaptureEvent(true, node.getId(), node.getAllianceWarId()));
            }
        }
    }

    @Override
    protected void replayAddTroop(BattleFieldMapNode node, BattleUnit troop) {
        AlliancePveReplayService.instance.createMessage(BattleFieldViewService.instance.createAddTroopUpdateData(node.getConfIndex(), troop).updateData, troop.getWarId());
    }

    @Override
    protected void onBuffBomb(BattleUnit troop, BattleFieldMapNode node) {
        if (troop.getUserId() != UserInfo.NPC_USER) {
            Map<Integer, Integer> woundSoldiers = troop.getSoldiers();
            AllianceRaidArmy army = AllianceRaidArmyService.instance.getRaidArmy(troop.getUserId());
            army.addWoundedSoldier(woundSoldiers);
            AllianceRaidArmyService.instance.update(army);

            // 发送阵亡消息
            troop.setSoldiers(new HashMap<Integer, Integer>());
            troop.setFighterId(0);
            AlliPveMarchingService.instance.loseTroop(troop, node.getId());

            RPCUpdateAlliBattle.Response response = BattleFieldViewService.instance.createPlayerDeadMessage(Lists.newArrayList(troop), node, BattleFieldPlayerDeadType.Bomb);
            List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(node.getAllianceWarId());
            WorldMessageManager.instance.send(allPlayers, response);
        }

    }

    @Override
    protected void onNodeBuffShow(BattleFieldMapNode node) {
        // 录像
        Response response = BattleFieldViewService.instance.createShowBuffMessage(node);
        ViewAlliBattleUpdataData res = response.updateData;
        AlliancePveReplayService.instance.createMessage(res, node.getAllianceWarId());

        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(node.getAllianceWarId());
        WorldMessageManager.instance.send(allPlayers, response);

    }

    @Override
    protected void onNodeBuffHide(BattleFieldMapNode node) {
        // 录像
        Response response = BattleFieldViewService.instance.createHideBuffMessage(node);
        ViewAlliBattleUpdataData res = response.updateData;
        AlliancePveReplayService.instance.createMessage(res, node.getAllianceWarId());

        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(node.getAllianceWarId());
        WorldMessageManager.instance.send(allPlayers, response);

        if (node.hasWaitingBuffType(BattleFieldBuffType.Bomb)) {
            ScheduleEventManager.instance.submit(new AlliPveSpecialBuffRefreshEvent(node.getAllianceWarId(), node.getId()));
        }
    }

    @Override
    public void headQurarterCapture(boolean isWin, BattleFieldMapNode node) {
        AllianceRaid raid = AllianceRaidService.instance.getRaidById(node.getAllianceWarId());
        if (!isWin) {
            AlliancePveWarService.instance.losePveWar(raid);
        } else {
            AlliancePveWarService.instance.winPveWar(raid);
        }

    }

    // 战斗场景需要的属性
    @Override
    public ViewUserSimple createBattleDataUserView(BattleUnit troop) {
        long userId = troop.getUserId();
        ViewUserSimple viewUser = BattleFieldViewService.instance.createSimpleUserInfo(troop);
        if (userId == UserInfo.NPC_USER) {
            viewUser.armySourceId = UserInfo.NPC_USER;
            return viewUser;
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(troop.getUserId());
            viewUser.battleTechs = getBattleTechs(troop.getUserId(), troop);
            viewUser.power = user.getPower();
            viewUser.armySourceId = user.getBattleArmySourceId();
            return viewUser;
        }
    }

    public List<Integer> getBattleTechs(long userId, BattleUnit troop) {
        List<Integer> battleTechs = BattleService.instance.getBattleEffects(userId, true);
        Map<Integer, Integer> techMap = GameUtility.convertIntListToMap(battleTechs);
        int hpEffect = troop.getBuffValue(BattleFieldBuffType.Hp);
        for (TechEffectType type : TechEffectType.hpTypes) {
            GameUtility.addAnyValue(techMap, type.id(), hpEffect);
        }
        int attEffect = troop.getBuffValue(BattleFieldBuffType.Attack);
        for (TechEffectType type : TechEffectType.attTypes) {
            GameUtility.addAnyValue(techMap, type.id(), attEffect);
        }
        if (troop.getFighterId() > 0) {
            Fighter fighter = FighterService.instance.getUserFighterById(userId, troop.getFighterId());
            if (fighter != null) {
                Map<Integer, Integer> fighterEffects = FighterService.instance.getFighterEffects(userId, troop.getFighterId());
                techMap = GameUtility.add(techMap, fighterEffects);
            }
        }
        return GameUtility.convertMapToIntList(techMap);
    }

    @Override
    protected long getHeadQuarterNode(long userId, long warId) {
        return AlliancePveWarService.instance.getHeadQuarterNode(userId, warId);
    }

    public void headQurarterCaptureForFailed(boolean isWin, BattleFieldMapNode node) {
        AllianceRaid raid = AllianceRaidService.instance.getRaidById(node.getAllianceWarId());

        // 删除所有npc_troop,重置用户troop
        Map<Long, AlliPveTroopInfo> warTroop = AlliPveTroopService.instance.getCurrentWarTroopMapWrite(raid.getId());
        List<Long> attackers = new ArrayList<Long>();
        for (AlliPveTroopInfo troop : warTroop.values()) {
            if (troop.getUserId() != UserInfo.NPC_USER) {
                attackers.add(troop.getUserId());
            }
        }
        LoggerService.debug("headQurarterCaptureForFailed failed isWin:{},nodeId:{},raidId:{},users:{},currentStage:{},warId:{}", isWin, node.getId(),
                raid.getId(), JsonUtils.toString(attackers), raid.getCurrentMapindex(), node.getAllianceWarId());
        AlliancePveWarService.instance.losePveWar(raid);

    }

    @Override
    protected void onAddUserBuff(int bfType, double effect, long userId, long nodeId, BattleUnit troopInfo) {
        RPCUpdateAlliBattle.Response response = BattleFieldViewService.instance.createAddUserBuffMessage(userId, bfType, effect, BattleFieldMapNode.toNodeIndex(nodeId), troopInfo);
        List<Long> allPlayers = WorldAlliPveWatcherManager.getInstance().getWatchersInWar(troopInfo.getWarId());
        WorldMessageManager.instance.send(allPlayers, response);
    }

    @Override
    protected void submitMarchFinishEvent(BattleFieldMarch march) {
        // 创建军队到达事件
        long delay = march.getEndMarchTime() - Time.nowLong();
        if (delay <= 0) {
            ScheduleEventManager.instance.submit(new AlliPveMarchFinishEvent(march.getUserId(), march.getTo(), 0, march.getId()));
        } else {
            ScheduleEventManager.instance.submit(new AlliPveMarchFinishEvent(march.getUserId(), march.getTo(), delay, march.getId()));
        }
    }

    @Override
    protected void sendAddMarchMessage(BattleFieldMapNode mapNode, BattleUnit troopUnit) {
        AlliPveMarchingService.instance.sendAlliBattleAddTroopMessage(mapNode, (AlliPveTroopInfo) troopUnit);
    }

    @Override
    protected void replayStartMarch(BattleFieldMarch march, boolean create) {
        if (create) {
            if (march.getFrom() != march.getTo()) {
                ViewAlliBattleUpdataData message = BattleFieldViewService.instance.createAddMarchMessage(march).updateData;
                AlliancePveReplayService.instance.createMessage(message, march.getWarId());
            }
        } else {
            ViewAlliBattleUpdataData message = BattleFieldViewService.instance.createUpdateMarchMessage(march).updateData;
            AlliancePveReplayService.instance.createMessage(message, march.getWarId());
        }

    }

    @Override
    protected void replayRemoveMarch(BattleUnit troop, BattleFieldMarch marching) {
        if (marching != null) {
            ViewAlliBattleUpdataData res = BattleFieldViewService.instance.createRemoveMarchData(marching).updateData;
            AlliancePveReplayService.instance.createMessage(res, troop.getWarId());
        }

    }

    @Override
    public BattleUnit getBattleUnitByUserId(long firstAttackerId) {
        return AlliPveTroopService.instance.getAlliPveTroopByUser(firstAttackerId);
    }

    @Override
    public void loseTroop(BattleUnit troopInfo, BattleFieldMapNode mapNode) {
        AlliPveMarchingService.instance.loseTroop(troopInfo, mapNode.getId());
    }

    public void lockRelateNodes(long nodeId) {
        getNodeManager().lockRelateNodes(nodeId);
    }

}
