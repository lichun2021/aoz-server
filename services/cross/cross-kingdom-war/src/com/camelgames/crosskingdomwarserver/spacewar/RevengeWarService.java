package com.camelgames.crosskingdomwarserver.spacewar;

import java.util.List;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.doomsdayserver.spacewar.bean.RevengeEnemy;
import com.camelgames.doomsdayserver.spacewar.bean.RevengeWar;

public class RevengeWarService {

    public static RevengeWarService instance;

    protected GameStorageManager storageManager;

    public RevengeWarService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createRevengeWar(RevengeWar war) {
        this.storageManager.create(war);
    }

    public void updateRevengeWar(RevengeWar war) {
        this.storageManager.update(war);
    }

    public void deleteRevengeWar(RevengeWar war) {
        this.storageManager.delete(war);
    }

    public RevengeWar findRevengeWar(int attackServerId, int defendServerId, long startTime) {
        List<RevengeWar> list = this.storageManager.query(RevengeWar.class, attackServerId);
        for (RevengeWar l : list) {
            if (l.getDefendServer() == defendServerId && l.getStartTime() == startTime) {
                return l;
            }
        }
        return null;
    }

    public int isRevengeWar(int attackServerId, int defendServerId, long startTime) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + RevengeWar.EntryTableName + " where (atk_svr=" + attackServerId
                + " and def_svr=" + defendServerId + " and start_time=" + startTime + ") or (atk_svr=" + defendServerId + " and def_svr=" + attackServerId + " and start_time=" + startTime + ")");
    }

    public boolean hasRevegendWar(int svrId, long startTime) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + RevengeWar.EntryTableName
                + " where (atk_svr=? or def_svr=?) and start_time=?", new Object[] { svrId, svrId, startTime }) > 0;
    }

    public RevengeEnemy findRevengeEnemy(int attackServerId, int defendServerId) {
        List<RevengeEnemy> list = this.storageManager.query(RevengeEnemy.class, attackServerId);
        for (RevengeEnemy l : list) {
            if (l.getDefendServer() == defendServerId) {
                return l;
            }
        }
        return null;
    }

    public void createEnemy(int attackServerId, int defendServerId) {
        RevengeEnemy e = this.findRevengeEnemy(attackServerId, defendServerId);
        if (e == null) {
            e = new RevengeEnemy();
            e.setAttackServer(attackServerId);
            e.setDefendServer(defendServerId);
            this.storageManager.create(e);
        }
    }

    public void removeEnemy(int attackServerId, int defendServerId) {
        RevengeEnemy e = this.findRevengeEnemy(attackServerId, defendServerId);
        if (e != null) {
            this.storageManager.delete(e);
        }
    }

}
