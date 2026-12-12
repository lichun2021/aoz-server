package com.camelgames.doomsdayserver.nppa;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.nppa.bean.NppaServerConfig;
import com.camelgames.doomsdayserver.nppa.schedule.LoadNppaDataEvent;
import com.camelgames.doomsdayserver.nppa.schedule.LoadNppaLogEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class NppaDataManager {

    public static NppaDataManager instance = new NppaDataManager();

    private Map<Integer, NppaServerConfig> serverConfMap = Maps.newConcurrentMap();
    public String nppaServerUrl = "";

    public synchronized void loadData() {
        Map<Integer, NppaServerConfig> newServerConfMap = Maps.newConcurrentMap();
        List<NppaServerConfig> list = this.findServerConfigList();
        for (NppaServerConfig l : list) {
            newServerConfMap.put(l.getId(), l);
            nppaServerUrl = l.getHttpUrl();
        }
        this.serverConfMap = newServerConfMap;
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public List<NppaServerConfig> findServerConfigList() {
        return this.getReadDbTool().queryList("select * from " + NppaServerConfig.EntryTableName + " where status=1", NppaServerConfig.class, new Object[] {});
    }

    public Map<Integer, NppaServerConfig> getServerConfMap() {
        return serverConfMap;
    }

    public int findMinBattleServer() {
        return this.serverConfMap.isEmpty() ? -1 : GameUtility.min(this.serverConfMap.keySet());
    }

    public void createConnections() {
        for (NppaServerConfig conf : serverConfMap.values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(),"NppaDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkNppaServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public void onBootstrap() {
        NppaDataManager.instance.loadData();

        ScheduleEventManager.instance.submitWithFixedDelay(new LoadNppaDataEvent(), Time.Second * 10, Time.Second * 10);
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadNppaLogEvent(), Time.Second * 3, Time.Second * 3);
    }

}
