package com.camelgames.crosskingdomwarserver.spacewar;

import java.util.List;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServer;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;

public class SpaceWarServerService {

    public static SpaceWarServerService instance;

    protected GameStorageManager storageManager;

    public SpaceWarServerService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public List<SpaceServer> findServers() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + SpaceServer.EntryTableName, SpaceServer.class, new Object[] {});
    }

    public List<SpaceServerExt> findServerExts() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + SpaceServerExt.EntryTableName, SpaceServerExt.class, new Object[] {});
    }

}
