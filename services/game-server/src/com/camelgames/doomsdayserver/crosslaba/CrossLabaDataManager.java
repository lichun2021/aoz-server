package com.camelgames.doomsdayserver.crosslaba;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaActInfo;
import com.camelgames.doomsdayserver.crosslaba.bean.CrossLabaServerConfig;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Maps;

public class CrossLabaDataManager {

    public static CrossLabaDataManager instance = new CrossLabaDataManager();

    private ConcurrentMap<Integer, CrossLabaServerConfig> serverConfMap = Maps.newConcurrentMap();
    private ConcurrentMap<Long, CrossLabaActInfo> actInfoMap = Maps.newConcurrentMap();

    public synchronized void loadServerConfigMap() {
        ConcurrentMap<Integer, CrossLabaServerConfig> temp = Maps.newConcurrentMap();
        List<CrossLabaServerConfig> list = CrossLabaDbToolManager.instance.findServerConfigList();
        for (CrossLabaServerConfig l : list) {
            temp.put(l.getId(), l);
        }
        this.serverConfMap = temp;
    }

    public synchronized void loadCrossLabaActInfoMap() {
        ConcurrentMap<Long, CrossLabaActInfo> temp = Maps.newConcurrentMap();
        List<CrossLabaActInfo> list = CrossLabaDbToolManager.instance.findCrossLabaActInfoList();
        for (CrossLabaActInfo l : list) {
            if (l.getServerIds().contains(ConstantConfig.server_id)) {
                temp.put(l.getId(), l);
            }
        }
        this.actInfoMap = temp;
    }

    public void createConnections() {
        for (CrossLabaServerConfig conf : serverConfMap.values()) {
            try {
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "CrossLabaDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkLabaServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }

    public CrossLabaActInfo findCrossLabaActInfo(long activityId) {
        for (CrossLabaActInfo info : this.actInfoMap.values()) {
            if (info.getActivityId() == activityId && info.getServerIds().contains(ConstantConfig.server_id)) {
                return info;
            }
        }
        return null;
    }

}
