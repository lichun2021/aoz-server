package com.camelgames.doomsdayserver.bean.alliraid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "a_r_i")
public class AllianceRaid extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -6884505732644060528L;

    public static String EntryTableName = "alliance_raid";

    public static final long NO_RAID = 0L;

    private long id;
    private long allianceId;
    private int groupId;
    private long startTime;
    private long finishTime;
    private long endTime;
    private AllianceRaidStatus status = AllianceRaidStatus.waiting;
    private boolean win;
    private int nodeId;
    private boolean settle;
    private List<Integer> passedMapId;
    private int currentMapoffset;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        this.groupId = rs.getInt("group_id");
        this.startTime = rs.getLong("start_time");
        this.finishTime = rs.getLong("finish_time");
        this.status = IdEnum.get(AllianceRaidStatus.class, rs.getInt("status"));
        this.win = rs.getBoolean("win");
        this.nodeId = rs.getInt("node_id");
        this.settle = rs.getBoolean("settle");
        this.endTime = rs.getLong("end_time");
        this.currentMapoffset = rs.getInt("current_map");
        String str = rs.getString("passed_map_id");
        if (StringUtils.isNotBlank(str)) {
            passedMapId = GameUtility.convertStringArrayToIntegerList(str.split(","));
        } else {
            passedMapId = new ArrayList<Integer>();
        }
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "group_id", "start_time", "finish_time", "status", "win", "node_id", "settle", "end_time", "passed_map_id", "current_map" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.groupId, this.startTime, this.finishTime, this.status.id(), this.win, this.nodeId, this.settle, this.endTime,
                StringUtils.join(passedMapId, ","), currentMapoffset };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "alliance_id" };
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
        return new long[] { this.allianceId };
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
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getStartTime() {
        return startTime;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public AllianceRaidStatus getStatus() {
        return status;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public void setCurrentMapOffset(int mapoffset) {
        this.currentMapoffset = mapoffset;
        if (mapoffset > 0) {
            addPassedMapId(mapoffset - 1);
        }
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public void setStatus(AllianceRaidStatus status) {
        this.status = status;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public boolean isWin() {
        return win;
    }

    public boolean isSettle() {
        return settle;
    }

    public void setWin(boolean win) {
        this.win = win;
    }

    public void setSettle(boolean settle) {
        this.settle = settle;
    }

    public long getEndTime() {
        return endTime;
    }

    public void setEndTime(long endTime) {
        this.endTime = endTime;
    }

    public void addPassedMapId(int confId2) {
        if (passedMapId == null) {
            passedMapId = new ArrayList<Integer>();
        }
        if (!passedMapId.contains(confId2)) {
            passedMapId.add(confId2);
        }
    }

    public int getGroupId() {
        return groupId;
    }

    public int getCurrentMapindex() {
        return groupId * 4096 + (currentMapoffset + 1);
    }

    public int getMapOffset() {
        return currentMapoffset;
    }

    public int getUseTime() {
        return (int) ((endTime - startTime) / 1000);
    }

    public int getPassedMapCount() {
        return this.passedMapId.size();
    }

    public int getTeamScore() {
        if (passedMapId == null) {
            return 0;
        } else {
            if (passedMapId.size() > 0) {
                return passedMapId.get(passedMapId.size() - 1) + 1;
            } else {
                return 0;
            }
        }
    }

    public boolean isComplete() {
        return status == AllianceRaidStatus.finish || status == AllianceRaidStatus.exception;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
