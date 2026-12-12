package com.camelgames.alliancebattleserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.alliancebattleserver.world.AllianceWarMapNode;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "ti")
public class TroopInfo extends EntryObject implements SqlObject {
    /**
     *
     */
    private static final long serialVersionUID = -1974645456762962887L;
    private long userId;
    private Map<Integer, Integer> soldierMap = new HashMap<Integer, Integer>();
    private int fighterNumber;
    private long fromNodeId;
    private long toNodeId;
    private long currentHomeNodeId;
    TroopStatus troopStatus = TroopStatus.stay;
    MarchType marchType = MarchType.defence;
    private boolean isWithdraw;
    private long warId;
    // troop是否有效
    private boolean isValid;

    long startMarchTime;
    long marchTime;
    long endMarchTime;
    private float startPosition;
    boolean isRetreat;

    transient private Object[] oldColumnValue;

    public static final String EntryTableName = "troop_info";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.soldierMap = getMapFromList(rs.getString("soldier"));
        this.fighterNumber = rs.getInt("fighter_number");
        this.fromNodeId = rs.getLong("from_node_id");
        this.toNodeId = rs.getLong("to_node_id");
        this.currentHomeNodeId = rs.getLong("last_stay_node_id");
        this.troopStatus = IdEnum.get(TroopStatus.class, rs.getInt("troop_status"));
        this.startMarchTime = rs.getLong("start_march_time");
        this.marchTime = rs.getLong("march_time");
        this.endMarchTime = rs.getLong("end_march_time");
        this.marchType = IdEnum.get(MarchType.class, rs.getInt("march_type"));
        this.warId = rs.getLong("war_id");
        this.startPosition = rs.getFloat("start_position");
        this.isValid = rs.getBoolean("is_valid");
        this.isWithdraw = rs.getBoolean("is_withdraw");
        this.isRetreat = rs.getBoolean("is_retreat");

    }

    private Map<Integer, Integer> getMapFromList(String string) {
        if (StringUtils.isBlank(string)) {
            return new HashMap<Integer, Integer>();
        } else {
            List<Integer> list = GameUtility.convertStringArrayToIntegerList(string.split(","));
            Map<Integer, Integer> map = new HashMap<Integer, Integer>();
            for (int index = 0; index < list.size(); index += 2) {
                map.put(list.get(index), list.get(index + 1));
            }
            return map;
        }
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "soldier", "fighter_number", "from_node_id", "to_node_id", "last_stay_node_id", "troop_status", "start_march_time", "march_time", "end_march_time", "march_type", "war_id",
                "start_position", "is_valid", "is_withdraw", "is_retreat" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, getSoldierStr(), fighterNumber, fromNodeId, toNodeId, currentHomeNodeId, troopStatus.id(), startMarchTime, marchTime, endMarchTime, marchType.id(), warId, startPosition,
                this.isValid, this.isWithdraw, this.isRetreat };
    }

    private String getSoldierStr() {
        List<Integer> list = new ArrayList<Integer>();
        for (Integer key : soldierMap.keySet()) {
            list.add(key);
            list.add(soldierMap.get(key));
        }
        return StringUtils.join(list, ",");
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
        return new String[] { "war_id" };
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
        return new long[] { warId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;

    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public TroopStatus getStatus() {
        return troopStatus;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getSoldier() {
        return Collections.unmodifiableMap(soldierMap);
    }

    public void setSoldier(Map<Integer, Integer> soldier) {
        this.soldierMap = soldier;
    }

    public long getFromNodeId() {
        return fromNodeId;
    }

    public int getFromConfNodeIndex() {
        return AllianceWarMapNode.toNodeIndex(fromNodeId);
    }

    public int getToConfNodeIndex() {
        return AllianceWarMapNode.toNodeIndex(toNodeId);

    }

    public void setFromNodeId(long fromNodeId) {
        this.fromNodeId = fromNodeId;
    }

    public long getToNodeId() {
        return toNodeId;
    }

    public void setToNodeId(long toNodeId) {
        this.toNodeId = toNodeId;
    }

    public TroopStatus getTroopStatus() {
        return troopStatus;
    }

    public void setTroopStatus(TroopStatus troopStatus) {
        this.troopStatus = troopStatus;
    }

    public long getStartMarchTime() {
        return startMarchTime;
    }

    public void setStartMarchTime(long startMarchTime) {
        this.startMarchTime = startMarchTime;
    }

    public long getMarchTime() {
        return marchTime;
    }

    public void setMarchTime(long marchTime2) {
        this.marchTime = marchTime2;
    }

    public long getEndMarchTime() {
        return endMarchTime;
    }

    public void setEndMarchTime(long endMarchTime) {
        this.endMarchTime = endMarchTime;
    }

    public MarchType getMarchType() {
        return marchType;
    }

    public long getCurrentHomeNode() {
        return currentHomeNodeId;
    }

    public void setCurrentHomeNode(long currentHomeId) {
        this.currentHomeNodeId = currentHomeId;
    }

    public Map<Integer, Integer> getSoldiers() {
        if (soldierMap != null) {
            return Collections.unmodifiableMap(soldierMap);
        }else {
            return new HashMap<Integer, Integer>();
        }
    }

    public void setMarchType(MarchType marchType) {
        this.marchType = marchType;

    }

    public void setStatus(TroopStatus status) {
        this.troopStatus = status;
    }

    public void setCurrentWarId(long currentWarId2) {
        this.warId = currentWarId2;

    }

    public long getWarId() {
        return warId;
    }

    public long getTimeLeft() {
        switch (troopStatus) {
        case marching:
            return (endMarchTime - Time.nowLong());
        default:
            return 0;
        }
    }

    public void addSodier(List<Integer> soldiers) {
        for (int index = 0; index < soldiers.size(); index += 2) {
            int gid = soldiers.get(index);
            int count = soldiers.get(index + 1);
            if (!soldierMap.containsKey(gid)) {
                soldierMap.put(gid, count);
            } else {
                soldierMap.put(gid, soldierMap.get(gid) + count);
            }

        }

    }

    public List<Integer> getSoldierList() {
        List<Integer> retList = new ArrayList<Integer>();
        for (Integer key : soldierMap.keySet()) {
            retList.add(key);
            retList.add(soldierMap.get(key));
        }
        return retList;
    }

    public List<Integer> createTroopFormation() {
        Map<Integer, Integer> formationData = new HashMap<Integer, Integer>();
        for (Entry<Integer, Integer> entry : soldierMap.entrySet()) {
            int modelType = WarriorConfManager.getInstance().getWarriorConf(entry.getKey()).getModelType();
            int count = entry.getValue();
            if (formationData.containsKey(modelType)) {
                count += formationData.get(modelType);
            }
            formationData.put(modelType, count);
        }
        List<Integer> ret = new ArrayList<Integer>();
        for (Integer modelType : WarriorConfManager.formationCol.keySet()) {
            if (formationData.containsKey(modelType)) {
                int rowCount = formationData.get(modelType);
                for (int i = 0; i < rowCount; i++) {
                    ret.add(modelType);
                    ret.add(WarriorConfManager.formationCol.get(modelType));
                }
            }
        }
        return ret;
    }

    public void setSoldiers(Map<Integer, Integer> newSoldier) {
        this.soldierMap = new HashMap<Integer, Integer>();
        if (newSoldier != null) {
            for (Entry<Integer, Integer> entry : newSoldier.entrySet()) {
                if(entry.getValue() > 0){
                    this.soldierMap.put(entry.getKey(), entry.getValue());
                }
            }
        }
    }

    public double getStartPostion() {
        return startPosition;
    }

    public void setStartPosition(float startPosition) {
        this.startPosition = startPosition;
    }

    public float getCurrentPosition() {
        if (this.troopStatus == TroopStatus.marching) {
            if (this.getStartMarchTime() == 0) {
                return startPosition;
            } else {
                return startPosition + (1 - startPosition) * Math.min(1, Math.max(0, ((float) (Time.nowLong() - this.startMarchTime)) / (this.endMarchTime - this.startMarchTime)));
            }
        } else {
            return 1;
        }
    }

    public int getTotalTime() {
        return (int) ((getEndMarchTime() - getStartMarchTime()) / 1000);
    }

    public boolean isValid() {
        return isValid;
    }

    public void setValid(boolean isValid) {
        this.isValid = isValid;
    }

    public Boolean isWithdraw() {
        return isWithdraw;
    }

    public void setWithdraw(boolean isWithdraw) {
        this.isWithdraw = isWithdraw;
    }

    public boolean isRetreat() {
        return isRetreat;
    }

    public void setRetreat(boolean isRetreat) {
        this.isRetreat = isRetreat;
    }

    @Override
    public OwnerType getOwnerType() {
        // TODO Auto-generated method stub
        return null;
    }

    public Integer getFighterNumber() {
        return fighterNumber;
    }

    public void setFighterNumber(Integer fighterNumber) {
        if (fighterNumber != null) {
            this.fighterNumber = fighterNumber;
        }
    }
}
