package com.camelgames.doomsdayserver.catchfish;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishAct;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishActServer;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.bean.CatchFishServerConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Maps;

public class CatchFishDbToolManager {

    public static CatchFishDbToolManager instance = new CatchFishDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    // 中心服
    public ConcurrentMap<Integer, CatchFishServerConfig> loadServerConfig() {
        ConcurrentMap<Integer, CatchFishServerConfig> serverMap = Maps.newConcurrentMap();
        String sql = "SELECT * FROM " + CatchFishServerConfig.EntryTableName + " WHERE `status`=1";
        List<CatchFishServerConfig> serverList = this.getReadDbTool().queryList(sql, CatchFishServerConfig.class, new Object[] {});
        for (CatchFishServerConfig server : serverList) {
            serverMap.put(server.getId(), server);
        }
        return serverMap;
    }

    public ConcurrentMap<Long, CatchFishAct> findAllAct() {
        String sql = "SELECT a.* FROM " + CatchFishAct.EntryTableName + " a, " + CatchFishActServer.EntryTableName + " s " +
                "WHERE a.act_id = s.activity_id AND s.server_id = " + ConstantConfig.server_id;
        List<CatchFishAct> acts = this.getReadDbTool().queryList(sql, CatchFishAct.class, new Object[]{});
        ConcurrentMap<Long, CatchFishAct> actMap = Maps.newConcurrentMap();
        for (CatchFishAct act : acts) {
            actMap.put(act.getActId(), act);
        }
        return actMap;
    }

}
