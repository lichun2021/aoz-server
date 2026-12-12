package com.camelgames.doomsdayserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateBuilding;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "deco_b_")
public class DecorateBuilding extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "decorate_building";
    
    long id;
    long userId;
    int gid;
    int level;
    int x;
    int y;
    List<Long> units = Lists.newArrayList();
    long baseId;
    transient Object[] oldColumnValue;
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        gid = rs.getInt("gid");
        level = rs.getInt("level");
        x = rs.getInt("x");
        y = rs.getInt("y");
        units = GameUtility.convertStringToList(rs.getString("units"), Long.class);
        baseId = rs.getLong("base_id");
    }
    @Override
    public String toString() {
        return id + "|" + userId + "|" + gid + "|" + level + "|" + x + ":" + y + "|" + units.toString() + "|" + baseId;
    }
    
    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "level", "x", "y", "units", "base_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, level, x, y, GameUtility.convertListToString(units), baseId };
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

    public int getNodeId() {
        return DecorateBuilding.toId(x, y);
    }

    public void setNodeId(int nodeId) {
        this.x = DecorateBuilding.x(nodeId);
        this.y = DecorateBuilding.y(nodeId);
    }
    
    public static int toId(int x, int y) {
        return y * GlobalConf.instance.getDecorateMapWidth() + x;
    }
    
    public static int y(int nodeId) {
        return nodeId / GlobalConf.instance.getDecorateMapWidth();
    }
    
    public static int x(int nodeId) {
        return nodeId % GlobalConf.instance.getDecorateMapWidth();
    }

    public List<Long> getUnits() {
        return units;
    }

    public void setUnits(List<Long> units) {
        this.units = units;
    }

    public long getBaseId() {
        return baseId;
    }

    public void setBaseId(long baseId) {
        this.baseId = baseId;
    }

    public boolean isInUnits() {
        return baseId > 0;
    }

    public boolean isBase() {
        return units.size() > 0;
    }

    public ViewDecorateBuilding toView() {
        ViewDecorateBuilding view = new ViewDecorateBuilding();
        view.id = id;
        view.gid = gid;
        view.level = level;
        view.x = x;
        view.y = y;
        if (units.size() > 0) {
            view.units = Lists.newArrayList(units);
        }
        if (baseId > 0) {
            view.baseId = baseId;
        }
        return view;
    }

    public ViewDecorateBuilding toShareView() {
        ViewDecorateBuilding view = new ViewDecorateBuilding();
        view.gid = gid;
        view.level = level;
        return view;
    }
}
