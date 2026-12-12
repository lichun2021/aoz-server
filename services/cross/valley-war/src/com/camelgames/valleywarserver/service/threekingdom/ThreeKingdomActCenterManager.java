package com.camelgames.valleywarserver.service.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomServerConfig;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.valleywarserver.service.LoggerService;
import com.camelgames.valleywarserver.service.ValleyWarService;
import com.camelgames.valleywarserver.world.WorldTKWarManager;

public class ThreeKingdomActCenterManager {

    public static ThreeKingdomActCenterManager instance = new ThreeKingdomActCenterManager();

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

    public void refreshScore(ThreeKingdomWarRealm match) {

        int atkScore = 0;
        int lostCount = 0;

        List<ThreeKingdomWarNode> nodes = ThreeKingdomNodeManager.instance.findNodes(match.getId());
        for (ThreeKingdomWarNode node : nodes) {
            if (node.getWinAlliId() == match.getAttAllianceId()) {
//                atkScore += node.getScore();
                // TODO 加积分
            }
            lostCount += WarriorConfManager.getInstance().getWarriorPopulation(node.getKillSoliders());
        }
        match.setAtkScore(atkScore);
        match.setAtkLostCount(lostCount);
        LoggerService.debug("warRealmId :" + match.getId() + " atkScore :" + atkScore  + "lostCount :" + lostCount);
        ThreeKingdomCenterService.instance.update(match);

        WorldTKWarManager.instance.refreshWar(match.getId());
    }

    public ThreeKingdomAlliInfo findAlli(long alliId) {
        return ThreeKingdomCenterService.instance.getStorageManager().get(ThreeKingdomAlliInfo.class, alliId);
    }
    
    public ThreeKingdomUserInfo findUser(long userId) {
        return ThreeKingdomCenterService.instance.getStorageManager().get(ThreeKingdomUserInfo.class, userId);
    }
    
}
