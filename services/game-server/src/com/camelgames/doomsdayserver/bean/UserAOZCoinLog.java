package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.messages.view.ViewUserAOZCoinLog;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "user_aoz_coin_log_")
public class UserAOZCoinLog extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "user_flame_log";

    private long id;
    private long userId;
    private int aozCoin;
    private int freeAOZCoin;
    private int gmAOZCoin;
    private int dateId;
    private long createTime = Time.nowLong();
    private String gameOrderId = "";
    private int serverId;
    private String uuidStr = "";
    private boolean syncState = false;
    private int refundAOZCoin;
    private int refundFreeAOZCoin;
    private int refundGmAOZCoin;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.aozCoin = rs.getInt("flame");
        this.freeAOZCoin = rs.getInt("free_flame");
        this.gmAOZCoin = rs.getInt("gm_flame");
        this.dateId = rs.getInt("date_id");
        this.createTime = rs.getLong("create_time");
        this.gameOrderId = rs.getString("game_order_id");
        this.serverId = rs.getInt("server_id");
        this.uuidStr = rs.getString("uuid_str");
        this.syncState = rs.getBoolean("sync_state");
        this.refundAOZCoin = rs.getInt("refund_flame");
        this.refundFreeAOZCoin = rs.getInt("refund_free_flame");
        this.refundGmAOZCoin = rs.getInt("refund_gm_flame");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "flame", "free_flame", "gm_flame", "date_id", "create_time", "game_order_id", "server_id", "uuid_str", "sync_state", "refund_flame", "refund_free_flame",
                "refund_gm_flame" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.aozCoin, this.freeAOZCoin, this.gmAOZCoin, this.dateId, this.createTime, this.gameOrderId, this.serverId, this.uuidStr, this.syncState, 
                this.refundAOZCoin, this.refundFreeAOZCoin, this.refundGmAOZCoin };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public int getAozCoin() {
        return aozCoin;
    }

    public void setAozCoin(int aozCoin) {
        this.aozCoin = aozCoin;
    }

    public int getFreeAOZCoin() {
        return freeAOZCoin;
    }

    public void setFreeAOZCoin(int freeAOZCoin) {
        this.freeAOZCoin = freeAOZCoin;
    }

    public int getGmAOZCoin() {
        return gmAOZCoin;
    }

    public void setGmAOZCoin(int gmAOZCoin) {
        this.gmAOZCoin = gmAOZCoin;
    }

    public int getDateId() {
        return dateId;
    }

    public long getCreateTime() {
        return createTime;
    }

    public String getGameOrderId() {
        return gameOrderId;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setDateId(int dateId) {
        this.dateId = dateId;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public void setGameOrderId(String gameOrderId) {
        this.gameOrderId = gameOrderId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public String getUuidStr() {
        return uuidStr;
    }

    public void setUuidStr(String uuidStr) {
        this.uuidStr = uuidStr;
    }

    public boolean isSyncState() {
        return syncState;
    }

    public void setSyncState(boolean syncState) {
        this.syncState = syncState;
    }
    
    public int getRefundAOZCoin() {
        return refundAOZCoin;
    }

    public void setRefundAOZCoin(int refundAOZCoin) {
        this.refundAOZCoin = refundAOZCoin;
    }

    public int getRefundFreeAOZCoin() {
        return refundFreeAOZCoin;
    }

    public void setRefundFreeAOZCoin(int refundFreeAOZCoin) {
        this.refundFreeAOZCoin = refundFreeAOZCoin;
    }

    public int getRefundGmAOZCoin() {
        return refundGmAOZCoin;
    }

    public void setRefundGmAOZCoin(int refundGmAOZCoin) {
        this.refundGmAOZCoin = refundGmAOZCoin;
    }

    public ViewUserAOZCoinLog toView() {
        ViewUserAOZCoinLog view = new ViewUserAOZCoinLog();
        view.userId = this.userId;
        view.aozCoin = this.aozCoin;
        view.freeAOZCoin = this.freeAOZCoin;
        view.gmAOZCoin = this.gmAOZCoin;
        view.dateId = this.dateId;
        view.createTime = this.createTime;
        view.gameOrderId = this.gameOrderId;
        view.serverId = this.serverId;
        view.uuidStr = this.uuidStr;
        view.refundAOZCoin = this.refundAOZCoin;
        view.refundFreeAOZCoin = this.refundFreeAOZCoin;
        view.refundGmAOZCoin = this.refundGmAOZCoin;
        return view;
    }
}
