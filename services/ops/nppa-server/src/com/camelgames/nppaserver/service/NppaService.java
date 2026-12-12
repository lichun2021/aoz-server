package com.camelgames.nppaserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.nppa.bean.NppaLog;
import com.camelgames.doomsdayserver.nppa.bean.NppaPi;
import com.camelgames.nppaserver.GameStorageManager;
import com.camelgames.tools.Time;

public class NppaService {

    public static NppaService instance;

    protected GameStorageManager storageManager;

    public NppaService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createPi(NppaPi pi) {
        this.storageManager.create(pi);
    }

    public void updatePi(NppaPi pi) {
        this.storageManager.update(pi);
    }

    public NppaPi findPi(long userId) {
        return this.storageManager.get(NppaPi.class, userId);
    }

    public List<NppaPi> findPi(int queryLimit) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().queryList("select * from " + NppaPi.EntryTableName + " where pi_status in (-1,1,2) and pi_time in (0," + Time.getDateId(Time
                .nowLong()) + ") limit " + queryLimit, NppaPi.class, new Object[] {});
    }

    public void createLog(NppaLog log) {
        this.storageManager.create(log);
    }

}
