package com.camelgames.doomsdayserver.bean.alliraid;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import jdk.nashorn.internal.objects.Global;
import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "a_r_army")
public class AllianceRaidArmy extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1253877511929400020L;

    public static String EntryTableName = "alliance_raid_army";

    // 总军队=驻防+伤兵+出征
    private long userId;

    private long allianceId;

    private long warId;

    // 驻防
    private Map<Integer, Integer> garrisonSoldier = new HashMap<Integer, Integer>();
    // 未治疗的伤兵
    private Map<Integer, Integer> woundedSoldier = new HashMap<Integer, Integer>();

    // 正在治疗的伤兵
    private Map<Integer, Integer> treatmentSoldier = Maps.newHashMap(); // 治疗的伤兵

    private Map<Integer, Integer> battleTechs = new HashMap<Integer, Integer>();

    private long finishTime; // 治疗结束时间

    private List<Integer> titanBattleInfo = new ArrayList<>();
    private List<Integer> fighterTech = new ArrayList<>();
    private List<Integer> fighterBattleInfo = new ArrayList<>();
    
    transient private Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.warId = rs.getLong("war_id");
        this.garrisonSoldier = GameUtility.parseTypeCountStringToMap(rs.getString("garrison_soldier"));
        this.woundedSoldier = GameUtility.parseTypeCountStringToMap(rs.getString("wounded_soldier"));
        this.treatmentSoldier = GameUtility.parseTypeCountStringToMap(rs.getString("treatment_soldier"));
        this.battleTechs = GameUtility.parseTypeCountStringToMap(rs.getString("battle_techs"));
        this.finishTime = rs.getLong("finish_time");
        titanBattleInfo = parseBattleInfo(rs.getString("titan_battle_info"));
        fighterTech = parseBattleInfo(rs.getString("fighter_tech"));
        fighterBattleInfo = parseBattleInfo(rs.getString("fighter_battle_info"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "alliance_id", "war_id", "garrison_soldier", "wounded_soldier", "treatment_soldier", "battle_techs", "finish_time" , "titan_battle_info", "fighter_tech", "fighter_battle_info"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.allianceId, this.warId, GameUtility.parseTypeCountMapToString(this.garrisonSoldier), GameUtility.parseTypeCountMapToString(this.woundedSoldier),
                GameUtility.parseTypeCountMapToString(this.treatmentSoldier), GameUtility.parseTypeCountMapToString(battleTechs), this.finishTime,titanBattleInfoToString(),fighterTechToString(), fighterBattleInfoToString() };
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
        return new long[] { this.warId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getUserId() {
        return userId;
    }

    public Map<Integer, Integer> getGarrisonSoldier() {
        return Maps.newHashMap(garrisonSoldier);
    }

    public Map<Integer, Integer> getWoundedSoldier() {
        return Maps.newHashMap(woundedSoldier);
    }

    public Map<Integer, Integer> getTreatmentSoldier() {
        return Maps.newHashMap(treatmentSoldier);
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setGarrisonSoldier(Map<Integer, Integer> garrisonSoldier) {
        Map<Integer, Integer> newMap = new HashMap<Integer, Integer>();
        for (Integer k : garrisonSoldier.keySet()) {
            if (GlobalType.isTitan(k) || GlobalType.isFighter(k)) {
                continue;
            }
            newMap.put(k, garrisonSoldier.get(k));
        }
        this.garrisonSoldier = Maps.newHashMap(newMap);
    }

    public void setWoundedSoldier(Map<Integer, Integer> woundedSoldier) {
        Map<Integer, Integer> newMap = new HashMap<Integer, Integer>();
        for (Integer k : woundedSoldier.keySet()) {
            if (GlobalType.isTitan(k) || GlobalType.isFighter(k)) {
                continue;
            }
            newMap.put(k, woundedSoldier.get(k));
        }

        this.woundedSoldier = Maps.newHashMap(newMap);
    }

    public void setTreatmentSoldier(Map<Integer, Integer> treatmentSoldier) {
        Map<Integer, Integer> newMap = new HashMap<Integer, Integer>();
        for (Integer k : treatmentSoldier.keySet()) {
            if (GlobalType.isTitan(k) || GlobalType.isFighter(k)) {
                continue;
            }
            newMap.put(k, treatmentSoldier.get(k));
        }

        this.treatmentSoldier = Maps.newHashMap(newMap);
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public Map<Integer, Integer> getBattleTechs() {
        return Maps.newHashMap(battleTechs);
    }

    public void setBattleTechs(Map<Integer, Integer> battleTechs) {
        this.battleTechs = Maps.newHashMap(battleTechs);
    }

    public long getAllianceId() {
        return allianceId;
    }

    public long getWarId() {
        return warId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void reset() {
        warId = AllianceRaid.NO_RAID;
        allianceId = AllianceInfo.NO_ALLIANCE;
        garrisonSoldier.clear();
        woundedSoldier.clear();
        treatmentSoldier.clear();
        battleTechs.clear();
        finishTime = 0;
    }

    public void clear() {
        treatmentSoldier.clear();
        finishTime = 0;
    }

    public boolean enoughWoundedSolider(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (woundedSoldier.containsKey(ent.getKey()) && woundedSoldier.get(ent.getKey()) >= ent.getValue()) {
                ;
            } else {
                return false;
            }
        }
        return true;
    }

    public boolean isIdle() {
        return this.treatmentSoldier.size() == 0;
    }

    public void speedUp(long speedTime) {
        this.finishTime = Math.max(this.finishTime - speedTime, 0);
    }

    public int getTimeLeft() {
        return (int) (Math.max(this.finishTime - Time.nowLong(), 0) / 1000);
    }

    public void removeWounded(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            int gid = ent.getKey();
            int newCount = ent.getValue();
            if (this.woundedSoldier.containsKey(gid)) {
                newCount = this.woundedSoldier.get(gid) - newCount;
            }
            if (newCount > 0) {
                this.woundedSoldier.put(gid, newCount);
            } else {
                this.woundedSoldier.remove(gid);
            }
        }
    }

    public void addGarrisonSoldier(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            if (GlobalType.isTitan(ent.getKey()) || GlobalType.isFighter(ent.getKey())) {
                continue;
            }

            int newCount = ent.getValue();
            if (this.garrisonSoldier.containsKey(ent.getKey())) {
                newCount += this.garrisonSoldier.get(ent.getKey());
            }
            this.garrisonSoldier.put(ent.getKey(), newCount);
        }
    }

    public void addWoundedSoldier(Map<Integer, Integer> woundedSoldiers) {
        for (Integer key : woundedSoldiers.keySet()) {
            if (GlobalType.isTitan(key) || GlobalType.isFighter(key)) {
                continue;
            }

            if (woundedSoldier.containsKey(key)) {
                woundedSoldier.put(key, woundedSoldier.get(key) + woundedSoldiers.get(key));
            } else {
                woundedSoldier.put(key, woundedSoldiers.get(key));
            }
        }

    }

    public boolean hasSoldier(List<Integer> soldiers) {
        Map<Integer, Integer> soldierCount = new HashMap<Integer, Integer>();
        for (int index = 0; index < soldiers.size(); index += 2) {
            int gid = soldiers.get(index);
            int count = soldiers.get(index + 1);
            if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                continue;
            }

            if (soldierCount.containsKey(gid)) {
                soldierCount.put(gid, soldierCount.get(gid) + count);
            } else {
                soldierCount.put(gid, count);
            }
        }

        for (Integer key : soldierCount.keySet()) {
            int count = soldierCount.get(key);
            if (!garrisonSoldier.containsKey(key)) {
                return false;
            }
            if (count > garrisonSoldier.get(key)) {
                return false;
            }
        }

        return true;
    }

    public void sendSoldier(List<Integer> soldiers) {
        for (int index = 0; index < soldiers.size(); index += 2) {
            int gid = soldiers.get(index);
            int count = soldiers.get(index + 1);

            if (GlobalType.isTitan(gid) || GlobalType.isFighter(gid)) {
                continue;
            }

            if (!garrisonSoldier.containsKey(gid)) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError, "gid:%s is null", gid);
            } else {
                int totalCount = garrisonSoldier.get(gid);
                int surCount = totalCount - count;
                if (surCount == 0) {
                    garrisonSoldier.remove(gid);
                } else if (surCount > 0) {
                    garrisonSoldier.put(gid, surCount);
                } else {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError, "gid:%s,needCount:%s,totalCount:%s", gid, count, totalCount);
                }
            }

        }

    }
    
    private List<Integer> parseBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private String titanBattleInfoToString() {
        if (titanBattleInfo == null || titanBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.titanBattleInfo, ",");
    }

    private String fighterBattleInfoToString() {
        if (fighterBattleInfo == null || fighterBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.fighterBattleInfo, ",");
    }
    
    private String fighterTechToString() {
        if (fighterTech == null || fighterTech.size() == 0) {
            return "";
        }
        return StringUtils.join(this.fighterTech, ",");
    }
    
    public List<Integer> getTitanBattleInfo() {
        return titanBattleInfo;
    }

    public void setTitanBattleInfo(List<Integer> titanBattleInfo) {
        this.titanBattleInfo = titanBattleInfo;
    }

    public List<Integer> getFighterBattleInfo() {
        return fighterBattleInfo;
    }

    public void setFighterBattleInfo(List<Integer> fighterBattleInfo) {
        this.fighterBattleInfo = fighterBattleInfo;
    }

    public List<Integer> getFighterTech() {
        return fighterTech;
    }

    public void setFighterTech(List<Integer> fighterTech) {
        this.fighterTech = fighterTech;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }
}
