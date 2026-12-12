package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncBuffBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossUserEffect;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.citywar.ViceCityWarService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.Set;

@RPCAnnotation
public class SyncCrossGSEffectHandler {

    @RPCMethodAnnotation
    public RPCSyncBuffBuilding.Response syncBuffBuilding(RequestContext context, RPCSyncBuffBuilding.Request request) {
        List<ViewCrossUserEffect> viewCrossUserEffects = Lists.newArrayList();
        if (Bootstrap.isStarted()) {
            // List<Long> allianceIds = Lists.newArrayList();
            // if (request.type == ActivityType.SuperCarnival.id()) {
            //     String sql = "SELECT alliance_id FROM `super_carnival_war_alli` WHERE war_id=? AND server_id =?";
            //     Object[] params = {request.warId, ConstantConfig.server_id};
            //     allianceIds = (List<Long>) SuperCarnivalDbToolManager.instance.getReadDbTool().getJdbcTemplate().queryForList(sql, params, Long.class);
            // } else if (request.type == ActivityType.STWar.id()) {
            //     allianceIds = SpaceWarDbToolManager.instance.findAllAllianceId();
            // } else if (request.type == 0) {
            //     allianceIds = CrossKingdomWarDbToolManager.instance.findAllAllianceIds();
            // }
            Set<Long> allAllianceIds = WorldAllianceManager.getInstance().getAllAllianceIds();
            for (Long allianceId : allAllianceIds) {
                Map<Integer, Integer> buffBuildingEffectMap = Maps.newHashMap();
                Map<Integer, Integer> viceCityMap = Maps.newHashMap();
                // 联盟增益建筑
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                if (worldAlliance == null) {
                    continue;
                }
                buffBuildingEffectMap = worldAlliance.getBuffBuildingEffectMap();
                if (buffBuildingEffectMap.isEmpty()) {
                    buffBuildingEffectMap = WorldAlliance.computeBuffBuildingEffectMap(allianceId);
                }
                // 城市战
                viceCityMap.putAll(ViceCityWarService.instance.getViceCityEffectMap(allianceId));

                ViewCrossUserEffect eff = new ViewCrossUserEffect();
                eff.id = allianceId;
                eff.buffBuildings = GameUtility.convertMapToIntList(buffBuildingEffectMap);
                eff.viceCity = GameUtility.convertMapToIntList(viceCityMap);
                viewCrossUserEffects.add(eff);
            }
        }
        RPCSyncBuffBuilding.Response response = new RPCSyncBuffBuilding.Response();
        response.viewCrossUserEffects = viewCrossUserEffects;
        return response;
    }
}
