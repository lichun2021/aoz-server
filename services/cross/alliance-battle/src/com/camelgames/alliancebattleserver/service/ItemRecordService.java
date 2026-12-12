package com.camelgames.alliancebattleserver.service;

import java.util.List;

import com.camelgames.alliancebattleserver.GameStorageManager;
import com.camelgames.alliancebattleserver.bean.ItemUseRecord;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleCostItemSuccess;
import com.camelgames.doomsdayserver.cross.bean.AlliBattleRequestOrder;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class ItemRecordService {
    public static ItemRecordService instance;
    GameStorageManager storageManager;
    JdbcDBTool dbTool;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ItemRecordService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public void addRecord(Long userId, long warId, int gid, int count, int level) {
        ItemUseRecord record = new ItemUseRecord();
        record.setBattleId(warId);
        record.setCount(count);
        record.setGid(gid);
        record.setLevel(level);
        record.setUserId(userId);
        record.setTs(Time.nowLong());
        storageManager.create(record);
    }

    public AlliBattleRequestOrder getOrderById(Long transId) {
        return storageManager.get(AlliBattleRequestOrder.class, transId);
    }

    public void updateOrder(AlliBattleRequestOrder order) {
        storageManager.update(order);
    }

    public void addSuccessRecord(long warId, AlliBattleRequestMessage request) {
        if (request.fromServerId != null && request.costItems != null && request.costRecordId != null && request.userId != null) {
            AlliBattleCostItemSuccess s = new AlliBattleCostItemSuccess();
            s.setServerId(request.fromServerId);
            s.setRecordId(request.costRecordId);
            s.setCost(request.costItems);
            s.setWarId(warId);
            s.setUserId(request.userId);
            this.storageManager.create(s);
        }
    }

    public List<AlliBattleCostItemSuccess> findExpireRecord() {
        return this.dbTool.queryList("select * from " + AlliBattleCostItemSuccess.EntryTableName + " where cost_time<?", AlliBattleCostItemSuccess.class,
                new Object[] { Time.nowLong() - 30 * Time.Day });
    }

    public void deleteSuccessRecord(AlliBattleCostItemSuccess record) {
        this.dbTool.delete(record);
    }

}
