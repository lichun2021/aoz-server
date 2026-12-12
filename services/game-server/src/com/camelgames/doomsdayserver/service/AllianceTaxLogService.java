package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceTaxLog;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class AllianceTaxLogService {

    public static AllianceTaxLogService instance;

    private GameStorageManager storageManager;

    public AllianceTaxLogService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(AllianceTaxLog item) {
        storageManager.update(item);
    }

    public void create(AllianceTaxLog item) {
        storageManager.create(item);
    }

    public void delete(AllianceTaxLog item) {
        storageManager.delete(item);
    }

    public List<AllianceTaxLog> findByOwnerId(long allianceId) {
        return this.storageManager.query(AllianceTaxLog.class, allianceId);
    }

    public List<AllianceTaxLog> getTaxLogs(long allianceId, Long startNum) {
        startNum = startNum == null || startNum == 0 ? Long.MAX_VALUE : startNum;
        String sql = "select * from " + AllianceTaxLog.EntryTableName + " where alliance_id=" + allianceId + " and id<" + startNum + " order by id desc limit 10";
        JdbcDBTool dbTool = storageManager.getMysqlStorageProvider().getDbTool();
        return dbTool.queryList(sql, AllianceTaxLog.class, new Object[] {});
    }

    public void addTaxLog(long allianceId, WorldUser taxUser, int gid, int tax) {
        AllianceTaxLog log = new AllianceTaxLog();
        log.setAllianceId(allianceId);

        log.setTaxUserId(taxUser.getId());
        log.setTaxUserName(taxUser.getName());

        if (taxUser.hasAlliance()) {
            WorldAlliance taxAlliance = WorldAllianceManager.getInstance().getAllianceRead(taxUser.getAllianceId());
            log.setTaxAllianceId(taxAlliance.getId());
            log.setTaxAllianceName(taxAlliance.getShortName());
        }
        log.setGid(gid);
        log.setCount(tax);
        log.setTime(Time.nowInt());

        this.create(log);
    }

    public void dismissAlliance(long allianceId) {
        JdbcDBTool dbTool = storageManager.getMysqlStorageProvider().getDbTool();
        dbTool.executeUpdate("delete from " + AllianceTaxLog.EntryTableName + " where alliance_id=" + allianceId, new Object[] {});
    }

}
