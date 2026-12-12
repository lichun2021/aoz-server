package com.camelgames.doomsdayserver.service.alliance;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.DeviceXpType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.NpcConfType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.ArtifactBossNodeInfo;
import com.camelgames.doomsdayserver.bean.SummonMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RallyLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRallyTroop;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.StartRallyMarchEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AntiBotCaptchaService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.OfflineMsgODManager;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.RallyLoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserCityCodeXpService;
import com.camelgames.doomsdayserver.service.UserDeviceXpService;
import com.camelgames.doomsdayserver.service.UserSwitchService;
import com.camelgames.doomsdayserver.service.ValveManager;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.AllianceRelationManager;
import com.camelgames.doomsdayserver.world.ArtifactBossNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.SummonMonsterNode;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AllianceRallyService {

    public static AllianceRallyService instance;
    public GameStorageManager storageManager;

    public AllianceRallyService() {
        instance = this;
    }

    public void startJoinRallyMarch(UserInfo user, List<Integer> list, Long fighterId, long destination, long rallyLeaderTroopId) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(destination);
        if (!targetNode.isCity()) {
            throw RPCExceptions.unknow();
        }
        TroopInfo leaderTroop = TroopService.instance.getTroopInfo(targetNode.getUserId(), rallyLeaderTroopId);
        Assertion.notNull(leaderTroop, RPCErrorType.ErrorDataError, "rally troop %d not exists", rallyLeaderTroopId);
        MapNode destNode = MapNodeManager.getInstance().getMapNodeRead(leaderTroop.getRallyNodeId());
        checkJoinRally(user, soldiers, leaderTroop, destNode);

        if (destNode.isArtifactBoss()) {
            ArtifactBossService.instance.checkArtifactBossMarchTimes(user.getId(), (ArtifactBossNode) destNode);
            TroopService.instance.addMarchLog(user.getId(), "rally_artifact", destNode.getId(), destNode.getLevel());
        } else if (destNode.isNpc4()) {
            Assertion.isTrue(NpcService.instance.canFightNpc4(user.getId(), NpcConfType.DefaultType), RPCErrorType.ErrorRedicRallyCount, "user %d no npc4 fight count left", user.getId());
            TroopService.instance.addMarchLog(user.getId(), "rally_ruin", destNode.getId(), destNode.getLevel());
        } else if (destNode.isAllianceNode()) {
            AllianceMapNode allianceMapNode = (AllianceMapNode) destNode;
            Assertion.isFalse(AllianceRelationManager.instance.isFamilyAlliance(user.getAllianceId(), allianceMapNode.getAllianceId()), RPCErrorType.ErrorAllianceFamilyAttack,
                    "user %d , alliance %d is family", user.getId(), allianceMapNode.getAllianceId());
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorAttackAllianceBuilding1, "user %d not join an alliance", user.getId());
            Assertion.isTrue(CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getMinAttackAllianceBuildingCityLevel(), RPCErrorType.ErrorAttackAllianceBuilding2,
                    "user %d level not enough ", user.getId());
        } else {
            Assertion.isFalse(AllianceRelationManager.instance.isFamilyUser(user.getId(), destNode.getUserId()), RPCErrorType.ErrorAllianceFamilyAttack, "user %d , alliance %d is family", user
                    .getId(), destNode.getUserId());
        }

        if (destNode.isCity() || destNode.isAllianceNode() || destNode.isKingdomNode() || destNode.isKingdomTower() || destNode.isViceCityNode()) {
            Assertion.isFalse(AccountService.instance.inNoviceProtect(user.getId()), RPCErrorType.ErrorInNoviceProtect, "user %d in novice protect", user.getId());
            CityBuffService.instance.addRemoveShieldLog(user.getId(), "join_rally");
            MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();
        }
        TroopService.instance.checkTroopSoldierCountLimit(user, soldiers, false, BattleService.instance.serverInCrossWar());
        TroopInfo troopInfo = TroopService.instance.startMarch(user, soldiers, fighterId, destination, MarchType.joinRally, null);
        troopInfo.setLeaderRallyTroopId(leaderTroop.getId());
        troopInfo.setLeaderRallyUserId(leaderTroop.getUserId());
        troopInfo.setRallyNodeId(leaderTroop.getRallyNodeId());
        if (destNode.isArtifactBoss()) {
            troopInfo.setUsedStamina(ArtifactBossActivityManager.instance.getStamina());
            troopInfo.setTempUsedStamina(ArtifactBossActivityManager.instance.getStamina());
            RewardService.getInstance().pay(user, GlobalType.stamina.getId(), ArtifactBossActivityManager.instance.getStamina());
        } else if (destNode.isSummonMonster()) {
            troopInfo.setUsedStamina(GlobalConf.instance.getEventMonsterCost());
            troopInfo.setTempUsedStamina(GlobalConf.instance.getEventMonsterCost());
            RewardService.getInstance().pay(user, GlobalType.stamina.getId(), GlobalConf.instance.getEventMonsterCost());
        }

        leaderTroop.addRallyPartner(troopInfo.getId(), troopInfo.getUserId());
        TroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
        TroopService.instance.update(troopInfo);
        TroopService.instance.update(leaderTroop);
        if (destNode.isNpc4()) {
            UserDeviceXpService.instance.logTroop(user.getId(), DeviceXpType.RallyRuins, troopInfo.getId());
            UserCityCodeXpService.instance.logTroop(user.getId(), DeviceXpType.RallyRuins, troopInfo.getId());
        }
    }

    public void joinRally(TroopInfo troopInfo) {
        TroopInfo leaderTroop = this.getLeaderTroop(troopInfo);
        if (leaderTroop == null || leaderTroop.getStatus() != TroopStatus.rallying) {
            TroopService.instance.withdraw(troopInfo);
        } else {
            MapNode destNode = MapNodeManager.getInstance().getMapNodeRead(leaderTroop.getRallyNodeId());
            if (destNode.isArtifactBoss()
                    && AllianceRallyService.instance.getPartnerTroops(leaderTroop).size() + 1 > ArtifactBossActivityManager.instance.getMaxRallyTroopNum()) {
                TroopService.instance.withdraw(troopInfo);
                return;
            } else if (destNode.isSummonMonster()
                    && AllianceRallyService.instance.getPartnerTroops(leaderTroop).size() + 1 > GlobalConf.instance.getSummonMonsterRallyMemberCount()) {
                TroopService.instance.withdraw(troopInfo);
                return;
            }

            troopInfo.setStartMarchTime(leaderTroop.getStartMarchTime());
            TroopService.instance.update(troopInfo);
            TroopService.instance.setTroopStatus(troopInfo, TroopStatus.rallying);

            TroopService.instance.removeMarchingTroop(troopInfo);
            TroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
            CommonResponse.addCreateView(troopInfo.getUserId(), ViewService.instance.createRallyTroopView(leaderTroop));
        }
    }

    public void checkJoinRally(UserInfo user, Map<Integer, Integer> soldiers, TroopInfo leaderTroop, MapNode destNode) {
        for (TroopInfo troop : TroopService.instance.getTroopInfoList(user.getId())) {
            if (troop.isRallyTroop() && troop.getLeaderRallyTroopId() == leaderTroop.getId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        if (leaderTroop == null || leaderTroop.getMarchType() != MarchType.rally || leaderTroop.getStatus() != TroopStatus.rallying) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (BattleService.instance.isEnemy(user.getId(), leaderTroop.getUserId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        int maxTroopNum = getMaxRallyTroopCount(alliance);
        if (destNode.isArtifactBoss()) {
            ArtifactBossActivityConf actConf = ArtifactBossActivityManager.instance.getCurrentActivity();
            Assertion.notNull(actConf, RPCErrorType.ErrorDataError, "user %d aritfact boss act is null", user.getId());
            maxTroopNum = ArtifactBossActivityManager.instance.getMaxRallyTroopNum();
        } else if (destNode.isSummonMonster()) {
            maxTroopNum = GlobalConf.instance.getSummonMonsterRallyMemberCount();
        }

        if (AllianceRallyService.instance.getPartnerTroops(leaderTroop).size() + 1 >= maxTroopNum) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallyTroopFull);
        }
        UserInfo troopUser = AccountService.instance.getUserInfo(leaderTroop.getUserId());
        int joinCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (joinCount + this.getRallySoldierCount(leaderTroop) > getMaxRallySoldierCount(troopUser)) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallySoldierFull);
        }
    }

    /**
     * 不计算"泰坦"和"丧尸部队"的单位数量
     * 
     * @param leaderTroop
     * @return
     */
    public int getRallySoldierCount(TroopInfo leaderTroop) {
        Map<Integer, Integer> soldiers = leaderTroop.getSoldiers();
        for (TroopInfo troopInfo : AllianceRallyService.instance.getPartnerTroops(leaderTroop)) {
            soldiers = GameUtility.add(soldiers, troopInfo.getSoldiers());
        }
        return WarriorConfManager.getInstance().getSoldierCount(soldiers);
    }
    
    public int getRallySoldierPopulation(TroopInfo leaderTroop) {
        Map<Integer, Integer> soldiers = leaderTroop.getSoldiers();
        for (TroopInfo troopInfo : AllianceRallyService.instance.getPartnerTroops(leaderTroop)) {
            soldiers = GameUtility.add(soldiers, troopInfo.getSoldiers());
        }
        return WarriorConfManager.getInstance().getWarriorPopulation(soldiers);
    }

    public void startRally(UserInfo user, List<Integer> list, Long fighterId, long destination, Integer rallyDuration) {
        // 检查是否向同一个目标发起了多次集结
        boolean multiRally = false;
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);

        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo troop : troops) {
            if (!TroopService.instance.isWithdraw(troop) && troop.getMarchType() == MarchType.rally && troop.getToNodeId() == destination) {
                multiRally = true;
            }
        }

        MapNode destNode = MapNodeManager.getInstance().getMapNodeRead(destination);
        if (destNode.isArtifactBoss()) {
            ArtifactBossService.instance.checkArtifactBossMarchTimes(user.getId(), (ArtifactBossNode) destNode);
            ArtifactBossNodeInfo info = ArtifactBossService.instance.findByNodeId(destination);
            if(info == null) {
            	MapNode destNodeWrite = MapNodeManager.getInstance().getMapNodeWrite(destination);
            	if(destNodeWrite.isArtifactBoss()) {
            		LoggerService.debug("startRally ArtifactBoss nodeInfo is null:{}",destination);
            		ArtifactBossService.instance.deleteArtifactBossNode((ArtifactBossNode) destNodeWrite);
            		return;
            	}
            }
//            Assertion.notNull(info, RPCErrorType.ErrorDataError, "user %d not allowed to rally no exists artifact boss", user.getId());
            AllianceChat chatMsg = ChatService.instance.addAllianceRallyArtifactBoss(user, info);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
            TroopService.instance.addMarchLog(user.getId(), "rally_artifact", destNode.getId(), destNode.getLevel());
        } else if (destNode.isSummonMonster()) {
            SummonMonsterNode summonNode = (SummonMonsterNode) destNode;
            SummonMonsterNodeInfo info = AllianceSummonService.instance.findSummonNode(summonNode.getInfoId());
            Assertion.isTrue(summonNode.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorSummonMonster5,
                    "summon monster node {}, alliance {} , user {} , alliance {}", destination, summonNode.getAllianceId(), user.getId(),
                    user.getAllianceId());
            AllianceChat chatMsg = ChatService.instance.addAllianceRallySummon(user, info);
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
            TroopService.instance.addMarchLog(user.getId(), "rally_summon", destNode.getId(), destNode.getLevel());
        } else if (destNode.isNpc4()) {
            Assertion.isTrue(NpcService.instance.canFightNpc4(user.getId(), NpcConfType.DefaultType), RPCErrorType.ErrorRedicRallyCount, "user %d no npc4 fight count left", user.getId());
            AllianceChat chatMsg = ChatService.instance.addAllianceRuinsShare(user, destNode.x(), destNode.y());
            ChatService.instance.pushAllianceChatToAlliance(chatMsg);
            OfflineMsgODManager.tryPushStartRallyRuinsMsg(user.getId(), user.getAllianceId());
            TroopService.instance.addMarchLog(user.getId(), "rally_ruin", destNode.getId(), destNode.getLevel());
        } else if (destNode.isAllianceNode()) {
            AllianceMapNode allianceMapNode = (AllianceMapNode) destNode;
            Assertion.isFalse(AllianceRelationManager.instance.isFamilyAlliance(user.getAllianceId(), allianceMapNode.getAllianceId()), RPCErrorType.ErrorAllianceFamilyAttack,
                    "user %d , alliance %d is family", user.getId(), allianceMapNode.getAllianceId());
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorAttackAllianceBuilding1, "user %d not join an alliance", user.getId());
            Assertion.isTrue(CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getMinAttackAllianceBuildingCityLevel(), RPCErrorType.ErrorAttackAllianceBuilding2,
                    "user %d level not enough ", user.getId());

            // 如果是联盟旗帜,并且处于联盟boss不能集结
            Assertion.isFalse(destNode.isAllianceFlagInBossWar(), RPCErrorType.ErrorAllianceBoss, "user:%d,nodeId:%d,allianceId:%d", user.getId(), destNode.getId(), user.getAllianceId());
        } else {
            Assertion.isFalse(AllianceRelationManager.instance.isFamilyUser(user.getId(), destNode.getUserId()), RPCErrorType.ErrorAllianceFamilyAttack, "user %d , alliance %d is family", user
                    .getId(), destNode.getUserId());
            Assertion.isTrue(!destNode.isEmpty() && !destNode.isBlock(), RPCErrorType.ErrorNoWorldBossActivity, "error destNode! destNode gid=%d",
                    destNode.getGid());
            if (!destNode.isCity()) {
                LoggerService.error("find invalid rally target!user={}, alliance={}, (x,y)=({},{}), node gid={}", user.getId(), user.getAllianceId(),
                        destNode.x(), destNode.y(), destNode.getGid());
            }
        }
        Assertion.isFalse(multiRally, RPCErrorType.ErrorRallyMultiTimesToOneNode, "user %d multi rally to node %d", user.getId(), destination);

        int joinCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (joinCount > getMaxRallySoldierCount(user)) {
            throw RPCExceptions.error(RPCErrorType.ErrorRallySoldierFull);
        }
        if (destNode.isCity() || destNode.isAllianceNode() || destNode.isKingdomNode() || destNode.isKingdomTower() || destNode.isViceCityNode()) {
            Assertion.isFalse(AccountService.instance.inNoviceProtect(user.getId()), RPCErrorType.ErrorInNoviceProtect, "user %d in novice protect", user.getId());
            CityBuffService.instance.addRemoveShieldLog(user.getId(), "start_rally");
            MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();
            if (destNode.isCity()) {
                int noticePowerLimit = UserSwitchService.instance.getUserSwitchValWithOpen(destNode.getUserId(), GlobalType.switchTroopAndBattle2.id());
                if (WarriorConfManager.getInstance().getWarriorPower(soldiers, user.getId(), fighterId) >= noticePowerLimit) {
                    OfflineMsgService.instance.recordMessage(destNode.getUserId(), NoticeType.AttackBegin, destNode.getTypeId());
                }
            } else {
                OfflineMsgService.instance.recordMessage(destNode.getUserId(), NoticeType.AttackBegin, destNode.getTypeId());
            }
        }

        TroopService.instance.checkTroopSoldierCountLimit(user, soldiers, false, BattleService.instance.serverInCrossWar());
        TroopInfo troopInfo = ArmyService.instance.createTroop(user, soldiers, fighterId, MarchType.rally);
        troopInfo.setMarchType(MarchType.rally);
        troopInfo.setToNodeId(destination);
        troopInfo.setRallyNodeId(destination);
        troopInfo.setFromNodeId(user.getCityNodeId());
        troopInfo.setStartRallyTime(Time.nowLong());
        int[] rallyDurations = destNode.isArtifactBoss() || destNode.isSummonMonster() ? GlobalConf.instance.getArtifactBossRallyDurations()
                : GlobalConf.instance.getRallyDurations();
        troopInfo.setStartMarchTime(troopInfo.getStartRallyTime() + rallyDurations[rallyDuration]);
        troopInfo.setLeaderRallyTroopId(troopInfo.getId());
        if (destNode.isArtifactBoss()) {
            troopInfo.setUsedStamina(ArtifactBossActivityManager.instance.getStamina());
            troopInfo.setTempUsedStamina(ArtifactBossActivityManager.instance.getStamina());
            RewardService.getInstance().pay(user, GlobalType.stamina.getId(), ArtifactBossActivityManager.instance.getStamina());
        } else if (destNode.isSummonMonster()) {
            troopInfo.setUsedStamina(GlobalConf.instance.getEventMonsterCost());
            troopInfo.setTempUsedStamina(GlobalConf.instance.getEventMonsterCost());
            RewardService.getInstance().pay(user, GlobalType.stamina.getId(), GlobalConf.instance.getEventMonsterCost());
        }

        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        troopInfo.setNodeSize(fromNode.getWidth(), destNode.getWidth());
        // CommonResponse.addCreateView(troopInfo.getUserId(),
        // ViewService.instance.createRallyTroopView(troopInfo));
        TroopService.instance.update(troopInfo);
        TroopService.instance.setTroopStatus(troopInfo, TroopStatus.rallying);

        TitanService.instance.checkTroopUseTitanStamina(user, troopInfo, troopInfo.getMarchType(), troopInfo.getRallyNodeId());
        FighterService.instance.FighterToTroop(user, troopInfo, fighterId);

        TroopService.instance.addOrUpdateRallyingTroopInNode(troopInfo);
        StartRallyMarchEvent event = new StartRallyMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getFromNodeId(),
                rallyDurations[rallyDuration]);
        ScheduleEventManager.instance.submit(event);
        if (destNode.isAllianceNode()) {
            AntiBotCaptchaService.instance.recordAttackAllianceNode(user.getId(), 1);
        }

        UserDeviceXpService.instance.logTroop(user.getId(), DeviceXpType.RallyRuins, troopInfo.getId());
        UserCityCodeXpService.instance.logTroop(user.getId(), DeviceXpType.RallyRuins, troopInfo.getId());

        recordRallyStartLog(user, destNode, troopInfo, soldiers, destination);

    }


    public void startRallyMarch(TroopInfo leaderTroop) {
        // 当目标联盟已经处于boss战
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(leaderTroop.getToNodeId());
        if (node.isAllianceFlagInBossWar()) {
            // TroopService.instance.safeRemoveAllianceBossTroop(leaderTroop);
            LoggerService.debug("remove rally troopId:{}", leaderTroop.getId());
            TroopService.instance.safeRemove(leaderTroop);
            return;
        }

        boolean hasPartnerTroop = false;
        List<TroopInfo> partnerTroops = AllianceRallyService.instance.getPartnerTroops(leaderTroop);

        for (TroopInfo troopInfo : partnerTroops) {
            if (troopInfo.getStatus() == TroopStatus.rallying) {
                hasPartnerTroop = true;
            }
        }

        if ((node.isArtifactBoss() || node.isSummonMonster()) && !hasPartnerTroop) {
            LoggerService.debug("remove rally troopId:{}", leaderTroop.getId());
            TroopService.instance.safeRemove(leaderTroop);
            Mails.sendRallyFailed(leaderTroop.getUserId(), node.getGid());
            return;
        }

        for (TroopInfo troopInfo : AllianceRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (troopInfo.getStatus() != TroopStatus.rallying) {
                this.removeRallyPartner(troopInfo);
            }
        }

        TroopService.instance.startMarch(leaderTroop, leaderTroop.getFromNodeId(), leaderTroop.getToNodeId(), leaderTroop.getMarchType(), null);
    }

    public int getMaxRallyTroopCount(AllianceInfo alliance) {
        if (alliance == null) {
            return 0;
        }
        return GlobalConf.instance.getInitRallyTroopCount() + AllianceTechService.instance.getTechEffectValue(alliance.getId(), TechEffectType.rallyTroopCount);
    }

    public int getMaxRallySoldierCount(UserInfo user) {
        LoggerService.debug("user {} rallyAddPer {}",user.getId(),CityService.instance.getUserEffectValue(user, TechEffectType.rallySizeAdd));
        int maxRallySoldierCount = (int)(CityService.instance.getUserEffectValue(user, TechEffectType.rallySoldierCount)*(1+ CityService.instance.getUserEffectValue(user, TechEffectType.rallySizeAdd)/ ConstantConfig.base_percent_value) );
        return maxRallySoldierCount;
    }

    public void dismissRally(UserInfo user, long troopId) {
        MapNodeManager.getInstance().lockUser(user.getId());
        TroopInfo leaderTroop = TroopService.instance.getTroopInfo(user.getId(), troopId);

        Assertion.notNull(leaderTroop, RPCErrorType.ErrorDataError, "troop %d not exists", troopId);
        Assertion.isTrue(leaderTroop.getMarchType() == MarchType.rally, RPCErrorType.ErrorDataError, "troop march type must be rally");
        Assertion.isTrue(leaderTroop.getStatus() == TroopStatus.rallying, RPCErrorType.ErrorDataError,"troop status must be rallying");
        Assertion.isTrue(leaderTroop.isRallyLeader() && leaderTroop.getUserId() == user.getId(), RPCErrorType.ErrorDataError, "user %d cann't withdraw troop %d", user.getId(), leaderTroop.getId());

        recordRallyDissmissLog(user, leaderTroop);

        TroopService.instance.withdrawAllAttackingRallyPartnerTroops(leaderTroop);
        removeRallyLeader(leaderTroop);
        TroopService.instance.safeRemove(leaderTroop);
    }

    public void removeRallyLeader(TroopInfo leaderTroop) {
        List<TroopInfo> troops = AllianceRallyService.instance.getPartnerTroops(leaderTroop);
        for (TroopInfo rallyTroop : troops) {
            TroopService.instance.returnStamina(rallyTroop);
            TroopService.instance.removeRallyTroopInNode(rallyTroop);
        }
        TroopService.instance.removeRallyTroopInNode(leaderTroop);
        leaderTroop.setLeaderRallyTroopId(TroopInfo.NO_TROOP);
        TroopService.instance.returnStamina(leaderTroop);
        TroopService.instance.update(leaderTroop);
        AllianceBattleManager.getInstance().refreshOnRemoveAttackingTroop(leaderTroop);
    }

    public void removeRallyPartner(TroopInfo partnerTroop) {
        TroopService.instance.removeRallyTroopInNode(partnerTroop);
        TroopInfo leaderTroop = getLeaderTroop(partnerTroop);
        if (leaderTroop != null) {
            leaderTroop.removeRallyPartner(partnerTroop.getId());
            TroopService.instance.update(leaderTroop);
            if (!(partnerTroop.getStatus() == TroopStatus.marching && leaderTroop.getStatus() == TroopStatus.rallying)) {
                CommonResponse.addDeleteView(partnerTroop.getUserId(), ViewRallyTroop.class, leaderTroop.getId());
            }
        }
        partnerTroop.setLeaderRallyTroopId(TroopInfo.NO_TROOP);
        TroopService.instance.update(partnerTroop);
        AllianceBattleManager.getInstance().refreshOnRemoveAttackingTroop(partnerTroop);
    }

    public boolean isUserPartner(long userId, TroopInfo leaderTroop) {
        for (TroopInfo troop : AllianceRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (troop.getUserId() == userId) {
                return true;
            }
        }
        return false;
    }

    public boolean isUnderRally(MapNode mapNode) {
        for (TroopInfo troop : TroopService.instance.getMarchingTroopList(mapNode.getId())) {
            if (BattleService.instance.isEnemy(troop, mapNode) && troop.isRallyLeader()) {
                return true;
            }
        }
        return false;
    }

    public List<TroopInfo> getPartnerTroops(TroopInfo leaderTroop) {
        if (!leaderTroop.isRallyLeader()) {
        	LoggerService.debug("getPartnerTroops error leaderTroop marchType :{},userId: {}",leaderTroop.getMarchType(),leaderTroop.getUserId());
            throw RPCExceptions.unknow();
        }
        List<TroopInfo> troops = new ArrayList<TroopInfo>();
        Map<Long, Long> rallyPartners = new LinkedHashMap<Long, Long>(leaderTroop.getRallyPartners());
        for (long troopId : rallyPartners.keySet()) {
            long userId = rallyPartners.get(troopId);
            TroopInfo partnerTroop = TroopService.instance.getTroopInfo(userId, troopId);
            if (partnerTroop != null) {
                if (BattleService.instance.isEnemy(partnerTroop.getUserId(), leaderTroop.getUserId())) {
                    LoggerService.error("rally partner user {} {} is not in alliance of leader {}", partnerTroop.getUserId(), partnerTroop.getId(), leaderTroop.getUserId());
                    continue;
                }
                troops.add(partnerTroop);
            } else {
                LoggerService.error("miss partner troop {} in rally troop {}", troopId, leaderTroop.getId());
            }
        }
        return troops;
    }

    public TroopInfo getLeaderTroop(TroopInfo partnerTroop) {
        if (!partnerTroop.isRallyPartner() && partnerTroop.getMarchType() != MarchType.reinforce) {
            throw RPCExceptions.unknow();
        }
        TroopInfo leaderTroop = TroopService.instance.getTroopInfo(partnerTroop.getLeaderRallyUserId(), partnerTroop.getLeaderRallyTroopId());
        return leaderTroop;
    }

    public void rallyReinforce(TroopInfo leaderTroop) {
        List<TroopInfo> partnerTroops = AllianceRallyService.instance.getPartnerTroops(leaderTroop);
        for (TroopInfo partnerTroop : partnerTroops) {
            this.removeRallyPartner(partnerTroop);
            CommonResponse.addDeleteView(partnerTroop.getUserId(), ViewRallyTroop.class, leaderTroop.getId());
        }
        this.removeRallyLeader(leaderTroop);
        TroopService.instance.enterReinforceNode(leaderTroop);
        for (TroopInfo partnerTroop : partnerTroops) {
            TroopService.instance.enterReinforceNode(partnerTroop);
        }

        // CommonResponse.addDeleteView(leaderTroop.getUserId(),
        // ViewRallyTroop.class, leaderTroop.getId());
    }

    private void recordRallyStartLog(UserInfo user, MapNode destNode, TroopInfo troopInfo, Map<Integer, Integer> soldiers, long destination) {
        try {
            // 记录一次集结日志
            if (ValveManager.instance.isLogRallyRecord()) {
                if (destNode.isCity() || destNode.isAllianceNode()) {
                    RallyLog log = new RallyLog();
                    log.setRallyId(troopInfo.getId());
                    log.setRallyLeaderId(user.getId());
                    log.setRallyLeaderPos(user.getCityNodeId());
                    int soldierNum = 0;
                    for (Integer num : soldiers.values()) {
                        soldierNum += num;
                    }
                    log.setRallySoldierNum(soldierNum);
                    log.setRallyTargetPos(destination);
                    log.setRallyTargetBuild(destNode.getGid());
                    if (destNode.isCity()) {
                        log.setRallyTargetId(destNode.getUserId());
                    } else if (destNode.isAllianceNode()) {
                        AllianceMapNode allianceMapNode = (AllianceMapNode) destNode;
                        log.setRallyTargetId(allianceMapNode.getAllianceId());
                    }
                    log.setRallyTargetReinforce(destNode.getDefendTroops().size());

                    int cate = (int) (troopInfo.getStartMarchTime() - troopInfo.getStartRallyTime()) / 1000 / 60;
                    log.setRallyStartTime(troopInfo.getStartRallyTime());
                    log.setRallyCancleTime(0l);
                    log.setRallyType(cate);

                    RallyLoggerService.instance.create(log);
                }
            }
        } catch (Exception e) {
            LoggerService.debug("Rally record log start rally error.", e);
        }
    }

    private void recordRallyDissmissLog(UserInfo user, TroopInfo leaderTroop) {
        try {
            // 取消玩家城市集结时，记录日志 集结玩家ID，城市坐标 被集结玩家ID，城市坐标；集结类型；集结取消时间；开始集结的时间；
            MapNode destNode = MapNodeManager.getInstance().getMapNodeRead(leaderTroop.getToNodeId());
            if (ValveManager.instance.isLogRallyRecord()) {
                if (destNode.isCity() || destNode.isAllianceNode()) {
                    RallyLog log = new RallyLog();
                    log.setRallyId(leaderTroop.getId());
                    log.setRallyLeaderId(user.getId());
                    log.setRallyLeaderPos(user.getCityNodeId());

                    log.setRallySoldierNum(0);
                    log.setRallyTargetPos(leaderTroop.getToNodeId());
                    log.setRallyTargetBuild(destNode.getGid());
                    if (destNode.isCity()) {
                        log.setRallyTargetId(destNode.getUserId());
                    } else if (destNode.isAllianceNode()) {
                        AllianceMapNode allianceMapNode = (AllianceMapNode) destNode;
                        log.setRallyTargetId(allianceMapNode.getAllianceId());
                    }
                    log.setRallyTargetReinforce(destNode.getDefendTroops().size());

                    int cate = (int) (leaderTroop.getStartMarchTime() - leaderTroop.getStartRallyTime()) / 1000 / 60;
                    log.setRallyStartTime(leaderTroop.getStartRallyTime());
                    log.setRallyCancleTime(Time.nowLong());
                    log.setRallyType(cate);

                    RallyLoggerService.instance.create(log);
                }
            }
        } catch (Exception e) {
            LoggerService.error("Rally record log error, dismiss error", e);
        }

    }

}
