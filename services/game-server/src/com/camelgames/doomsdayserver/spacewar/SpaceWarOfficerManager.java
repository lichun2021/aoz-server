package com.camelgames.doomsdayserver.spacewar;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameEnums.ViceCityWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomBuff;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomMember;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityChief;
import com.camelgames.doomsdayserver.bean.vicecitywar.ViceCityWar;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarOfficerUpdate;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;


public class SpaceWarOfficerManager {

    public static SpaceWarOfficerManager instance = new SpaceWarOfficerManager();

    private List<KingdomMember> members = Lists.newArrayList();
    
    private List<ViceCityChief> viceCityChiefs = Lists.newArrayList();
    
    private List<KingdomBuff> kingdomBuffs = Lists.newArrayList();

    public void loadOtherSvrMembers() {
        List<KingdomMember> newMembers = Lists.newArrayList();
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            int serverId = war.getOtherSvr();
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
            if (dbTool != null) {
                List<KingdomInfo> list = dbTool.queryList("select * from " + KingdomInfo.EntryTableName + " order by id desc limit 1", KingdomInfo.class, new Object[] {});
                if (list.size() == 1) {
                    long warId = -1;
                    KingdomInfo lastKingdomInfo = list.get(0);
                    if (lastKingdomInfo.isCrossWar()) {
                        if ((lastKingdomInfo.getCrossWarAttackServerId() == serverId) || (lastKingdomInfo.getCrossWarDefendServerId() == serverId && lastKingdomInfo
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
        }
        members = newMembers;
    }

    public KingdomMember getKingdomMember(long userId) {
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            for (KingdomMember mem : members) {
                if (mem.getUserId() == userId) {
                    return mem;
                }
            }
        }
        return null;
    }

    public void tryUpdateOfficerToOtherSvr(List<Long> officers) {
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            if (GSService.instance.isBattleSvrMerged(war.getBattleServerList())) {
                return;
            }
            RPCSTWarOfficerUpdate.Request request = new RPCSTWarOfficerUpdate.Request();
            request.fromServerId = ConstantConfig.server_id;
            request.toServerId = war.getOtherSvr();
            request.officers = officers;
            GSService.instance.sendCrossRequest(request);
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
