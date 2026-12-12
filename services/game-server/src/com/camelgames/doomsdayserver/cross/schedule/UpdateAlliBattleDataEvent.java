package com.camelgames.doomsdayserver.cross.schedule;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.configs.AllianceWarScoreConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.cross.AlliBattleDBToolManager;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossAllianceExt;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class UpdateAlliBattleDataEvent extends ScheduleEvent {

    public static long counter = 0;
    private Set<Long> updateAlliances;

    private ConcurrentHashMap<Long, CrossUser> crossUserMap;
    private ConcurrentHashMap<Long, CrossAlliance> crossAllianceMap;

    public UpdateAlliBattleDataEvent(long delay, Set<Long> updateAlliances, ConcurrentHashMap<Long, CrossUser> crossUserMap, ConcurrentHashMap<Long, CrossAlliance> crossAllianceMap) {
        super(delay);
        if (updateAlliances != null) {
            this.updateAlliances = updateAlliances;
        }
        if (crossUserMap != null) {
            this.crossUserMap = crossUserMap;
        }
        if (crossAllianceMap != null) {
            this.crossAllianceMap = crossAllianceMap;
        }
    }


    @Override
    public void exec() {
        try {
            if (ConstantConfig.small_server == 0) {
                if (AlliBattleService.instance.isOpenAlliBattle()) {
                    if (this.updateAlliances == null) {
                        List<Long> currentServerAlliance = AllianceService.instance.getAllAllianceIds();

                        List<Long> allianceIds = RankingManager.instance.get(RankInfoType.AlliancePower).greatThan(GlobalConf.instance.getCrossWarMinAlliancePower());

                        List<Long> allianceIds2 = AlliBattleDBToolManager.instance.findAllAllianceIds();

                        this.updateAlliances = Sets.newHashSet();
                        for (long allianceId : allianceIds) {
                            if (currentServerAlliance.contains(allianceId)) {
                                updateAlliances.add(allianceId);
                            }
                        }
                        for (long allianceId : allianceIds2) {
                            if (currentServerAlliance.contains(allianceId)) {
                                updateAlliances.add(allianceId);
                            }
                        }
                        {
                            List<CrossAlliance> crossAlliances = AlliBattleDBToolManager.instance.findAllAlliance();
                            crossAllianceMap = new ConcurrentHashMap<Long, CrossAlliance>();
                            for (CrossAlliance t : crossAlliances)
                                crossAllianceMap.put(t.getId(), t);
                            List<CrossUser> crossUsers = AlliBattleDBToolManager.instance.findAllUser();
                            crossUserMap = new ConcurrentHashMap<Long, CrossUser>();
                            for (CrossUser t : crossUsers) {
                                crossUserMap.put(t.getId(), t);
                            }
                            deleteInvaildCrossUser();
                        }
                        AlliBattleDataManager.instance.loadAlliance();

                        if (counter % 6 == 0) {
                            AlliBattleDataManager.instance.loadUser();
                        }
                        counter += 1;
                    }
                    LoggerService.debug("UpdateAlliBattleDataEvent updateAlliances size {}", updateAlliances.size());
                    Set<Long> updateIds = Sets.newHashSet();
                    int count = 0;
                    Iterator<Long> it = updateAlliances.iterator();
                    List<Long> removeIds = Lists.newArrayList();
                    while (it.hasNext() && count < 10) {
                        long id = it.next();
                        updateIds.add(id);
                        removeIds.add(id);
                        count++;
                    }
                    for (long id : removeIds) {
                        updateAlliances.remove(id);
                    }
                    updateCrossAlliance(updateIds);
                    updateCrossUser(updateIds);
                }
            }
            AlliBattleDataManager.instance.loadServer();
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error", e);
        } finally {
            if (updateAlliances != null && updateAlliances.size() > 0) {
                ScheduleEventManager.instance.submit(new UpdateAlliBattleDataEvent(0, updateAlliances, crossUserMap, crossAllianceMap));
            } else {
                ScheduleEventManager.instance.submit(new UpdateAlliBattleDataEvent(5 * Time.Minute, null, null, null));
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

    private void updateCrossAlliance(Set<Long> allianceIds) {
        try {
            Map<Long, CrossAlliance> newMap = Maps.newHashMap();
            for (long allianceId : allianceIds) {
                CrossAlliance ca = AlliBattleService.instance.createCrossAlliance(allianceId);
                if (ca != null) {
                    newMap.put(ca.getId(), ca);
                }
            }

            for (CrossAlliance newEntry : newMap.values()) {
                CrossAlliance oldEntry = crossAllianceMap.get(newEntry.getId());
                if (oldEntry == null) {
                    AlliBattleDBToolManager.instance.createCrossAlliance(newEntry);
                } else {
                    if (!newEntry.equals(oldEntry)) {
                        AlliBattleDBToolManager.instance.updateCrossAlliance(newEntry);
                    }
                }

                CrossAllianceExt ext = AlliBattleDBToolManager.instance.findAllianceExt(newEntry.getId());
                if (ext == null) {
                    ext = new CrossAllianceExt();
                    ext.setId(newEntry.getId());
                    ext.setScore(AllianceWarScoreConfManager.getInitScore(newEntry.getPower()));
                    AlliBattleDBToolManager.instance.createCrossAllianceExt(ext);
                }
            }
        } catch (Exception e) {
            LoggerService.error("update cross alliance data failed" + e.getMessage(), e);
        }
    }

    private void deleteInvaildCrossUser() {
        List<Long> deleteUser = Lists.newArrayList();
        for (CrossUser oldUser : crossUserMap.values()) {
            if (WorldUserManager.getInstance().isLocalUser(oldUser.getId()))
                continue;
            deleteUser.add(oldUser.getId());
            AlliBattleDBToolManager.instance.deleteCrossUser(oldUser);
        }
        LoggerService.debug("UpdateAlliBattleDataEvent snapdata allibattle :" + JSON.toJSONString(deleteUser));
    }

    private void updateCrossUser(Set<Long> allianceIds) {
        try {
            Set<Long> newUserIds = Sets.newHashSet();
            for (long allianceId : allianceIds) {
                newUserIds.addAll(AllianceService.instance.getAllianceMemberIdList(allianceId));
            }

            Map<Long, CrossUser> newMap = Maps.newHashMap();
            for (long uid : newUserIds) {
                CrossUser cu = AlliBattleService.instance.createCrossUser(uid);
                if (cu != null) {
                    newMap.put(cu.getId(), cu);
                }
            }

            for (CrossUser newEntry : newMap.values()) {
                CrossUser oldEntry = crossUserMap.get(newEntry.getId());
                if (oldEntry == null) {
                    AlliBattleDBToolManager.instance.createCrossUser(newEntry);
                } else {
                    if (!newEntry.equals(oldEntry)) {
                        AlliBattleDBToolManager.instance.updateCrossUser(newEntry);
                    }
                }
            }

        } catch (Exception e) {
            LoggerService.error("update cross user data failed" + e.getMessage(), e);
        }
    }

}
