package com.camelgames.doomsdayserver.bean.vicecitywar;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.ViceCityWarStatus;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "v_c_w")
public class ViceCityWar extends EntryObject implements SqlObject, Cloneable {
    private static final long serialVersionUID = -1;

    public static final String EntryTableName = "vice_city_war";

    long id;
    int startFightTime;
    int finishWarTime;

    ViceCityWarStatus status;
    Map<Long, Long> cityWinnerMap = new HashMap<Long, Long>();
//    Map<Long, Integer> scores = new HashMap<Long, Integer>();
    transient Object[] oldValues;
    Map<Long, Map<Long, Integer>> scoresMap = new HashMap<Long, Map<Long,Integer>>();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        status = IdEnum.get(ViceCityWarStatus.class, rs.getInt("status"));
        startFightTime = rs.getInt("start_war_time");
        finishWarTime = rs.getInt("finish_war_time");
        scoresMap = new HashMap<Long, Map<Long,Integer>>();
        String scoreStr = rs.getString("scores");
        //noidId:allianceId,score;
        if (!StringUtils.isEmpty(scoreStr)) {
            String[] cityScoreStrs = scoreStr.split(";");
            for(int i=0; i < cityScoreStrs.length; i++){
                String[] sArray = cityScoreStrs[i].split(":");
                long nodeId = Integer.parseInt(sArray[0]);
                Map<Long, Integer> scores = new HashMap<Long, Integer>();
                String[] str = sArray[1].split(",");
                for (int j = 0; j < str.length / 2; j++) {
                    long allianceId = Long.parseLong(str[j * 2]);
                    int score = Integer.parseInt(str[j * 2 + 1]);
                    scores.put(allianceId, score);
                }
                scoresMap.put(nodeId, scores);
            }
        }
        
        cityWinnerMap = new HashMap<Long, Long>();
        String cityWinnersStr = rs.getString("city_winners");
        if (!StringUtils.isEmpty(cityWinnersStr)) {
            String[] str = cityWinnersStr.split(",");
            for (int i = 0; i < str.length / 2; i++) {
                long nodeId = Long.parseLong(str[i * 2]);
                long allianceId = Integer.parseInt(str[i * 2 + 1]);
                cityWinnerMap.put(nodeId, allianceId);
            }
        }
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "status", "start_war_time", "finish_war_time", "city_winners","scores"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        List<Object> objs = new ArrayList<Object>();
        String scoreString = getScoresString();
        for (Entry<Long, Long> entry : cityWinnerMap.entrySet()) {
            objs.add(entry.getKey());
            objs.add(entry.getValue());
        }

