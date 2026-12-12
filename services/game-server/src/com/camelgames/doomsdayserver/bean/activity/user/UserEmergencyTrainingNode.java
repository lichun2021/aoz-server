package com.camelgames.doomsdayserver.bean.activity.user;

import com.alibaba.fastjson.JSON;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingEventType;
import com.camelgames.doomsdayserver.GameEnums.EmergencyTrainingNodeType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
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
import java.util.stream.Collectors;

@CacheAnnotation(prefix = "u_et_node")
public class UserEmergencyTrainingNode extends EntryObject implements SqlObject {
    private static final long serialVersionUID = - 7120254335691776996L;
    private long id;
    private long userId;
    private long activityId;
    private int mid; // 地图配置编号
    private int stageId; // 地图关卡编号
    private int nodeId; // 节点
    private EmergencyTrainingNodeType type;
    private List<Integer> eventType = new ArrayList<>();
    private boolean pass;
    private Map<Integer, Integer> oriSoldierMap = new HashMap<>();
    private Map<Integer, Integer> soldierMap = new HashMap<>();

    private Map<Integer, Integer> effects = new HashMap<>();
    private List<Integer> titanConfigGid = new ArrayList<>(); // titan等级技能组配置id
    private int warplaneConfigGid; // 战机等级技能组配置id
    private long icon;
    private int reduceItemCount;
    private int star;
    private int showPower;
    private List<Reward> useItem = new ArrayList<>();
    private boolean attackWin; // temporary
    private boolean challenged;

    transient Object[] oldColumnValue;

