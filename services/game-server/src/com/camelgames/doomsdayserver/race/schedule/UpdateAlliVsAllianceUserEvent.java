package com.camelgames.doomsdayserver.race.schedule;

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
import com.camelgames.doomsdayserver.race.AlliVsDbToolManager;
import com.camelgames.doomsdayserver.race.bean.AlliVsAlliance;
import com.camelgames.doomsdayserver.race.bean.AlliVsUser;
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

public class UpdateAlliVsAllianceUserEvent extends ScheduleEvent {

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        try {
            List<Long> currentServerAlliance = AllianceService.instance.getAllAllianceIds();

            List<Long> allianceIds = Lists.newArrayList();
            List<RankUnit> top10 = RankingManager.instance.get(RankInfoType.AlliancePower).topN(GlobalConf.instance.getAlliVsAlliancePowerLimit());
            for (RankUnit ru : top10) {
                allianceIds.add(ru.getId());
            }

            List<Long> allianceIds2 = AlliVsDbToolManager.instance.findAllAllianceIds();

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

            updateAllianceSnapData(updateAlliances);
            updateUserSnapData(updateAlliances);
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    private void updateAllianceSnapData(Set<Long> allianceIds) {
        try {
            List<AlliVsAlliance> list = AlliVsDbToolManager.instance.findAllAlliance();

            Map<Long, AlliVsAlliance> oldMap = Maps.newConcurrentMap();
            for (AlliVsAlliance t : list) {
                oldMap.put(t.getId(), t);
            }

            Map<Long, AlliVsAlliance> newMap = Maps.newConcurrentMap();
            for (long allianceId : allianceIds) {
                AlliVsAlliance ra = this.createRaceAlliance(allianceId);
                if (ra != null) {
                    newMap.put(ra.getId(), ra);
                }
            }

            for (AlliVsAlliance newEntry : newMap.values()) {
                AlliVsAlliance oldEntry = oldMap.get(newEntry.getId());
                if (oldEntry == null) {
                    AlliVsDbToolManager.instance.getDbTool().save(newEntry);
                } else {
                    if (!newEntry.equals(oldEntry)) {
                        AlliVsDbToolManager.instance.getDbTool().update(newEntry);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.debug("update race alliance data failed" + e.getMessage());
        }
    }

    private void updateUserSnapData(Set<Long> allianceIds) {
        try {
            Map<Long, AlliVsUser> oldMap = Maps.newConcurrentMap();
            List<AlliVsUser> list = AlliVsDbToolManager.instance.findAllUser();
            for (AlliVsUser t : list) {
                oldMap.put(t.getId(), t);
            }

            Set<Long> newUserIds = Sets.newHashSet();
            newUserIds.addAll(oldMap.keySet());
            for (long allianceId : allianceIds) {
                newUserIds.addAll(AllianceService.instance.getAllianceMemberIdList(allianceId));
            }

            Map<Long, AlliVsUser> newMap = Maps.newConcurrentMap();
            for (long uid : newUserIds) {
                AlliVsUser ru = this.createRaceUser(uid);
                if (ru != null) {
                    newMap.put(ru.getId(), ru);
                }
            }

            for (AlliVsUser newEntry : newMap.values()) {
                AlliVsUser oldEntry = oldMap.get(newEntry.getId());
                if (oldEntry == null) {
                    AlliVsDbToolManager.instance.getDbTool().save(newEntry);
                } else {
                    if (!newEntry.equals(oldEntry)) {
                        AlliVsDbToolManager.instance.getDbTool().update(newEntry);
                    }
                }
            }

            List<Long> deleteUser = Lists.newArrayList();
            for (AlliVsUser oldUser : oldMap.values()) {
                if (WorldUserManager.getInstance().isLocalUser(oldUser.getId())) {
                    continue;
                }
                deleteUser.add(oldUser.getId());
                AlliVsDbToolManager.instance.getDbTool().delete(oldUser);
            }
            LoggerService.debug("update snapdata allivsalliance :" + JSON.toJSONString(deleteUser));
        } catch (Exception e) {
            LoggerService.debug("update race user data failed" + e.getMessage());
        }
    }

    private AlliVsAlliance createRaceAlliance(long allianceId) {
        AlliVsAlliance snap = null;
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo != null) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);

            snap = new AlliVsAlliance();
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

    private AlliVsUser createRaceUser(long userId) {
        AlliVsUser snap = null;
        if (WorldUserManager.getInstance().isLocalUser(userId)) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu != null) {
                snap = new AlliVsUser();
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
