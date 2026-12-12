package com.camelgames.doomsdayserver.crosskingdomwar.schedule;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDbToolManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomUser;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class UpdateCrossKingdomAllianceUserEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            List<Long> currentServerAlliance = AllianceService.instance.getAllAllianceIds();

            List<Long> allianceIds = Lists.newArrayList();
            List<RankUnit> top10 = RankingManager.instance.get(RankInfoType.AlliancePower).topN(GlobalConf.instance.getAlliVsAlliancePowerLimit());
            for (RankUnit ru : top10) {
                allianceIds.add(ru.getId());
            }

            List<Long> allianceIds2 = CrossKingdomWarDbToolManager.instance.findAllAllianceIds();

            List<Long> allianceIds3 = CrossKingdomWarService.instance.getKingFamilys(ConstantConfig.server_id);

            Set<Long> updateAlliances = Sets.newHashSet();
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
            for (long allianceId : allianceIds3) {
                if (currentServerAlliance.contains(allianceId)) {
                    updateAlliances.add(allianceId);
                }
            }

            updateAllianceSnapData(updateAlliances);
            updateUserSnapData(updateAlliances);
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    private void updateAllianceSnapData(Set<Long> allianceIds) {
        try {
            List<CrossKingdomAlliance> list = CrossKingdomWarDbToolManager.instance.findAllAlliance();

            Map<Long, CrossKingdomAlliance> oldMap = Maps.newConcurrentMap();
            for (CrossKingdomAlliance t : list) {
                oldMap.put(t.getId(), t);
            }

            Map<Long, CrossKingdomAlliance> newMap = Maps.newConcurrentMap();
            for (long allianceId : allianceIds) {
                CrossKingdomAlliance ra = this.createRaceAlliance(allianceId);
                if (ra != null) {
                    newMap.put(ra.getId(), ra);
                }
            }

            for (CrossKingdomAlliance newEntry : newMap.values()) {
                CrossKingdomAlliance oldEntry = oldMap.get(newEntry.getId());
                if (oldEntry == null) {
                    CrossKingdomWarDbToolManager.instance.getDbTool().save(newEntry);
                } else {
                    if (!newEntry.equals(oldEntry)) {
                        CrossKingdomWarDbToolManager.instance.getDbTool().update(newEntry);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.debug("update race alliance data failed" + e.getMessage());
        }
    }

    private void updateUserSnapData(Set<Long> allianceIds) {
        try {
            Map<Long, CrossKingdomUser> oldMap = Maps.newConcurrentMap();
            List<CrossKingdomUser> list = CrossKingdomWarDbToolManager.instance.findAllUser();
            for (CrossKingdomUser t : list) {
                oldMap.put(t.getId(), t);
            }

            Set<Long> newUserIds = Sets.newHashSet();
            newUserIds.addAll(oldMap.keySet());
            for (long allianceId : allianceIds) {
                newUserIds.addAll(AllianceService.instance.getAllianceMemberIdList(allianceId));
            }
            Map<Long, CrossKingdomUser> newMap = Maps.newConcurrentMap();
            for (long uid : newUserIds) {
                CrossKingdomUser ru = this.createRaceUser(uid);
                if (ru != null) {
                    newMap.put(ru.getId(), ru);
                }
            }

            for (CrossKingdomUser newEntry : newMap.values()) {
                CrossKingdomUser oldEntry = oldMap.get(newEntry.getId());
                if (oldEntry == null) {
                    CrossKingdomWarDbToolManager.instance.getDbTool().save(newEntry);
                } else {
                    if (!newEntry.equals(oldEntry)) {
                        CrossKingdomWarDbToolManager.instance.getDbTool().update(newEntry);
                    }
                }
            }

            List<Long> deleteUser = Lists.newArrayList();
            for (CrossKingdomUser oldUser : oldMap.values()) {
                if (WorldUserManager.getInstance().isLocalUser(oldUser.getId()))
                    continue;
                deleteUser.add(oldUser.getId());
                CrossKingdomWarDbToolManager.instance.getDbTool().delete(oldUser);
            }
            LoggerService.debug("update snapdata crosskingdomallianceuser :" + JSON.toJSONString(deleteUser));
        } catch (Exception e) {
            LoggerService.debug("update race user data failed" + e.getMessage());
        }
    }

    private CrossKingdomAlliance createRaceAlliance(long allianceId) {
        CrossKingdomAlliance snap = null;
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo != null) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);

            snap = new CrossKingdomAlliance();
            snap.setId(allianceInfo.getId());
            snap.setName(allianceInfo.getName());
            snap.setShortName(allianceInfo.getShortName());
            snap.setLanguage(allianceInfo.getLanguage());
            snap.setFlag(allianceInfo.getFlag());
            snap.setCustomFlag(allianceInfo.getCustomFlag());
            snap.setCustomFlagEffect(allianceInfo.getCustomFlagEffect());
            snap.setPower(worldAlliance.getPower());
            snap.setServerId(ConstantConfig.server_id);
            snap.setMemberCount(AllianceService.instance.getAllianceMembers(allianceId).size());
            snap.setDismiss(false);
            snap.setPowerRank(RankingManager.instance.get(RankInfoType.AlliancePower).findById(allianceInfo.getId()).getIndex());
            AllianceMember chief = AllianceService.instance.getAllianceChief(allianceId);
            if (chief != null)
                snap.setChiefId(chief.getUserId());

            AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
            if (build != null && !build.isDemolished()) {
                snap.setDemolish(false);
            } else {
                snap.setDemolish(true);
            }
        }
        return snap;
    }

    private CrossKingdomUser createRaceUser(long userId) {
        CrossKingdomUser snap = null;
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu != null) {
                snap = new CrossKingdomUser();
                snap.setId(wu.getId());
                snap.setName(wu.getName());
                snap.setLanguage(wu.getLanguage());
                snap.setAllianceId(wu.getAllianceId());
                snap.setSystemIcon(wu.getSystemIcon());
                snap.setCustomIcon(wu.getCustomIcon());
                snap.setServerId(ConstantConfig.server_id);
                snap.setKingdomMemberGid(KingdomService.instance.getKingdomMemberGid(userId));
            }
        }
        return snap;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
