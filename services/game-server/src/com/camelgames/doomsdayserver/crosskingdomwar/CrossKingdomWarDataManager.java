package com.camelgames.doomsdayserver.crosskingdomwar;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class CrossKingdomWarDataManager {

    public static CrossKingdomWarDataManager instance = new CrossKingdomWarDataManager();

    private ConcurrentMap<Integer, CrossKingdomServer> serverMap = Maps.newConcurrentMap();
    private ConcurrentMap<Integer, CrossKingdomServerExt> serverExtMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, CrossKingdomWar> warMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, CrossKingdomAlliance> allianceMap = Maps.newConcurrentMap();
    private ConcurrentMap<Integer, CrossKingdomServerConfig> serverConfMap = Maps.newConcurrentMap();

    public synchronized void loadServer() {
        ConcurrentMap<Integer, CrossKingdomServer> newServerMap = Maps.newConcurrentMap();
        List<CrossKingdomServer> list = CrossKingdomWarDbToolManager.instance.findServerList();
        for (CrossKingdomServer svr : list) {
            newServerMap.putIfAbsent(svr.getId(), svr);
        }
        this.serverMap = newServerMap;

        ConcurrentMap<Integer, CrossKingdomServerExt> newServerExtMap = Maps.newConcurrentMap();
        List<CrossKingdomServerExt> newList = CrossKingdomWarDbToolManager.instance.findServerExtList();
        for (CrossKingdomServerExt svr : newList) {
            newServerExtMap.putIfAbsent(svr.getId(), svr);
        }
        this.serverExtMap = newServerExtMap;
    }

    public synchronized void loadServerConf() {
        ConcurrentMap<Integer, CrossKingdomServerConfig> newMap = Maps.newConcurrentMap();
        List<CrossKingdomServerConfig> list = CrossKingdomWarDbToolManager.instance.findServerConfigList();
        for (CrossKingdomServerConfig l : list) {
            newMap.put(l.getId(), l);
        }
        this.serverConfMap = newMap;
    }

    public synchronized void loadWar() {
        ConcurrentMap<Long, CrossKingdomWar> newMap = Maps.newConcurrentMap();
        List<CrossKingdomWar> list = CrossKingdomWarDbToolManager.instance.findWarList();
        for (CrossKingdomWar svr : list) {
            newMap.putIfAbsent(svr.getId(), svr);
        }
        this.warMap = newMap;
    }

    public synchronized void clearAllianceMap() {
        allianceMap.clear();
    }

    public ConcurrentMap<Integer, CrossKingdomServer> getServerMap() {
        return serverMap;
    }

    public ConcurrentMap<Long, CrossKingdomWar> getWarMap() {
        return warMap;
    }

    public CrossKingdomAlliance getCrossKingdomAlliance(long allianceId) {
        CrossKingdomAlliance alli = allianceMap.get(allianceId);
        if (alli == null) {
            alli = CrossKingdomWarDbToolManager.instance.findAlliance(allianceId);
            if (alli != null) {
                allianceMap.put(allianceId, alli);
            }
        }
        return alli;
    }

    public void addWar(CrossKingdomWar war) {
        this.warMap.put(war.getId(), war);
    }

    public ConcurrentMap<Integer, CrossKingdomServerExt> getServerExtMap() {
        return serverExtMap;
    }

    public int getXpRank(int serverId) {
        List<Integer> list = Lists.newArrayList();
        for (CrossKingdomServerExt ext : this.serverExtMap.values()) {
            if (ext.isOpenCrossWar()) {
                list.add(ext.getId());
            }
        }
        Collections.sort(list, new Comparator<Integer>() {
            @Override
            public int compare(Integer o1, Integer o2) {
                int xp1 = serverExtMap.get(o1).getXp();
                int xp2 = serverExtMap.get(o2).getXp();
                if (xp1 == xp2) {
                    return Integer.compare(o1, o2);
                }
                return Integer.compare(xp2, xp1);
            }
        });
        if (list.contains(serverId))
            return list.indexOf(serverId) + 1;
        return -1;
    }

    public CrossKingdomServer findServer(int serverId) {
        return this.serverMap.get(serverId);
    }

    public CrossKingdomServerExt findServerExt(int serverId) {
        return this.serverExtMap.get(serverId);
    }

    public void updateWar(CrossKingdomWar war) {
        CrossKingdomWarDbToolManager.instance.getDbTool().update(war);
        this.warMap.put(war.getId(), war);

    }

    public void updateServerExt(CrossKingdomServerExt svrExt) {
        CrossKingdomWarDbToolManager.instance.getDbTool().update(svrExt);
        this.serverExtMap.put(svrExt.getId(), svrExt);
    }

    public CrossKingdomServerExt findServerExtFromDB(int serverId) {
        return CrossKingdomWarDbToolManager.instance.getDbTool().get(CrossKingdomServerExt.class, serverId);
    }

    public CrossKingdomWar findWarFromDB(long warId) {
        return CrossKingdomWarDbToolManager.instance.getDbTool().get(CrossKingdomWar.class, warId);
    }

    public ConcurrentMap<Integer, CrossKingdomServerConfig> getServerConfMap() {
        return serverConfMap;
    }

    public void createConnections() {
        for (CrossKingdomServerConfig conf : this.serverConfMap.values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "CrossKingdomWarDataManager");
            } catch (Throwable exp) {
                LoggerService.error("CheckCrossKingdomWarServerConnectionEvent error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public int getMinRaceServerId() {
        int min = Integer.MAX_VALUE;
        for (int temp : serverConfMap.keySet())
            min = Math.min(min, temp);
        return min;
    }

    public String getKingdomStr(int serverId) {
        CrossKingdomServer svr = CrossKingdomWarDataManager.instance.getServerMap().get(serverId);
        if (svr != null && !svr.getKingdomName().isEmpty()) {
            return serverId + "(" + svr.getKingdomName() + ")";
        } else {
            return serverId + "";
        }
    }

    public int getOpenKingdomNum() {
        int num = 0;
        for (CrossKingdomServerExt ext : this.serverExtMap.values()) {
            if (ext.isOpenCrossWar())
                num += 1;
        }
        return num;
    }

    public boolean isCurrentSvrOpenCrossKingdomWar() {
        CrossKingdomServerExt ext = this.serverExtMap.get(ConstantConfig.server_id);
        return ext != null && ext.isOpenCrossWar();
    }

}
