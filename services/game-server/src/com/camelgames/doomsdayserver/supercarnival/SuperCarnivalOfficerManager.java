package com.camelgames.doomsdayserver.supercarnival;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameEnums.ViceCityWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomBuff;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMember;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityChief;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityWar;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarOfficerUpdate;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class SuperCarnivalOfficerManager {

    public static SuperCarnivalOfficerManager instance = new SuperCarnivalOfficerManager();

    private Map<Integer, List<KingdomMember>> memberMap = Maps.newConcurrentMap();
    
    private List<ViceCityChief> viceCityChiefs = Lists.newArrayList();

    private List<KingdomBuff> kingdomBuffs = Lists.newArrayList();
    
    public void loadOtherSvrMembers() {
        Map<Integer, List<KingdomMember>> newMemberMap = Maps.newConcurrentMap();
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            for (SuperCarnivalWarRealm realm : war.getRealmMap().values()) {
                if (realm.isLocalRealm()) {
                    continue;
                }
                List<KingdomMember> newMembers = Lists.newArrayList();
                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(realm.getServerId());
                if (dbTool != null) {
                    List<KingdomInfo> list = dbTool.queryList("select * from " + KingdomInfo.EntryTableName + " order by id desc limit 1", KingdomInfo.class, new Object[] {});
                    if (list.size() == 1) {
                        long warId = -1;
                        KingdomInfo lastKingdomInfo = list.get(0);
                        if (lastKingdomInfo.isCrossWar()) {
                            if ((lastKingdomInfo.getCrossWarAttackServerId() == realm.getServerId()) || (lastKingdomInfo.getCrossWarDefendServerId() == realm.getServerId() && lastKingdomInfo
                                    .getCrossWarResult() == CrossKingdomWarResult.DefWin)) {
                                warId = lastKingdomInfo.getWarId();
                            }
                        } else {
                            warId = lastKingdomInfo.getWarId();
                        }
                        if (warId >= 0) {
                            newMembers = dbTool.queryList("select * from " + KingdomMember.EntryTableName + " where war_id=?", KingdomMember.class, new Object[] { warId });
                        }
                    }
                    
                    viceCityChiefs.clear();
                    ViceCityWar currentWar = dbTool.get(ViceCityWar.class, 0);
                    int lastId = dbTool.getJdbcTemplate().queryForInt("SELECT max(id) FROM " + ViceCityWar.EntryTableName);
                    ViceCityWar lastWar = dbTool.get(ViceCityWar.class, lastId);
                    if(currentWar != null && currentWar.getStatus() == ViceCityWarStatus.waitingNext && lastWar != null && lastWar.getId() > 0){
                        if (dbTool != null) {
                            viceCityChiefs = dbTool.findBy(ViceCityChief.class, new String[] { "war_id"}, new Object[] { lastWar.getId()});
                        }
                    }
                    LoggerService.debug("loadOtherSvrMembers viceCityChiefs size :{}",viceCityChiefs.size());
                    
                    kingdomBuffs = dbTool.findAll(KingdomBuff.class);
                    
                }
                newMemberMap.put(realm.getServerId(), newMembers);
            }
        }
        memberMap = newMemberMap;
    }

    public KingdomMember getKingdomMember(long userId) {
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            for (Entry<Integer, List<KingdomMember>> ent : memberMap.entrySet()) {
                for (KingdomMember mem : ent.getValue()) {
                    if (mem.getUserId() == userId) {
                        return mem;
                    }
                }
            }
        }
        return null;
    }

    public void tryUpdateOfficerToOtherSvr(List<Long> officers) {
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            for (SuperCarnivalWarRealm realm : war.getRealmMap().values()) {
                if (realm.isLocalRealm() || GSService.instance.isBattleSvrMerged(realm.getServerId())) {
                    continue;
                }
                RPCSuperCarnivalWarOfficerUpdate.Request request = new RPCSuperCarnivalWarOfficerUpdate.Request();
                request.fromServerId = ConstantConfig.server_id;
                request.toServerId = realm.getServerId();
                request.officers = officers;
                GSService.instance.sendCrossRequest(request);
            }
        }
    }
    
    public int getUserChiefCity(long userId) {
        int chiefCityGid = 0;
        for(ViceCityChief chief : viceCityChiefs) {
            if(chief.getChiefId() == userId) {
                chiefCityGid = chief.getCityGid();
                break;
            }
        }
        return chiefCityGid;
    }
    
    public List<KingdomBuff> getKingdomBuff() {
        return this.kingdomBuffs;
    }

}
