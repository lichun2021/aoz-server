package com.camelgames.doomsdayserver.bean.royalwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "royal_war_item_buy_")
public class RoyalWarItemBuy extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "royal_war_item_buy";

    private long id;
    private long userId;
    private long warId;
    private Map<Integer, Integer> itemBuy = Maps.newHashMap();
    private Map<Integer, Integer> itemUse = Maps.newHashMap();

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        itemBuy = GameUtility.convertListStringToMap(rs.getString("item_buy"));
        itemUse = GameUtility.convertListStringToMap(rs.getString("item_use"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "war_id", "item_buy", "item_use" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.warId, GameUtility.convertIntMapToStr(itemBuy), GameUtility.convertIntMapToStr(itemUse) };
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

    public Map<Integer, Integer> getItemBuy() {
        return itemBuy;
    }

    public void setItemBuy(Map<Integer, Integer> itemBuy) {
        this.itemBuy = itemBuy;
    }

    public Map<Integer, Integer> getItemUse() {
        return itemUse;
    }

    public void setItemUse(Map<Integer, Integer> itemUse) {
        this.itemUse = itemUse;
    }

    public void useItem(int gid, int count) {
        itemUse.put(gid, getItemUseCount(gid) + count);
    }

    public int getItemUseCount(int gid) {
        return itemUse.getOrDefault(gid, 0);
    }
}
