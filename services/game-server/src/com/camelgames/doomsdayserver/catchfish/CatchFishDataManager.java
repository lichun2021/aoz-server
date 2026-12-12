package com.camelgames.doomsdayserver.catchfish;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishAct;
import com.camelgames.doomsdayserver.cross.bean.CatchFishServerConfig;
import com.camelgames.doomsdayserver.cross.client.CrossAliBattleMessagePackCodecFactory;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.Optional;
import java.util.concurrent.ConcurrentMap;

public class CatchFishDataManager {
    public static CatchFishDataManager instance = new CatchFishDataManager();
    // 中心服配置
    private ConcurrentMap<Long, CatchFishAct> actMap = Maps.newConcurrentMap();
    private ConcurrentMap<Integer, CatchFishServerConfig> serverConfMap = Maps.newConcurrentMap();
    
    public void loadInitData() {
        this.serverConfMap = CatchFishDbToolManager.instance.loadServerConfig();
        this.actMap = CatchFishDbToolManager.instance.findAllAct();
    }
    
    public void createConnections() {
        for (CatchFishServerConfig conf : serverConfMap.values()) {
            try {
                LoggerService.debug("checkCatchFishServer" + conf.getId());
                CrossServerProxy.instance.createConnection(conf, new CrossAliBattleMessagePackCodecFactory(), "CatchFishCrossDataManager");
            } catch (Throwable exp) {
                LoggerService.error("checkCatchFishServer error serverId" + conf.getId() + "  details: " + exp.getMessage());
            }
        }
    }
    
    public int findMinBattleServer() {
        return GameUtility.min(serverConfMap.keySet());
    }

    public CatchFishAct getCurrentAct() {
        Optional<CatchFishAct> currentAct = actMap.values().stream().filter(act -> act.isValid(Time.nowInt())).findAny();
        return currentAct.isPresent() ? currentAct.get() : null;
    }

    public CatchFishAct getActByActId(long activityId) {
        return actMap.get(activityId);
    }
}
