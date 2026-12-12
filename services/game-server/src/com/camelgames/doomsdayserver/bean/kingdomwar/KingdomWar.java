package com.camelgames.doomsdayserver.bean.kingdomwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;

@CacheAnnotation(prefix = "k_w")
public class KingdomWar extends EntryObject implements SqlObject, Cloneable {
    private static final long serialVersionUID = -4389413619927631006L;

    public static final String EntryTableName = "kingdom_war";

    long id;
    int startCrownFightTime;
    int startCrownMarchTime;
    int startCrownGuardTime;
    int finishWarTime;

    KingdomWarStatus status;
    long crownAllianceId;
    long winAllianceId;
    long crownMarchTroopId;
    long lastKingdomInfoId;
    Map<Long, Integer> scores = new HashMap<Long, Integer>();
    transient Object[] oldValues;
    private long crossWarId;
    // 在占塔结束后发积分奖励邮件(只发一次)
    private boolean sendReward;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        startCrownFightTime = rs.getInt("kingdom_node_time");
        startCrownMarchTime = rs.getInt("crown_march_time");
        startCrownGuardTime = rs.getInt("crown_fight_time");
        status = IdEnum.get(KingdomWarStatus.class, rs.getInt("status"));
        crownAllianceId = rs.getLong("crown_alliance_id");
        winAllianceId = rs.getLong("win_alliance_id");
        crownMarchTroopId = rs.getLong("crown_march_troop_id");
        finishWarTime = rs.getInt("finish_war_time");
        lastKingdomInfoId = rs.getLong("last_kingdom_info");
        scores = new HashMap<Long, Integer>();
        String scoreStr = rs.getString("scores");
        if (!StringUtils.isEmpty(scoreStr)) {
            String[] str = scoreStr.split(",");
            for (int i = 0; i < str.length / 2; i++) {
                long allianceId = Long.parseLong(str[i * 2]);
                int score = Integer.parseInt(str[i * 2 + 1]);
                scores.put(allianceId, score);
            }
        }
        this.crossWarId = rs.getLong("cross_war_id");
        this.sendReward = rs.getBoolean("send_reward");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "kingdom_node_time", "crown_march_time", "crown_fight_time", "status", "crown_alliance_id", "win_alliance_id", "crown_march_troop_id", "scores", "finish_war_time",
                "last_kingdom_info", "cross_war_id", "send_reward" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        List<Object> objs = new ArrayList<Object>();
        for (Entry<Long, Integer> entry : scores.entrySet()) {
            objs.add(entry.getKey());
            objs.add(entry.getValue());
        }

        return new Object[] { id, startCrownFightTime, startCrownMarchTime, startCrownGuardTime, status.id(), crownAllianceId, winAllianceId, crownMarchTroopId, StringUtils.join(objs.toArray(
                new Object[0]), ","), finishWarTime, lastKingdomInfoId, this.crossWarId, sendReward };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        oldValues = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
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
        return new long[] { id };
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

    public KingdomWarStatus getStatus() {
        return status;
    }

    public void setStatus(KingdomWarStatus status) {
        this.status = status;
    }

    public long getCrownAllianceId() {
        return crownAllianceId;
    }

    public void setCrownAllianceId(long crownAllianceId) {
        this.crownAllianceId = crownAllianceId;
    }

    public long getWinAllianceId() {
        return winAllianceId;
    }

    public void setWinAllianceId(long winAllianceId) {
        this.winAllianceId = winAllianceId;
    }

    public int getStartCrownFightTime() {
        return startCrownFightTime;
    }

    public void setStartCrownFightTime(int startCrownFightTime) {
        this.startCrownFightTime = startCrownFightTime;
    }

    public int getStartCrownMarchTime() {
        return startCrownMarchTime;
    }

    public void setStartCrownMarchTime(int startCrownMarchTime) {
        this.startCrownMarchTime = startCrownMarchTime;
    }

    public int getStartCrownGuardTime() {
        return startCrownGuardTime;
    }

    public void setStartCrownGuardTime(int startCrownFightTime) {
        this.startCrownGuardTime = startCrownFightTime;
    }

    public int getFinishWarTime() {
        return finishWarTime;
    }

    public void setFinishWarTime(int finishWarTime) {
        this.finishWarTime = finishWarTime;
    }

    public long getCrownMarchTroopId() {
        return crownMarchTroopId;
    }

    public void setCrownMarchTroopId(long crownMarchTroopId) {
        this.crownMarchTroopId = crownMarchTroopId;
    }

    @Override
    public KingdomWar clone() {
        try {
            return (KingdomWar) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }

    public int getAllianceScore(long allianceId) {
        if (scores.containsKey(allianceId)) {
            return scores.get(allianceId);
        } else {
            return 0;
        }
    }

    public Map getScores() {
        return Collections.unmodifiableMap(scores);
    }

    public void addAllianceScore(long allianceId, int score) {
        scores.put(allianceId, getAllianceScore(allianceId) + score);
    }

    public List<Long> getScoreSortedAllianceIds() {
        List<Long> allianceIds = new ArrayList<Long>(scores.keySet());
        Collections.sort(allianceIds, new Comparator<Long>() {
            @Override
            public int compare(Long o1, Long o2) {
                return Integer.compare(scores.get(o2), scores.get(o1));
            }
        });
        return allianceIds;
    }

    public void clearScore() {
        scores = new HashMap<Long, Integer>();
    }

    public long getLastKingdomInfoId() {
        return lastKingdomInfoId;
    }

    public void setLastKingdomInfoId(long lastKingdomInfoId) {
        this.lastKingdomInfoId = lastKingdomInfoId;
    }

    public int getAllianceScoreRank(long allianceId) {
        int index = getScoreSortedAllianceIds().indexOf(allianceId);
        return index;
    }

    public void dismissAlliance(long allianceId) {
        scores.remove(allianceId);
    }

    @Override
    public String toString() {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("id", id);
        data.put("startCrownFightTime", startCrownFightTime);
        data.put("startCrownMarchTime", startCrownMarchTime);
        data.put("startCrownGuardTime", startCrownGuardTime);
        data.put("finishWarTime", finishWarTime);
        data.put("status", status.toString());
        data.put("crownAllianceId", crownAllianceId);
        data.put("winAllianceId", winAllianceId);
        data.put("crownMarchTroopId", crownMarchTroopId);
        data.put("lastKingdomInfoId", lastKingdomInfoId);
        data.put("scores", scores);
        data.put("cross_war_id", this.crossWarId);
        data.put("send_reward", sendReward);
        return JsonUtils.toString(data);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getCrossWarId() {
        return crossWarId;
    }

    public void setCrossWarId(long crossWarId) {
        this.crossWarId = crossWarId;
    }

    public boolean isSendReward() {
        return sendReward;
    }

    public void setSendReward(boolean sendReward) {
        this.sendReward = sendReward;
    }

}