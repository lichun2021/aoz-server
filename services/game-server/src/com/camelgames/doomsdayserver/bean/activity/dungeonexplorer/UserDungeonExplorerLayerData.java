package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;

/**
 * @Title: DungeonExplorerLayerData
 * @ClassName: com.camelgames.doomsdayserver.bean.dungeonarmy.DungeonExplorerLayerData.java
 * @Description: 玩家地牢探索的兵种设置
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-07-21
 */
@CacheAnnotation(prefix = "dungeon_explorer_layer_data")
public class UserDungeonExplorerLayerData extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -3609540991482748935L;
    long userId;
    /**
     * 地图格子数据 key: id, value: DungeonExplorerCellObject
     */
    private HashMap<Integer, DungeonExplorerCellObject> cellObjMap = new HashMap<>();

    public UserDungeonExplorerLayerData() {
    }

    public UserDungeonExplorerLayerData(long userId) {
        this.userId = userId;
    }

    public void setCellDataMap(HashMap<Integer, DungeonExplorerCellObject> cellObjMap) {
        this.cellObjMap = cellObjMap;
    }

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        cellObjMap = parseDataStringToMap(rs.getString("layer_data"));

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"user_id", "layer_data"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.userId, parseDungeonExplorerCellObjectMapToString(cellObjMap)};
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
        return new String[]{"user_id"};
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return "user_dungeon_explorer_layer";
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[]{userId};
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, DungeonExplorerCellObject> getCellDataMap() {
        return cellObjMap;
    }

    @Override
    public String toString() {
        return String.format("dungeonLayer %d cellObjectMap %s ", userId, JsonUtils.toString(cellObjMap));
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    private static HashMap<Integer, DungeonExplorerCellObject> parseDataStringToMap(String str) {
        HashMap<Integer, DungeonExplorerCellObject> ret = new HashMap<>();
        if (str != null) {
            String[] items = str.split(",");
            DungeonExplorerCellObject object = null;
            int paramLen = 11;
            for (int i = 0; i < items.length / paramLen; i++) {
                Integer id = Integer.parseInt(items[i * paramLen]);
                Integer iconId = Integer.parseInt(items[i * paramLen + 1]);
                Integer type = Integer.parseInt(items[i * paramLen + 2]);
                Integer gid = Integer.parseInt(items[i * paramLen + 3]);
                Integer level = Integer.parseInt(StringUtil.isNullOrTrimEmpty(items[i * paramLen + 4]) ? "0" : items[i * paramLen + 4]);
                Integer count = Integer.parseInt(StringUtil.isNullOrTrimEmpty(items[i * paramLen + 5]) ? "1" : items[i * paramLen + 5]);
                String otherInfo = items[i * paramLen + 6];
                Byte state = Byte.parseByte(items[i * paramLen + 7]);
                String addOns = items[i * paramLen + 8];
                long bossD = Long.parseLong(items[i * paramLen + 9]);
                Integer refreshCount = Integer.parseInt(items[i * paramLen + 10]);
                object = new DungeonExplorerCellObject(id, iconId, type, gid, level, count, refreshCount, otherInfo, state);
                object.setAddOns(addOns);
                object.setBossDamagePop(bossD);
                ret.put(id, object);
            }
        }
        return ret;
    }

    private static String parseDungeonExplorerCellObjectMapToString(Map<Integer, DungeonExplorerCellObject> data) {
        int count = data.size();
        StringBuilder sb = new StringBuilder();
        for (DungeonExplorerCellObject obj : data.values()) {
            if (obj != null) {
                sb.append(obj.getId()).append(",")
                        .append(obj.getIconId()).append(",")
                        .append(obj.getType()).append(",")
                        .append(obj.getGid()).append(",")
                        .append(obj.getLevel()).append(",")
                        .append(obj.getCount()).append(",")
                        .append(obj.getOtherInfos()).append(",")
                        .append(obj.getState()).append(",")
                        .append(obj.getAddOns()).append(",")
                        .append(obj.getBossDamagePop()).append(",")
                        .append(obj.getRefreshBuffCount());
                count--;
                if (count > 0) {
                    sb.append(",");
                }
            } else {
                LoggerService.debug("Current cell is no have something");
            }
        }
        return sb.toString();
    }
}