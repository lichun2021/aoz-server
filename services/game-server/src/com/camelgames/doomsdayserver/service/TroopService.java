package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.CrossOptimizeManager;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.DeviceXpType;
import com.camelgames.doomsdayserver.GameEnums.DiligenceType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.NpcConfType;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.GameEnums.SpyResult;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.Segment;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.ServerEnums.MarchTimeType;
import com.camelgames.doomsdayserver.ServerEnums.NewBattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.AllianceBossNpcInfo;
import com.camelgames.doomsdayserver.bean.AllianceBossState;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.NpcNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserAllianceBoss;
import com.camelgames.doomsdayserver.bean.UserDailyTransport;
import com.camelgames.doomsdayserver.bean.UserHighEnergeOre;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPveInfo;
import com.camelgames.doomsdayserver.bean.UserTransportLimit;
import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.bean.ZombieTech;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomWar;
import com.camelgames.doomsdayserver.bean.mail.ReinforceUser;
import com.camelgames.doomsdayserver.configs.AllianceBuildingCarnivalConf;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.FarmPointConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HighEnergeOreFarmConf;
import com.camelgames.doomsdayserver.configs.RemKillBaseConf;
import com.camelgames.doomsdayserver.configs.SpyLimitConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.TransportLimitConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.LogItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBossGlobalState;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.royalwar.RoyalWarService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishFarmHighEnergeOreEvent;
import com.camelgames.doomsdayserver.schedule.FinishMarchEvent;
import com.camelgames.doomsdayserver.schedule.RefreshFarmEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.TroopDeleteEvent;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBossWarManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceRallyService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSummonService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.path.BigMapManager;
import com.camelgames.doomsdayserver.service.path.Int2;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalRobService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.world.AllianceBattleManager;
import com.camelgames.doomsdayserver.world.AllianceCarnivalCityNode;
import com.camelgames.doomsdayserver.world.AllianceCityNode;
import com.camelgames.doomsdayserver.world.AllianceMapNode;
import com.camelgames.doomsdayserver.world.AlliancePortalManager;
import com.camelgames.doomsdayserver.world.AllianceRelationManager;
import com.camelgames.doomsdayserver.world.Battle;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.MapNodeTroopManager;
import com.camelgames.doomsdayserver.world.MapZone;
import com.camelgames.doomsdayserver.world.MarchingTroop;
import com.camelgames.doomsdayserver.world.MarchingTroopManager;
import com.camelgames.doomsdayserver.world.Npc6Node;
import com.camelgames.doomsdayserver.world.NpcNode;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.SummonMonsterNode;
import com.camelgames.doomsdayserver.world.TowerManager;
import com.camelgames.doomsdayserver.world.TreasureNode;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceBossNpcManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldBattleManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

public class TroopService {
    public static TroopService instance;
    public GameStorageManager storageManager;

    public TroopService() {
        instance = this;
    }

    public List<TroopInfo> getTroopInfoList(long userId) {
        if (userId == UserInfo.NPC_USER) {
            return new ArrayList<TroopInfo>();
        }
        return storageManager.query(TroopInfo.class, userId);
    }

    public Map<Long, ReinforceUser> getReinforceUserViewList(long nodeId) {
        Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap();
        for (TroopInfo troop : TroopService.instance.getDefendTroopList(nodeId)) {
            ReinforceUser tempUser = new ReinforceUser();
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(troop.getUserId());
            tempUser.setUserId(worldUser.getId());
            tempUser.setName(worldUser.getName());
            tempUser.setLevel(worldUser.getLevel());
            tempUser.setCustomIcon(worldUser.getCustomIcon());
            tempUser.setSystemIcon(worldUser.getSystemIcon());
            tempUser.setSoliders(troop.getSoldiers());
            //            if (PetService.instance.soldiersConstainsPet(troop.getSoldiers())) {
            //                tempUser.setPet(PetService.instance.getSpyPetList(troop.getUserId()));
            //                tempUser.setPetSkills(PetService.instance.getSpyPetSkillList(troop.getUserId()));
            //                tempUser.setPetName(PetService.instance.getSpyPetName(troop.getUserId()));
            //            }
            tempUser.setBadgeBuffs(UserBadgeBuffService.instance.getSpyBadgeBuffList(troop.getUserId()));
			tempUser.setFullData(1);
            tempUser.setCityLevel(CityService.instance.getCityLevel(troop.getUserId()));
            reinforceUser.put(worldUser.getId(), tempUser);
        }
        return reinforceUser;
    }

    public List<TroopInfo> getWaitingAttackTroopList(long nodeId) {
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        List<TroopInfo> ret = new ArrayList<TroopInfo>();
        for (Entry<Long, Long> entry : node.getWaitingAttackTroops().entrySet()) {
            TroopInfo troop = TroopService.instance.getTroopInfo(entry.getValue(), entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found waiting attack troop {} {} in {}", entry.getValue(), entry.getKey(), nodeId);
                MapNodeTroopManager.removeWaitingAttackTroop(node.getId(), entry.getKey(), null);
            }
        }
        return ret;
    }

