package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "hero_super_attri_c_s_")
public class HeroSuperAttriCrystalSupply extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -2411015750257149310L;
    public static final String EntryTableName = "hero_super_attri_crystal_supply";
    transient Object[] oldColumnValue;

    private long id;
    private long userId;
    // 补发道具的英雄
    private List<Integer> heroGidList;
    // 补发道具的数
    private Map<Integer, Integer> itemGidNumMap;
    // 补发时间
    private long createTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.heroGidList = GameUtility.convertStringToList(rs.getString("hero_gids"), Integer.class);
        this.itemGidNumMap = GameUtility.convertListStringToMap(rs.getString("item_gid_num"));
        this.createTime = rs.getLong("create_time");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "hero_gids", "item_gid_num", "create_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, GameUtility.convertListToString(heroGidList), GameUtility.convertIntMapToStr(itemGidNumMap), createTime };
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id; 
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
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

    public List<Integer> getHeroGidList() {
        return heroGidList;
    }

    public void setHeroGidList(List<Integer> heroGidList) {
        this.heroGidList = heroGidList;
    }

    public Map<Integer, Integer> getItemGidNumMap() {
        return itemGidNumMap;
    }

    public void setItemGidNumMap(Map<Integer, Integer> itemGidNumMap) {
        this.itemGidNumMap = itemGidNumMap;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
}
