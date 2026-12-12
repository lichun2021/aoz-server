 package com.camelgames.doomsdayserver.bean.alliraid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "a_pve_ne")
public class AlliPveNpcTroopExtra extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 380398551987890686L;
    private long id;
    private int confId;
    private long pveWarId;
    private long nextMoveTime;
    private long lastMoveTime;
    private List<Integer> paths;
    transient private Object[] oldColumnValue;
    public static final String EntryTableName = "alli_pve_troop_extra";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        confId = rs.getInt("conf_id");
        pveWarId = rs.getLong("war_id");
        nextMoveTime = rs.getLong("next_move_time");
        lastMoveTime = rs.getLong("last_move_time");
        String str = rs.getString("paths");
        paths = new ArrayList<Integer>();
        if (StringUtils.isNotBlank(str)) {
            paths = GameUtility.convertStringArrayToIntegerList(str.split(","));
        }

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "conf_id", "war_id", "next_move_time", "last_move_time", "paths" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, confId, pveWarId, nextMoveTime, lastMoveTime, paths == null ? "" : StringUtils.join(paths, ",") };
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
        return new long[] { pveWarId };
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

    public long getNextMoveTime() {
        return nextMoveTime;
    }

    public void setNextMoveTime(long nextMoveTime) {
        this.nextMoveTime = nextMoveTime;
    }

    public long getLastMoveTime() {
        return lastMoveTime;
    }

    public void setLastMoveTime(long lastMoveTime) {
        this.lastMoveTime = lastMoveTime;
    }

    public int getNextNodeId(int nodeConfIndex) {
        int index = paths.indexOf(nodeConfIndex);
        if (index >= 0) {
            int nextIndex = index + 1;
            if (nextIndex >= paths.size()) {
                return -1;
            } else {
                return paths.get(nextIndex);
            }
        } else {
            return -1;
        }
    }

    public boolean hasPath() {
        return paths != null && paths.size() > 0;
    }

    public void setPaths(List<Integer> movePath) {
        this.paths = movePath;
    }

    public int getConfId() {
        return confId;
    }

    public long getPveWarId() {
        return pveWarId;
    }

    public void setPveWarId(long pveWarId) {
        this.pveWarId = pveWarId;
    }

    public List<Integer> getPaths() {
        return paths;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setConfId(int confId) {
        this.confId = confId;
    }

    public void addNextMoveDelay(long l) {
        nextMoveTime = Time.nowLong() + l;

    }

    public boolean nodeInPath(int currentNodeIndex) {
        if (paths != null) {
            return paths.contains(currentNodeIndex);
        } else {
            return false;
        }
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