    public List<TroopInfo> getDefendTroopList(long nodeId) {
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        List<TroopInfo> ret = new ArrayList<TroopInfo>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            TroopInfo troop = TroopService.instance.getTroopInfo(entry.getValue(), entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found defend troop {} {} in {}", entry.getValue(), entry.getKey(), nodeId);
                MapNodeTroopManager.removeDefendingTroop(node.getId(), entry.getKey());
            }
        }
        return ret;
    }

    public List<TroopInfo> getMarchingTroopList(long nodeId) {
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(nodeId);
        List<TroopInfo> ret = new ArrayList<TroopInfo>();
        for (Entry<Long, Long> entry : node.getMarchingTroops().entrySet()) {
            TroopInfo troop = TroopService.instance.getTroopInfo(entry.getValue(), entry.getKey());
            if (troop != null) {
                ret.add(troop);
            } else {
                LoggerService.error("not found marching troop {] {} in {}", entry.getValue(), entry.getKey(), nodeId);
                MapNodeTroopManager.removeMarchingTroop(node.getId(), entry.getKey());
            }
        }
        return ret;
    }

    public TroopInfo getTroopInfo(long userId, long troopId) {
        TroopInfo troop = storageManager.get(TroopInfo.class, userId, TroopInfo.getTroopDBId(troopId));
        if (troop == null) {
            LoggerService.debug("troop not found userId {} troopId {}", userId, troopId);
        }
        return troop;
    }

    public List<TroopInfo> getReinforceTroops(long uid) {
        List<TroopInfo> list = getTroopInfoList(uid);
        List<TroopInfo> result = new ArrayList<TroopInfo>();
        for (TroopInfo t : list) {
            if (t.getMarchType() == MarchType.reinforce) {
                result.add(t);
            }
        }

        return result;
    }

    public void delete(TroopInfo troopInfo) {
        if (LoggerService.isDebugEnabled()) {
            StackTraceElement[] traceElements = new RuntimeException().getStackTrace();
            int threadStep = 6;
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < threadStep && i < traceElements.length; ++i) {
                sb.append(traceElements[i].toString());
                sb.append(" ");
            }
            LoggerService.debug("remove troopInfo {}, user {}, contextName {}, thread {}, when {}",
                    troopInfo.getId(), troopInfo.getUserId(), RequestContext.getCurrentContextName(), Thread.currentThread().getId(),
                    sb.toString());
        }
        if (troopInfo.getSafeRemoveServerId() > 0) {
            Assertion.isTrue(troopInfo.getSafeRemoveServerId() == ConstantConfig.server_id, RPCErrorType.ErrorDataError,
                    "user %d troop %d safeserver %d not in current server %d", troopInfo.getUserId(), troopInfo.getId(), troopInfo.getSafeRemoveServerId(),
                    ConstantConfig.server_id);
        }
        storageManager.delete(troopInfo);
        if (!troopInfo.isCrownMarch()) {
            CommonResponse.addDeleteView(troopInfo.getUserId(), ViewTroop.class, troopInfo.getId());
            GoldFarmerService.instance.logMarch(troopInfo, false);
        }
        TroopDeleteEvent.deleteTroop(troopInfo);
    }

    public void update(TroopInfo troopInfo) {
        storageManager.update(troopInfo);
        if (!troopInfo.isCrownMarch()) {
            if (Bootstrap.isStarted()) {
                CommonResponse.addUpdateView(troopInfo.getUserId(), ViewService.instance.createTroopView(troopInfo));
                if (troopInfo.isRallyLeader()) {
                    for (TroopInfo partnerTroop : AllianceRallyService.instance.getPartnerTroops(troopInfo)) {
                        if (troopInfo.getStatus() == partnerTroop.getStatus()) {
                            CommonResponse.addUpdateView(partnerTroop.getUserId(), ViewService.instance.createRallyTroopView(troopInfo));
                        }
                    }
                }
            }
        }
    }

    public void create(TroopInfo troopInfo) {
        troopInfo.setSafeRemoveServerId(ConstantConfig.server_id);
        storageManager.create(troopInfo);
        if (troopInfo.getMarchType() != MarchType.allianceNpc && troopInfo.getMarchType() != MarchType.crownMarch) {
            UserInfo userInfo = AccountService.instance.getUserInfo(troopInfo.getUserId());
            if (userInfo != null) {
                if (userInfo.isJumpedCrossWar()) {
                    Assertion.isTrue(userInfo.getJumpedServerId() == ConstantConfig.server_id, "user %d is jumped to svr %d, but create troop in svr %d",
                            userInfo.getId(), userInfo.getJumpedServerId(), ConstantConfig.server_id);
                } else {
                    Assertion.isTrue(userInfo.getFromServerId() == ConstantConfig.server_id, "user %d local_svr %d, but create troop in svr %d",
                            userInfo.getId(), userInfo.getFromServerId(), ConstantConfig.server_id);
                }
            }
        }

        if (!troopInfo.isCrownMarch()) {
            CommonResponse.addCreateView(troopInfo.getUserId(), ViewService.instance.createTroopView(troopInfo));
            GoldFarmerService.instance.logMarch(troopInfo, true);
        }
    }

    private boolean isAllianceBoss(long userId, MapNode fromNode, MapNode targetNode) {
        boolean isAllianceBoss = false;
        if (targetNode.isAllianceFlagInBossWar()) {
            if (userId != UserInfo.NPC_USER) {
                isAllianceBoss = true;
            }

        } else if (fromNode.isAllianceFlagInBossWar()) {
            if (userId != UserInfo.NPC_USER) {
                if (!BattleService.instance.isEnemy(userId, fromNode)) {
                    isAllianceBoss = true;
                }
            }
        }
        return isAllianceBoss;
    }

    private float getTroopBaseSpeed(Map<Integer, Integer> soldiers) {
        float marchSpeed = Float.MAX_VALUE;
        for (int type : soldiers.keySet()) {
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(type);
            if (conf.getMoveSpeed() < marchSpeed) {
                marchSpeed = conf.getMoveSpeed();
            }
        }
        return marchSpeed;
    }

    public float computeMarchSpeed(long userId, Map<Integer, Integer> soldiers, MarchType marchType, boolean cityReinforce) {
        float marchSpeed = Float.MAX_VALUE;
        if (marchType == MarchType.spy || marchType == MarchType.visitNpc) {
            marchSpeed = GlobalConf.instance.getSpyMarchSpeed();
        } else if (marchType == MarchType.transport) {
            marchSpeed = GlobalConf.instance.getTransportMarchSpeed();
        } else if (marchType == MarchType.crownMarch) {
            marchSpeed = GlobalConf.instance.getCrownMarchSpeed();
        } else {
            marchSpeed = getTroopBaseSpeed(soldiers);
        }
        marchSpeed /= GlobalConf.instance.getMarchTimeSpeedRatio();
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        float addRate = 0;
        if (userId != UserInfo.NPC_USER) {
            addRate = CityService.instance.getUserEffectValue(userInfo, TechEffectType.marchSpeed) / ConstantConfig.base_percent_value;
        }

        if (marchType == MarchType.npc || marchType == MarchType.attackActMonster || marchType == MarchType.attackWaterMonster
                || marchType == MarchType.attackNpc6 || marchType == MarchType.attackSummonMonster || marchType == MarchType.remKill) {
            addRate += CityService.instance.getUserEffectValue(userInfo, TechEffectType.pveMarchSpeed) / ConstantConfig.base_percent_value;
        }

        if (cityReinforce) {
            addRate += CityService.instance.getUserEffectValue(userInfo, TechEffectType.reinforceCityMarchSpeed) / ConstantConfig.base_percent_value;
        }

        if (marchType == MarchType.spy || marchType == MarchType.visitNpc) {
            //侦查塔20级要提高行军速度
            addRate += CityService.instance.getUserEffectValue(userInfo, TechEffectType.spyMarchSpeed) / ConstantConfig.base_percent_value;
        }

        marchSpeed *= (1 + addRate);
        return marchSpeed;
    }

    /**
     * 当withdraw=true的时候，pathNodes为已经设置好的路径信息
     */
    public int getMarchTime(long userId, MapNode fromNode, MapNode targetNode, Map<Integer, Integer> soldiers, MarchType marchType, List<Integer> pathNodes,
            boolean withdrawWithOldPath, boolean viceBlackLand) {
        float marchSpeed = Float.MAX_VALUE;
        if (marchType != MarchType.attackWorldBoss && marchType != MarchType.attackWorldBossNew) {
            if (isAllianceBoss(userId, fromNode, targetNode)) {
                marchSpeed = GlobalConf.instance.getAllianceBossMarchRate();
            } else {
                boolean cityReinforce = targetNode.isCity() && marchType == MarchType.reinforce;
                marchSpeed = computeMarchSpeed(userId, soldiers, marchType, cityReinforce);
            }
            if (marchType == MarchType.remKill || marchType == MarchType.challengeNpc4) {
                marchSpeed *= GlobalConf.instance.getRemKillSpeedRate();
            }
        }

        if (marchType == MarchType.spy) {
            return getSpyMarchTime(userId, marchSpeed, fromNode, targetNode, viceBlackLand);
        } else if(marchType == MarchType.crownMarch){
            return getCrownMarchTime(userId, marchSpeed, fromNode, targetNode);
        }else {
            Int2 from = new Int2(-1, -1);
            Int2 target = new Int2(-1, -1);
            List<Int2> path = new ArrayList<Int2>();
            double[] distance = new double[2];

            TroopService.instance.computePath(fromNode, targetNode, withdrawWithOldPath, pathNodes, from, target, path, distance, viceBlackLand);
            if (path.size() < 2) {
                LoggerService.error("can not find path!from=" + from.toString() + ", to=" + target.toString(),
                        new RuntimeException());
                return Integer.MAX_VALUE;
            }
            double totalDistance = distance[0];
            double blacklandDistance = distance[1];
            int marchTime = 0;
            if (MarchType.attackWorldBoss == marchType || MarchType.attackWorldBossNew == marchType) {
                marchTime = (int) (GlobalConf.instance.getWorldBossAttackMarchTime() * Time.Second);
            } else if(MarchType.npc == marchType){
                marchTime = (int) (computeMarchTime(marchSpeed, totalDistance, blacklandDistance) / GlobalConf.instance.getPveMarchtimeRate());
            }else if(MarchType.visitNpc == marchType){
                marchTime = (int) (GlobalConf.instance.getVisitNpcMarchTime() * Time.Second);
            }else if(MarchType.UraniumMonster == marchType) {
            	marchTime = GlobalConf.instance.getUraniumMonsterMoveTime() * 1000;
            }
            else
            {
                marchTime = (int) computeMarchTime(marchSpeed, totalDistance, blacklandDistance);
            }

            LoggerService.debug("user {} from {} to {} marchtype {} speed {} marchTime {} distance {} blacklandDistance {}", userId, from.toString(),
                    target.toString(), marchType, marchSpeed, marchTime, totalDistance, blacklandDistance);
            if (!withdrawWithOldPath) {
                pathNodes.clear();
                for (int i = 1; i < path.size() - 1; ++i) {
                    Int2 nodePos = path.get(i);
                    pathNodes.add((int) MapNode.toId(nodePos.x, nodePos.y));
                }
            }

            if (marchType == MarchType.allianceNpc) {
                marchTime = getAllianceBossFlagMarchTime(marchTime);
            }
            return marchTime;
        }
    }

    public double computeMarchTime(float marchSpeed, double totalDistance, double blacklandDistance) {
        return (10
                + Math.ceil((totalDistance - blacklandDistance) / marchSpeed + blacklandDistance / (GlobalConf.instance.getBlacklandSpeedRate() * marchSpeed)))
                * Time.Second;
    }

    private int getAllianceBossFlagMarchTime(int marchTime) {
        if (marchTime > GlobalConf.instance.getAllianceBossFlagMonsterTimeMax()) {
            int dt = GlobalConf.instance.getAllianceBossFlagMonsterTimeMax() - GlobalConf.instance.getAllianceBossFlagMonsterTimeMin();
            return (int) (GlobalConf.instance.getAllianceBossFlagMonsterTimeMin() + Math.random() * dt);
        } else {
            return marchTime;
        }
    }

    public void computePath(MapNode fromNode, MapNode targetNode, boolean withdrawWithOldPath, List<Integer> oldPathNodes, Int2 from, Int2 target,
            List<Int2> path, double[] distance, boolean viceBlackLand) {
        from.x = fromNode.x();
        from.y = fromNode.y();
        target.x = targetNode.x();
        target.y = targetNode.y();
        from.x += fromNode.getWidth() / 2;
        from.y += fromNode.getHeight() / 2;
        target.x += targetNode.getWidth() / 2;
        target.y += targetNode.getHeight() / 2;
        
        path.clear();
        if (!withdrawWithOldPath) {
            path.addAll(BigMapManager.instance.getJPSSubgoalCombinePath(from, target));
        } else {
            path.add(from);
            for (int nodeId : oldPathNodes) {
                int x = MapNode.idToX(nodeId);
                int y = MapNode.idToY(nodeId);
                path.add(new Int2(x, y));
            }
            path.add(target);
        }
        if (path.size() < 2) {
            return;
        }
        distance[0] = WorldMapManager.instance.computeDistance(path);
        distance[1] = WorldMapManager.instance.computeBlacklandDistance(path, viceBlackLand);
    }

    private int getSpyMarchTime(long userId, float marchSpeed, MapNode fromNode, MapNode targetNode, boolean viceBlackLand) {
        double fromX = fromNode.x() + 0.5f * fromNode.getWidth();
        double fromY = fromNode.y() + 0.5f * fromNode.getHeight();
        double targetX = targetNode.x() + 0.5f * targetNode.getWidth();
        double targetY = targetNode.y() + 0.5f * targetNode.getHeight();
        double distance = Segment.distance(fromX, fromY, targetX, targetY);
        double blacklandDistance = WorldMapManager.instance.computeBlacklandDistance(new Segment(fromX, fromY, targetX, targetY), viceBlackLand);
        int marchTime = (int) computeMarchTime(marchSpeed, distance, blacklandDistance);

        LoggerService.debug("user {} from {} to {} marchtype {} speed {} marchTime {} distance {} blacklandDistance {}", userId, fromX + "," + fromY,
                targetX + "," + targetY, MarchType.spy, marchSpeed, marchTime, distance, blacklandDistance);
        return marchTime;
    }
    
    
    private int getCrownMarchTime(long userId, float marchSpeed, MapNode fromNode, MapNode targetNode) {
        double fromX = fromNode.x() + 0.5f * fromNode.getWidth();
        double fromY = fromNode.y() + 0.5f * fromNode.getHeight();
        double targetX = targetNode.x() + 0.5f * targetNode.getWidth();
        double targetY = targetNode.y() + 0.5f * targetNode.getHeight();
        double distance = Segment.distance(fromX, fromY, targetX, targetY);
//        double blacklandDistance = WorldMapManager.instance.computeBlacklandDistance(new Segment(fromX, fromY, targetX, targetY));
        int marchTime = (int) ((10 + Math.ceil(distance  / marchSpeed))* Time.Second);

        LoggerService.debug("user {} from {} to {} marchtype {} speed {} marchTime {} distance {} ", userId, fromX + "," + fromY,
                targetX + "," + targetY, MarchType.spy, marchSpeed, marchTime, distance);
        return marchTime;
    }

    public List<Int2> getJPSMarchPath(int fromX, int fromY, int toX, int toY) {
        List<Int2> path = BigMapManager.instance.getJPSPath(new Int2(fromX, fromY), new Int2(toX, toY));
        return path;
    }

    public void startTroop(TroopInfo troopInfo) {
        MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopWrite(troopInfo.getId());
        boolean create = marchingTroop == null;
        if (create) {
            marchingTroop = new MarchingTroop();
            marchingTroop.setId(troopInfo.getId());
        } else if (marchingTroop.isDeleted()) {
            marchingTroop.recreate();
        }

        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setFrom(troopInfo.getFromNodeId());
        marchingTroop.setUserId(troopInfo.getUserId());
        marchingTroop.setMarchTime(troopInfo.getMarchTime());
        marchingTroop.setTo(troopInfo.getToNodeId());
        marchingTroop.setMarchType(troopInfo.getMarchType());
        marchingTroop.setFormationData(troopInfo.getFormationData());
        marchingTroop.setPower(WarriorConfManager.getInstance().getWarriorPower(troopInfo.getSoldiers(), troopInfo.getUserId(), troopInfo.getFighterId()));
        marchingTroop.setWithdrawing(TroopService.instance.isWithdraw(troopInfo));
        marchingTroop.genBlacklandIntersection();
        marchingTroop.setNpcId(troopInfo.getAllianceBossId());
        marchingTroop.setPathNodes(troopInfo.getPathNodes());
        marchingTroop.setLastSpeedUpTime(0);
        marchingTroop.setSpeedUpCount(0);
        marchingTroop.setFightAllianceBoss(false);
        marchingTroop.setFighterAdvanceLevel(FighterService.instance.getFighterAdvanceLevel(troopInfo.getUserId(), troopInfo.getFighterId()));
        marchingTroop.setFighterSkinGid(FighterService.instance.getFighterSkinGid(troopInfo.getUserId(), troopInfo.getFighterId()));
        if (troopInfo.getMarchType() == MarchType.attackAllianceNpc) {
            marchingTroop.setFightAllianceBoss(true);
        } else if (troopInfo.getMarchType() == MarchType.reinforce) {
            MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
            MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
            if (AllianceBossService.instance.nodeAllianceBossCanFight(toNode, troopInfo.getUserId())) {
                marchingTroop.setFightAllianceBoss(true);
            } else if (AllianceBossService.instance.nodeAllianceBossCanFight(fromNode, troopInfo.getUserId())) {
                marchingTroop.setFightAllianceBoss(true);
            }
        }
        if (create) {
            marchingTroop.create();
        } else {
            marchingTroop.update();
        }
        addMarchingTroopInNode(marchingTroop);
        LoggerService.debug("troopInfo.getTimeLeft()=" + troopInfo.getTimeLeft());
        if (troopInfo.getTimeLeft() > 0) {
            ScheduleEventManager.instance.submit(new FinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.isNpc(), troopInfo.getTimeLeft()));
        } else {
            new FinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.isNpc(), troopInfo.getTimeLeft()).exec();
        }
    }

    public TroopInfo startMarch(UserInfo userInfo, Map<Integer, Integer> soldiers, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource) {
        return startMarch(userInfo, soldiers, null, targetNodeId, marchType, resource);
    }

    public TroopInfo startMarch(UserInfo userInfo, Map<Integer, Integer> soldiers, Long fighterId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource) {
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        if (soldiers != null && marchType != MarchType.challengeNpc4 && targetNode.getGid() != GlobalType.mapWorldBoss.id()) {
            checkTroopSoldierCountLimit(userInfo, soldiers, false, BattleService.instance.serverInCrossWar());
        }
        checkTitanCount(userInfo,soldiers);
        FighterService.instance.checkFighterCount(userInfo, soldiers, fighterId);

        if (marchType == MarchType.transport || marchType == MarchType.spy || marchType == MarchType.visitNpc) {
            soldiers = null;
            fighterId = null;
        }
        TroopInfo troopInfo = ArmyService.instance.createTroop(userInfo, soldiers, fighterId, marchType);
        TitanService.instance.checkTroopUseTitanStamina(userInfo, troopInfo, marchType, targetNodeId);
        FighterService.instance.FighterToTroop(userInfo, troopInfo, fighterId);
        return startMarch(troopInfo, userInfo.getCityNodeId(), targetNodeId, marchType, resource);
    }
    
    /**
           * 检查泰坦出征个数
     * @param userInfo
     * @param soldiers
     */
    private void checkTitanCount(UserInfo userInfo, Map<Integer, Integer> soldiers) {
    	if(soldiers == null || soldiers.size() == 0)
    		return;
    	int count = 0;
		for(Integer gid : soldiers.keySet()) {
			if(GlobalType.isTitan(gid)) {
				count ++;
			}
		}
		if(count == 0)
			return;
		List<Integer> titanMarchNum = GlobalConf.instance.getTitanMarchingNum();
		int needCityLevel = titanMarchNum.get(count-1);
		Assertion.isTrue(CityService.instance.getCityLevel(userInfo.getId())+1 >= needCityLevel,RPCErrorType.ErrorDataError, "citylv not enough %d", needCityLevel);
		
//		int troopCountMax = getTroopSoliderCountLimit(userInfo);
//		int soldierCount = WarriorConfManager.getInstance().getWarriorPopulation(soldiers);
//		Assertion.isTrue(soldierCount*1000/troopCountMax > GlobalConf.instance.getTitanBattleLimit(), RPCErrorType.ErrorDataError, "soliders not enough cant take titan userId : {}",userInfo.getId());
		
	}

	public TroopInfo startMarch(TroopInfo troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource) {
        return startMarch(troopInfo, fromNodeId, targetNodeId, marchType, resource, MarchTimeType.Calc, false);
    }

    public TroopInfo startMarch(TroopInfo troopInfo, long fromNodeId, long targetNodeId, MarchType marchType, Map<Integer, Integer> resource,
            MarchTimeType marchTimeType, boolean withdrawWithOldPath) {
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeWrite(fromNodeId); // 锁起始点
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        if (targetNode.isCity()) {
            UserInfo targetUser = AccountService.instance.getUserInfo(targetNode.getUserId());
            if (troopInfo.getUserId() != targetUser.getId() && BanService.instance.isBanUserId(targetUser.getId())) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            if (troopInfo.getUserId() != targetUser.getId() && targetNode.getId() != targetUser.getCityNodeId()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        int marchTime = 0;
        List<Integer> pathNodes = new ArrayList<Integer>();
        boolean viceBlackLand = ViceCityWarService.instance.isBlackLand();
        troopInfo.setBlackLand(viceBlackLand ? 1 : 0);
        if (marchTimeType == MarchTimeType.Calc) {
            if (withdrawWithOldPath) {
                List<Integer> oldPathNodes = troopInfo.getPathNodes();
                for (int i = oldPathNodes.size() - 1; i >= 0; --i) {
                    pathNodes.add(oldPathNodes.get(i));
                }
            }
            marchTime = getMarchTime(troopInfo.getUserId(), fromNode, targetNode, troopInfo.getSoldiers(), marchType, pathNodes, withdrawWithOldPath,
                    viceBlackLand);
        } else if (marchTimeType == MarchTimeType.Second_3) {
            marchTime = 3000;
        } else if (marchTimeType == MarchTimeType.Now) {
            marchTime = 0;
        }

        if (marchTime == Integer.MAX_VALUE) {
            if (!Bootstrap.isStarted() || TroopService.instance.isWithdraw(troopInfo)) {
                this.safeRemove(troopInfo);
                return troopInfo;
            } else {
                Assertion.isTrue(false, "can not find path!");
            }
        }

        troopInfo.setPathNodes(pathNodes);
        troopInfo.setFromNodeId(fromNode.getId());
        troopInfo.setToNodeId(targetNodeId);
        troopInfo.setMarchType(marchType);
        troopInfo.setStartMarchTime(Time.nowLong());

        if (withdrawWithOldPath) {
            troopInfo.reverseNodeSize();
        } else {
            troopInfo.setNodeSize(fromNode.getWidth(), targetNode.getWidth());
        }

        if (marchTimeType == MarchTimeType.Calc) {
            troopInfo.setEndMarchTime((troopInfo.getStartMarchTime() + (long) (marchTime * (1 - troopInfo.getStartPosition()))));
        } else if (marchTimeType == MarchTimeType.Second_3) {
            troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + (long) marchTime);
        }
        troopInfo.setResources(resource);
        troopInfo.setMarchTime(marchTime);
        if (troopInfo.isRallyLeader() && !this.isWithdraw(troopInfo)) {
            for (TroopInfo partnerTroop : AllianceRallyService.instance.getPartnerTroops(troopInfo)) {
                partnerTroop.setFromNodeId(troopInfo.getFromNodeId());
                partnerTroop.setStatus(TroopStatus.marching);
                partnerTroop.setToNodeId(troopInfo.getToNodeId());
                partnerTroop.setMarchTime(troopInfo.getMarchTime());
                partnerTroop.setStartMarchTime(troopInfo.getStartMarchTime());
                partnerTroop.setEndMarchTime(troopInfo.getEndMarchTime());
                partnerTroop.setStartPosition(0);
                this.update(partnerTroop);
                addTroopTimeLog(partnerTroop);
            }
        }
        this.update(troopInfo);
        addTroopTimeLog(troopInfo);
        TroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        startTroop(troopInfo);
        return troopInfo;
    }

    public void checkTroopSoldierCountLimit(UserInfo userInfo, Map<Integer, Integer> soldiers, boolean isDungeonExplorer, boolean cross) {
        int limit = getTroopSoliderCountLimit(userInfo, cross);
        int zombieSoliderPop = 0;
        for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
            if (GlobalType.isZombieSolider(entry.getKey())) {
                zombieSoliderPop += WarriorConfManager.getInstance().getWarriorPopulation(entry.getKey()) * soldiers.get(entry.getKey());
            }
        }
        int total = WarriorConfManager.getInstance().getWarriorPopulation(soldiers);
        total -= zombieSoliderPop;
        Assertion.isTrue(total <= limit, RPCErrorType.ErrorTroopSoliderLimit, 
                "init %d troopSoldierLimit %d troopSoldierLimitPercent %d specialTroopSoldierExtraLimit %d alli_troopSoldierLimit %d troopSoldierExtraLimit %d crossTroopSoldierExtraLimit %d total %d limit %d ", 
                GlobalConf.instance.getInitTroopMax(), CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierLimit), CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierLimitPercent),
                CityService.instance.getUserEffectValue(userInfo, TechEffectType.specialTroopSoldierExtraLimit), AlliBattleTechService.instance.getTechEffectValue(userInfo, TechEffectType.troopSoldierLimit),
                CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierExtraLimit), CityService.instance.getUserEffectValue(userInfo, TechEffectType.crossTroopSoldierExtraLimit),
                total, limit);
        int zombieSoliderMax = CityService.instance.getUserEffectValue(userInfo, TechEffectType.ZombieSoliderMarchMax);

        if (isDungeonExplorer) {
            zombieSoliderMax *= GlobalConf.instance.getDungeonZombiesRate();
        }
        Assertion.isTrue(zombieSoliderPop <= zombieSoliderMax, RPCErrorType.ErrorTroopSoliderLimit, "user %d zombieSoldierLimit %d total %d ", userInfo.getId(), zombieSoliderMax, zombieSoliderPop);
    }

    public int getTroopSoliderCountLimit(UserInfo userInfo, boolean cross) {
        int limit = GlobalConf.instance.getInitTroopMax() + CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierLimit);
        limit = (int) Math.ceil(limit * (1 + CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierLimitPercent) / ConstantConfig.base_percent_value));
        int specialExtraLimit = CityService.instance.getUserEffectValue(userInfo, TechEffectType.specialTroopSoldierExtraLimit);
        int extraLimit = AlliBattleTechService.instance.getTechEffectValue(userInfo, TechEffectType.troopSoldierLimit)
                + CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierExtraLimit) + specialExtraLimit;
        if (cross || userInfo.isJumpedToServer(ConstantConfig.server_id)) {
            extraLimit += CityService.instance.getUserEffectValue(userInfo, TechEffectType.crossTroopSoldierExtraLimit);
            extraLimit += Math.round(0.5 * specialExtraLimit);
        }
        limit += extraLimit;
        
        LoggerService.debug("TroopService getTroopSoliderCountLimit init {} cityeffect.troopSoldierLimit(50462802) {} "
                + "cityeffect.troopSoldierLimitPercent(50397286) {} cityeffect.specialTroopSoldierExtraLimit(50462874) {} "
                + "allieffect.troopSoldierLimit(50462802) {} cityeffect.troopSoldierExtraLimit(50462870) {} "
                + "cityeffect.crossTroopSoldierExtraLimit(50462871) {} limit {}", GlobalConf.instance.getInitTroopMax(), 
                CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierLimit), CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierLimitPercent),
                CityService.instance.getUserEffectValue(userInfo, TechEffectType.specialTroopSoldierExtraLimit), AlliBattleTechService.instance.getTechEffectValue(userInfo, TechEffectType.troopSoldierLimit),
                CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierExtraLimit), CityService.instance.getUserEffectValue(userInfo, TechEffectType.crossTroopSoldierExtraLimit), limit);
        
        addTroopSoliderCountLimitLog(userInfo.getId(), limit, GlobalConf.instance.getInitTroopMax(),
                CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierLimit),
                CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopSoldierLimitPercent),
                extraLimit);
        return limit;
    }

    public int getTroopSoliderCountLimit(UserInfo userInfo) {
        return getTroopSoliderCountLimit(userInfo, false);
    }

    public TroopInfo startAttackActMonsterMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId) {

        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isActivityNpc(), RPCErrorType.ErrorDataError, "node:{},type:{} is not actNpcNode", targetNodeId, targetNode.getType());
        Assertion.isTrue(ActivityService.instance.canAttacActivityMonsterMatch(user.getId()), RPCErrorType.ErrorMaxAttackActivityMonsterCount,
                "user %d attack actNpcNode max times today", user.getId());
        // 扣除体力
        CityService.instance.refreshStamina(user);
        TroopInfo troop = startMarch(user, soldiers, fighterId, targetNode.getId(), MarchType.attackActMonster, null);
        troop.setUsedStamina(GlobalConf.instance.getEventMonsterCost());
        troop.setTempUsedStamina(GlobalConf.instance.getEventMonsterCost());
        update(troop);
        RewardService.getInstance().pay(user, GlobalType.stamina.getId(), GlobalConf.instance.getEventMonsterCost());
        addMarchLog(user.getId(), "atk_act_monster", targetNode.getId(), targetNode.getLevel());
        return troop;
    }

    public TroopInfo startAttackWorldBossMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId, MarchType marchType) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(
                (marchType == MarchType.attackWorldBoss && targetNode.getGid() == GlobalType.mapWorldBoss.id())
                        || (marchType == MarchType.attackWorldBossNew && targetNode.getGid() == GlobalType.mapWorldBossNew.id()),
                RPCErrorType.ErrorDataError, "node:%d ,type:%s is not world boss,or not match marchtype %s", targetNodeId, targetNode.getType(), marchType);
        Assertion.isTrue(ActivityService.instance.canAttacWorldBossMarch(user.getId(), targetNode.getGid()), RPCErrorType.ErrorDataError,
                "user %d attack actNpcNode max times today", user.getId());
        return startMarch(user, soldiers, fighterId, targetNode.getId(), marchType, null);
    }

    public TroopInfo startAttackWaterMonsterMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId) {
        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isNpc5(), RPCErrorType.ErrorDataError, "node:{},type:{} is not water monster npc", targetNodeId, targetNode.getType());
        Assertion.isTrue(ActivityService.instance.canAttackWaterMonsterMatch(user.getId()), RPCErrorType.ErrorDataError, "user %d attack water monster max times today", user.getId());
        CityService.instance.refreshStamina(user);
        TroopInfo troop = startMarch(user, soliders, fighterId, targetNode.getId(), MarchType.attackWaterMonster, null);
        troop.setUsedStamina(GlobalConf.instance.getEventMonsterCost());
        troop.setTempUsedStamina(GlobalConf.instance.getEventMonsterCost());
        update(troop);
        RewardService.getInstance().pay(user, GlobalType.stamina.getId(), GlobalConf.instance.getEventMonsterCost());
        return troop;
    }

    @Deprecated //召唤boss需求改为走集结
    public TroopInfo startAttackSummonMonsterMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId) {
        AllianceSummonService.instance.checkJoinAlliTimeLimit(user.getId());
        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isSummonMonster(), RPCErrorType.ErrorDataError, "node:{},type:{} is not summon monster npc", targetNodeId, targetNode.getType());
        SummonMonsterNode summonNode = (SummonMonsterNode) targetNode;
        Assertion.isTrue(summonNode.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorSummonMonster5, "summon monster node {}, alliance {} , user {} , alliance {}", targetNodeId, summonNode
                .getAllianceId(), user.getId(), user.getAllianceId());
        CityService.instance.refreshStamina(user);
        TroopInfo troop = startMarch(user, soliders, fighterId, targetNode.getId(), MarchType.attackSummonMonster, null);
        troop.setUsedStamina(GlobalConf.instance.getEventMonsterCost());
        troop.setTempUsedStamina(GlobalConf.instance.getEventMonsterCost());
        update(troop);
        RewardService.getInstance().pay(user, GlobalType.stamina.getId(), GlobalConf.instance.getEventMonsterCost());
        addMarchLog(user.getId(), "atk_summon_monster", targetNode.getId(), targetNode.getLevel());
        return troop;
    }

    public TroopInfo startAttackMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(!targetNode.isPortalTower(), RPCErrorType.ErrorDataError, "can not attack portal tower");
        
    	Assertion.isTrue(targetNode.isViceCityNode() ||targetNode.isKingdomNode() || targetNode.isKingdomTower() || targetNode.isSuperCarnivalCity() || BattleService.instance.isEnemy(user, targetNode), RPCErrorType.ErrorDataError,
                "user %d not allowed to attack the same alliance member", user.getId());
        
        if(targetNode.isCity()) {
        	boolean dbHasProtect = CityBuffService.instance.hasProtect(targetNode.getUserId());
            if(targetNode.hasProtect() != dbHasProtect) {
            	LoggerService.error("user :{},protect status not match,mem:{},Db:{}",targetNode.getUserId(),targetNode.hasProtect(),dbHasProtect);
            }
            Assertion.isFalse(dbHasProtect, RPCErrorType.ErrorShieldOpen, "target user %d open peace shield", targetNode.getUserId());
        }
        
        Assertion.isFalse(targetNode.hasProtect(), RPCErrorType.ErrorShieldOpen, "target user %d open peace shield", targetNode.getUserId());
        Assertion.isFalse(AccountService.instance.inNoviceProtect(user.getId()), RPCErrorType.ErrorInNoviceProtect, "user %d in novice protect", user.getId());
       
        WorldAlliance targetNodeAlliance = WorldAllianceManager.getInstance().getMapNodeAlliance(targetNode);
        if (targetNodeAlliance != null) {
        	if(!targetNode.isSuperCarnivalCity()) {
        		Assertion.isFalse(AllianceRelationManager.instance.isFamilyAlliance(user.getAllianceId(), targetNodeAlliance.getId()), RPCErrorType.ErrorAllianceFamilyAttack,
                        "user %d , user %d is family", user.getId(), targetNodeAlliance.getId());
        	}
        }

        if (targetNode.isAllianceNode()) {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorAttackAllianceBuilding1, "user %d not join an alliance", user.getId());
            Assertion.isTrue(CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getMinAttackAllianceBuildingCityLevel(), RPCErrorType.ErrorAttackAllianceBuilding2,
                    "user %d level not enough ", user.getId());
        }
        if (targetNode.isCity()) {
            int noticePowerLimit = UserSwitchService.instance.getUserSwitchValWithOpen(targetNode.getUserId(), GlobalType.switchTroopAndBattle2.id());
            if (WarriorConfManager.getInstance().getWarriorPower(soldiers, user.getId(), fighterId) >= noticePowerLimit) {
                OfflineMsgService.instance.recordMessage(targetNode.getUserId(), NoticeType.AttackBegin, targetNode.getTypeId());
            }
        } else {
            OfflineMsgService.instance.recordMessage(targetNode.getUserId(), NoticeType.AttackBegin, targetNode.getTypeId());
        }
        CityBuffService.instance.addRemoveShieldLog(user.getId(), "attack");
        MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();

        TroopInfo troop = startMarch(user, soldiers, fighterId, targetNode.getId(), MarchType.attack, null);
        if (targetNode.isAllianceNode()) {
            AntiBotCaptchaService.instance.recordAttackAllianceNode(user.getId(), 1);
        }
        return troop;
    }

    public TroopInfo startPortalAttack(UserInfo user, long nodeId) {
        if (!user.hasAlliance()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        AllianceBuildingInfo portalGate = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), GlobalType.mapAlliancePortalGate);

        if (portalGate.isDemolished()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(portalGate.getNodeId());
        if (mapNode.isInBattle()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        Map<Long, Long> defendeTroops = mapNode.getDefendTroops();
        TroopInfo troop = null;
        for (long troopId : defendeTroops.keySet()) {
            long userId = defendeTroops.get(troopId);
            if (userId == user.getId()) {
                troop = TroopService.instance.getTroopInfo(userId, troopId);
            }
        }
        removeDefencingTroopInNode(troop);

        CityBuffService.instance.addRemoveShieldLog(user.getId(), "attack_port");
        MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();

        return this.startMarch(troop, portalGate.getNodeId(), nodeId, MarchType.attack, null);
    }

    public TroopInfo startCrownMarch(UserInfo allianceChiefUser, long fromNodeId) {
        AllianceBuildingInfo buildingInfo = AllianceBuildingService.instance.getAllianceBuilding(allianceChiefUser.getAllianceId(), GlobalType.mapAllianceCity);
        if (buildingInfo == null || buildingInfo.isDemolished()) {
            return null;
        }
        TroopInfo troopInfo = new TroopInfo();
        troopInfo.setUserId(allianceChiefUser.getId());
        troopInfo.setMarchType(MarchType.crownMarch);
        TroopService.instance.create(troopInfo);
        TroopService.instance.startMarch(troopInfo, fromNodeId, buildingInfo.getNodeId(), MarchType.crownMarch, null);
        return troopInfo;
    }

    // boss,同一个节点不能有两个以上的boss
    public void startAllianceBossMarch(int gid, int bossLevel, long targetNodeId, long fromNodeId, AllianceBossNpcInfo npcInfo) {
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>();
        soldiers.put(gid, 1);

        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.getType() == GlobalType.mapAllianceFlag, "targetNodeId:" + targetNodeId + ",type:" + targetNode.getType());

        AllianceMapNode npcNode = (AllianceMapNode) targetNode;
        long allianceId = npcNode.getAllianceId();
        Assertion.isTrue(AllianceBossService.instance.allianceBossCanFight(allianceId), RPCErrorType.ErrorAllianceBossExpired, "targetNodeId:" + targetNodeId + ",type:" + targetNode.getType()
                + ",allianceId:" + allianceId);

        Assertion.isTrue(!npcNode.hasAllianceBossInMarching(), RPCErrorType.ErrorDataError, "has boss in node targetNodeId:%d,type:%s,allianceId:%d", targetNodeId, targetNode.getType().toString(),
                allianceId);
        TroopInfo troopInfo = createAllianceBossThroopInfo(gid, targetNodeId, fromNodeId, npcInfo.getId());
        npcInfo.markFight();
        AllianceBossService.instance.updateAllianceBossNpc(npcInfo);
        WorldAllianceBossNpcManager.getInstance().syncInfo(npcInfo);

        AllianceBossState state = AllianceBossService.instance.getCurrentAllianceBossState(allianceId);
        if (state.getCurrentWave() < npcInfo.getWave()) {
            state.setCurrentWave(npcInfo.getWave());
            AllianceBossService.instance.updateAllianceBossState(state);
            AllianceBossService.instance.syncMemberAllianceBossWave(state);
        }

        startMarch(troopInfo, fromNodeId, targetNodeId, MarchType.allianceNpc, new HashMap<Integer, Integer>());
    }

    private TroopInfo createAllianceBossThroopInfo(int gid, long targetNodeId, long fromNodeId, long npcInfoId) {
        TroopInfo troop = new TroopInfo();
        troop.setUserId(UserInfo.NPC_USER);
        troop.setFromNodeId(fromNodeId);
        troop.setToNodeId(targetNodeId);
        troop.setMarchType(MarchType.allianceNpc);
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(fromNodeId);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        troop.setNodeSize(fromNode.getWidth(), targetNode.getWidth());
        Map<Integer, Integer> soldiers = new HashMap<Integer, Integer>();
        soldiers.put(gid, 1);
        troop.setSoldiers(soldiers);
        troop.setAllianceBossId(npcInfoId);
        create(troop);
        return troop;
    }

    public void startMonsterMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId, int automaticKillMonsterIndex) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        if (!targetNode.isNpc1()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        } else {
            NpcNodeInfo nodeInfo = NpcService.instance.getNpcNodeInfoByNodeId(targetNode.getId());
            if (nodeInfo == null) {
                LoggerService.debug("startMonsterMarch , user {}, npc node id {} not exist in database!", user.getId(), targetNodeId);
            }
        }
        OperateLogService.instance.logBattle(user.getId(), OperateBattleType.Pve);
        UserPveInfo pveInfo = NpcService.instance.getUserPveInfo(user);

        if (targetNode.getLevel() > pveInfo.getMonsterLevel() + 1) {
            LoggerService.logCheat("error monster level {} {} {}", user.getId(), targetNode.getLevel(), pveInfo.getMonsterLevel());
            CheaterService.instance.addScriptCheater(user.getId());
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        CityService.instance.refreshStamina(user);
        TroopInfo troop = startMarch(user, soldiers, fighterId, targetNodeId, MarchType.npc, null);
        troop.setUsedStamina(GlobalConf.instance.getAttackNPCStamina());
        troop.setTempUsedStamina(GlobalConf.instance.getAttackNPCStamina());
        troop.setAutomaticKillMonsterIndex(automaticKillMonsterIndex);
        update(troop);
        RewardService.getInstance().pay(user, GlobalType.stamina.getId(), GlobalConf.instance.getAttackNPCStamina());
        addMarchLog(user.getId(), "atk_pve", targetNode.getId(), targetNode.getLevel());
    }

    /**
     * 开始采集入口. 创建军队, 开始行军
     * 
     */
    public void startFarmMartch(UserInfo user, List<Integer> soldiersList, Long fighterId, long targetNodeId) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(soldiersList);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        if (!targetNode.isResourceNode()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (targetNode.isSuperResourceNode()) {
            FarmService.instance.checkSuperResourceNode(user, (ResourceNode) targetNode, null);
        } else {
            FarmService.instance.checkNormalResourceNodeLevelLimit(user, (ResourceNode) targetNode);
        }

        OperateLogService.instance.logBattleFarmMarch(user.getId(), targetNode.getGid());
        if (BattleService.instance.isEnemy(user, targetNode)) {
            int noticePowerLimit = UserSwitchService.instance.getUserSwitchValWithOpen(targetNode.getUserId(), GlobalType.switchTroopAndBattle2.id());
            if (WarriorConfManager.getInstance().getWarriorPower(soldiers, user.getId(), fighterId) >= noticePowerLimit) {
                OfflineMsgService.instance.recordMessage(targetNode.getUserId(), NoticeType.AttackBegin, targetNode.getTypeId());
            }
            Assertion.isFalse(AccountService.instance.inNoviceProtect(user.getId()), RPCErrorType.ErrorInNoviceProtect, "user %d in novice protect", user.getId());
            CityBuffService.instance.addRemoveShieldLog(user.getId(), "attack_farm");
            MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();
        }
        //Assertion.isFalse(PetService.instance.soldiersConstainsPet(soldiers), RPCErrorType.ErrorDataError, "user %d farm not allowed to send pet", user.getId());

        TroopService.instance.startMarch(user, soldiers, fighterId, targetNodeId, MarchType.farm, null);
    }

    public void startTreasureMarch(UserInfo user, List<Integer> soldiersList, Long fighterId, long targetNodeId) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(soldiersList);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isTreasureNode(), RPCErrorType.ErrorDataError, "treasure node error");
        TreasureNode treasureNode = (TreasureNode) targetNode;
        TreasureService.instance.checkTreasureNode(user, treasureNode, null);
        //Assertion.isFalse(PetService.instance.soldiersConstainsPet(soldiers), RPCErrorType.ErrorDataError, "user %d farm not allowed to send pet", user.getId());
        TroopService.instance.startMarch(user, soldiers, fighterId, targetNodeId, MarchType.treasure, null);
    }

    /**
     * 开始运输入口.
     */
    public void startTransportMartch(UserInfo user, List<Integer> goodsList, long targetNodeId) {
        Assertion.isTrue(transportTimesRemaining(user, false) > 0, RPCErrorType.ErrorDataError, "user %d transport times is %d", user.getId(), 0);
        Map<Integer, Integer> goods = GameUtility.convertIntListToMap(goodsList);
        int load = FarmPointConfManager.getInstance().getResourceLoad(goods);
        List<Integer> allowType = Lists.newArrayList(GlobalType.food.id(), GlobalType.oil.id(), GlobalType.iron.id(), GlobalType.rareEarth.id());
        for (Entry<Integer, Integer> entry : goods.entrySet()) {
            if (!allowType.contains(entry.getKey())) {
                throw RPCExceptions.unknow();
            }
        }
        if (load > GlobalConf.instance.getTransportLimit()) {
            throw RPCExceptions.unknow();
        }
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        if (!targetNode.isCity()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (BattleService.instance.isEnemy(targetNode.getUserId(), user.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (CityService.instance.getCityLevel(user.getId()) < GlobalConf.instance.getNoviceProtectCityLevel()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (CityService.instance.getCityLevel(targetNode.getUserId()) < GlobalConf.instance.getNoviceProtectCityLevel()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        UserInfo targetUserInfo = AccountService.instance.getUserInfo(targetNode.getUserId());
        Assertion.notNull(targetUserInfo, RPCErrorType.ErrorUserNotExist, "user %d transport, and target user %d not exist.", user.getId(), targetNode.getUserId());
        Assertion.isTrue(transportTimesRemaining(targetUserInfo, true) > 0, RPCErrorType.ErrorDataError, "user %d be assistance remaining times is %d", targetNode.getUserId(), 0);
        UserTransportLimit userTransportLimit = TroopService.instance.getUserTransportLimit(user.getId());
        userTransportLimit.setAssistCount(userTransportLimit.getAssistCount() + 1);
        TroopService.instance.update(userTransportLimit);
        LoggerService.debug("ASSIST startTransportMartch. user {} times {} , target user {} times {}", user.getId(), userTransportLimit.getAssistCount(), targetUserInfo.getId());
        RewardService.getInstance().pay(user, goods);
        float rate = (GlobalConf.instance.getTransportRate()/ ConstantConfig.base_percent_value) * (1 - CityService.instance.getUserEffectValue(user, TechEffectType.transportRate) / ConstantConfig.base_percent_value) ;
        rate = Math.max(0, rate);
        for (Entry<Integer, Integer> entry : goods.entrySet()) {
            entry.setValue((int) (entry.getValue() * (1 - rate)));
        }
        TroopService.instance.startMarch(user, null, null, targetNodeId, MarchType.transport, goods);
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.AllianceTransResources, 1);
    }
    
    /**
     * 盟友援助剩余次数. 服务器中的建筑等级是0开始, 策划配的是1开始
     * 
     * @param userInfo 玩家信息
     * @param isTarget true userId为援助目标
     * @return 被援助玩家则返回剩余被援助次数
     */
    public int transportTimesRemaining(UserInfo userInfo, boolean isTarget) {
        Assertion.notNull(userInfo, "get transportTimesRemaining error! userInfo is null.");
        WorldUser userRead = WorldUserManager.getInstance().getUserRead(userInfo.getId());
        TransportLimitConf transportLimitConf = ConfigManager.getInstance().getTransportLimitConfMap().get(userRead.getCityLevel() + 1);
        Assertion.notNull(transportLimitConf, "transportLimitConf is null! user %d, majorCityLevel:%d.", userInfo.getId(), userRead.getCityLevel());
        UserTransportLimit userTransportLimit = TroopService.instance.getUserTransportLimit(userInfo.getId());
        if (isTarget) {
            return transportLimitConf.getFromMax() - userTransportLimit.getAssistMeCount();
        } else {
            return transportLimitConf.getToMax() - userTransportLimit.getAssistCount();
        }
    }

    public void startVisitNpcMarch(UserInfo user, long targetNodeId) {
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isHalloweenNpc(), RPCErrorType.ErrorDataError, "user %d node %d is not a halloween npc", user.getId(), targetNodeId);
        Assertion.isTrue(ActivityService.instance.canVisitNpcMarch(user.getId()), RPCErrorType.ErrorDataError, "user %d visit npc max times today",
                user.getId());
        CityService.instance.refreshStamina(user);

        TroopInfo troop = TroopService.instance.startMarch(user, null, null, targetNodeId, MarchType.visitNpc, null);
        troop.setUsedStamina(GlobalConf.instance.getAttackNPCStamina());
        troop.setTempUsedStamina(GlobalConf.instance.getAttackNPCStamina());
        update(troop);
        RewardService.getInstance().pay(user, GlobalType.stamina.getId(), GlobalConf.instance.getAttackNPCStamina());
        addMarchLog(user.getId(), "visit_npc", targetNode.getId(), targetNode.getLevel());
    }

    public void startSpyMartch(UserInfo user, long targetNodeId) {
        List<Long> friends = Lists.newArrayList();
        for (AllianceMember mem : AllianceService.instance.getAllianceMembers(user.getAllianceId())) {
            friends.add(mem.getUserId());
        }

        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);

        Assertion.isFalse(targetNode.isInBattle(), RPCErrorType.ErrorDataError, "target %d is in battle, cannot spy", targetNode.getId());
        Assertion.isFalse(AccountService.instance.inNoviceProtect(user.getId()), RPCErrorType.ErrorInNoviceProtect, "user %d in novice protect", user.getId());
        CityBuffService.instance.addRemoveShieldLog(user.getId(), "spy");
        MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();

        WorldAlliance targetNodeAlliance = WorldAllianceManager.getInstance().getMapNodeAlliance(targetNode);
        if (targetNodeAlliance != null) {
        	if(!targetNode.isSuperCarnivalCity()) {
        		Assertion.isFalse(AllianceRelationManager.instance.isFamilyAlliance(user.getAllianceId(), targetNodeAlliance.getId()), RPCErrorType.ErrorAllianceFamilyAttack,
                        "user %d , user %d is family", user.getId(), targetNodeAlliance.getId());
        	}
        }

        if (targetNode.isNpc()) {
            throw RPCExceptions.unknow();
        } else if (targetNode.isCity()) {
            WorldUser temp = WorldUserManager.getInstance().getUserRead(targetNode.getUserId());
            if (temp != null) {
                Assertion.isTrue(canUserSpy(user, temp.getCityLevel()), RPCErrorType.ErrorSpyLevelLimit, "user can not spy city. userId: %d, spy city level %d", user.getId(), temp.getCityLevel());
                OfflineMsgService.instance.recordMessage(temp.getId(), NoticeType.BeSpyed, 0);
            }
        } else if (targetNode.isAllianceNode()) {
            Assertion.isTrue(user.hasAlliance(), RPCErrorType.ErrorAttackAllianceBuilding1, "user %d not join an alliance", user.getId());
            Assertion.isTrue(CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getMinAttackAllianceBuildingCityLevel(), RPCErrorType.ErrorAttackAllianceBuilding2,
                    "user %d level not enough ", user.getId());
        }

        TroopService.instance.startMarch(user, null, null, targetNodeId, MarchType.spy, null);
    }

    private boolean canUserSpy(UserInfo user, int spyCityLevel) {
        WorldUser worldUser = WorldUserManager.getInstance().get(user.getId());
        SpyLimitConf spyLimitConf = ConfigManager.getInstance().getSpyLimitConf(worldUser.getCityLevel());
        if (spyLimitConf != null) {
            return spyLimitConf.getSpyCityLevel() >= spyCityLevel;
        }
        return true;
    }

    public void startReinforceMartch(UserInfo user, List<Integer> soldiersList, Long fighterId, long targetNodeId) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(soldiersList);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        if (targetNode.isPortalGate()) {
            AllianceBuildingInfo portalTower = AllianceBuildingService.instance.getAllianceBuilding(user.getAllianceId(), GlobalType.mapAlliancePortalTower);
            targetNodeId = portalTower.getNodeId();
            targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        }
        if (targetNode.isCity()) {
            if (targetNode.getDefendTroops().containsValue(user.getId())) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        } else if (targetNode.isAllianceNode()) {
            if (targetNode.getDefendTroops().containsValue(user.getId())) {
                if (targetNode.isAllianceFlagInBossWar()) {
                    // 联盟boss战特殊错误码
                    throw RPCExceptions.error(RPCErrorType.ErrorAllianceBossUserAttack);
                } else {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
            }

            AllianceBossService.instance.checkAllianceBossMatch(user, targetNode);

            if (targetNode.getMarchingTroops().containsValue(user.getId())) {
                for (TroopInfo troopInfo : TroopService.instance.getMarchingTroopList(targetNodeId)) {
                    if (troopInfo.getUserId() == user.getId()) {
                        if (!troopInfo.isCrownMarch()) {
                            if (targetNode.isAllianceFlagInBossWar()) {
                                // 联盟boss战特殊错误码
                                throw RPCExceptions.error(RPCErrorType.ErrorAllianceBossUserAttack);
                            }

                            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                        }
                    }
                }
            }
        } else if (targetNode.isKingdomNode() || targetNode.isKingdomTower()) {
//            if (targetNode.getDefendTroops().values().contains(user.getId()) || targetNode.getMarchingTroops().values().contains(user.getId()) || targetNode.getRallyingTroops().values().contains(user
//                    .getId())) {
//                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
//            }

            if (targetNode.getDefendTroops().containsValue(user.getId())) {
                for (Entry<Long, Long> entry : targetNode.getDefendTroops().entrySet()) {
                    if (entry.getValue() == user.getId()) {
                        throw RPCExceptions.error(RPCErrorType.ErrorDataError, "targetNode %d defendTroops contains user %d troopId %d", targetNode.getGid(), user.getId(), entry.getKey());
                    }
                }
            }

            if (targetNode.getMarchingTroops().containsValue(user.getId())) {
                for (Entry<Long, Long> entry : targetNode.getMarchingTroops().entrySet()) {
                    if (entry.getValue() == user.getId()) {
                        throw RPCExceptions.error(RPCErrorType.ErrorDataError, "targetNode %d MarchingTroops contains user %d troopId %d", targetNode.getGid(), user.getId(), entry.getKey());
                    }
                }
            }

            if (targetNode.getRallyingTroops().containsValue(user.getId())) {
                for (Entry<Long, Long> entry : targetNode.getRallyingTroops().entrySet()) {
                    if (entry.getValue() == user.getId()) {
                        throw RPCExceptions.error(RPCErrorType.ErrorDataError, "targetNode %d RallyingTroops contains user %d troopId %d", targetNode.getGid(), user.getId(), entry.getKey());
                    }
                }
            }

            Assertion.isFalse(AccountService.instance.inNoviceProtect(user.getId()), RPCErrorType.ErrorInNoviceProtect, "user %d in protect , cannot join kingdom war", user.getId());

            CityBuffService.instance.addRemoveShieldLog(user.getId(), "attack_kingdom");
            MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();
        }else if (targetNode.isViceCityNode()) {
            if (targetNode.getDefendTroops().containsValue(user.getId()) || targetNode.getMarchingTroops().containsValue(user.getId()) || targetNode.getRallyingTroops().containsValue(user
                    .getId())) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }

            Assertion.isFalse(AccountService.instance.inNoviceProtect(user.getId()), RPCErrorType.ErrorInNoviceProtect, "user %d in protect , cannot join viceCity war", user.getId());

            CityBuffService.instance.addRemoveShieldLog(user.getId(), "attack_viceCity");
            MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId()).removeProtect();
        }
        else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        if (BattleService.instance.isEnemy(targetNode.getUserId(), user.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }

        TroopService.instance.startMarch(user, soldiers, fighterId, targetNodeId, MarchType.reinforce, null);
        NewBattlePassService.instance.asynRecord(user, NewBattlePassTaskType.AllianceGarrison, 1);
    }

    public void safeRemove(TroopInfo troopInfo) {
        if (troopInfo.isRallyLeader()) {
            this.withdrawAllAttackingRallyPartnerTroops(troopInfo);
            AllianceRallyService.instance.removeRallyLeader(troopInfo);
        }
        if (troopInfo.isRallyPartner()) {
            AllianceRallyService.instance.removeRallyPartner(troopInfo);
        }

        if (troopInfo.getMarchType() == MarchType.allianceNpc) {
            withdrawAllianceBoss(troopInfo);
        } else {
            assistanceFinish(troopInfo);
            addTroopGoods(troopInfo);
            ArmyService.instance.returnTroopSoldiers(troopInfo);
            removeTroopInfo(troopInfo);
            TitanService.instance.titanBack(troopInfo.getUserId(), troopInfo.getId());
            FighterService.instance.FighterBackFromTroop(troopInfo.getUserId(), troopInfo.getId());
        }
    }

    public void withdraw(TroopInfo troopInfo, MarchTimeType marchTimeType) {

        if (isWithdraw(troopInfo)) {
            if (troopInfo.getEndMarchTime() < Time.nowLong()) {
                LoggerService.error("found withdraw arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
                MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
                if (!toNode.isInBattle()) {
                    safeRemove(troopInfo);
                } else {
                    LoggerService.error("found withdraw arrived troop withdraw again, city in battle!!! {} {}", troopInfo.getUserId(), troopInfo.getId());
                }
            } else {
                LoggerService.error("found withdraw not arrived troop withdraw again, {} {}", troopInfo.getUserId(), troopInfo.getId());
            }
            return;
        }
        MapNodeManager.getInstance().lockNode(troopInfo.getToNodeId()); // 锁起始点
        if (troopInfo.getMarchType() == MarchType.allianceNpc) {
            withdrawAllianceBoss(troopInfo);
            return;
        }
        if (troopInfo.getStatus() == TroopStatus.battle) {
            LoggerService.error("withdraw a troop in battle status " + troopInfo.getId(), new RuntimeException());
        }
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        MapNode fromNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getFromNodeId());
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        returnStamina(troopInfo);

        boolean isToCity = troopInfo.getToNodeId() == user.getCityNodeId();
        boolean sameNode = troopInfo.getToNodeId() == troopInfo.getFromNodeId();
        if (isToCity || sameNode) {
            safeRemove(troopInfo);
        } else {
            boolean withdrawWithOldPath = true;
            fromNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
            if (troopInfo.isRallyLeader()) {
                withdrawAllAttackingRallyPartnerTroops(troopInfo);
                AllianceRallyService.instance.removeRallyLeader(troopInfo);
            }
            if (troopInfo.isRallyPartner()) {
                AllianceRallyService.instance.removeRallyPartner(troopInfo);
                withdrawWithOldPath = false;
            }
            if (troopInfo.getLeaderRallyUserId() != UserInfo.NO_USER && troopInfo.getLeaderRallyUserId() > 0
                    && troopInfo.getLeaderRallyUserId() != troopInfo.getUserId()) {
                //当一个参加rally的troop进入节点以后，相关的march type, leaderRallyTroopId都会被重置，但是leaderRallyUserId会保留
                //曾经以partner身份参加rally的troop都无法按照原路返回，必须重新计算
                withdrawWithOldPath = false;
            }
            float currentPosition = troopInfo.getCurrentPosition();
            LoggerService.debug("startTime {} endTime {} nowTime {} currentPosition{}", troopInfo.getStartMarchTime(), troopInfo.getEndMarchTime(), Time.nowLong(), troopInfo.getCurrentPosition());
            troopInfo.setStartPosition(1 - currentPosition);
            update(troopInfo);
            removeDefencingTroopInNode(troopInfo);
            removeMarchingTroop(troopInfo);
            removeWaitingAttackTroopInNode(troopInfo);

            startMarch(troopInfo, toNode.getId(), fromNode.getId(), troopInfo.getMarchType(), troopInfo.getResources(), marchTimeType, withdrawWithOldPath);
        }
    }

    public void withdraw(TroopInfo troopInfo) {
        withdraw(troopInfo, MarchTimeType.Calc);
    }

    public List<MapNode> getTroopMapNodes(TroopInfo troopInfo) {
        long[] nodeIds = new long[] { troopInfo.getFromNodeId(), troopInfo.getToNodeId() };
        Arrays.sort(nodeIds);
        List<MapNode> nodes = new ArrayList<MapNode>();
        for (long nodeId : nodeIds) {
            nodes.add(MapNodeManager.getInstance().getMapNodeRead(nodeId));
        }
        return nodes;
    }

    private void removeTroopInfo(TroopInfo troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        removeDefencingTroopInNode(troopInfo);
        removeRallyTroopInNode(troopInfo);
        delete(troopInfo);
    }

    public void removeDefencingTroopInNode(TroopInfo troopInfo) {
        List<MapNode> nodes = getTroopMapNodes(troopInfo);
        for (MapNode node : nodes) {
            if (node.getDefendTroops().containsKey(troopInfo.getId())) {
                TowerManager.instance.beforeRemoveDefenceTroop(node, troopInfo);
                MapNodeTroopManager.removeDefendingTroop(node.getId(), troopInfo.getId());
                TowerManager.instance.afterRemoveDefenceTroop(node, troopInfo);
                if (node.getUserId() == UserInfo.NO_USER) {
                    AllianceBattleManager.getInstance().removeAllianceBattleWithDefendingTroop(troopInfo, node);
                }
                AllianceBattleManager.getInstance().delete(troopInfo);
                if (node.isCity()) {
                    CommonResponse.getUpdate(node.getUserId()).reinforced = MapNodeManager.getInstance().isReinfored(MapNodeManager.getInstance().getMapNodeRead(node.getId())) ? 1 : 0;
                } else {
                    resortDefendsTroops(node);
                }
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} defending troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
        }
    }

    public void resortDefendsTroops(MapNode node) {
        if (!node.getDefendTroops().isEmpty()) {
            long maxRallyCountTroop = 0;
            int maxCount = 0;
            Map<Long, Long> troops = node.getDefendTroops();
            for (long troopId : troops.keySet()) {
                long userId = troops.get(troopId);
                UserInfo user = AccountService.instance.getUserInfo(userId);
                int count = AllianceRallyService.instance.getMaxRallySoldierCount(user);
                if (maxCount < count) {
                    maxCount = count;
                    maxRallyCountTroop = troopId;
                }
            }
            MapNodeTroopManager.setFirstDefendTroop(node.getId(), maxRallyCountTroop);

        }
    }

    public void addDefencingTroopInNode(TroopInfo troopInfo) {
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        TowerManager.instance.beforeAddDefenceTroop(node, troopInfo);
        MapNodeTroopManager.addDefendingTroop(node.getId(), troopInfo.getId(), troopInfo.getUserId());
        TowerManager.instance.afterAddDefenceTroop(node, troopInfo);
        AllianceBattleManager.getInstance().add(troopInfo);
        if (node.isCity()) {
            CommonResponse.getUpdate(node.getUserId()).reinforced = MapNodeManager.getInstance().isReinfored(MapNodeManager.getInstance().getMapNodeRead(node.getId())) ? 1 : 0;
        }
    }

    public void removeWaitingAttackTroopInNode(TroopInfo troopInfo) {
        List<MapNode> nodes = getTroopMapNodes(troopInfo);
        for (MapNode node : nodes) {
            if (node.getWaitingAttackTroops().containsKey(troopInfo.getId())) {
                MapNodeTroopManager.removeWaitingAttackTroop(node.getId(), troopInfo.getId(),null);
                AllianceBattleManager.getInstance().delete(troopInfo);
                if (node.getId() == troopInfo.getFromNodeId()) {
                    LoggerService.debug("troop id {} user {} found in from node {} attacking troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                }
            }
        }
    }

    public void addWaitingAttackTroopInNode(TroopInfo troopInfo) {
        MapNodeTroopManager.addWaitingAttackTroop(troopInfo.getToNodeId(), troopInfo.getId(), troopInfo.getUserId());
        AllianceBattleManager.getInstance().add(troopInfo);
    }

    public void removeRallyTroopInNode(TroopInfo troopInfo) {
        if (troopInfo.isRallyTroop()) {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getRallyNodeId());
            if (node != null && node.getRallyingTroops().containsKey(troopInfo.getId())) {
                TowerManager.instance.removeRallyTroop(node, troopInfo);
                MapNodeTroopManager.removeRallyingTroop(node.getId(), troopInfo.getId());
                AllianceBattleManager.getInstance().delete(troopInfo);
            }
        }
    }

    public void addOrUpdateRallyingTroopInNode(TroopInfo troopInfo) {
        if (troopInfo.isRallyTroop()) {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getRallyNodeId());
            TowerManager.instance.addRallyTroop(node, troopInfo);
            MapNodeTroopManager.addRallyingTroop(node.getId(), troopInfo.getId(), troopInfo.getUserId());
            AllianceBattleManager.getInstance().add(troopInfo);
        }
    }

    public void addMarchingTroopInNode(MarchingTroop troop) {
        MapNode toNode = MapNodeManager.getInstance().getMapNodeRead(troop.getTo());
        TroopInfo troopInfo = this.getTroopInfo(troop.getUserId(), troop.getId());
        if (toNode.isInBattle()) {
            // to node 没锁有可能有脏数据
            Battle battle = WorldBattleManager.getInstance().getBattleRead(toNode.getBattleId());
            if (battle != null && !BattleService.instance.needWaitBattle(troopInfo, toNode)) {
                BattleService.instance.addMarchingArmyToBattleWatcher(toNode, troop.getId(), true);
            }
        }
        TowerManager.instance.addMarchingTroop(toNode, troopInfo);
        MapNodeTroopManager.addMarchingTroop(troop.getTo(), troop.getId(), troop.getUserId(), troop.getMarchType());
        AllianceBattleManager.getInstance().add(troopInfo);
    }

    public void removeMarchingTroop(TroopInfo troopInfo) {
        MarchingTroop troop = MarchingTroopManager.getInstance().getTroopWrite(troopInfo.getId());
        if (troop != null) {
            troop.delete();
            List<MapNode> nodes = getTroopMapNodes(troopInfo);
            for (MapNode node : nodes) {
                if (node.getMarchingTroops().containsKey(troopInfo.getId())) {
                    TowerManager.instance.removeMarchingTroop(node, troopInfo);
                    MapNodeTroopManager.removeMarchingTroop(node.getId(), troopInfo.getId());
                    if (node.isInBattle()) {
                        if (troopInfo.getStatus() == TroopStatus.marching) {
                            BattleService.instance.removeMarchingArmyToBattle(node, troop);
                        }
                    }

                    AllianceBattleManager.getInstance().delete(troopInfo);

                    if (node.getId() == troopInfo.getFromNodeId()) {
                        LoggerService.debug("troop id {} user {} found in from node {} marching troops", troopInfo.getId(), troopInfo.getUserId(), node.getId());
                    }
                }
            }
        }
    }

    public void arriveNode(TroopInfo troopInfo) {
    	
        UserInfo troopUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(troopInfo.getToNodeId());
        TroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
        if(mapNode.isCity() &&
                (LegendWarService.instance.isUserJoinWar(mapNode.getUserId()) || SurvivalWarService.instance.isUserJoinWar(mapNode.getUserId())
                || ExpeditionWarService.instance.isUserJoinWar(mapNode.getUserId()) || RoyalWarService.instance.isUserJoinWar(mapNode.getUserId()))){
            this.withdraw(troopInfo);
            return;
        }

        if (troopInfo.getMarchType() == MarchType.allianceNpc) {
            if (mapNode.hasDefencing()) {
                // 如果有战斗代表troop已经在战斗中了
                // 因为boss战开启后节点不会发生其他类型的战斗,只能是boss战
                if (!mapNode.isInBattle()) {
                    attackNode(troopInfo, mapNode);
                } else {
                    Battle battle = WorldBattleManager.getInstance().getBattleRead(mapNode.getBattleId());
                    if (battle != null && !battle.getCurrentJoinedTroopIds().contains(troopInfo.getId())) {
                        // 如果当前战斗的参战队列没有这个boss队列,是一种未知情况 打印日志
                        LoggerService.error("alliance boss battle error arrive node:{},troopId:{},troopUser:{},battleId:{} troop not in current battle error",
                                mapNode.getId(), troopInfo.getId(), troopInfo.getUserId(), mapNode.getBattleId());
                    }
                }
            } else {
                // 占领节点
                enterNode(troopInfo, mapNode);
            }
            TowerManager.instance.udpateWatchingAllianceBosstroop(mapNode, troopInfo);
        } else {
        	if(mapNode.isSuperCarnivalCity()) {//联盟争夺殿特殊处理
        		//首先 分没了不能进入
        		AllianceCarnivalCityNode carnivalCityNode = (AllianceCarnivalCityNode)mapNode;
        		if(carnivalCityNode.getScore() <= 0 && troopUser.getAllianceId() != carnivalCityNode.getAllianceId()) {
        			this.withdraw(troopInfo);
        			LoggerService.debug("arriveNode mapAllianceCarnivalCity score 0 allianceId:{}",carnivalCityNode.getAllianceId());
        			return;
        		}
        		boolean isNodeInBattle = mapNode.isInBattle();
        		boolean isEnemy = BattleService.instance.isEnemy(troopInfo,mapNode);
        		boolean canEnterNode = SuperCarnivalRobService.instance.canEnterCarnivalCity(troopInfo.getCrossCarnivalId(), troopInfo.getUserId(), carnivalCityNode);
        		boolean isWarTroop = !mapNode.isNpc() && troopInfo.canJoinPVPBattle();
        		
        		LoggerService.debug("arriveMapAllianceCarnivalCity user :{},isNodeInBattle:{},isEnemy:{},canEnterNode :{}",troopInfo.getUserId(),isNodeInBattle,isEnemy,canEnterNode);
        		//还有分的情况
        		if(isWarTroop) {
        			if (isNodeInBattle) {
                        if (BattleService.instance.needWaitBattleCarnival(troopInfo, carnivalCityNode)) {
                            BattleService.instance.waitBattle(troopInfo);
                            LoggerService.debug("arriveMapAllianceCarnivalCity waitBattle user :{},isNodeInBattle:{},isEnemy:{},canEnterNode :{}",troopInfo.getUserId(),isNodeInBattle,isEnemy,canEnterNode);
                        } else {
                            BattleService.instance.joinBattle(troopInfo, mapNode);
                            LoggerService.debug("arriveMapAllianceCarnivalCity joinbattle user :{},isNodeInBattle:{},isEnemy:{},canEnterNode :{}",troopInfo.getUserId(),isNodeInBattle,isEnemy,canEnterNode);
                        }
                    } else {
                        if (isEnemy) {
                            attackCarnivalNode(troopInfo, mapNode);
                        } else {
                        	if(canEnterNode) {
                        		enterNode(troopInfo, mapNode);
                        	}else {
                        		this.withdraw(troopInfo);
    						}
                        }
                    }
        		}else {
        			enterNode(troopInfo, mapNode);
				}
        	}else {
        		boolean isEnemy = BattleService.instance.isEnemy(troopUser, mapNode);
                boolean isNodeInBattle = mapNode.isInBattle();
                boolean isWarTroop = !mapNode.isNpc() && troopInfo.canJoinPVPBattle();
                int arriveType = 0;//到达后的行为选择 
                if (isWarTroop) {
                    if (isNodeInBattle) {
                        if (BattleService.instance.needWaitBattle(troopInfo, mapNode)) {
                            BattleService.instance.waitBattle(troopInfo);
                            arriveType = 1;
                        } else {
                            BattleService.instance.joinBattle(troopInfo, mapNode);
                            arriveType = 2;
                        }
                    } else {
                        if (isEnemy) {
                            attackNode(troopInfo, mapNode);
                            arriveType = 3;
                        } else {
                            enterNode(troopInfo, mapNode);
                            arriveType = 4;
                        }
                    }
                } else {
                    enterNode(troopInfo, mapNode);
                    arriveType = 5;
                }
                LoggerService.debug("arriveNode user:{},nodeId:{},arriveType:{},troopType:{},troopId:{}",troopInfo.getUserId(),mapNode.getId(),arriveType,troopInfo.getMarchType(),troopInfo.getId());
                if(mapNode.isCity() && troopInfo.getMarchType() == MarchType.attack && mapNode.getUserId() != troopUser.getId()){
                    BattlePassService.instance.asynRecord(troopUser, BattlePassTaskType.AttackCity, 1);
                }
                if(mapNode.isAllianceFlagInBossWar() && troopInfo.getMarchType() == MarchType.attackAllianceNpc){
                    BattlePassService.instance.asynRecord(troopUser, BattlePassTaskType.AllianceNPC, 1);
                }
        	}
        }
    }

    public void finishMarch(long troopId) {
        MarchingTroop troop = MarchingTroopManager.getInstance().getTroopWrite(troopId);
        if (troop == null) {
            return;
        }

        TroopInfo troopInfo = getTroopInfo(troop.getUserId(), troopId);
        if (troopInfo == null) {
            LoggerService.debug("FinishMarchEvent user {} troop {} is null", troop.getUserId(), troopId);
            return;
        }
        if (troopInfo.getMarchType() == MarchType.crownMarch) {
            LoggerService.debug("finish crown march at id {} node {}", troopInfo.getId(), troopInfo.getToNodeId());
            KingdomWarService.instance.finishCrownMarch(troopInfo);
            return;
        }
        if (BanService.instance.isBanUserId(troop.getUserId())) {
            TroopService.instance.safeRemove(TroopService.instance.getTroopInfo(troop.getUserId(), troopId));
            return;
        }
        if (troop.getTo() != troopInfo.getToNodeId()) {
            throw RPCExceptions.unknow();
        }
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(troopInfo.getToNodeId());
        if (!mapNode.getMarchingTroops().containsKey(troopId)) { // 目标节点换了，部队撤回
            long npcInfoId = 0;
            if (mapNode instanceof NpcNode) {
                npcInfoId = ((NpcNode) mapNode).getInfoId();
            }
            LoggerService.debug("finish march node {} node type {} npcInfoId {} marching troops not contain troop {} tonode {}  marchingTroops debug info {}",
                    mapNode.getId(), mapNode.getType(), npcInfoId, troopInfo.getId(), troopInfo.getToNodeId(),
                    MapNodeTroopManager.getMarchingTroopsDebugInfo(mapNode.getId()));
            withdraw(troopInfo);
            return;
        }
        if (mapNode.isCity()) {
            UserInfo user = AccountService.instance.getUserInfo(mapNode.getUserId());
            if (!user.isLocalUser() && !(CrossKingdomWarService.instance.isWarInFightTime() || SpaceWarService.instance.isWarInFightTime() || SuperCarnivalService.instance.isWarInFightTime())) {
                mapNode.delete();
                LoggerService.error("finish march node {} troop {} remove error cross user {} city node ", mapNode.getId(), troopInfo.getId(), mapNode.getUserId());
                ScheduleEventManager.instance.clearUserSchedule(user.getId());
                withdraw(troopInfo);
                return;
            }
        }

        if (mapNode.isAllianceFlagInBossWar()) {
            // troopInfo不是当前联盟的boss
            // troopInfo的User 是非本方玩家
            if (troopInfo.getMarchType() != MarchType.allianceNpc) {
                boolean isEnemy = BattleService.instance.isEnemy(troopInfo.getUserId(), mapNode);
                if (isEnemy) {
                    safeRemoveTroopCauseAllianceBoss(troopInfo, mapNode);
                    return;
                }
            }
        }
        if (mapNode.needTroopCount()) {
            MapNodeManager.getInstance().updateTroopCount(mapNode);
        }

        LoggerService.debug("finish march at id{} node {}, type {}, marchType {}",
                troopInfo.getId(), mapNode.getId(), mapNode.getType(), troopInfo.getMarchType());
        arriveNode(troopInfo);
    }

    /**
     * 侦查的三种情况: 1.侦查敌人 2.侦查敌方联盟建筑 3.侦查被非同盟玩家占领的采集点（采集点只能被玩家占领，不能被同盟占领）,不包括超级采集点
     */
    public void spyNode(TroopInfo troopInfo, MapNode toNode) {
        if (toNode.isEmpty()) {
            Mails.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.NodeEmpty);
        } else if (toNode.isResourceNode() && toNode.getUserId() == UserInfo.NO_USER) {
            Mails.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.EnemyLeave);
        } else if (toNode.isTreasureNode() && toNode.getUserId() == UserInfo.NO_USER) {
            Mails.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.EnemyLeave);
        } else {
            if (BattleService.instance.isEnemy(troopInfo, toNode) || toNode.isSuperCarnivalCity()) {
                // 目标节点如果是联盟旗帜,并且联盟正处于联盟boss活动中,则返回失败邮件
                if (toNode.isAllianceFlagInBossWar()) {
                    Mails.sendAllianceFlagFightFaided(troopInfo.getUserId(), toNode.getId());
                } else {
                    // 目标节点正在战斗,侦察失败
                    if (toNode.isInBattle()) {
                        Mails.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Battle);
                    } else if (toNode.hasFog()) {
                        Mails.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Fog);
                    } else if (toNode.hasProtect()) {
                        Mails.sendSpyActiveMailFailed(troopInfo, toNode, SpyResult.Protect);
                    } else {
                        Mails.sendSpyActiveMailSuccess(troopInfo, toNode);
                        Mails.sendSpyPassiveMail(troopInfo, toNode);
                    }
                }
            }
        }
        withdraw(troopInfo);
    }

    public void enterNode(TroopInfo troopInfo, MapNode mapNode) {
        TroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);
        if (mapNode.isBlock() || mapNode.isEmpty()) {
            withdraw(troopInfo);
            return;
        }
        switch (mapNode.getType()) {
        case mapFoodMine:
        case mapOilMine:
        case mapIronMine:
        case mapRareEarthMine:
        case mapMojoMine:
        case mapAdvanceFoodMine:
        case mapAdvanceOilMine:
        case mapAdvanceIronMine:
        case mapAdvanceRareEarthMine:
        case mapAdvanceMojoMine:
            arriveResourceNode(troopInfo, mapNode);
            break;
        case mapAllianceCity:
        case mapAllianceStronghold:
        case mapAllianceTechBuilding1:
        case mapAllianceTechBuilding2:
        case mapAllianceTechBuilding3:
        case mapAllianceFlag:
            arriveAllianceMapNode(troopInfo, mapNode);
            break;
        case mapHighEnergeOreMine:
            arriveHighEnergeOreNode(troopInfo, mapNode);
            break;
        case mapNpc1:
        case mapNpc4:
        case mapVisitNPC:
        case mapNpc6_1:
        case mapNpc6_2:
        case mapWorldBoss:
        case mapWorldBossNew:
        case mapNpcArtifact1:
        case mapNpc7_1:
        case mapNpc7_2:
        case mapNpc7_3:
        case mapNpc7_4:
        case mapNpc7_5:
        case mapNpc7_6:
        case mapUraniumMonster:
            NpcService.instance.arriveNpcNode(mapNode, troopInfo);
            break;
        case mapCity:
            arriveCity(troopInfo, (CityNode) mapNode);
            break;
        case mapAlliancePortalTower:
            AlliancePortalManager.instance.enterPortalTower(troopInfo, (AllianceMapNode) mapNode);
            break;
        case mapAlliancePortalGate:
        case mapKingdom:
        case mapKingdomTower:
        case mapViceCityYD:
        case mapViceCityHJ:
        case mapViceCityWS:
        case mapAllianceCarnivalCity:
            if (troopInfo.isRallyLeader()) {
                AllianceRallyService.instance.rallyReinforce(troopInfo);
            } else {
                enterReinforceNode(troopInfo);
            }
            break;
        case mapTreasureMine:
            arriveTreasureNode(troopInfo, mapNode);
            break;
        default:
            throw RPCExceptions.unknow();
        }
    }

    private void arriveHighEnergeOreNode(TroopInfo troopInfo, MapNode mapNode) {
        if (troopInfo.getMarchType() == MarchType.unlockHighEnergeOre) {
            UserHighEnergeOre userHighEnergeOre = FarmService.instance.getUserHighEnergeOre(troopInfo.getUserId());
            if (troopInfo.getHighEnergeOreLevel() != userHighEnergeOre.getOpenLevel() + 1) {
                LoggerService.error("arrive high energe ore node error! user={}, troop highenerge ore level={}, user highenerge ore level={}",
                        troopInfo.getUserId(), troopInfo.getHighEnergeOreLevel(), userHighEnergeOre.getOpenLevel());
                withdraw(troopInfo);
            } else {
                FarmService.instance.unlockHighEnergeOreLevel(mapNode, troopInfo);
            }
        } else if (troopInfo.getMarchType() == MarchType.farmHighEnergeOre) {
            UserHighEnergeOre userHighEnergeOre = FarmService.instance.getUserHighEnergeOre(troopInfo.getUserId());
            if (troopInfo.getHighEnergeOreLevel() > userHighEnergeOre.getOpenLevel()) {
                LoggerService.error("farm high energe ore node error! user={}, troop highenerge ore level={}, user highenerge ore level={}",
                        troopInfo.getUserId(), troopInfo.getHighEnergeOreLevel(), userHighEnergeOre.getOpenLevel());
                withdraw(troopInfo);
            } else {
                FarmService.instance.startFarmHighEnergeOre(troopInfo);
            }
        } else {
            withdraw(troopInfo);
        }

    }

    private void arriveResourceNode(TroopInfo troopInfo, MapNode mapNode) {
        if (troopInfo.getMarchType() == MarchType.farm) {
            FarmService.instance.startFarm(troopInfo);
        } else if (troopInfo.getMarchType() == MarchType.spy) {
            spyNode(troopInfo, mapNode);
        } else {
            withdraw(troopInfo);
        }
    }

    private void arriveAllianceMapNode(TroopInfo troopInfo, MapNode mapNode) {
        if (troopInfo.getMarchType() == MarchType.reinforce) {
            // 如果处于联盟boss战,并且用户之前参见联盟boss那么返回
            if (mapNode.isAllianceFlagInBossWar()) {
                boolean canFightCurrentBoss = AllianceBossService.instance.canFightCurrentBoss(troopInfo.getUserId());
                if (!canFightCurrentBoss) {
                    withdraw(troopInfo);
                } else {
                    enterReinforceNode(troopInfo);
                    if (BattleService.instance.hasValidBossAttacking(mapNode)) {
                        AllianceMapNode allianceNode = (AllianceMapNode) mapNode;
                        int flagHp = allianceNode.getCurrentHp();
                        if (flagHp > 0) {
                            startAllianceBossMarchByDefencer(troopInfo, mapNode, allianceNode);
                        }
                    }
                }
            } else {
                enterReinforceNode(troopInfo);
            }
        } else if (troopInfo.getMarchType() == MarchType.spy) {
            spyNode(troopInfo, mapNode);
        } else if (troopInfo.getMarchType() == MarchType.attackAllianceNpc) {
            boolean inAllianceBoss = mapNode.isAllianceFlagInBossWar();
            if (inAllianceBoss) {
                boolean canFightCurrentBoss = AllianceBossService.instance.canFightCurrentBoss(troopInfo.getUserId());
                boolean hasAttackingBoss = BattleService.instance.hasValidBossAttacking(mapNode);
                if (canFightCurrentBoss && hasAttackingBoss) {
                    AllianceMapNode allianceNode = (AllianceMapNode) mapNode;
                    int flagHp = allianceNode.getCurrentHp();
                    if (flagHp > 0) {
                        enterReinforceNode(troopInfo);
                        startAllianceBossMarchByDefencer(troopInfo, mapNode, allianceNode);
                    } else {
                        withdraw(troopInfo);
                    }
                } else {
                    withdraw(troopInfo);
                }
            } else {
                withdraw(troopInfo);
            }

        } else if (troopInfo.getMarchType() == MarchType.allianceNpc) {
            allianceBossOccupyFlag(troopInfo, mapNode);
        } else {
            withdraw(troopInfo);
        }
    }

    private void allianceBossOccupyFlag(TroopInfo attackTroop, MapNode mapNode) {
        // 检查当前联盟boss是否过期

        // 怪物要住在了节点,要更新troop的起止节点,不记录多个军队
        // troop必须在marchTroop队列
        TroopService.instance.setTroopStatus(attackTroop, TroopStatus.stay);

        // 修改节点状态
        AllianceMapNode targetNode = (AllianceMapNode) MapNodeManager.getInstance().getMapNodeRead(attackTroop.getToNodeId());

        AllianceBuildingInfo buildingInfo = AllianceBuildingService.instance.getAllianceBuilding(targetNode.getAllianceId(), targetNode.getBuildingId());
        AllianceBuildingService.instance.update(buildingInfo);

        // 开启旗帜燃烧
        AllianceBuildingService.instance.damage(buildingInfo, 0L);
        AllianceBuildingService.instance.update(buildingInfo);

        // 刷新from和to节点 去掉行军线
        syncRemoveMarchingView(MarchingTroopManager.getInstance().getTroopRead(attackTroop.getId()));

    }

    private void syncRemoveMarchingView(MarchingTroop troop) {
        Set<MapZone> mapZones = WorldMapManager.instance.getMapZonesNearByPath(troop.getFrom(), troop.getTo(), troop.getPathNodes());
        List<Long> watcherIds = WorldMapManager.instance.findWatchersWithPath(mapZones, troop.getFrom(), troop.getTo(), troop.getPathNodes());
        CrossOptimizeManager.sendSyncMapDataMarchingTroopMessage(watcherIds, troop, false);
    }

    private void startAllianceBossMarchByDefencer(TroopInfo troopInfo, MapNode mapNode, AllianceMapNode allianceNode) {
        TroopInfo bossTroop = TroopService.instance.getTroopInfo(UserInfo.NPC_USER, allianceNode.getAllianceBossTroopId());
        bossTroop.setEndMarchTime(troopInfo.getEndMarchTime() + 1);
        TroopService.instance.update(bossTroop);
        arriveNode(bossTroop);
    }

    private void attackNode(TroopInfo troopInfo, MapNode mapNode) {
        if (mapNode.hasProtect()) {
            this.withdraw(troopInfo);
        } else {
            if (!BattleService.instance.isEnemy(troopInfo, mapNode)) {
                this.withdraw(troopInfo);
            } else {
                BattleService.instance.startBattle(mapNode);
                LoggerService.debug("battle {} started, start troop {}", mapNode.getBattleId(), troopInfo.getId());
                BattleService.instance.joinBattle(troopInfo, mapNode);
            }
        }
    }
    
    private void attackCarnivalNode(TroopInfo troopInfo, MapNode mapNode) {
        if (mapNode.hasProtect()) {
            this.withdraw(troopInfo);
        } else {
            if (!BattleService.instance.isEnemy(troopInfo, mapNode)) {
                this.withdraw(troopInfo);
            } else {
                BattleService.instance.startBattle(mapNode);
                LoggerService.debug("battle {} started, start troop {}", mapNode.getBattleId(), troopInfo.getId());
                BattleService.instance.joinBattle(troopInfo, mapNode);
            }
        }
    }


    private void arriveCity(TroopInfo troopInfo, CityNode cityNode) {
        UserInfo nodeUser = AccountService.instance.getUserInfo(cityNode.getUserId());
        if (cityNode.getUserId() == troopInfo.getUserId()) {
            update(troopInfo);
            safeRemove(troopInfo);

            if (troopInfo.getMarchType() == MarchType.spy) {
                OfflineMsgService.instance.recordMessage(cityNode.getUserId(), NoticeType.SpyTroopReturnCity, 0);
            } else if (troopInfo.getMarchType() == MarchType.farm) {
                OfflineMsgService.instance.recordMessage(cityNode.getUserId(), NoticeType.FarmTroopReturnCity, 0);
            } else if (troopInfo.getMarchType() == MarchType.attack) {
                OfflineMsgService.instance.recordMessage(cityNode.getUserId(), NoticeType.AttackReturn, 0);
            }
        } else {
            switch (troopInfo.getMarchType()) {
            case reinforce:
                enterReinforceNode(troopInfo);
                break;
            case transport:
                enterTransportCity(nodeUser, troopInfo);
                break;
            case spy:
                spyNode(troopInfo, cityNode);
                break;
            case joinRally:
                AllianceRallyService.instance.joinRally(troopInfo);
                break;
            default:
                withdraw(troopInfo);
                break;
            }
        }
    }

    public void enterReinforceNode(final TroopInfo troopInfo) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(troopInfo.getToNodeId());
        TroopService.instance.setTroopStatus(troopInfo, TroopStatus.stay);

        if (troopInfo.getMarchType() == MarchType.spy) {
            spyNode(troopInfo, mapNode);
            return;
        }
        if (BattleService.instance.isEnemy(troopInfo, mapNode) && !mapNode.isSuperCarnivalCity()) {
            withdraw(troopInfo);
            return;
        }
        
        if((mapNode.isViceCityNode() || mapNode.isKingdomNode() || mapNode.isKingdomTower()) && mapNode.hasProtect()){
            withdraw(troopInfo);
            return;
        }

        if (troopInfo.getMarchType() == MarchType.attackAllianceNpc) {
            troopInfo.setMarchType(MarchType.attackAllianceNpc);
        } else {
            troopInfo.setMarchType(MarchType.reinforce);
        }

        update(troopInfo);
        if (mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
            return;
        }
        if (mapNode.getDefendTroops().containsValue(troopInfo.getUserId())) {
            if (!(mapNode.isCity() && mapNode.getUserId() == troopInfo.getUserId())) {
                withdraw(troopInfo);
                return;
            }
        }
        final UserInfo troopUser = AccountService.instance.getUserInfo(troopInfo.getUserId());
        // 判断目标玩家是否满足被协防的条件
        if (mapNode.getType() == GlobalType.mapCity) {
            UserInfo user = AccountService.instance.getUserInfo(mapNode.getUserId());
            if (!CityService.instance.hasBuilding(user, GlobalType.cityEmbassy.id())) {
                withdraw(troopInfo);
                return;
            }
            CommonResponse.getUpdate(mapNode.getUserId()).reinforced = 1;

            UserDailyTaskService.instance.record(troopUser, DailyTaskType.ReinforceSolider, troopInfo.getSoldierPop());
        }
        if (Bootstrap.isStarted()) {
            int reforcementLeftCount = getReforcementSoliderCountLeft(mapNode, troopInfo);
            if (reforcementLeftCount <= 0) {
                ScheduleEventManager.instance.submit(new ScheduleEvent() {
                    @Override
                    public void exec() {
                        WorldMessageManager.instance.send(troopInfo.getUserId(), ViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                    }
                });
    
                withdraw(troopInfo);
                return;
            } else if (reforcementLeftCount < troopInfo.getSoldierPop()) { // 分兵,
                // 撤回一部分士兵,
                // 分出一部分士兵
                Map<Integer, Integer> allSoliders = Maps.newHashMap(troopInfo.getSoldiers());

                int troopLimit = TroopService.instance.getTroopSoliderCountLimit(troopUser, BattleService.instance.serverInCrossWar());
                double titanSoldierPencentLimit = getSendTitanSoldierPencentLimit(troopUser);
                double fighterSoldierPercentLimit = getSendFighterSoldierPercentLimit();
                Map<Integer, Integer> reforcementSoliderMap = WarriorConfManager.getInstance().getTopNSolider(allSoliders, reforcementLeftCount, troopLimit, titanSoldierPencentLimit, fighterSoldierPercentLimit);
                Map<Integer, Integer> backSoliderMap = GameUtility.dec(allSoliders, reforcementSoliderMap);
                TroopInfo withdrawTroop = troopInfo.clone();
                withdrawTroop.clearResource();
                withdrawTroop.setSoldiers(backSoliderMap);
                TroopService.instance.create(withdrawTroop);
                ScheduleEventManager.instance.submit(new ScheduleEvent() {
                    @Override
                    public void exec() {
                        WorldMessageManager.instance.send(troopInfo.getUserId(), ViewService.instance.createReinforceSoldierLimitErrorResponse(troopUser));
                    }
                });
                withdraw(withdrawTroop);
                troopInfo.setSoldiers(reforcementSoliderMap);
                TroopService.instance.update(troopInfo);
                List<Titan> titans = TitanService.instance.getTitans(troopInfo.getUserId());
                for (Titan titan : titans) {
                    if (backSoliderMap.getOrDefault(titan.getGid(), 0) > 0) {
                        titan.setTroopId(withdrawTroop.getId());
                        TitanService.instance.updateTitan(titan);
                    }
                }
                for (Entry<Integer, Integer> entry : backSoliderMap.entrySet()) {
                    if (GlobalType.isFighter(entry.getKey()) && entry.getValue() > 0) {
                        Fighter fighter = FighterService.instance.getUserFighterById(troopUser.getId(), withdrawTroop.getFighterId());
                        fighter.setTroopId(withdrawTroop.getId());
                        FighterService.instance.updateFighter(fighter);
                    }
                }
            }
        }
        addDefencingTroopInNode(troopInfo);
    }

    private double getSendTitanSoldierPencentLimit(UserInfo troopUser) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(troopUser.getId());
        double soldierPencentLimit = 0.3d;
        if (worldUser != null) {
            List<Integer> titanBattleLimit = GlobalConf.instance.getTitanBattleLimit();
            soldierPencentLimit = worldUser.getCityLevel() <= ConfUtil.getDataLevel(titanBattleLimit.get(0)) ? titanBattleLimit.get(1) / ConstantConfig.base_percent_value :
                    titanBattleLimit.get(2) / ConstantConfig.base_percent_value;
        }
        return soldierPencentLimit;
    }

    public double getSendFighterSoldierPercentLimit() {
        return GlobalConf.instance.getFighterBattleLimit() / ConstantConfig.base_percent_value;
    }

    public void enterTransportCity(UserInfo cityUser, TroopInfo troopInfo) {
        FarmService.instance.finishTransport(troopInfo, cityUser);
    }

    public void createCityDefenceTroop(MapNode node) {
        if (!node.isCity()) {
            throw RPCExceptions.unknow();
        }
        UserInfo userInfo = AccountService.instance.getUserInfo(node.getUserId());
        
        ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(node.getUserId());
        

        Map<Integer, Integer> soldiers = Maps.newHashMap();
        if(zombieTech.getUseInCityDefence() == 1){
            soldiers = Maps.newHashMap(ArmyService.instance.getUserArmySoldiers(userInfo.getId()));
        }else {
            soldiers = ArmyService.instance.getUserArmySoldiersWithoutZombie(userInfo.getId());
        }
        int soldiersCount = WarriorConfManager.getInstance().getSoldierCount(soldiers);
        if (soldiersCount >= GlobalConf.instance.getTitanDefendSoldierLimit()) {
            List<Titan> titans = TitanService.instance.getTitans(userInfo.getId());
            for(Titan titan : titans) {
                if(titan.getStatus() == GameEnums.TitanStatus.active && titan.isIdle() && titan.getGid() > 0) {
                    soldiers.put(titan.getGid(), 1);
                }
            }
        }
        Long fighterId = null;
        if (soldiersCount >= GlobalConf.instance.getFighterDefendSoldierLimit()) {
            Fighter fighter = FighterService.instance.findHighestPowerFighter(userInfo.getId(), true);
            if (fighter != null) {
                soldiers.put(fighter.getGid(), 1);
                fighterId = fighter.getId();
            }
        }
        // 城防傀儡部队,不参加出征部队限制计算
        WallInfo wall = WallService.instance.getWallInfo(userInfo);
        Map<Integer, Integer> puppets = wall.getPuppetMap();
        wall.clearPuppet();
        WallService.instance.update(wall);
        soldiers.putAll(puppets);
        TroopInfo troopInfo = ArmyService.instance.createTroop(userInfo, soldiers, fighterId, MarchType.defence);
        troopInfo.setFromNodeId(node.getId());
        troopInfo.setToNodeId(node.getId());
        troopInfo.setMarchType(MarchType.defence);
        this.update(troopInfo);
        TroopService.instance.setTroopStatus(troopInfo, TroopStatus.battle);
        TroopService.instance.addDefencingTroopInNode(troopInfo);
    }

    public void addTroopGoods(TroopInfo troopInfo) {
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        RewardService.getInstance().giveReward(user, troopInfo.getResources());
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void logSoldiers(UserInfo user) {
        LogItem soldierLog = new LogItem();
        soldierLog.name = "login_solders";
        soldierLog.userId = user.getId();
        soldierLog.timestamp = Time.nowLong();
        HashMap params = new HashMap();
        List<Integer> armySoldiers = GameUtility.convertMapToIntList(ArmyService.instance.getUserArmySoldiers(user.getId()));
        params.put("army", armySoldiers);
        LoggerService.debug("user {} army soldiers {}", user.getId(), armySoldiers);
        List<TroopInfo> troopInfos = this.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troopInfos) {
            List<Integer> troopSoldiers = GameUtility.convertMapToIntList(troopInfo.getSoldiers());
            LoggerService.debug("user {} troop {} soldiers {}", user.getId(), troopInfo.getId(), troopSoldiers);
            params.put("troop" + troopInfo.getId(), troopSoldiers);
        }
        soldierLog.params = params;
        LoggerService.instance.getRequestLogger().log(soldierLog);
    }

    public void processLogin(UserInfo user) {
        if (user.isCrossWarJumpedOutUser()) {
            return;
        }
        logSoldiers(user);

        List<TroopInfo> troopInfos = this.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troopInfos) {
            try {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());

                switch (troopInfo.getStatus()) {
                case rallying:
                    if (troopInfo.isRallyPartner() && Time.nowLong() - troopInfo.getEndMarchTime() > 60000) {
                        TroopInfo leaderTroopInfo = AllianceRallyService.instance.getLeaderTroop(troopInfo);
                        if (leaderTroopInfo == null) {
                            LoggerService.error("not found leader troopinfo in rallying, id {}, user {} node {}, withdraw it!", troopInfo.getId(), troopInfo.getUserId(), mapNode
                                    .getId());
                            TroopService.instance.withdraw(troopInfo);
                        }
                    } else if (troopInfo.isRallyLeader() && Time.nowLong() - troopInfo.getStartMarchTime() > 30 * 60 * 1000) {
                        LoggerService.error("rally leader start timeout, id {}, user {} node {}, withdraw it!",
                                troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                        TroopService.instance.withdraw(troopInfo);
                    }
                    break;
                case marching:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 120000) {
                        LoggerService.error("found timeout troopinfo in marching, id {}, user {} node {}, withdraw it!", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                        if (troopInfo.isCrownMarch()) {
                            KingdomWarService.instance.finishCrownMarch(troopInfo);
                        } else {
                            TroopService.instance.withdraw(troopInfo);
                        }
                    }
                    break;
                case waitingAttack:
                    if (Time.nowLong() - troopInfo.getEndMarchTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in waitingAttack without battle object, id {}, user {} node {}, withdraw it!", troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId());
                            TroopService.instance.withdraw(troopInfo);
                        } else {
                            BattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case battle:
                    if (Time.nowLong() - troopInfo.getEndBattleTime() > 600000) {
                        if (!mapNode.isInBattle()) {
                            LoggerService.error("found troopinfo in battle without battle object, id {}, user {} node {}, safeRemove it!", troopInfo.getId(), troopInfo.getUserId(),
                                    mapNode.getId());
                            TroopService.instance.safeRemove(troopInfo);
                        } else {
                            BattleService.instance.checkBattleIsFailed(mapNode);
                        }
                    }
                    break;
                case stay:
                    switch (troopInfo.getMarchType()) {
                    case defence:
                        if (!mapNode.isInBattle()) {
                            this.safeRemove(troopInfo);
                        } else {
                            BattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case farm:
                        if (!mapNode.isInBattle() && troopInfo.getTimeLeft() == 0) {
                            if (troopInfo.needRestoreFarmEvent()) {
                                ScheduleEventManager.instance.submit(new RefreshFarmEvent(mapNode.getId(), Time.nowLong()));
                            }
                        }
                        break;
                    case farmHighEnergeOre:
                        if (!mapNode.isInBattle() && troopInfo.getTimeLeft() == 0) {
                            if (troopInfo.needRestoreFarmEvent()) {
                                ScheduleEventManager.instance.submit(new FinishFarmHighEnergeOreEvent(user.getId(), troopInfo.getId(), Time.nowLong()));
                            }
                        }
                        break;
                    case reinforce:
                        if (mapNode.getId() == user.getCityNodeId()) {
                            this.safeRemove(troopInfo);
                        } else if (!mapNode.getDefendTroops().containsKey(troopInfo.getId())) {
                            if(!mapNode.isInBattle()){
                                LoggerService.error("found troopinfo stay reinforce not in defend troops, id {}, user {} node {}, enter node!", troopInfo.getId(),
                                        troopInfo.getUserId(), mapNode.getId());
                                TroopService.instance.enterReinforceNode(troopInfo);
                            }
                        }
                        if (mapNode.isInBattle()) {
                            BattleService.instance.checkBattleIsFailed(mapNode);
                        }
                        break;
                    case attackAllianceNpc:
                    case attack:
                    case transport:
                        LoggerService.error("found troopinfo stay in attack, id {}, user {} node {}, withdraw!", troopInfo.getId(), troopInfo.getUserId(), mapNode.getId());
                        TroopService.instance.withdraw(troopInfo);
                        break;
                    case spy:
                        break;
                    case challengeNpc4:
                        if (mapNode.getId() == user.getCityNodeId()) {
                            this.safeRemove(troopInfo);
                        }
                        break;
                    case treasure:
                        if (!mapNode.isInBattle() && troopInfo.getTimeLeft() == 0) {
                            TreasureService.instance.finishFarm(troopInfo, MarchTimeType.Calc);
                            TreasureService.instance.refresh(mapNode.getId());
                        }
                        break;
                    default:
                        break;
                    }
                    break;
                }
            } catch (Exception e) {
                LoggerService.error("login check of troop faield", e);
                TroopService.instance.withdraw(troopInfo);
            }
        }

    }

    public void recallMarch(long userId, long troopId) {
        TroopInfo troopInfo = getTroopInfo(userId, troopId);
        if (troopInfo == null)
            return;
        Set<Long> nodeIds = Sets.newHashSet();
        nodeIds.add(troopInfo.getToNodeId());
        nodeIds.add(troopInfo.getFromNodeId());
        MapNodeManager.getInstance().lockNodes(nodeIds.toArray(new Long[0]));

        MapNode toNode = MapNodeManager.getInstance().getMapNodeWrite(troopInfo.getToNodeId());

        Assertion.notNull(troopInfo, RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] doesn't exists", userId, troopId);
        Assertion.isFalse(isWithdraw(troopInfo), RPCErrorType.ErrorDataError, "troopInfo  [%d , %d] is withdrawing", userId, troopId);

        switch (troopInfo.getStatus()) {
        case marching:
        case rallying:
            withdraw(troopInfo);
            break;
        case stay:
            if (troopInfo.getMarchType() == MarchType.farm && toNode.isResourceNode()) {
                FarmService.instance.finishFarm(troopInfo, MarchTimeType.Calc);
                FarmService.instance.refresh(toNode.getId());
            } else if (troopInfo.getMarchType() == MarchType.treasure && toNode.isTreasureNode()) {
                TreasureService.instance.finishFarm(troopInfo, MarchTimeType.Calc);
                TreasureService.instance.refresh(toNode.getId());
            } else if (troopInfo.getMarchType() == MarchType.farmHighEnergeOre && toNode.isHighEnergeOreNode()) {
                FarmService.instance.finishFarmHighEnergeOre(troopInfo, MarchTimeType.Calc);
            } else {
                withdraw(troopInfo);
            }
            break;
        case battle:
        case waitingAttack:
            throw RPCExceptions.error(RPCErrorType.ErrorRecallBattleTroop, "user %d recall troop %d in battle", userId, troopId);
        default:
            break;
        }
    }

    public void sendBackMarch(long userId, long troopId, MarchTimeType marchTimeType) {
        MapNodeManager.getInstance().lockUser(userId);// 取玩家所有的部队之前,锁点处理
        TroopInfo troopInfo = this.getTroopInfo(userId, troopId);
        troopInfo.setMarchType(MarchType.sendback);
        update(troopInfo);
        MapNode defCity = MapNodeManager.getInstance().getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo, marchTimeType);
    }

    public void sendBackRally(TroopInfo troopInfo) {
        MapNode defCity = MapNodeManager.getInstance().getMapNodeWrite(troopInfo.getToNodeId());
        if (defCity.isInBattle()) {
            return;
        }
        withdraw(troopInfo);
    }

    public int getUserTroopFightPower(UserInfo user) {
        int result = 0;
        List<TroopInfo> list = getTroopInfoList(user.getId());
        for (TroopInfo t : list) {
            result += WarriorConfManager.getInstance().getWarriorPower(t.getSoldiers());
        }
        return result;
    }

    public void setTroopStatus(TroopInfo troopInfo, TroopStatus status) {
        troopInfo.setStatus(status);
        TroopService.instance.update(troopInfo);
    }

    public int getTroopQueueMaxNum(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        return GlobalConf.instance.getDefaultMarchingQueue() + CityService.instance.getUserEffectValue(user, TechEffectType.toQueue);
    }

    public void checkTroopQueue(UserInfo user) {
        int max = getTroopQueueMaxNum(user.getId());
        int cur = 0;
        List<TroopInfo> troopInfoList = this.getTroopInfoList(user.getId());
        for (TroopInfo troopInfo : troopInfoList) {
            MarchType marchType = troopInfo.getMarchType();
            if (marchType == MarchType.attack || marchType == MarchType.farm || marchType == MarchType.joinRally || marchType == MarchType.rally || marchType == MarchType.transport
                    || marchType == MarchType.spy || marchType == MarchType.reinforce || marchType == MarchType.npc || marchType == MarchType.attackAllianceNpc || marchType == MarchType.visitNpc
                    || marchType == MarchType.attackWaterMonster || marchType == MarchType.challengeNpc4 || marchType == MarchType.attackNpc6 || marchType == MarchType.remKill
                    || marchType == MarchType.attackSummonMonster || marchType == MarchType.attackPveChapter || marchType == MarchType.unlockHighEnergeOre) {
                cur++;
            }
        }

        Assertion.isTrue(max > cur, RPCErrorType.ErrorDataError, "User : %d , Max Troop Num : %d , Current Troop Num : %d", user.getId(), max, cur);
    }

    public int getTroopLoad(TroopInfo troopInfo) {
        return getTroopLoad(troopInfo.getUserId(), troopInfo.getSoldiers());
    }

    public int getTroopLoad(long userId, Map<Integer, Integer> soliders) {
        int load = WarriorConfManager.getInstance().getLoad(soliders);
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        float addRate = CityService.instance.getUserEffectValue(userInfo, TechEffectType.troopLoad) / ConstantConfig.base_percent_value;
        load *= 1 + addRate;
        return load;
    }

    public List<TroopInfo> getReinforcingTroops(MapNode node) {
        List<TroopInfo> ret = new ArrayList<TroopInfo>();
        for (Entry<Long, Long> entry : node.getDefendTroops().entrySet()) {
            if (entry.getValue() != node.getUserId()) {
                TroopInfo troopInfo = getTroopInfo(entry.getValue(), entry.getKey());
                if (troopInfo != null) {
                    ret.add(troopInfo);
                }
            }
        }
        return ret;
    }

    public void safeRemoveTroops(long userId) {
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(userId);
        for (TroopInfo troop : troops) {
            if (troop.getMarchType() == MarchType.crownMarch) {
                continue;
            }
            if (troop.getMarchType() == MarchType.farm && troop.getStatus() == TroopStatus.stay) {
                long oldNodeId = troop.getToNodeId();
                FarmService.instance.finishFarm(troop, MarchTimeType.Calc);
                FarmService.instance.refresh(oldNodeId);
            } else if (troop.getMarchType() == MarchType.farmHighEnergeOre && troop.getStatus() == TroopStatus.stay) {
                FarmService.instance.finishFarmHighEnergeOre(troop, MarchTimeType.Calc);
            } else if (troop.getStatus() == TroopStatus.marching && troop.getUsedStamina() > 0) {
                returnStamina(troop);
            }
            TroopService.instance.safeRemove(troop);
        }
    }

    public boolean isToSelfCity(TroopInfo troopInfo) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        return (mapNode.getUserId() == troopInfo.getUserId() && mapNode.isCity());
    }

    public boolean isWithdraw(TroopInfo troopInfo) {
        return TroopService.instance.isToSelfCity(troopInfo);
    }

    /**
     * 1.退盟时,召回所有已经驻防在联盟建筑, 联盟其他玩家, 或者正在采集超级采集点的部队
     * 
     * 2.所有正在行军的驻防、运输部队均召回
     */
    public void recallTroopsWhenLeaveAlliance(long allianceId, long userId) {
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(userId);
        for (TroopInfo troop : troops) {
            if (troop.getStatus() == TroopStatus.stay) {
                MapNode tempNode = MapNodeManager.getInstance().getMapNodeRead(troop.getToNodeId());
                if (tempNode.isSuperResourceNode()) {
                    FarmService.instance.finishFarm(troop, MarchTimeType.Calc);
                    FarmService.instance.refresh(tempNode.getId());
                } else if (tempNode.isAllianceNode())
                    TroopService.instance.withdraw(troop);
                else if (tempNode.isTreasureNode()) {
                    TreasureService.instance.finishFarm(troop, MarchTimeType.Calc);
                } else if (BattleService.instance.isEnemy(userId, tempNode))
                    TroopService.instance.withdraw(troop);
            }
            if (!TroopService.instance.isWithdraw(troop)) {
                if (troop.getMarchType() == MarchType.reinforce || troop.getMarchType() == MarchType.transport) {
                    TroopService.instance.withdraw(troop);
                }
            }
        }
    }

    /**
     * 退盟时,遣返所有已经驻防的友军
     */
    public void deportacionTroopsWhenLeaveAlliance(UserInfo userInfo) {
        Set<TroopInfo> troops = Sets.newHashSet();
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(userInfo.getCityNodeId());
        for (TroopInfo troop : TroopService.instance.getDefendTroopList(node.getId())) {
            if (BattleService.instance.isEnemy(troop.getUserId(), userInfo.getId())) {
                troops.add(troop);
            }
        }
        for (TroopInfo troopInfo : troops) {
            TroopService.instance.withdraw(troopInfo);
        }
    }

    public int getReforcementSoliderCountLeft(MapNode mapNode, TroopInfo troopInfo) {
        int reforcementCapacity = getReforcementSoliderMaxCount(mapNode, troopInfo);
        int count = 0;
        for (TroopInfo troop : TroopService.instance.getDefendTroopList(mapNode.getId())) {
            if (mapNode.isCity() && troop.getUserId() == mapNode.getUserId()) {
                continue;
            }
            count += troop.getSoldierPop();
        }

        return reforcementCapacity - count;
    }

    public int getReforcementSoliderMaxCount(MapNode mapNode, TroopInfo troopInfo) {
        int reforcementCapacity = 0;
        if (mapNode.getType() != null) {
            switch (mapNode.getType()) {
            case mapCity:
                UserInfo user = AccountService.instance.getUserInfo(mapNode.getUserId());
                if (user == null) {
                    LoggerService.error("getReforcementSoliderMaxCount in cityNode not found user, {} {}", mapNode.getId(), mapNode.getUserId());
                    return 0;
                }
                int a = CityService.instance.getUserEffectValue(user, TechEffectType.reforcementCapacity);
                float addRate = CityService.instance.getUserEffectValue(user, TechEffectType.reforcementCapacityAddRate) / ConstantConfig.base_percent_value;
                reforcementCapacity = (int) (a * (1 + addRate));
                break;
            case mapAllianceCity:
            case mapAllianceTechBuilding1:
            case mapAllianceTechBuilding2:
            case mapAllianceTechBuilding3:
            case mapAllianceFlag:
            case mapKingdom:
            case mapKingdomTower:
            case mapViceCityYD:
            case mapViceCityHJ:
            case mapViceCityWS:
                List<Long> userIds = new ArrayList<Long>();
                if (troopInfo != null) {
                    userIds.add(troopInfo.getUserId());
                }
                userIds.addAll(mapNode.getDefendTroops().values());
                for (long userId : userIds) {
                    UserInfo userInfo = AccountService.instance.getUserInfo(userId);
                    int count = AllianceRallyService.instance.getMaxRallySoldierCount(userInfo);
                    if (count > reforcementCapacity) {
                        reforcementCapacity = count;
                    }
                }
                if (mapNode.getDefendTroops().isEmpty()) {
                    if (troopInfo != null) {
                        reforcementCapacity = Math.max(troopInfo.getSoldierPop(), reforcementCapacity);
                    }
                }
                break;
            case mapAllianceStronghold:
            case mapAlliancePortalTower:
            case mapAlliancePortalGate:
                reforcementCapacity = Integer.MAX_VALUE;
                break;
            case mapAllianceCarnivalCity:
            	AllianceBuildingCarnivalConf conf = AllianceBuildingConfManager.getInstance().getCarnivalBuildingConfByLv(mapNode.getLevel());
            	reforcementCapacity = conf.getTroopLimit();
            	break;
            default:
                break;
            }
        }
        return reforcementCapacity;
    }

    public void withdrawAllAttackingRallyPartnerTroops(TroopInfo leaderTroop) {
        for (TroopInfo partnerTroop : AllianceRallyService.instance.getPartnerTroops(leaderTroop)) {
            if (partnerTroop != null) {
                if (partnerTroop.isRallyPartnerInRallyMarching() || partnerTroop.isRallyPartnerInWaiting()) {
                    this.withdraw(partnerTroop);
                }
            }
        }
    }

    public void speedUpTroop(TroopInfo troopInfo, int timeLeft, int marchTime) {
        long oldEndMarchTime = troopInfo.getEndMarchTime();
        troopInfo.setMarchTime(marchTime);
        troopInfo.setStartPosition(troopInfo.getCurrentPosition());
        troopInfo.setStartMarchTime(Time.nowLong());
        troopInfo.setEndMarchTime(troopInfo.getStartMarchTime() + timeLeft);
        TroopService.instance.update(troopInfo);
        addTroopTimeLog(troopInfo);
        if (troopInfo.isRallyLeader()) {
            for (TroopInfo partnerTroop : AllianceRallyService.instance.getPartnerTroops(troopInfo)) {
                partnerTroop.setMarchTime(marchTime);
                partnerTroop.setStartPosition(troopInfo.getStartPosition());
                partnerTroop.setStartMarchTime(troopInfo.getStartMarchTime());
                partnerTroop.setEndMarchTime(troopInfo.getEndMarchTime());
                TroopService.instance.update(partnerTroop);
            }
        }
        MarchingTroop marchingTroop = MarchingTroopManager.getInstance().getTroopWrite(troopInfo.getId());
        marchingTroop.setEndMarchTime(troopInfo.getEndMarchTime());
        marchingTroop.setMarchTime(marchTime);
        marchingTroop.addSpeedUpCount();
        marchingTroop.update();
        updateBattleOnSpeedUpMarching(troopInfo, oldEndMarchTime);
        updateTroopViewOnSpeedUpMarching(troopInfo);
        ScheduleEventManager.instance.submit(new FinishMarchEvent(troopInfo.getUserId(), troopInfo.getId(), troopInfo.getToNodeId(), troopInfo.isNpc(), troopInfo.getTimeLeft()));
    }

    public void updateTroopViewOnSpeedUpMarching(TroopInfo troopInfo) {
        MapNode mapNode = null;
        if (troopInfo.isRallyTroop() && !TroopService.instance.isWithdraw(troopInfo)) {
            mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getRallyNodeId());
        } else {
            mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        }
        boolean isEmptyKingdomNode = mapNode.getDefendTroops().isEmpty() && (mapNode.isKingdomNode() || mapNode.isKingdomTower() || mapNode.isViceCityNode());
        Set<Long> userIds = new HashSet<Long>();
        if (BattleService.instance.isEnemy(troopInfo, mapNode) || isEmptyKingdomNode) {
            WorldAlliance defendAlliance = WorldAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                for (AllianceMember member : AllianceService.instance.getAllianceMembers(defendAlliance.getId())) {
                    userIds.add(member.getUserId());
                }
            }
            WorldAlliance troopAlliance = WorldAllianceManager.getInstance().getTroopAlliance(troopInfo);
            if (troopAlliance != null) {
                for (AllianceMember member : AllianceService.instance.getAllianceMembers(troopAlliance.getId())) {
                    userIds.add(member.getUserId());
                }
            }
        } else {
            WorldAlliance defendAlliance = WorldAllianceManager.getInstance().getMapNodeAlliance(mapNode);
            if (defendAlliance != null) {
                for (AllianceMember member : AllianceService.instance.getAllianceMembers(defendAlliance.getId())) {
                    userIds.add(member.getUserId());
                }
            }
            for (WorldAlliance attackAlliance : AllianceBattleManager.getInstance().getAttackingAlliances(mapNode, true)) {
                for (AllianceMember member : AllianceService.instance.getAllianceMembers(attackAlliance.getId())) {
                    userIds.add(member.getUserId());
                }
            }
        }
        userIds.add(troopInfo.getUserId());
        userIds.add(mapNode.getUserId());
        CrossOptimizeManager.sendUpdateSpeedUpAllianceBattleTroopMessage(userIds, troopInfo);
    }

    private void updateBattleOnSpeedUpMarching(TroopInfo troopInfo, long oldEndMarchTime) {
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
        if (node.isInBattle()) {
            Battle battle = WorldBattleManager.getInstance().getBattleRead(node.getBattleId());
            if (battle != null && !BattleService.instance.needWaitBattle(troopInfo, node)) {
                boolean fullData = oldEndMarchTime > battle.getFinishTime();
                BattleService.instance.addMarchingArmyToBattleWatcher(node, troopInfo.getId(), fullData);
            }
        }
    }

    public void startAttackAlianceBossMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId) {
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.getType() == GlobalType.mapAllianceFlag, "userId:%d,allianceId:%d", user.getId(), user.getAllianceId());
        Assertion.isTrue(AllianceBossService.instance.allianceBossCanFight(user.getAllianceId()), RPCErrorType.ErrorAllianceBossExpired, "userId:%d,allianceId:%d", user.getId(), user.getAllianceId());
        AllianceMapNode allianceMapNode = (AllianceMapNode) targetNode;
        Assertion.isTrue(allianceMapNode.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorAllianceBossNotMyAlliance, "userId:%d,allianceId:%d,nodeAllianceId:%d", user.getId(), user
                .getAllianceId(), allianceMapNode.getAllianceId());
        Assertion.isTrue(AllianceBossService.instance.isOccupiedByBoss(allianceMapNode), RPCErrorType.ErrorDataError, "userId:%d,allianceId:%d", user.getId(), user.getAllianceId());
        int now = Time.nowInt();
        ViewAllianceBossGlobalState viewGlobalState = AllianceBossWarManager.instance.getViewGlobalState();

        Assertion.isTrue(viewGlobalState.isViewValidTime(), RPCErrorType.ErrorAllianceBossExpired, "userId:%d,allianceId:%d,rewardTime:%d,now:%d", user.getId(), user.getAllianceId(), viewGlobalState
                .getRewardTime(), now);

        UserAllianceBoss userBoss = AllianceBossService.instance.getUserAllianceBoss(user.getId(), viewGlobalState.getId());
        Assertion.isTrue(userBoss == null || userBoss.getAllianceId() == user.getAllianceId(), RPCErrorType.ErrorAllianceBossAnotherAlliance, "userId:%d,allianceId:%d,rewardTime:%d,ubAllianceId:%s",
                user.getId(), user.getAllianceId(), viewGlobalState.getRewardTime(), userBoss == null ? "null" : userBoss.getAllianceId() + "");

        // 增加用户队列数判断
        if (targetNode.getDefendTroops().containsValue(user.getId())) {
            // 联盟boss战特殊错误码
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceBossUserAttack);
        }

        if (targetNode.getMarchingTroops().containsValue(user.getId())) {
            throw RPCExceptions.error(RPCErrorType.ErrorAllianceBossUserAttack);
        }

        OperateLogService.instance.logBattle(user.getId(), OperateBattleType.territoryDef);
        addMarchLog(user.getId(), "atk_alli_def", targetNode.getId(), targetNode.getLevel());
        TroopInfo troop = startMarch(user, soldiers, fighterId, targetNodeId, MarchType.attackAllianceNpc, null);
        update(troop);
    }

    public void withdrawAllianceBoss(TroopInfo troopInfo) {
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());

        safeRemoveAllianceBossTroop(troopInfo);

        // 触发下一波的逻辑
        long allianceId = ((AllianceMapNode) mapNode).getAllianceId();
        AllianceBossService.instance.tryToStartWaveBossMarch(allianceId, mapNode);
    }

    public void safeRemoveAllianceBossTroop(TroopInfo troopInfo) {
        // 执行撤军逻辑
        LoggerService.debug("withdrawAllianceBoss-startTime {} endTime {} nowTime {} currentPosition{}", troopInfo.getStartMarchTime(), troopInfo.getEndMarchTime(), Time.nowLong(), troopInfo
                .getCurrentPosition());
        removeMarchingTroop(troopInfo);
        removeWaitingAttackTroopInNode(troopInfo);

        long bossId = troopInfo.getAllianceBossId();
        AllianceBossNpcInfo npcInfo = AllianceBossService.instance.getAllianceBossNpc(bossId);
        long allianceId = npcInfo.getAllianceId();
        TowerManager.instance.safeRemoveWatchingAllianceBossTroop(allianceId, troopInfo.getId());
        LoggerService.debug("withdrawAllianceBoss troopId:{},npcId:{},node:{},allianceId:{}", troopInfo.getId(), troopInfo.getAllianceBossId(), troopInfo.getToNodeId(), allianceId);

        // 删除troopInfo
        delete(troopInfo);
        // 将怪物设置为死掉
        npcInfo.markKilled();
        AllianceBossService.instance.updateAllianceBossNpc(npcInfo);
    }

    // 方法不能用strogemanage返回对象,因为通过dbtool返回的对象不能执行db操作
    public List<TroopInfo> getAllianceBossTroopByBossIds(List<Long> npcIdList) {
        if (npcIdList.size() == 0) {
            return new ArrayList<TroopInfo>();
        }

        String sql = "select * from " + TroopInfo.EntryName + " where alliance_boss_id in (" + StringUtils.join(npcIdList, ",") + ");";

        List<TroopInfo> mapList = storageManager.getMysqlStorageProvider().getDbTool().queryList(sql, TroopInfo.class, new Object[0]);
        return mapList;
    }

    public void safeRemoveTroopCauseAllianceBoss(TroopInfo leaderTroop, MapNode node) {
        Mails.sendAllianceFlagFightFaided(leaderTroop.getUserId(), MapNodeManager.getInstance().getNodeAllianceId(node));
        TroopService.instance.withdraw(leaderTroop);
    }

    public TroopInfo startChallengeNpc4(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getMagicCrystalOreOpenLimit(), RPCErrorType.ErrorDataError, "user %d city level is %d", user.getId(), cityLevel);
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isNpc4(), RPCErrorType.ErrorDataError, "user %d not allowed to attack the same alliance member", user.getId());
        Assertion.isTrue(NpcService.instance.canFightNpc4(user.getId(), NpcConfType.challenge), RPCErrorType.ErrorChallengeNpc4Limit, "user %d no npc4 fight count left", user.getId());
        Assertion.isTrue(user.getFromServerId() == ConstantConfig.server_id, RPCErrorType.ErrorLegendWarRelamLimit, "user %d not allowed to challenge npc4 cross server", user.getId());
        
        Assertion.isFalse(AccountService.instance.inNoviceProtect(user.getId()), RPCErrorType.ErrorInNoviceProtect, "user %d in novice protect", user.getId());
        addMarchLog(user.getId(), "challenge_ruin", targetNode.getId(), targetNode.getLevel());
        return startMarch(user, soldiers, fighterId, targetNode.getId(), MarchType.challengeNpc4, null);
    }

    public TroopInfo startAttackNpc6March(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId) {
        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isNpc6(), RPCErrorType.ErrorDataError, "node:{},type:{} is not water monster npc", targetNodeId, targetNode.getType());

        Npc6Node npc6Node = (Npc6Node) targetNode;
        Assertion.isTrue(Npc6ActivityService.instance.canStartAttackNpc6March(user.getId(), npc6Node.getActivityId()), RPCErrorType.ErrorDataError, "user %d attack npc6 max times today", user
                .getId());
        addMarchLog(user.getId(), "atk_npc6", targetNode.getId(), targetNode.getLevel());
        CityService.instance.refreshStamina(user);
        TroopInfo troop = startMarch(user, soliders, fighterId, targetNode.getId(), MarchType.attackNpc6, null);
        troop.setUsedStamina(GlobalConf.instance.getEventMonsterCost());
        troop.setTempUsedStamina(GlobalConf.instance.getEventMonsterCost());
        update(troop);
        RewardService.getInstance().pay(user, GlobalType.stamina.getId(), GlobalConf.instance.getEventMonsterCost());
        return troop;
    }

    public TroopInfo startAttackPveChapterMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId) {
        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isPveChapterNode(), RPCErrorType.ErrorDataError, "node:{},type:{} is not water monster npc", targetNodeId, targetNode.getType());
        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(user.getId())) {
            if (TroopService.instance.isWithdraw(troopInfo))
                continue;
            Assertion.isTrue(troopInfo.getMarchType() != MarchType.attackPveChapter, RPCErrorType.ErrorPveTroopNumLimit, "user %d already has troops to attack pve chapter", user.getId());
        }
        Assertion.isTrue(UserPveChapterService.instance.attackGid(user.getId()) > 0, RPCErrorType.ErrorDataError, "user %d attack pve chapter node error", user.getId());
        return startMarch(user, soliders, fighterId, targetNode.getId(), MarchType.attackPveChapter, null);
    }

    public TroopInfo startAttackRemKillMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId, int remKillGid, int remKillLevel, int count) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= GlobalConf.instance.getRemKillOpenLevel(), RPCErrorType.ErrorDataError, "user %d rem kill city level limit", user.getId());
        RemKillBaseConf conf = ConfigManager.getInstance().getRemKillBaseConfMap().get(remKillGid);
        Assertion.isTrue(cityLevel >= conf.getLevelMin() && cityLevel <= conf.getLevelMax(), RPCErrorType.ErrorDataError,
                "user %d rem kill city level limit. userlevel=%d,minlevel=%d, maxlevel=%d", user.getId(), cityLevel, conf.getLevelMin(), conf.getLevelMax());
        Assertion.isTrue(RemKillService.instance.canStartRemKillMarch(user.getId(), conf), RPCErrorType.ErrorDataError, "user %d attack rem kill is max today",
                user.getId());
        Assertion.isFalse(RemKillService.instance.hasRemKillMarch(user.getId(), conf), RPCErrorType.ErrorRemKillMarchLimitGid, "user %d has troop attack rem kill gid %d",
                user.getId(), conf.getGid());

        UserPveInfo pve = NpcService.instance.getUserPveInfo(user);
        Assertion.isTrue(remKillLevel < conf.getLevelConfs().size() && pve.getRemkillLastLevel(remKillGid) + 1 >= remKillLevel, RPCErrorType.ErrorDataError,
                "user %d rem %d is unlock", user.getId(), remKillGid);

        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(user.getId())) {
            if (troopInfo.getToNodeId() == targetNodeId) {
                Assertion.isTrue(troopInfo.getMarchType() != MarchType.remKill, RPCErrorType.ErrorRemKillMarchLimit, "user %d is already start rem kill march to node %d", user.getId(), targetNodeId);
            }
        }

        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isNpc4(), RPCErrorType.ErrorDataError, "node:{},type:{} is not water monster npc", targetNodeId, targetNode.getType());
        CityService.instance.refreshStamina(user);
        TroopInfo troop = startMarch(user, soliders, fighterId, targetNode.getId(), MarchType.remKill, null);
        int costStamina = GlobalConf.instance.getRemKillCost() * count;
        troop.setUsedStamina(costStamina);
        troop.setTempUsedStamina(costStamina);
        troop.setRemKillGid(remKillGid);
        troop.setRemKillLevel(remKillLevel);
        troop.setCount(count);
        update(troop);
        RewardService.getInstance().pay(user, GlobalType.stamina.getId(), costStamina);
        addMarchLog(user.getId(), "remkill_ruin", targetNode.getId(), targetNode.getLevel());
        if(remKillGid == 1){
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.RuinsResidentExplore,1);
        }else if(remKillGid == 2){
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.RuinsTechnologyExplore,1);
        }else if(remKillGid == 3){
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.RuinsHallExplore,1);
        }
        UserDeviceXpService.instance.logTroop(user.getId(), DeviceXpType.RemKill, troop.getId());
        UserCityCodeXpService.instance.logTroop(user.getId(), DeviceXpType.RemKill, troop.getId());
        return troop;
    }

    public void startFarmHighEnergeOreMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId, int highEnergeOreLevel) {
        int highEnergeOreTroopCount = getHighEnergeOreTroopCount(user, MarchType.farmHighEnergeOre);
        Assertion.isTrue(highEnergeOreTroopCount == 0, RPCErrorType.ErrorFarmHighEnergeOreTroopCount, "user %d high energe ore troop count %d", user.getId(),
                highEnergeOreTroopCount);
        Assertion.isTrue(highEnergeOreLevel >= 0 && highEnergeOreLevel < ConfigManager.getInstance().getHighEnergeOreFarmList().size(),
                RPCErrorType.ErrorDataError, "user %d high energe ore level %d error!", user.getId(), highEnergeOreLevel);
        HighEnergeOreFarmConf conf = ConfigManager.getInstance().getHighEnergeOreFarmList().get(highEnergeOreLevel);
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= conf.getLevelMin(), RPCErrorType.ErrorDataError, "user %d high energe ore level %d citylevel %d too low", user.getId(),
                highEnergeOreLevel, cityLevel);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(targetNode.isHighEnergeOreNode(), RPCErrorType.ErrorDataError, "node:{},type:{} is not high energe ore node", targetNodeId,
                targetNode.getType());

        UserHighEnergeOre userHighEnergeOre = FarmService.instance.getAndRefreshUserHighEnergeOre(user.getId());
        Assertion.isTrue(highEnergeOreLevel <= userHighEnergeOre.getOpenLevel(), RPCErrorType.ErrorDataError,
                "user %d high energe ore troop farm level error!farm level=%d, user open level=%d", user.getId(), highEnergeOreLevel,
                userHighEnergeOre.getOpenLevel());
        Assertion.isTrue(userHighEnergeOre.getFarmTime() < GlobalConf.instance.getHighEnergeOreFarmTime(), RPCErrorType.ErrorDataError,
                "user %d farm time %d exceed limit!", user.getId(), userHighEnergeOre.getFarmTime());
        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        OperateLogService.instance.logBattleFarmMarch(user.getId(), targetNode.getGid());
        OperateLogService.instance.logFarmHighEnerge(user.getId(), highEnergeOreLevel);
        TroopInfo troop = startMarch(user, soliders, fighterId, targetNode.getId(), MarchType.farmHighEnergeOre, null);
        troop.setHighEnergeOreLevel(highEnergeOreLevel);
        update(troop);
    }

    /**
     * @param user
     * @param list
     * @param targetNodeId
     * @param highEnergeOreLevel
     */
    public void startUnlockHighEnergeOreMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId, int highEnergeOreLevel) {
        int highEnergeOreTroopCount = getHighEnergeOreTroopCount(user, MarchType.unlockHighEnergeOre);
        Assertion.isTrue(highEnergeOreTroopCount == 0, RPCErrorType.ErrorUnlockHighEnergeOreTroopCount, "user %d high energe ore troop count %d", user.getId(),
                highEnergeOreTroopCount);
        Assertion.isTrue(highEnergeOreLevel >= 0 && highEnergeOreLevel < ConfigManager.getInstance().getHighEnergeOreFarmList().size(),
                RPCErrorType.ErrorDataError, "user %d high energe ore level %d error!", user.getId(), highEnergeOreLevel);
        HighEnergeOreFarmConf conf = ConfigManager.getInstance().getHighEnergeOreFarmList().get(highEnergeOreLevel);
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        Assertion.isTrue(cityLevel >= conf.getLevelMin(), RPCErrorType.ErrorDataError, "user %d high energe ore level %d citylevel %d too low", user.getId(),
                highEnergeOreLevel, cityLevel);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);        
        Assertion.isTrue(targetNode.isHighEnergeOreNode(), RPCErrorType.ErrorDataError, "node:{},type:{} is not high energe ore node", targetNodeId,
                targetNode.getType());

        UserHighEnergeOre userHighEnergeOre = FarmService.instance.getUserHighEnergeOre(user.getId());
        Assertion.isTrue(highEnergeOreLevel == userHighEnergeOre.getOpenLevel() + 1, RPCErrorType.ErrorDataError,
                "user %d high energe ore troop open level error!attacklevel=%d, user open level=%d", user.getId(), highEnergeOreLevel,
                userHighEnergeOre.getOpenLevel());

        Map<Integer, Integer> soliders = GameUtility.convertIntListToMap(list);
        TroopInfo troop = startMarch(user, soliders, fighterId, targetNode.getId(), MarchType.unlockHighEnergeOre, null);
        troop.setHighEnergeOreLevel(highEnergeOreLevel);
        update(troop);
    }

    private int getHighEnergeOreTroopCount(UserInfo user, MarchType marchType) {
        Assertion.isTrue(marchType == MarchType.unlockHighEnergeOre || marchType == MarchType.farmHighEnergeOre, "march type error! marchType=%s",
                marchType.toString());
        List<TroopInfo> troops = this.getTroopInfoList(user.getId());
        int count = 0;
        for (TroopInfo t : troops) {
            if (t.getMarchType() == marchType && t.getFromNodeId() == user.getCityNodeId()) {
                count++;
            }
        }
        return count;
    }

    public void returnStamina(TroopInfo troopInfo) {
        UserInfo user = AccountService.instance.getUserInfo(troopInfo.getUserId());
        if(troopInfo.getUsedStamina() == 0 && troopInfo.getTempUsedStamina() > 0){
            UserDiligenceService.instance.record(user.getId(), DiligenceType.CostStamina, troopInfo.getTempUsedStamina());
        }
        if (troopInfo.getUsedStamina() > 0) {
            RewardService.getInstance().giveReward(user, GlobalType.stamina.getId(), troopInfo.getUsedStamina(), 0, false);
            troopInfo.setUsedStamina(0);
            this.update(troopInfo);
        }
        if (troopInfo.getPetStamina() > 0) {
            RewardService.getInstance().giveReward(user, GlobalType.petStamina.getId(), troopInfo.getPetStamina());
            troopInfo.setPetStamina(0);
            this.update(troopInfo);
        }
        troopInfo.setTempUsedStamina(0);
        
        if(troopInfo.getUsedUraniumMonsterItem() > 0) {
            Reward cost = GlobalConf.instance.getUraniumMonsterCost();
            Reward multiCost = new Reward(cost.getId(), cost.getLevel(), cost.getCount() * troopInfo.getUsedUraniumMonsterItem());
        	RewardService.getInstance().giveReward(user, multiCost);
        	troopInfo.setUsedUraniumMonsterItem(0);
        	this.update(troopInfo);
        }
        this.update(troopInfo);
    }

    private void arriveTreasureNode(TroopInfo troopInfo, MapNode mapNode) {
        if (troopInfo.getMarchType() == MarchType.treasure) {
            TreasureService.instance.startFarm(troopInfo);
        } else if (troopInfo.getMarchType() == MarchType.spy) {
            spyNode(troopInfo, mapNode);
        } else {
            withdraw(troopInfo);
        }
    }

    private void addTroopSoliderCountLimitLog(long userId, int limit, int init, int troopSoldierLimit, int troopSoldierLimitPercent, int militaryAdd) {
        try {
            RewardLog log = new RewardLog(limit, 0, 0, String.valueOf(init), String.valueOf(troopSoldierLimit), String.valueOf(troopSoldierLimitPercent),
                    String.valueOf(militaryAdd));
            log.setLogName("troop_queue_limit");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add troop_queue_limit log error");
        }
    }

    public void addTroopTimeLog(TroopInfo troopInfo) {
        try {
            LogItem log = new LogItem();
            log.name = "troop_time";
            log.userId = troopInfo.getUserId();
            log.timestamp = Time.nowLong();
            HashMap params = new HashMap();
            params.put("a", "tox_" + MapNode.idToX(troopInfo.getToNodeId()));
            params.put("b", "toy_" + MapNode.idToY(troopInfo.getToNodeId()));
            params.put("c", "mt_" + troopInfo.getMarchType().id());
            params.put("d", "tid_" + troopInfo.getId());
            params.put("e", "tl_" + troopInfo.getTimeLeft());
            log.params = params;
            LoggerService.instance.getRequestLogger().log(log);
        } catch (Exception e) {
            LoggerService.error("add troop_time log error");
        }
    }

    public void addMarchLog(long userId, String name, long nodeId, int level) {
        try {
            LogItem log = new LogItem();
            log.name = name;
            log.userId = userId;
            log.timestamp = Time.nowLong();
            HashMap params = new HashMap();
            params.put("a", "tox_" + MapNode.idToX(nodeId));
            params.put("b", "toy_" + MapNode.idToY(nodeId));
            params.put("c", "lv_" + level);
            log.params = params;
            LoggerService.instance.getRequestLogger().log(log);
        } catch (Exception e) {
            LoggerService.error("add " + name + " log error");
        }
    }

    public void addFirstKillPve(long userId, long nodeId, int level) {
        try {
            RewardLog log = new RewardLog(MapNode.idToX(nodeId), MapNode.idToY(nodeId), level);
            log.setLogName("first_kill");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add troop_queue_limit log error");
        }
    }

    public void addKingdomWarMarchLog(long userId, MapNode targetNode) {
        boolean realmWar = false;
        if (targetNode.isKingdomNode() || targetNode.isKingdomTower()) {
            realmWar = true;
        } else if (targetNode.isAllianceCity() && targetNode instanceof AllianceCityNode) {
            KingdomWar war = KingdomWarService.instance.getWar();
            if (war != null && war.getCrownAllianceId() == ((AllianceCityNode) targetNode).getAllianceId()) {
                realmWar = true;
            }
        }
        if (realmWar) {
            addMarchLog(userId, "realm_war", targetNode.getId(), targetNode.getLevel());
        }
    }
    
    
    public float getMarchSpeed(long userId, MapNode fromNode, MapNode targetNode, Map<Integer, Integer> soldiers, MarchType marchType) {
        float marchSpeed = Float.MAX_VALUE;
        if (marchType == MarchType.spy || marchType == MarchType.visitNpc ) {
            marchSpeed = GlobalConf.instance.getSpyMarchSpeed();
        } else if (marchType == MarchType.transport) {
            marchSpeed = GlobalConf.instance.getTransportMarchSpeed();
        } else if (marchType == MarchType.crownMarch) {
            marchSpeed = GlobalConf.instance.getCrownMarchSpeed();
        } else {
            for (int type : soldiers.keySet()) {
                WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(type);
                if (conf.getMoveSpeed() < marchSpeed) {
                    marchSpeed = conf.getMoveSpeed();
                }
            }
        }
        marchSpeed /= GlobalConf.instance.getMarchTimeSpeedRatio();
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        float addRate = 0;
        if (userId != UserInfo.NPC_USER) {
            addRate = CityService.instance.getUserEffectValue(userInfo, TechEffectType.marchSpeed) / ConstantConfig.base_percent_value;
        }
        
        if (marchType == MarchType.spy || marchType == MarchType.visitNpc) {
            //侦查塔20级要提高行军速度
            addRate += CityService.instance.getUserEffectValue(userInfo, TechEffectType.spyMarchSpeed) / ConstantConfig.base_percent_value;
        }


        boolean isAllianceBoss = false;
        if (targetNode != null && targetNode.isAllianceFlagInBossWar()) {
            if (userId != UserInfo.NPC_USER) {
                isAllianceBoss = true;
            }

        } else if (fromNode != null && fromNode.isAllianceFlagInBossWar()) {
            if (userId != UserInfo.NPC_USER) {
                if (!BattleService.instance.isEnemy(userId, fromNode)) {
                    isAllianceBoss = true;
                }
            }
        }

        marchSpeed *= 1 + addRate;
        if (isAllianceBoss) {
            marchSpeed = GlobalConf.instance.getAllianceBossMarchRate();
        }
        return marchSpeed;
    }
    
    
    public TroopInfo startAttackUraniumMonsterMarch(UserInfo user, List<Integer> list, Long fighterId, long targetNodeId, MarchType marchType, Integer count) {
    	int fightCount = count != null ? count : 1;
        Map<Integer, Integer> soldiers = GameUtility.convertIntListToMap(list);
        MapNode targetNode = MapNodeManager.getInstance().getMapNodeRead(targetNodeId);
        Assertion.isTrue(marchType == MarchType.UraniumMonster && targetNode.getGid() == GlobalType.mapUraniumMonster.id(),
                RPCErrorType.ErrorDataError, "node:%d ,type:%s is not uranium monster,or not match marchtype %s", targetNodeId, targetNode.getType(), marchType);
        Reward cost = GlobalConf.instance.getUraniumMonsterCost();
        Reward multiCost = new Reward(cost.getId(), cost.getLevel(), cost.getCount() * fightCount);
        int staminaCost = GlobalConf.instance.getEventMonsterCost() * fightCount;
        CityService.instance.refreshStamina(user);
        TroopInfo troop = startMarch(user, soldiers, fighterId, targetNode.getId(), marchType, null);
        troop.setUsedStamina(staminaCost);
        troop.setUsedUraniumMonsterItem(fightCount);
        RewardService.getInstance().pay(user, GlobalType.stamina.getId(), staminaCost);
        RewardService.getInstance().pay(user, multiCost);
        LoggerService.debug("startAttackUraniumMonsterMarch user:{}, marchTime :{}, count:{}", user.getId(), troop.getMarchTime(), fightCount);
        update(troop);
        return troop;
    }
    
    /**
     * 援助结束
     * 可能援助失败: 因为自己或者目标的城市被移动了
     * 
     * @param troopInfo
     */
    public void assistanceFinish(TroopInfo troopInfo) {
        if (troopInfo == null || troopInfo.getMarchType() != MarchType.transport || troopInfo.isTransportSucc()) {
            return;
        }
        UserTransportLimit userTransportLimit = getUserTransportLimit(troopInfo.getUserId());
        userTransportLimit.setAssistCount(userTransportLimit.getAssistCount() - 1);
        update(userTransportLimit);
        LoggerService.debug("ASSIST assistanceFailed. troop id {} user {} times {}", troopInfo.getId(), userTransportLimit.getUserId(), userTransportLimit.getAssistCount());
    }

    public UserDailyTransport create(UserDailyTransport userDailyTransport) {
        storageManager.create(userDailyTransport);
        return userDailyTransport;
    }

    public void delete(UserDailyTransport userDailyTransport) {
        storageManager.delete(userDailyTransport);
    }

    /**
     * 获取UserDailyTransport对象
     * 
     * @param userId
     * @return 不会为null
     */
    public UserDailyTransport getUserDailyTransport(long userId) {
        UserDailyTransport userDailyTransport = storageManager.getCross(UserDailyTransport.class, userId);
        if (userDailyTransport == null) {
            userDailyTransport = new UserDailyTransport();
            userDailyTransport.setUserId(userId);
            userDailyTransport.reset();
            create(userDailyTransport);
        } else if (!Time.isSameDay(userDailyTransport.getUpdateTime(), Time.nowLong())) {
            userDailyTransport.reset();
            update(userDailyTransport);
            LoggerService.debug("ASSIST resetAssistCount user {}, timeLong {}.", userId, Time.nowLong());
        }
        return userDailyTransport;
    }

    public void update(UserDailyTransport userDailyTransport) {
        storageManager.update(userDailyTransport);
    }

    // 盟友援助改为周限制
    public UserTransportLimit create(UserTransportLimit userTransportLimit) {
        storageManager.create(userTransportLimit);
        return userTransportLimit;
    }

    public void delete(UserTransportLimit userTransportLimit) {
        storageManager.delete(userTransportLimit);
    }

    /**
     * 获取UserTransportLimit对象
     * 
     * 每周重置援助次数
     * 
     * @param userId
     * @return 不会为null
     */
    public UserTransportLimit getUserTransportLimit(long userId) {
        UserTransportLimit userTransportLimit = storageManager.getCross(UserTransportLimit.class, userId);
        if (userTransportLimit == null) {
            userTransportLimit = new UserTransportLimit();
            userTransportLimit.setUserId(userId);
            userTransportLimit.reset();
            create(userTransportLimit);
        } else if (!Time.isSameWeek(userTransportLimit.getUpdateTime(), Time.nowLong())) {
            userTransportLimit.reset();
            update(userTransportLimit);
            LoggerService.debug("ASSIST resetAssistCount user {}, timeLong {}.", userId, Time.nowLong());
        }
        return userTransportLimit;
    }

    public void update(UserTransportLimit userTransportLimit) {
        storageManager.update(userTransportLimit);
    }
    
    
    public boolean canUseShield(long userId) {
    	boolean canUse = true;
    	List<TroopInfo> troopList = getTroopInfoList(userId);
    	if(troopList != null && troopList.size() > 0) {
    		for(TroopInfo troopInfo : troopList) {
    			if(!TroopService.instance.isWithdraw(troopInfo)) {
    				if(troopInfo.getMarchType() == MarchType.attack) {
    					canUse = false;
    					break;
    				}else if (troopInfo.getMarchType() == MarchType.rally) {
						MapNode destNode = MapNodeManager.getInstance().getMapNodeRead(troopInfo.getToNodeId());
						if (destNode.isCity() || destNode.isAllianceNode() || destNode.isKingdomNode() || destNode.isKingdomTower() || destNode.isViceCityNode()) {
							canUse = false;
	    					break;
						}
					}else if(troopInfo.getMarchType() == MarchType.joinRally) {
						TroopInfo leaderTroopInfo = getTroopInfo(troopInfo.getLeaderRallyUserId(), troopInfo.getLeaderRallyTroopId());
						if(leaderTroopInfo != null && !TroopService.instance.isWithdraw(leaderTroopInfo)) {
							MapNode destNode = MapNodeManager.getInstance().getMapNodeRead(leaderTroopInfo.getToNodeId());
							if (destNode.isCity() || destNode.isAllianceNode() || destNode.isKingdomNode() || destNode.isKingdomTower() || destNode.isViceCityNode()) {
								canUse = false;
		    					break;
							}
						}
					}
    				
    			}
    		}
    	}
    	
    	return canUse;
    }
}
