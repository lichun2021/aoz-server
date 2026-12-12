package com.camelgames.doomsdayserver.cross.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

@CacheAnnotation(prefix = "ub_a")
public class CrossUserArmy extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1253877511929400020L;

    // 总军队=驻防+伤兵+出征
    private long userId;
    private int serverId;
    private long allianceId;
    // 驻防
    private Map<Integer, Integer> garrisonSoldier = new HashMap<Integer, Integer>();
    // 未治疗的伤兵
    private Map<Integer, Integer> woundedSoldier = new HashMap<Integer, Integer>();

    private Map<Integer, Integer> battleTechs = new HashMap<Integer, Integer>();

    private long currentJoinWarId;

    // 正在治疗的伤兵
    private Map<Integer, Integer> treatmentSoldier = Maps.newHashMap(); // 治疗的伤兵

    private long finishTime; // 治疗结束时间

    private int backHome; // 首次返回大本营免费

    // 跨服战时刻的宠物
    private int pet;
    
    private List<Integer> titanBattleInfo = new ArrayList<>();
    private List<Integer> titanSkinBattleInfo = new ArrayList<>();
    private List<Integer> armamentBattleInfo = Lists.newArrayList();

    private List<Integer> fighterTech = Lists.newArrayList();
    private List<Integer> fighterBattleInfo = Lists.newArrayList();
    private List<Integer> fighterAdvanceLevel = Lists.newArrayList();
    private List<Integer> fighterSkinGid = Lists.newArrayList();

    transient private Object[] oldColumnValue;

    public static String EntryTableName = "cross_user_army";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.allianceId = rs.getLong("alliance_id");
        this.garrisonSoldier = GameUtility.parseTypeCountStringToMap(rs.getString("garrison_soldier"));
        this.woundedSoldier = GameUtility.parseTypeCountStringToMap(rs.getString("wounded_soldier"));
        this.battleTechs = GameUtility.parseTypeCountStringToMap(rs.getString("battle_techs"));
        this.currentJoinWarId = rs.getLong("current_join_war_id");
        this.treatmentSoldier = GameUtility.parseTypeCountStringToMap(rs.getString("treatment_soldier"));
        this.finishTime = rs.getLong("finish_time");
        this.backHome = rs.getInt("back_home");
        this.pet = rs.getInt("pet");
        titanBattleInfo = parseTitanBattleInfo(rs.getString("titan_battle_info"));
        titanSkinBattleInfo = parseTitanBattleInfo(rs.getString("titan_skin_battle_info"));
        armamentBattleInfo = parseArmamentBattleInfo(rs.getString("armament_battle_info"));
        fighterTech = parseFighterTechInfo(rs.getString("fighter_tech"));
        fighterBattleInfo = parseFighterBattleInfo(rs.getString("fighter_battle_info"));
        fighterAdvanceLevel = GameUtility.convertStringToList(rs.getString("fighter_advance_level"), Integer.class);
        fighterSkinGid = GameUtility.convertStringToList(rs.getString("fighter_skin_gid"), Integer.class);
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "server_id", "alliance_id", "garrison_soldier", "wounded_soldier", "battle_techs", "current_join_war_id", "treatment_soldier", "finish_time", "back_home",
                "pet" ,"titan_battle_info","titan_skin_battle_info","armament_battle_info", "fighter_tech", "fighter_battle_info", "fighter_advance_level", "fighter_skin_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, this.serverId, this.allianceId, GameUtility.parseTypeCountMapToString(garrisonSoldier), GameUtility.parseTypeCountMapToString(woundedSoldier),
                GameUtility.parseTypeCountMapToString(battleTechs), currentJoinWarId, GameUtility.parseTypeCountMapToString(this.treatmentSoldier), this.finishTime, this.backHome, this.pet ,
                titanBattleInfoToString(),titanSkinBattleInfoToString(),armamentBattleInfoToString(),fighterTechToString(),fighterBattleInfoToString(), GameUtility.convertListToString(fighterAdvanceLevel), GameUtility.convertListToString(fighterSkinGid) };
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
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;

    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getJoinedWarId() {
        return currentJoinWarId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public Map<Integer, Integer> getBattleTechs() {
        return Collections.unmodifiableMap(battleTechs);
    }

    public void reset() {
        this.battleTechs.clear();
        this.garrisonSoldier.clear();
        this.woundedSoldier.clear();
        this.currentJoinWarId = 0;
    }

    public void setSoldiers(List<Integer> soldiers) {
        Map<Integer, Integer> newMap = new HashMap<Integer, Integer>();
        for (int index = 0; index < soldiers.size(); index += 2) {
            if (GlobalType.isTitan(soldiers.get(index)) || GlobalType.isFighter(soldiers.get(index))) {
                continue;
            }

            newMap.put(soldiers.get(index), soldiers.get(index + 1));
        }
        garrisonSoldier = newMap;

    }

    public void setTechs(List<Integer> techs) {
        if (techs == null) {
            return;
        }
        Map<Integer, Integer> newMap = new HashMap<Integer, Integer>();
        for (int index = 0; index < techs.size(); index += 2) {
            newMap.put(techs.get(index), techs.get(index + 1));
        }
        this.battleTechs = newMap;

    }

    public void setUserId(long userId2) {
        this.userId = userId2;

    }

    public long getUserId() {
        return userId;
    }

    public List<Integer> getGarrisonSoldier() {
        List<Integer> list = new ArrayList<Integer>();
        for (Integer key : garrisonSoldier.keySet()) {
            list.add(key);
            list.add(garrisonSoldier.get(key));
        }
        return list;
    }

    public List<Integer> getTechsList() {
        List<Integer> list = new ArrayList<Integer>();
        for (Integer key : battleTechs.keySet()) {
            list.add(key);
            list.add(battleTechs.get(key));
        }
        return list;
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

    public Map<Integer, Integer> getGarrisonSoldierMap() {
        return Maps.newHashMap(this.garrisonSoldier);
    }

    public Map<Integer, Integer> getBattleTechsMap() {
        return Maps.newHashMap(this.battleTechs);
    }

    public void setBattleTechs(Map<Integer, Integer> battleTechs) {
        this.battleTechs = battleTechs;
    }

    public void addWoundedSoldier(Map<Integer, Integer> newWoundedSoldiers) {
        for (Integer key : newWoundedSoldiers.keySet()) {
            if (GlobalType.isTitan(key) || GlobalType.isFighter(key)) {
                continue;
            }

            if (woundedSoldier.containsKey(key)) {
                woundedSoldier.put(key, woundedSoldier.get(key) + newWoundedSoldiers.get(key));
            } else {
                woundedSoldier.put(key, newWoundedSoldiers.get(key));
            }
        }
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

    public Map<Integer, Integer> getWoundedSoldier() {
        return Maps.newHashMap(woundedSoldier);
    }

    public void removeWounded(Map<Integer, Integer> map) {
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            int key = ent.getKey();
            if (GlobalType.isTitan(key) || GlobalType.isFighter(key)) {
                continue;
            }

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
            int key = ent.getKey();
            if (GlobalType.isTitan(key) || GlobalType.isFighter(key)) {
                continue;
            }

            int newCount = ent.getValue();
            if (this.garrisonSoldier.containsKey(ent.getKey())) {
                newCount += this.garrisonSoldier.get(ent.getKey());
            }
            this.garrisonSoldier.put(ent.getKey(), newCount);
        }
    }

    public boolean isIdle() {
        return this.treatmentSoldier.size() == 0;
    }

    public void speedUp(long speedTime) {
        this.finishTime = Math.max(this.finishTime - speedTime, 0);
    }

    public void clear() {
        this.treatmentSoldier.clear();
        this.finishTime = 0;
    }

    public int getTimeLeft() {
        return (int) (Math.max(this.finishTime - Time.nowLong(), 0) / 1000);
    }

    public long getCurrentJoinWarId() {
        return currentJoinWarId;
    }

    public Map<Integer, Integer> getTreatmentSoldier() {
        return treatmentSoldier;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setWoundedSoldier(Map<Integer, Integer> woundedSoldier) {
        this.woundedSoldier = woundedSoldier;
    }

    public void setCurrentJoinWarId(long currentJoinWarId) {
        this.currentJoinWarId = currentJoinWarId;
    }

    public void setTreatmentSoldier(Map<Integer, Integer> treatmentSoldier) {
        this.treatmentSoldier = treatmentSoldier;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getBackHome() {
        return backHome;
    }

    public CrossUserArmy setBackHome(int backHome) {
        this.backHome = backHome;
        return this;
    }

    public void backHome() {
        this.backHome++;
    }

    public int backHomeMojo() {
        if (this.backHome == 0)
            return 0;
        return GlobalConf.instance.getAlliBattleRetBaseMojo();
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public void setPet(Integer pet) {
        this.pet = pet;
    }

    public int getPet() {
        return pet;
    }
    
    /**
     * 格式是 titanGid:spellgid,level,..., spellgid, level;
     * titanGid:spellgid,level,......
     */
    private List<Integer> parseTitanBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private String titanBattleInfoToString() {
        if (titanBattleInfo == null || titanBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.titanBattleInfo, ",");
    }
    
    public List<Integer> getTitanBattleInfo() {
        return titanBattleInfo;
    }

    public void setTitanBattleInfo(List<Integer> titanBattleInfo) {
        this.titanBattleInfo = titanBattleInfo;
    }
    
    private String titanSkinBattleInfoToString() {
        if (titanSkinBattleInfo == null || titanSkinBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.titanSkinBattleInfo, ",");
    }
    
    public List<Integer> getTitanSkinBattleInfo() {
        return titanSkinBattleInfo;
    }

    public void setTitanSkinBattleInfo(List<Integer> titanSkinBattleInfo) {
        this.titanSkinBattleInfo = titanSkinBattleInfo;
    }
    
    
    private List<Integer> parseArmamentBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private String armamentBattleInfoToString() {
        if (armamentBattleInfo == null || armamentBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.armamentBattleInfo, ",");
    }
    
    public List<Integer> getArmamentBattleInfo() {
        return armamentBattleInfo;
    }

    public void setArmamentBattleInfo(List<Integer> armamentBattleInfo) {
        this.armamentBattleInfo = armamentBattleInfo;
    }

    private List<Integer> parseFighterTechInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private String fighterTechToString() {
        if (fighterTech == null || fighterTech.size() == 0) {
            return "";
        }
        return StringUtils.join(this.fighterTech, ",");
    }

    private String fighterBattleInfoToString() {
        if (fighterBattleInfo == null || fighterBattleInfo.size() == 0) {
            return "";
        }
        return StringUtils.join(this.fighterBattleInfo, ",");
    }

    private List<Integer> parseFighterBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    public List<Integer> getFighterTech() {
        return fighterTech;
    }

    public void setFighterTech(List<Integer> fighterTech) {
        this.fighterTech = fighterTech;
    }

    public List<Integer> getFighterBattleInfo() {
        return fighterBattleInfo;
    }

    public void setFighterBattleInfo(List<Integer> fighterBattleInfo) {
        this.fighterBattleInfo = fighterBattleInfo;
    }

    public List<Integer> getFighterAdvanceLevel() {
        return fighterAdvanceLevel;
    }

    public void setFighterAdvanceLevel(List<Integer> fighterAdvanceLevel) {
        this.fighterAdvanceLevel = fighterAdvanceLevel;
    }

    public List<Integer> getFighterSkinGid() {
        return fighterSkinGid;
    }

    public void setFighterSkinGid(List<Integer> fighterSkinGids) {
        this.fighterSkinGid = fighterSkinGids;
    }
}
