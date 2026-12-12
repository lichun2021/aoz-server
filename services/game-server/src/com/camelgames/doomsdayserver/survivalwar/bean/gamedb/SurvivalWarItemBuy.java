package com.camelgames.doomsdayserver.survivalwar.bean.gamedb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "sw_item_buy_")
public class SurvivalWarItemBuy extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 644535068417030432L;

    public static final String EntryTableName = "survival_war_item_buy";

    private long id;
    private long userId;
    private long warId;
    // 在任意时间段都可以购买道具
    private long activityId;
    private int roundId;
    private Map<Integer, Integer> itemBuy = Maps.newHashMap();
    private Map<Integer, Integer> itemUse = Maps.newHashMap();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.activityId = rs.getLong("activity_id");
        this.roundId = rs.getInt("round_id");
        this.itemBuy = GameUtility.convertListStringToMap(rs.getString("item_buy"));
        this.itemUse = GameUtility.convertListStringToMap(rs.getString("item_use"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] {
                "id", "user_id", "war_id", "activity_id", "round_id", "item_buy", "item_use"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] {
                this.id, this.userId, this.warId, this.activityId, this.roundId, GameUtility.convertIntMapToStr(itemBuy), GameUtility.convertIntMapToStr(itemUse)
        };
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
        return new String[] {"user_id"};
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
        return new long[] {userId};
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

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRoundId() {
        return roundId;
    }

    public void setRoundId(int roundId) {
        this.roundId = roundId;
    }

    // 获取已购买的数量
    public int getItemCountPurchased(int gid) {
        return itemBuy.getOrDefault(gid, 0);
    }

    public Map<Integer, Integer> getItemBuy() {
        return itemBuy;
    }

    // 记录购买数量
    public void recordBuy(int gid, int count) {
        int newCount = getItemCountPurchased(gid) + count;
        if (newCount < 0) {
            LoggerService.error("user {} record survival war item count {} error", this.userId, newCount);
        }
        this.itemBuy.put(gid, newCount);
    }

    public int getItemCountUsed(int gid) {
        return itemUse.getOrDefault(gid, 0);
    }

    public Map<Integer, Integer> getItemUse() {
        return itemUse;
    }

    // 记录使用数量
    public void recordUse(int gid, int count) {
        itemUse.put(gid, getItemCountUsed(gid) + count);
    }
}
