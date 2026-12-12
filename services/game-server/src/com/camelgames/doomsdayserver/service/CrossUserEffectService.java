package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncBuffBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossUserEffect;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class CrossUserEffectService {
    public static CrossUserEffectService instance = new CrossUserEffectService();

    private final Map<Long, Map<Integer, Integer>> crossAllianceBuffs = Maps.newConcurrentMap();

    public void loadEffect() {
        if (!Bootstrap.isStarted()) {
            LoggerService.debug("CrossUserEffectService server not started");
            return;
        }
        long warId = 0l;
        int type = 0;
        List<Integer> serverIds = Lists.newArrayList();
        SuperCarnivalWar superCarnivalWar = SuperCarnivalService.instance.getCurrentWar();
        if (superCarnivalWar != null && superCarnivalWar.isFight()) {
            warId = superCarnivalWar.getId();
            type = ActivityType.SuperCarnival.id();
            serverIds.addAll(superCarnivalWar.getRealmMap().keySet());
        }
        if (warId == 0l) {
            SpaceWar spaceWar = SpaceWarService.instance.getCurrentWar();
            if (spaceWar != null && spaceWar.isFight()) {
                warId = spaceWar.getId();
                type = ActivityType.STWar.id();
                serverIds.add(spaceWar.getOtherSvr());
            }
        }
        if (warId == 0l) {
            CrossKingdomWar crossKingdomWar = CrossKingdomWarService.instance.getCurrentWar();
            if (crossKingdomWar != null) {
                warId = crossKingdomWar.getId();
                type = 0;
                serverIds.add(crossKingdomWar.enemySvrId(ConstantConfig.server_id));
            }
        }
        if (warId != 0l && type != 0 && !serverIds.isEmpty()) {
            for (Integer serverId : serverIds) {
                if (serverId <= 0 || serverId == ConstantConfig.server_id) {
                    continue;
                }
                RPCSyncBuffBuilding.Request request = new RPCSyncBuffBuilding.Request();
                request.serverId = serverId;
                request.type = type;
                request.warId = warId;
                if (GSService.instance.getServerStatus(serverId) < 0) {
                    continue;
                }
                RPCSyncBuffBuilding.Response response = GSService.instance.tryForwardRequest(serverId, request, RPCSyncBuffBuilding.Response.class);
                if (response != null) {
                    Map<Long, Map<Integer, Integer>> tempCrossAlliBuffs = Maps.newConcurrentMap();
                    for (ViewCrossUserEffect viewCrossUserEffect : response.viewCrossUserEffects) {
                        long allianceId = viewCrossUserEffect.id;
                        Map<Integer, Integer> updateMap = tempCrossAlliBuffs.computeIfAbsent(allianceId, v -> Maps.newConcurrentMap());
                        if (viewCrossUserEffect.buffBuildings != null) {
                            updateMap.putAll(GameUtility.convertIntListToMap(viewCrossUserEffect.buffBuildings));
                        }
                        if (viewCrossUserEffect.viceCity != null) {
                            updateMap.putAll(GameUtility.convertIntListToMap(viewCrossUserEffect.viceCity));
                        }
                    }
                    Iterator<Map.Entry<Long, Map<Integer, Integer>>> iter = tempCrossAlliBuffs.entrySet().iterator();
                    while (iter.hasNext()) {
                        Map.Entry<Long, Map<Integer, Integer>> nextAlli = iter.next();
                        if (nextAlli.getValue() == null || nextAlli.getValue().isEmpty()) {
                            iter.remove();
                        }
                    }
                    this.crossAllianceBuffs.putAll(tempCrossAlliBuffs);
                }
            }
        } else {
            this.crossAllianceBuffs.clear();
        }
        LoggerService.debug("CrossUserEffectService crossAllianceBuff.size={}", this.crossAllianceBuffs.size());
    }

    public Map<Integer, Integer> getCrossAllianceBuff(long allianceId) {
        return this.crossAllianceBuffs.getOrDefault(allianceId, Maps.newHashMap());
    }
}