    public static final String EntryTableName = "user_et_node";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        userId = rs.getLong("user_id");
        activityId = rs.getLong("activity_id");
        mid = rs.getInt("mid");
        stageId = rs.getInt("stage_id");
        nodeId = rs.getInt("node_id");
        pass = rs.getBoolean("pass");
        type = IdEnum.get(EmergencyTrainingNodeType.class, rs.getInt("type"));
        eventType = GameUtility.convertStringToList(rs.getString("event_type"), Integer.TYPE);
        /**
         * monster node
         */
        oriSoldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("ori_soldier_map"));
        soldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("soldier_map"));
        effects = GameUtility.parseTypeCountStringToMap(rs.getString("effects"));
        titanConfigGid = GameUtility.convertStringToList(rs.getString("titan_config_gid"), Integer.class);
        warplaneConfigGid = rs.getInt("warplane_config_gid");
        icon = rs.getLong("sys_icon");
        reduceItemCount = rs.getInt("reduce_item_count");
        star = rs.getInt("star");
        useItem = RewardUtil.from(rs.getString("use_item"));
        challenged = rs.getBoolean("challenged");
        showPower = rs.getInt("show_power");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "activity_id", "mid", "stage_id", "node_id", "pass", "type", "event_type", "ori_soldier_map", "soldier_map",
                "effects", "titan_config_gid", "warplane_config_gid", "sys_icon", "reduce_item_count", "star", "use_item", "challenged", "show_power" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, activityId, mid, stageId, nodeId, pass, type.id(), GameUtility.convertListToString(eventType), GameUtility.parseTypeCountMapToString(oriSoldierMap),
                GameUtility.parseTypeCountMapToString(soldierMap), GameUtility.parseTypeCountMapToString(effects), GameUtility.convertListToString(titanConfigGid),
                warplaneConfigGid, icon, reduceItemCount, star, RewardUtil.to(useItem), challenged, showPower };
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

    public int getMid() {
        return mid;
    }

    public void setMid(int mid) {
        this.mid = mid;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public EmergencyTrainingNodeType getType() {
        return type;
    }

    public void setType(EmergencyTrainingNodeType type) {
        this.type = type;
    }

    public EmergencyTrainingEventType getEventType(int index) {
        return (eventType == null || eventType.isEmpty()) ? EmergencyTrainingEventType.UNKNOWN : IdEnum.get(EmergencyTrainingEventType.class, eventType.get(index));
    }
    public List<EmergencyTrainingEventType> getEventType() {
        return eventType.stream().map(typeId -> IdEnum.get(EmergencyTrainingEventType.class, typeId)).collect(Collectors.toList());
    }

    public void addEventType(EmergencyTrainingEventType eventType) {
        this.eventType.add(eventType.id());
    }

    public boolean isPass() {
        return pass;
    }

    public void setPass(boolean pass) {
        this.pass = pass;
    }

    public Map<Integer, Integer> getSoldierMap() {
        return soldierMap;
    }

    public void setSoldierMap(Map<Integer, Integer> soldierMap) {
        this.soldierMap.clear();
        this.addSoldiers(soldierMap);
    }

    public Map<Integer, Integer> getEffects() {
        return effects;
    }

    public void setEffects(Map<Integer, Integer> effects) {
        this.effects = effects;
    }

    public List<Integer> getTitanConfigGid() {
        return titanConfigGid;
    }

    public void setTitanConfigGid(List<Integer> titanConfigGid) {
        this.titanConfigGid = titanConfigGid;
    }

    public int getWarplaneConfigGid() {
        return warplaneConfigGid;
    }

    public void setWarplaneConfigGid(int warplaneConfigGid) {
        this.warplaneConfigGid = warplaneConfigGid;
    }

    public int getStageId() {
        return stageId;
    }

    public void setStageId(int stageId) {
        this.stageId = stageId;
    }

    public Map<Integer, Integer> getOriSoldierMap() {
        return oriSoldierMap;
    }

    public void setOriSoldierMap(Map<Integer, Integer> oriSoldierMap) {
        this.oriSoldierMap = oriSoldierMap;
    }

    public void clearSoldiers() {
        this.soldierMap.clear();
    }

    public void addSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if(GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())){
                continue;
            }
            if (GlobalType.isWarrior(ent.getKey())) {
                addSoldier(ent.getKey(), ent.getValue());
            } else {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d  solider:%d is not warrior", this.userId, ent.getKey());
            }
        }
    }

    private void addSoldier(int gid, int count) {
        if (count < 0) {
            throw RPCExceptions.unknow();
        }
        int newCount = count;
        if (soldierMap.containsKey(gid)) {
            newCount += soldierMap.get(gid);
        }
        if (newCount == 0) {
            soldierMap.remove(gid);
        } else {
            soldierMap.put(gid, newCount);
        }
    }

    private void removeSoldier(int gid, int count) {
        Integer oldCount = soldierMap.get(gid);
        if (oldCount == null || oldCount < count) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "user:%d stage:%d node:%d solider:%d need:%d  not enough, current solider:%s", this.userId, this.stageId,
                    this.nodeId, gid, count, JSON.toJSONString(this.soldierMap));
        }
        if (oldCount - count == 0)
            soldierMap.remove(gid);
        else {
            soldierMap.put(gid, oldCount - count);
        }
    }

    public void removeSoldiers(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if(GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())){
                continue;
            }
            removeSoldier(ent.getKey(), ent.getValue());
        }
    }

    public long getIcon() {
        return icon;
    }

    public void setIcon(long icon) {
        this.icon = icon;
    }

    public int getReduceItemCount() {
        return reduceItemCount;
    }

    public void setReduceItemCount(int reduceItemCount) {
        this.reduceItemCount = reduceItemCount;
    }

    public boolean isAttackWin() {
        return attackWin;
    }

    public void setAttackWin(boolean attackWin) {
        this.attackWin = attackWin;
    }

    public int getStar() {
        return star;
    }

    public void setStar(int star) {
        this.star = star;
    }

    public List<Reward> getUseItem() {
        return useItem;
    }

    public void setUseItem(Reward reward) {
        this.useItem.add(reward);
    }

    public boolean isChallenged() {
        return challenged;
    }

    public void setChallenged(boolean challenged) {
        this.challenged = challenged;
    }

    public int getShowPower() {
        return showPower;
    }

    public void setShowPower(int showPower) {
        this.showPower = showPower;
    }
}
