package com.camelgames.doomsdayserver.bean.activity.user;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingMapStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.TrailShopConf.TrailShopGoods;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyShop;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "u_e_t_map")
public class UserEmergencyTrainingMap extends EntryObject implements SqlObject {
    private static final long serialVersionUID = - 7120254335691776996L;
    private long id;
    private long userId;
    private long activityId;
    private Map<Integer, Integer> mapStatus = new HashMap<>(); // 地图完成情况
    private int lastNodeId = -1;
    private int lastMapId = -1;

    private Map<Integer, Map<Integer, List<TrailShopGoods>>> shops = new HashMap<>();

    transient Object[] oldColumnValue;
    public static final String EntryTableName = "user_et_map";

    public UserEmergencyTrainingMap(long userId, long activityId) {
        this.userId = userId;
        this.activityId = activityId;
    }

    public UserEmergencyTrainingMap() {
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        mapStatus = GameUtility.convertListStringToMap(rs.getString("map_status"));
        lastNodeId = rs.getInt("last_node_id");
        lastMapId = rs.getInt("last_map_id");
        shops = convertStringToShop(rs.getString("shops"));
    }

    private Map<Integer, Map<Integer, List<TrailShopGoods>>> convertStringToShop(String str) {
        List<Integer> list = GameUtility.convertStringToList(str, Integer.class);
        Map<Integer, Map<Integer, List<TrailShopGoods>>> ret = new HashMap<>();
        for (int i = 0; i < list.size(); i += 6) {
            int stageId = list.get(i);
            int nodeId = list.get(i + 1);
            int gid = list.get(i + 2);
            int level = list.get(i + 3);
            int count = list.get(i + 4);
            int discount = list.get(i + 5);
            ret.computeIfAbsent(stageId, k -> new HashMap<>()).computeIfAbsent(nodeId, n -> new ArrayList<>()).add(new TrailShopGoods(new Reward(gid, level, count), discount));
        }
        return ret;
    }

    private String convertShopToString(Map<Integer, Map<Integer, List<TrailShopGoods>>> shops) {
        List<Integer> list = new ArrayList<>();
        for (Entry<Integer, Map<Integer, List<TrailShopGoods>>> entry : shops.entrySet()) {
            int stageId = entry.getKey();
            Map<Integer, List<TrailShopGoods>> nodes = entry.getValue();
            for (Entry<Integer, List<TrailShopGoods>> node : nodes.entrySet()) {
                int nodeId = node.getKey();
                List<TrailShopGoods> goods = node.getValue();
                for (TrailShopGoods good : goods) {
                    list.add(stageId);
                    list.add(nodeId);
                    list.add(good.getReward().getId());
                    list.add(good.getReward().getLevel());
                    list.add(good.getReward().getCount());
                    list.add(good.getDiscount());
                }
            }
        }
        return GameUtility.convertListToString(list);
    }


    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "map_status", "last_node_id", "last_map_id", "shops" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, GameUtility.convertIntMapToStr(mapStatus), lastNodeId, lastMapId, convertShopToString(shops) };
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
        return id;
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

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public Map<Integer, Integer> getMapStatus() {
        return mapStatus;
    }

    public void setMapStatus(Map<Integer, Integer> mapStatus) {
        this.mapStatus = mapStatus;
    }

    public int getLastNodeId() {
        return lastNodeId;
    }

    public int getLastMapId() {
        return lastMapId;
    }

    public void setLastMapId(int lastMapId) {
        this.lastMapId = lastMapId;
    }

    public void setLastNodeId(int lastNodeId) {
        this.lastNodeId = lastNodeId;
    }

    public boolean checkMapOpen(int stageId) {
        return mapStatus.getOrDefault(stageId, EmergencyTrainingMapStatus.CLOSE.id()) >= EmergencyTrainingMapStatus.OPEN.id();
    }

    public void openMap(int stageId) {
        mapStatus.put(stageId, EmergencyTrainingMapStatus.OPEN.id());
    }

    public boolean checkMapInit(int stageId) {
        return mapStatus.getOrDefault(stageId, EmergencyTrainingMapStatus.CLOSE.id()) >= EmergencyTrainingMapStatus.INIT.id();
    }

    public void initMap(int stageId) {
        mapStatus.put(stageId, EmergencyTrainingMapStatus.INIT.id());
    }

    public Map<Integer, Map<Integer, List<TrailShopGoods>>> getShops() {
        return shops;
    }

    public void setShops(Map<Integer, Map<Integer, List<TrailShopGoods>>> shops) {
        this.shops = shops;
    }

    public void addShop(int stageId, int nodeId, List<TrailShopGoods> goods) {
        shops.computeIfAbsent(stageId, s -> new HashMap<>()).computeIfAbsent(nodeId, n -> new ArrayList<>()).addAll(goods);
    }

    public TrailShopGoods buyItem(int stageId, int nodeId, int gid, int level, int count) {
        Assertion.isTrue(shops.containsKey(stageId) && shops.get(stageId).containsKey(nodeId), RPCErrorType.ErrorDataError, "user %d shop error stage %d node %d", userId,
                stageId, nodeId);
        List<TrailShopGoods> goods = shops.get(stageId).get(nodeId);
        TrailShopGoods good = null;
        for (TrailShopGoods t : goods) {
            if (t.getReward().getId() == gid && t.getReward().getLevel() == level) {
                good = t;
                break;
            }
        }
        Assertion.notNull(good, RPCErrorType.ErrorDataError, "user %d shop error stage %d node %d gid %d level %d", userId, stageId, nodeId, gid, level);
        Assertion.isTrue(good.getReward().getCount() >= count, RPCErrorType.ErrorDataError, "user %d shop error stage %d node %d gid %d level %d left %d", userId, stageId, nodeId,
                gid, level, good.getReward().getCount());
        good.buyItem(count);
        boolean soldOut = true;
        for (TrailShopGoods t : goods) {
            if (t.getReward().getCount() > 0) {
                soldOut = false;
                break;
            }
        }
        if (soldOut) {
            shops.get(stageId).remove(nodeId);
            if (shops.get(stageId).isEmpty()) {
                shops.remove(stageId);
            }
        }
        return good;
    }

    public List<ViewEmergencyShop> getShopView(int stage) {
        List<ViewEmergencyShop> list = new ArrayList<>();
        for (Entry<Integer, Map<Integer, List<TrailShopGoods>>> entry : shops.entrySet()) {
            int stageId = entry.getKey();
            if (stage != stageId) {
                continue;
            }
            Map<Integer, List<TrailShopGoods>> nodes = entry.getValue();
            for (Entry<Integer, List<TrailShopGoods>> node : nodes.entrySet()) {
                int nodeId = node.getKey();
                List<TrailShopGoods> goods = node.getValue();
                ViewEmergencyShop shop = new ViewEmergencyShop();
                shop.stageId = stageId;
                shop.nodeId = nodeId;
                shop.goods = goods;
                list.add(shop);
            }
        }
        return list;
    }
}
