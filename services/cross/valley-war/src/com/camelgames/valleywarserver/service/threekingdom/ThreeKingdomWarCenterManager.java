package com.camelgames.valleywarserver.service.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomServerConfig;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.valleywarserver.service.LoggerService;

public class ThreeKingdomWarCenterManager {

    public static ThreeKingdomWarCenterManager instance = new ThreeKingdomWarCenterManager();

	public void create(ThreeKingdomWar war) {
        ThreeKingdomCenterService.instance.getStorageManager().create(war);
    }

    public void update(ThreeKingdomWar war) {
        ThreeKingdomCenterService.instance.getStorageManager().update(war);
    }

    public ThreeKingdomWar findWar(long warId) {
        return ThreeKingdomCenterService.instance.getStorageManager().get(ThreeKingdomWar.class, warId);
    }

    public RandomElementFactory<Integer> getBattleSvrFac() {
        List<Integer> list = ThreeKingdomCenterService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ThreeKingdomServerConfig.EntryTableName
                + " where status=1", Integer.class);
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int l : list) {
            fac.add(l, 100);
        }
        return fac;
    }

    public int findMinBattleServer() {
        List<Integer> servers = ThreeKingdomCenterService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ThreeKingdomServerConfig.EntryTableName
                + " where status=1", Integer.class);
        return GameUtility.min(servers);
    }

    public void refreshScore(ThreeKingdomWarRealm warRealm, long attackAllianceId,int nodeScore, int extraScore, int baseDestroyScore) {
        int atkScore = 0;
        int lostCount = 0;
        List<ThreeKingdomWarRealm> matches = ThreeKingdomCenterService.instance.findWarRealmsByWarId(warRealm.getWarId());
        for(ThreeKingdomWarRealm realm : matches) {// 先计算加分
        	if(warRealm.getId() == realm.getId())
        		continue;
        	long defendAllianceId = realm.getAttAllianceId();
        	for(int islandId = 0; islandId < ThreeKingdomNodeManager.ISLAND_COUNT; islandId ++) {
        		List<ThreeKingdomWarNode> islandNodes = ThreeKingdomNodeManager.instance.getNodesByIslandId(warRealm.getId(), defendAllianceId, islandId);
        		for(ThreeKingdomWarNode node : islandNodes) {
        			if (node.getWinAlliId() == attackAllianceId) {
                        atkScore += nodeScore;
                    }
                    lostCount += WarriorConfManager.getInstance().getWarriorPopulation(node.getKillSoliders());
        		}
        		
        		boolean islandDestroy = ThreeKingdomNodeManager.instance.checkIslandDestroy(warRealm.getId(), defendAllianceId, islandId);
        		if(islandDestroy) {
        			atkScore += extraScore;
        		}
        		if(islandDestroy && islandId == 0) {
        			atkScore += baseDestroyScore;
        		}
        	}
        }
        
        
        warRealm.setAtkScore(atkScore);
        warRealm.setAtkLostCount(lostCount);
        ThreeKingdomCenterService.instance.update(warRealm);
        LoggerService.debug("warId :" + warRealm.getWarId() + " atkScore :" + atkScore  + " lostCount :" + lostCount);
        LoggerService.debug("refreshScore warRealm:{},count:{},members:{}",warRealm.getId(),warRealm.getAtkMemberCount(),warRealm.getAtkMemberList());
    }
    
    public void refreshAllRealmScore(ThreeKingdomWarRealm warRealm, int nodeScore, int extraScore, int baseDestroyScore) {
    	List<ThreeKingdomWarRealm> realms = ThreeKingdomCenterService.instance.findWarRealmsByWarId(warRealm.getWarId());
    	for(ThreeKingdomWarRealm realm : realms) {
    		if(warRealm.getId() != realm.getId()) {
    			refreshScore(realm,realm.getAttAllianceId(),nodeScore,extraScore,baseDestroyScore);
    		}else {
    			refreshScore(warRealm,warRealm.getAttAllianceId(),nodeScore,extraScore,baseDestroyScore);
			}
    		
    	}
    }


}