        return new Object[] { id, status.id(), startFightTime, finishWarTime,StringUtils.join(objs.toArray(new Object[0]), ","),  scoreString};
    }

    private String getScoresString() {
        StringBuilder sb = new StringBuilder();
        
        for (Entry<Long,Map<Long, Integer>> entry : scoresMap.entrySet()){
            Long nodeId = entry.getKey();
            sb.append(nodeId).append(":");
            Map<Long, Integer> allianceScores = entry.getValue();
            for (Entry<Long, Integer> alliEntry : allianceScores.entrySet()) {
                sb.append(alliEntry.getKey()).append(",");
                sb.append(alliEntry.getValue());
                sb.append(",");
            }
            sb.append(";");
        }
        return sb.toString();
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

    public ViceCityWarStatus getStatus() {
        return status;
    }

    public void setStatus(ViceCityWarStatus status) {
        this.status = status;
    }

    public int getStartFightTime() {
        return startFightTime;
    }

    public void setStartFightTime(int startFightTime) {
        this.startFightTime = startFightTime;
    }

    public int getFinishWarTime() {
        return finishWarTime;
    }

    public void setFinishWarTime(int finishWarTime) {
        this.finishWarTime = finishWarTime;
    }

    @Override
    public ViceCityWar clone() {
        try {
            return (ViceCityWar) super.clone();
        } catch (CloneNotSupportedException e) {
            throw new RuntimeException(e);
        }
    }
    
//    public int getAllianceScore(long allianceId) {
//        if (scores.containsKey(allianceId)) {
//            return scores.get(allianceId);
//        } else {
//            return 0;
//        }
//    }

//    public Map getScores() {
//        return Collections.unmodifiableMap(scores);
//    }

    public void addAllianceCityScore(long allianceId, int score, long nodeId) {
        Map<Long, Integer> allianceScores = scoresMap.get(nodeId);
        if(allianceScores == null){
            allianceScores = new HashMap<Long, Integer>();
        }
        allianceScores.put(allianceId, getAllianceCityScore(nodeId,allianceId) + score);
        scoresMap.put(nodeId, allianceScores);
        
    }
    
    public int getAllianceCityScore(long nodeId ,long allianceId) {
        Map<Long, Integer> allianceScores = scoresMap.get(nodeId);
        if(allianceScores == null){
            allianceScores = new HashMap<Long, Integer>();
        }
        
        if (allianceScores.containsKey(allianceId)) {
            return allianceScores.get(allianceId);
        } else {
            return 0;
        }
    }
    
    public List<Long> getCityScoreSortedAlliancedIds(long cityNodeId){
        final Map<Long, Integer> allianceScoresMap = scoresMap.get(cityNodeId);
        if(allianceScoresMap == null){
            return new ArrayList<Long>();
        }
        List<Long> allianceIds = new ArrayList<Long>(allianceScoresMap.keySet());
        Collections.sort(allianceIds, new Comparator<Long>() {
            @Override
            public int compare(Long o1, Long o2) {
                return Integer.compare(allianceScoresMap.get(o2), allianceScoresMap.get(o1));
            }
        });
        return allianceIds;
    }

    public void clearScore() {
        scoresMap = new HashMap<Long, Map<Long,Integer>>();
    }
    
    public void clearCityWinners(){
        cityWinnerMap = new HashMap<Long, Long>();
    }

    public int getAllianceScoreRank(long nodeId , long allianceId) {
        int index = getCityScoreSortedAlliancedIds(nodeId).indexOf(allianceId);
        return index;
    }

    public void dismissAlliance(long allianceId) {
        List<Long> removeIds = new ArrayList<>();
        for (Entry<Long, Map<Long, Integer>> entry : scoresMap.entrySet()) {
            Map<Long, Integer> scores = entry.getValue();
            if (scores.containsKey(allianceId)) {
                scores.remove(allianceId);
            }
            if (scores.size() == 0) {
                removeIds.add(entry.getKey());
            }
        }
        if (removeIds.size() > 0) {
            for (long id : removeIds) {
                scoresMap.remove(id);
            }
        }
    }
    
    public Map<Long, Map<Long, Integer>> getScoresMap() {
        return Collections.unmodifiableMap(scoresMap);
    }

    @Override
    public String toString() {
        Map<String, Object> data = new HashMap<String, Object>();
        data.put("id", id);
        data.put("startFightTime", startFightTime);
        data.put("finishWarTime", finishWarTime);
        data.put("status", status.toString());
        data.put("scores", scoresMap);
        return JsonUtils.toString(data);
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
    
//    public void setCityWinner(long nodeId) {
//        List<Long> sortedAllianceList = getCityScoreSortedAlliancedIds(nodeId);
//        if(sortedAllianceList.size() > 0){
//            cityWinnerMap.put(nodeId, sortedAllianceList.get(0));
//        }
//    }
    
    public void setCityWinner(long nodeId,long allianceId) {
        cityWinnerMap.put(nodeId, allianceId);
    }
    
    public int getCityMaxScore(long nodeId){
        List<Long> sortedAllianceList = getCityScoreSortedAlliancedIds(nodeId);
        if(sortedAllianceList.size() > 0){
            Map<Long, Integer> allianceScores = scoresMap.get(nodeId);
            return allianceScores.get(sortedAllianceList.get(0));
        }
        return 0;
    }
    
    public Map<Long, Long> getCityWinnerMap(){
        return cityWinnerMap;
    }
}