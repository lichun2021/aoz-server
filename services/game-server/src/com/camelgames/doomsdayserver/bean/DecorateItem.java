package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateItem;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "deco_item_")
public class DecorateItem extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "decorate_item";
    
    long id;
    long userId;
    int gid;
    int level;
    int count;
    transient Object[] oldColumnValue;
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
        count = rs.getInt("count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "level", "count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, level, count };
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
        return true;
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

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }
    
    public ViewDecorateItem toView() {
        ViewDecorateItem view = new ViewDecorateItem();
        view.id = id;
        view.gid = gid;
        view.level = level;
        view.count = count;
        return view;
    }

    public ViewDecorateBuilding toShareView() {
        ViewDecorateBuilding view = new ViewDecorateBuilding();
        view.gid = gid;
        view.level = level;
        return view;
    }
}
