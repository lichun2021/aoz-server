package com.camelgames.doomsdayserver.legendwar;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerConfig;
import com.camelgames.doomsdayserver.legendwar.bean.LegendServerInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Maps;

public class LegendWarDataManager {

    public static LegendWarDataManager instance = new LegendWarDataManager();

    private ConcurrentMap<Integer, LegendServerConfig> serverConfMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, LegendWar> warMap = Maps.newConcurrentMap();
    private ConcurrentMap<Integer, LegendServerInfo> serverInfoMap = Maps.newConcurrentMap();

    public synchronized void loadServerInfoMap() {
        ConcurrentMap<Integer, LegendServerInfo> newServerInfoMap = Maps.newConcurrentMap();
        List<LegendServerInfo> list = LegendWarDbToolManager.instance.findAllServer();
        for (LegendServerInfo l : list) {
            newServerInfoMap.put(l.getId(), l);
        }
        serverInfoMap = newServerInfoMap;
    }

    public synchronized void loadWarMap() {
        List<LegendWar> list = LegendWarDbToolManager.instance.findLegendWarList();
        ConcurrentMap<Long, LegendWar> newWarMap = Maps.newConcurrentMap();
        for (LegendWar l : list) {
            newWarMap.put(l.getId(), l);
        }
        warMap = newWarMap;
    }

    public synchronized void loadServerConfigMap() {
        List<LegendServerConfig> list = LegendWarDbToolManager.instance.findServerConfigList();
        ConcurrentMap<Integer, LegendServerConfig> newServerConfMap = Maps.newConcurrentMap();
        for (LegendServerConfig t : list) {
            newServerConfMap.put(t.getId(), t);
        }
        this.serverConfMap = newServerConfMap;
    }

    public ConcurrentMap<Integer, LegendServerConfig> getServerConfMap() {
        return serverConfMap;
    }

    public void createConnections() {
        for (LegendServerConfig conf : serverConfMap.values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "LegendWarDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkRaceServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public ConcurrentMap<Long, LegendWar> getWarMap() {
        return warMap;
    }

    public LegendServerInfo findServerInfo(int serverId) {
        return this.serverInfoMap.get(serverId);
    }

    public LegendWar findWar(long warId) {
        return this.warMap.get(warId);
    }

    public void addWar(LegendWar war) {
        this.warMap.put(war.getId(), war);
    }

    public int findMinBattleServer() {
        return GameUtility.min(serverConfMap.keySet());
    }

}
