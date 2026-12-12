package com.camelgames.royalwarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarInspire;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarJoinLog;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarUserWatch;
import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.bean.RoyalWarNodeAct;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.service.RoyalNpcService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.RoyalWarFlagService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.royalwarserver.world.RoyalActNode;
import com.camelgames.royalwarserver.world.RoyalCityNode;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalMapManager;
import com.camelgames.royalwarserver.world.WorldRoyalMapRegionManager;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.royalwarserver.world.WorldRoyalWar;
import com.camelgames.royalwarserver.world.WorldRoyalWarManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RoyalWarUpdateEvent extends RoyalScheduleEvent{

    private static Map<RoyalWarStatus, RoyalWarStatus> StageFromToMap = ImmutableMap.<RoyalWarStatus, RoyalWarStatus> builder()//
            .put(RoyalWarStatus.Fight1S2, RoyalWarStatus.Fight1S1)//
            .put(RoyalWarStatus.Fight1S3, RoyalWarStatus.Fight1S2)//
            .put(RoyalWarStatus.Wait2, RoyalWarStatus.Fight1S3)//
            .put(RoyalWarStatus.Fight2S2, RoyalWarStatus.Fight2S1)//
            .put(RoyalWarStatus.Fight2S3, RoyalWarStatus.Fight2S2)//
            .put(RoyalWarStatus.Wait3, RoyalWarStatus.Fight2S3)//
            .put(RoyalWarStatus.Fight3S2, RoyalWarStatus.Fight3S1)//
            .put(RoyalWarStatus.Fight3S3, RoyalWarStatus.Fight3S2)//
            .put(RoyalWarStatus.Finish, RoyalWarStatus.Fight3S3)//
            .build();

    private long warId;

    public RoyalWarUpdateEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        try {
            RoyalWar war = RoyalService.instance.findRoyalWar(warId);
            if (war == null) {
                LoggerService.error("RoyalWarUpdateEvent RoyalWar null warid {}", warId);
                return;
            } else {
                int now = Time.nowInt();

                RoyalWarStatus cur = war.getStatus(now);
                RoyalWarStatus expireStage = StageFromToMap.get(cur);
                if (war.getStatus() != cur) {
                    // 清理部队
                    if (expireStage != null) {
                        JdbcDBTool dbTool = RoyalNpcService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
                        List<RoyalWarTroop> troops = dbTool.queryList("select * from " + RoyalWarTroop.EntryName + " where war_id=? and status=? order by to_node asc", RoyalWarTroop.class,
                                new Object[] { warId, expireStage.id() });
                        LoggerService.debug("RoyaleWarUpdateEvent warId={} stage={}, troopSize={}", warId, cur.name(), troops.size());
                        if (troops.isEmpty()) {
                            // clean npc
                            List<RoyalWarNodeAct> npcs = dbTool.queryList("select * from " + RoyalWarNodeAct.EntryTableName + " where war_id=? and status=?", RoyalWarNodeAct.class, new Object[] {
                                    warId, expireStage.id() });
                            LoggerService.debug("RoyaleWarUpdateEvent warId={} stage={}, npcSize={}", warId, cur.name(), npcs.size());
                            for (RoyalWarNodeAct npc : npcs) {
                                RoyalMapNode node = RoyalMapNodeManager.getInstance(warId, npc.getBattleField()).getMapNodeWrite(npc.getNodeId());
                                if (node.isRoyalMonster()) {
                                    RoyalNpcService.instance.deleteNpcAct((RoyalActNode) node);
                                }
                            }
                        } else {
                            // clean troop
                            for (RoyalWarTroop troop : troops) {
                                if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                                    RoyalMapNode node = RoyalMapNodeManager.getInstance(troop.getWarId(), troop.getBattleField()).getMapNodeRead(troop.getToNodeId());
                                    if (node.isEmpty() || node.isBlock()) {
                                        RoyalTroopService.instance.safeRemove(troop);
                                        LoggerService.error("RoyalWarUpdateEvent warId={} stage={}, troop={} userId={} battle in empty node", warId, cur.name(), troop.getId(), troop.getUserId());
                                    } else {
                                    	if(troop.getItemGids() != null && troop.getItemGids().size() > 0) {
                                    		LoggerService.debug("royal changeStage before user:{},gids:{}",troop.getUserId(),troop.getItemGids());
                                    		List<Integer> afterGids = new ArrayList<>();
                                    		for(Integer itemGid : troop.getItemGids()) {
                                    			afterGids.add(Math.abs(itemGid));
                                        	}
                                    		troop.setItemGids(afterGids);
                                    		RoyalTroopService.instance.update(troop);
                                    		LoggerService.debug("royal changeStage after user:{},gids:{}",troop.getUserId(),afterGids);
                                    	}
                                        RoyalBattleService.instance.failBattle(troop.getToNodeId(), troop.getWarId(), troop.getBattleField(), troop.getId());
                                        LoggerService.debug("RoyalWarUpdateEvent warId={} stage={}, failBattle troop={}, userId={}", warId, cur.name(), troop.getId(), troop.getUserId());
                                    }
                                } else {
                                    RoyalTroopService.instance.safeRemove(troop);
                                    LoggerService.debug("RoyalWarUpdateEvent warId={} stage={}, safeRemove troop={}, userId={}", warId, cur.name(), troop.getId(), troop.getUserId());
                                }
                            }
                            // 这里return的意思是切换阶段时如果有troop，第一秒执行先清除troop,第二秒处理npc怪
                            return;
                        }

                    }

                    LoggerService.debug("RoyaleWarUpdateEvent warId={} fromStage={} toStage={}", warId, war.getStatus(), cur.name());

                    // 刷玩家晋级状态
                    war.setStatus(cur);
                    WorldRoyalWar worldWar = WorldRoyalWarManager.getInstance().getWarWrite(warId);
                    List<Integer> fields = RoyalWarStatus.RefreshBattleField().getOrDefault(expireStage, Lists.newArrayList());
                    if (cur.id() == RoyalWarStatus.Wait2.id() || cur.id() == RoyalWarStatus.Wait3.id() || cur.id() == RoyalWarStatus.Finish.id()) {
                        clearWar(war, cur, expireStage, fields);
                    } else {
                        refreshWar(war, worldWar, cur, expireStage, fields);
                    }
                    if (worldWar.getStatus().id() == RoyalWarStatus.Wait1.id()
                            || worldWar.getStatus().id() == RoyalWarStatus.Wait2.id()
                            || worldWar.getStatus().id() == RoyalWarStatus.Wait3.id()) {
                        // 清理内存中过期的排行榜数据
                        worldWar.clearRank();
                    }
                }
            }
        } catch (Throwable e) {
            LoggerService.error("update royale_war " + warId + " error", e);
        }
    }

    private void clearWar(RoyalWar war, RoyalWarStatus cur, RoyalWarStatus expireStage, List<Integer> fields) {
        for (int field : fields) {
            LoggerService.debug("RoyalWarUpdateEvent update clearWar warId {} status {} field {}" , warId, expireStage, field);
            List<RoyalWarFlagUser> flags = RoyalWarFlagService.instance.findRoyalWarFlagUser(warId, field);
            int joinCount = 0;
            for (RoyalWarFlagUser flagUser : flags) {
                RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(flagUser.getUserId());
                if (city == null) {
                    LoggerService.debug("RoyalWarUpdateEvent clearWar warId={} userId {} city is null fromStatus {} toStatus {}", warId, flagUser.getUserId(), expireStage, cur);
                    continue;
                }
                joinCount++;
                RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(city.getWarId(), city.getBattleField()).getMapNodeWrite(city.getNodeId());
                if (mapNode == null || !mapNode.isCity() || mapNode.getUserId() != flagUser.getUserId()) {
                    LoggerService.error("RoyalWarUpdateEvent clearWar warId={} battleField={} userId={} mapNode={} not city", warId, field, flagUser.getUserId(), city.getNodeId());
                    continue;
                }
                LoggerService.debug("Royal clearWar warId:{},battleField:{},user:{},nodeId:{}",war.getId(),field,flagUser.getUserId(),mapNode.getId());
                mapNode.delete();
                mapNode.unSync();
                RoyalCityNodeService.instance.deleteCity(city);
                WorldRoyalUserManager.getInstance().refreshUser(flagUser.getUserId());
            }
            LoggerService.debug("RoyalWarUpdateEvent update clearWar warId {} status {} field {} joinCount {}" , warId, expireStage, field, joinCount);
            RoyalWarJoinLog log = RoyalService.instance.getOrCreateLog(warId, RoyalWarStatus.getFight(expireStage));
            log.setField(joinCount, field);
            RoyalService.instance.updateByDdtool(log);
            RoyalService.instance.updateRoyalWar(war, true);
        }
    }

    private void refreshWar(RoyalWar war, WorldRoyalWar worldWar, RoyalWarStatus cur, RoyalWarStatus expireStage, List<Integer> fields) {
        Map<Long, Integer> upFields = Maps.newConcurrentMap();
        Map<Long, Integer> watchFields = Maps.newConcurrentMap();
        Map<Long, Integer> stillWatches = Maps.newConcurrentMap();
        for (int field : fields) {
        	WorldRoyalMapRegionManager.getInstance(warId, field).clearRegion();
            LoggerService.debug("RoyalWarUpdateEvent update warId {} status {} field {}" , warId, expireStage, field);
            List<RoyalWarFlagUser> flags = RoyalService.instance.refreshFlagUser(war, field, expireStage);
            int nextField = RoyalWarStatus.UpBattleField().getOrDefault(field, 0);
            // 现在还在观战的玩家转移到下一战场
            if (nextField > 0) {
                List<RoyalWarUserWatch> watches = RoyalService.instance.findUserWatches(warId, field);
                for (RoyalWarUserWatch watch : watches) {
                    if (watch.isQuit()) {
                        continue;
                    }
                    stillWatches.put(watch.getUserId(), nextField);
                    RoyalService.instance.addToWatch(watch, nextField);
                }
            }
            // 迁城处理
            if (expireStage != null) {
                int joinCount = 0;
                List<Long> allMoveTo = Lists.newArrayList();
                for (RoyalWarFlagUser flagUser : flags) {
//                                LoggerService.debug("RoyalWarUpdateEvent RandomMoveCity warId={} userId {} fromStatus {} toStatus {}", warId, flagUser.getUserId(), expireStage, cur);
                    RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(flagUser.getUserId());
                    if (city == null) {
                        LoggerService.debug("RoyalWarUpdateEvent refreshWar warId={} userId {} city is null fromStatus {} toStatus {}", warId, flagUser.getUserId(), expireStage,
                                cur);
                        continue;
                    }

                    //重置被核打击次数
                    city.setNuclearCount(0);
                    joinCount++;
                    /**
                     * 这一块分开的原因是为了定位线上迁城失败的问题
                     * 线上晋级玩家撒点在圈外原因是.在这里获取时出现error,就未进行迁城操作。为了避免这种情况如果玩家晋级了，就给玩家强制迁城。
                     */
                    RoyalMapNode mapNode = RoyalMapNodeManager.getInstance(city.getWarId(), city.getBattleField()).getMapNodeWrite(city.getNodeId());
                    if (mapNode == null || !mapNode.isCity() || mapNode.getUserId() != flagUser.getUserId()) {
                        LoggerService.error("RoyalWarUpdateEvent refreshWar warId={} battleField={} userId={} mapNode={} not city", warId, field, flagUser.getUserId(), city.getNodeId());
                        continue;
                    }

                    // 根据晋级和淘汰的状态进行迁城操作
                    int isOut = flagUser.getUpState(cur);
//                                LoggerService.debug("RoyalWarUpdateEvent RandomMoveCity warId={} userId {} isOut {}", warId, flagUser.getUserId(), isOut);
                    long moveTo = 0;
                    // 淘汰 直接删除城堡
                    if (isOut == 0) {
                        mapNode.delete();
                        mapNode.unSync();
                        RoyalCityNodeService.instance.deleteCity(city);
                        // 淘汰的加入观战列表
                        if (nextField > 0) {
                            watchFields.put(flagUser.getUserId(), nextField);
                        }
                    } else if (isOut == 1) {
                        if (nextField > 0) {
                            upFields.put(flagUser.getUserId(), nextField);
                            moveTo = WorldRoyalMapRegionManager.getInstance(warId, nextField).getRandomCityNodeId();
                            /**
                             * 这里迁城时会出现多个玩家迁移到同一个点 moveTo
                             * 加一个缓存list<long> 存放迁移点如果相同就重新进行moveTo
                             */
                            if (allMoveTo.contains(moveTo)) {
                                for (int i = 0; i < 100; i++) {
                                    moveTo = WorldRoyalMapRegionManager.getInstance(warId, nextField).getRandomCityNodeId();
                                    if (!allMoveTo.contains(moveTo)) {
                                        break;
                                    }
                                }
                            }
                            allMoveTo.add(moveTo);
                            WorldRoyalMapManager.instance.moveTo(flagUser.getUserId(), CityMoveType.RoyalStageMove, moveTo, nextField, false);
                        }

                        RoyalMapNode newMapNode =
                                RoyalMapNodeManager.getInstance(city.getWarId(), nextField).getMapNodeWrite(RoyalCityNodeService.instance.getCityNode(flagUser.getUserId()));
                        if (newMapNode.isCity()) {
                            RoyalCityNode cityNode = (RoyalCityNode) newMapNode;
                            cityNode.needSync();
                            cityNode.update();
                        }
                    }
                    WorldRoyalUserManager.getInstance().refreshUser(flagUser.getUserId());
                }
                LoggerService.debug("RoyalWarUpdateEvent update warId {} status {} field {} joinCount {}" , warId, expireStage, field, joinCount);
                RoyalWarJoinLog log = RoyalService.instance.getOrCreateLog(warId, RoyalWarStatus.getFight(expireStage));
                log.setField(joinCount, field);
                RoyalService.instance.updateByDdtool(log);
            }
        }

        RoyalService.instance.updateRoyalWar(war, true);

        // 切完阶段了再更新FlagUser新的战场
        List<RoyalWarFlagUser> refreshScoreUser = Lists.newArrayList();
        for (long userId : upFields.keySet()) {
            int field = upFields.get(userId);
            RoyalWarFlagUser flag = RoyalWarFlagService.instance.findFlagUser(userId, war.getId());
            if (flag == null) {
                continue;
            }
            flag.setBattleField(field);
            RoyalWarFlagService.instance.updateFlag(flag);
            RoyalWarInspire inspire = RoyalService.instance.getOrCreateInspire(userId, flag.getWarId());
            RoyalService.instance.checkInspireCount(worldWar, inspire);
            refreshScoreUser.add(flag);
        }
        for (long userId : watchFields.keySet()) {
            int field = watchFields.get(userId);
            RoyalWarFlagUser flag = RoyalWarFlagService.instance.findFlagUser(userId, war.getId());
            if (flag == null) {
                continue;
            }
            flag.setBattleField(field);
            RoyalWarFlagService.instance.updateFlag(flag);
            RoyalService.instance.addToWatch(flag.getUserId(), flag.getWarId(), field);
            refreshScoreUser.add(flag);
        }
        for (long userId : stillWatches.keySet()) {
            int field = stillWatches.get(userId);
            RoyalWarFlagUser flag = RoyalWarFlagService.instance.findFlagUser(userId, war.getId());
            if (flag == null) {
                continue;
            }
            flag.setBattleField(field);
            RoyalWarFlagService.instance.updateFlag(flag);
            refreshScoreUser.add(flag);
        }
        refreshScoreUser.stream().forEach(l -> worldWar.refreshScore(l, worldWar.getStatus()));
    }
}
