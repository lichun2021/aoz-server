package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "tk_inspire_")
public class ThreeKingdomInspire extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_inspire";

    private long id;
    private long actId;
    private long allianceId;
    private List<Integer> buffInProgress;
    private List<Integer> buffActive;
    private Map<Long, List<Integer>> debuffInProgress;
    private List<Integer> debuffActive;
    private int lastInspireTime;
    private int inspireCount;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.actId = rs.getLong("act_id");
        this.allianceId = rs.getLong("alli_id");
        this.buffInProgress = GameUtility.convertStringToList(rs.getString("buff_in_progress"), Integer.class);
        this.buffActive = GameUtility.convertStringToList(rs.getString("buff_active"), Integer.class);
        this.debuffInProgress = convertDebuffStringToMap(rs.getString("debuff_in_progress"));
        this.debuffActive = GameUtility.convertStringToList(rs.getString("debuff_active"), Integer.class);
        this.lastInspireTime = rs.getInt("last_inspire_time");
        this.inspireCount = rs.getInt("inspire_count");
    }

    private Map<Long, List<Integer>> convertDebuffStringToMap(String debuffStr) {
        Map<Long, List<Integer>> ret = Maps.newHashMap();
        if (StringUtils.isBlank(debuffStr)) {
            return ret;
        }
        String[] strArr = debuffStr.split(";");
        for (String str : strArr) {
            String[] allStr = str.split(",");
            long alliId = Long.valueOf(allStr[0]);
            List<Integer> lvs = Lists.newArrayList();
            for (int i = 1; i < allStr.length; i++) {
                lvs.add(Integer.valueOf(allStr[i]));
            }
            ret.put(alliId, lvs);
        }
        return ret;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "act_id", "alli_id", "buff_in_progress", "buff_active", "debuff_in_progress",
                "debuff_active", "last_inspire_time", "inspire_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, actId, allianceId, GameUtility.convertListToString(buffInProgress),
                GameUtility.convertListToString(buffActive), convertDebuffToString(debuffInProgress),
                GameUtility.convertListToString(debuffActive), lastInspireTime, inspireCount };
    }

    private String convertDebuffToString(Map<Long, List<Integer>> debuff) {
        if (debuff == null || debuff.size() == 0) {
            return "";
        }
        List<String> s = Lists.newArrayList();
        for (long alliId : debuff.keySet()) {
            List<Integer> lvs = debuff.get(alliId);
            String str = StringUtils.join(lvs, ",");
            str = String.valueOf(alliId) + "," + str;
            s.add(str);
        }
        return StringUtils.join(s, ";");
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
        return new String[] { "act_id" };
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
        return new long[] { this.actId };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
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

    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public List<Integer> getBuffInProgress() {
        return buffInProgress;
    }

    public void setBuffInProgress(List<Integer> buffInProgress) {
        this.buffInProgress = buffInProgress;
    }

    public List<Integer> getBuffActive() {
        return buffActive;
    }

    public void setBuffActive(List<Integer> buffActive) {
        this.buffActive = buffActive;
    }

    public Map<Long, List<Integer>> getDebuffInProgress() {
        return debuffInProgress;
    }

    public void setDebuffInProgress(Map<Long, List<Integer>> debuffInProgress) {
        this.debuffInProgress = debuffInProgress;
    }

    public List<Integer> getDebuffActive() {
        return debuffActive;
    }

    public void setDebuffActive(List<Integer> debuffActive) {
        this.debuffActive = debuffActive;
    }

    public int getLastInspireTime() {
        return lastInspireTime;
    }

    public void setLastInspireTime(int lastInspireTime) {
        this.lastInspireTime = lastInspireTime;
    }

    public int getInspireCount() {
        return inspireCount;
    }

    public void setInspireCount(int inspireCount) {
        this.inspireCount = inspireCount;
    }

    public int getBuffInProgressLevel() {
        return buffInProgress.stream().mapToInt(s -> s).sum();
    }
    
    public int getBuffActiveLevel() {
        return buffActive.stream().mapToInt(s -> s).sum();
    }
    
    public int getDebuffInProgressLevel() {
        int level = 0;
        for (long alliId : debuffInProgress.keySet()) {
            List<Integer> lvs = debuffInProgress.get(alliId);
            level += lvs.stream().mapToInt(s -> s).sum();
        }
        return level;
    }

    public int getDebuffInProgressLevel(long aid, int idx) {
        if (aid != this.allianceId) {
            if (!debuffInProgress.containsKey(aid)) {
                return 0;
            }
            List<Integer> lvs = debuffInProgress.get(aid);
            if (idx >= lvs.size()) {
                return 0;
            }
            return lvs.get(idx);
        } else {
            int level = 0;
            for (List<Integer> lvs : debuffInProgress.values()) {
                if (idx < lvs.size()) {
                    level += lvs.get(idx);
                }
            }
            return level;
        }
    }


    public List<Integer> getTotalDebuffProgress() {
        List<Integer> lvs = Lists.newArrayList();
        for (long alliId : debuffInProgress.keySet()) {
            List<Integer> l = debuffInProgress.get(alliId);
            for (int i = 0; i < l.size(); i++) {
                if (i >= lvs.size()) {
                    lvs.add(l.get(i));
                } else {
                    lvs.set(i, lvs.get(i) + l.get(i));
                }
            }
        }
        return lvs;
    }
    
    public int getDebuffActiveLevel() {
        return debuffActive.stream().mapToInt(s -> s).sum();
    }
    
}
