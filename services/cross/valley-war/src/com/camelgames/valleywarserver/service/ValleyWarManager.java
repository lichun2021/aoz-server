package com.camelgames.valleywarserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyServerConfig;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.valleywarserver.world.WorldValleyWarManager;

public class ValleyWarManager {

    public static ValleyWarManager instance = new ValleyWarManager();

	public void create(ValleyWar war) {
        ValleyWarService.instance.getStorageManager().create(war);
    }

    public void update(ValleyWar war) {
        ValleyWarService.instance.getStorageManager().update(war);
    }

    public ValleyWar findWar(long warId) {
        return ValleyWarService.instance.getStorageManager().get(ValleyWar.class, warId);
    }

    public RandomElementFactory<Integer> getBattleSvrFac() {
        List<Integer> list = ValleyWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ValleyServerConfig.EntryTableName
                + " where status=1", Integer.class);
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (int l : list) {
            fac.add(l, 100);
        }
        return fac;
    }

    public int findMinBattleServer() {
        List<Integer> servers = ValleyWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + ValleyServerConfig.EntryTableName
                + " where status=1", Integer.class);
        return GameUtility.min(servers);
    }

    public void createValleyWar(ValleyWarActivityConf actConf, long startTime, long endTime, long atkAlliId, long defAlliId, RandomElementFactory<Integer> battleServerFac, int group) {
        ValleyWar war = new ValleyWar();
        war.setStartTime(startTime);
        war.setEndTime(endTime);
        war.setActId(actConf.getId());
        war.setBattleServerId(battleServerFac.get());
        war.setAttAllianceId(atkAlliId);
        war.setDefAllianceId(defAlliId);
        war.setGroupId(group);
        ValleyAlliInfo info = ValleyAlliManager.instance.findAlli(defAlliId);
        war.setAlliGroup(actConf.getServerMap().get(info.getServerId()));
        this.create(war);
    }

    public void refreshScore(ValleyWar war) {

        int atkScore = 0;
        int lostCount = 0;

        List<ValleyWarNode> nodes = ValleyWarNodeManager.instance.findNodes(war.getId());
        for (ValleyWarNode node : nodes) {
            if (node.getWinAlliId() == war.getAttAllianceId()) {
                atkScore += node.getScore();
            }
            lostCount += ValleyWarService.instance.getTotalCount(node.getKillSoliders());
        }
        war.setAtkScore(atkScore);
        war.setAtkLostCount(lostCount);
        LoggerService.debug("warId :" + war.getId() + " atkScore :" + atkScore  + "lostCount :" + lostCount);
        this.update(war);

        WorldValleyWarManager.instance.refreshWar(war.getId());
    }


}
