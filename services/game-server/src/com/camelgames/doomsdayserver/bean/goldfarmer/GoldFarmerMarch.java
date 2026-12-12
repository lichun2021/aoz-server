package com.camelgames.doomsdayserver.bean.goldfarmer;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "GoldFarmerMarch_")
public class GoldFarmerMarch extends GoldFarmer {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "gold_farmer_march";

    private long fromNode;
    private long toNode;
    private long destNode;
    private int marchType;
    private int marchTime;
    private long troopId;
    private Map<Integer, Integer> soldiers = Maps.newHashMap();
    private int soldierCount;
    private boolean createTroop;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.fromNode = rs.getLong("from_node");
        this.toNode = rs.getLong("to_node");
        this.destNode = rs.getLong("dest_node");
        this.marchType = rs.getInt("march_type");
        this.marchTime = rs.getInt("march_time");
        this.troopId = rs.getLong("troop_id");
        this.soldiers = GameUtility.parseTypeCountStringToMap(rs.getString("soldiers"));
        this.soldierCount = rs.getInt("soldier_count");
        this.createTroop = rs.getBoolean("create_troop");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "from_node", "to_node", "dest_node", "march_type", "march_time", "troop_id", "soldiers", "soldier_count", "create_troop" };
    }
    
    private String parseTypeCountMapToString(Map<Integer, Integer> data) {
        int count = data.size();
        StringBuilder sb = new StringBuilder();
        for (Integer type : data.keySet()) {
            if (sb.length() + String.valueOf(type).length() + String.valueOf(data.get(type)).length() + 1 >= 1000) {
                break;
            }
            sb.append(type).append(",").append(data.get(type));
            if (sb.length() >= 999) {
                break;
            }
            count--;
            if (count > 0) {
                sb.append(",");
            }
        }
        return sb.toString();
    }
    
    

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { fromNode, toNode, destNode, marchType, marchTime, troopId, parseTypeCountMapToString(soldiers), soldierCount, this.createTroop };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getFromNode() {
        return fromNode;
    }

    public void setFromNode(long fromNode) {
        this.fromNode = fromNode;
    }

    public long getToNode() {
        return toNode;
    }

    public void setToNode(long toNode) {
        this.toNode = toNode;
    }

    public int getMarchType() {
        return marchType;
    }

    public void setMarchType(int marchType) {
        this.marchType = marchType;
    }

    public int getMarchTime() {
        return marchTime;
    }

    public void setMarchTime(int marchTime) {
        this.marchTime = marchTime;
    }

    public long getTroopId() {
        return troopId;
    }

    public void setTroopId(long troopId) {
        this.troopId = troopId;
    }

    public Map<Integer, Integer> getSoldiers() {
        return soldiers;
    }

    public void setSoldiers(Map<Integer, Integer> soldiers) {
        this.soldiers = soldiers;
    }

    public int getSoldierCount() {
        return soldierCount;
    }

    public void setSoldierCount(int soldierCount) {
        this.soldierCount = soldierCount;
    }

    public long getDestNode() {
        return destNode;
    }

    public void setDestNode(long destNode) {
        this.destNode = destNode;
    }

    public boolean isCreateTroop() {
        return createTroop;
    }

    public void setCreateTroop(boolean createTroop) {
        this.createTroop = createTroop;
    }

}