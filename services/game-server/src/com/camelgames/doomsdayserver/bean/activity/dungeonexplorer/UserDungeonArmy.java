package com.camelgames.doomsdayserver.bean.activity.dungeonexplorer;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

/**
 * @Title: DungeonArmy
 * @ClassName: com.camelgames.doomsdayserver.bean.dungeonarmy.DungeonArmy.java
 * @Description: 玩家地牢探索的兵种设置
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-07-21
 */
@CacheAnnotation(prefix = "dungeon_army")
public class UserDungeonArmy extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 5397028421038334380L;
    long userId;
    /**
     * 可用部队 key: gid value: count
     */
    private Map<Integer, Integer> soldierMap = Maps.newHashMap();

    /**
     * 可被救治部队
     */
    private Map<Integer, Integer> woundedMap = Maps.newHashMap();

    /**
     * 用来运算buff回兵的基础值
     */
    private Map<Integer, Integer> savedSoldierMap = Maps.newHashMap();
    private List<Integer> titanBattleInfo = Lists.newArrayList();
    private long fighterId;
    private Map<Integer, Integer> fighterTech = Maps.newHashMap();
    private List<Integer> fighterBattleInfo = Lists.newArrayList();
    private Integer fighterAdvanceLevel = -1;
    private Integer fighterSkinGid = 0;

    private int isHaveZombieSoldier;

    transient Object[] oldColumnValue;

    public UserDungeonArmy() {
    }

    public UserDungeonArmy(long userId) {
        this.userId = userId;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        userId = rs.getLong("user_id");
        soldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("soldier_map"));
        woundedMap = GameUtility.parseTypeCountStringToMap(rs.getString("wounded_map"));
        savedSoldierMap = GameUtility.parseTypeCountStringToMap(rs.getString("saved_soldier_map"));
        titanBattleInfo = GameUtility.convertStringToList(rs.getString("titan_battle_info"), Integer.class);
        fighterId = rs.getLong("fighter_id");
        fighterTech = GameUtility.parseTypeCountStringToMap(rs.getString("fighter_tech"));
        fighterBattleInfo = GameUtility.convertStringToList(rs.getString("fighter_battle_info"), Integer.class);
        isHaveZombieSoldier = rs.getInt("is_have_zombie_soldier");
        fighterAdvanceLevel = rs.getInt("fighter_advance_level");
        fighterSkinGid = rs.getInt("fighter_skin_gid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "soldier_map", "wounded_map", "saved_soldier_map", "titan_battle_info", "fighter_id", "fighter_tech", "fighter_battle_info", "is_have_zombie_soldier", "fighter_advance_level", "fighter_skin_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, GameUtility.parseTypeCountMapToString(soldierMap), GameUtility.parseTypeCountMapToString(woundedMap), GameUtility.parseTypeCountMapToString(savedSoldierMap),
                GameUtility.convertListToString(titanBattleInfo), fighterId, GameUtility.parseTypeCountMapToString(fighterTech), GameUtility.convertListToString(fighterBattleInfo), isHaveZombieSoldier, fighterAdvanceLevel, fighterSkinGid };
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
        return "user_dungeon_explorer_army";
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

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public Map<Integer, Integer> getSoldierMap() {
        return soldierMap;
    }

    public Map<Integer, Integer> getWoundedMap() {
        return woundedMap;
    }

    public Map<Integer, Integer> getSavedSoldierMap() {
        return savedSoldierMap;
    }

    public void setSavedSoldierMap(Map<Integer, Integer> savedSoldierMap) {
        this.savedSoldierMap = savedSoldierMap;
    }

    public List<Integer> getTitanBattleInfo() {
        return titanBattleInfo;
    }

    public void setTitanBattleInfo(List<Integer> titanBattleInfo) {
        this.titanBattleInfo = titanBattleInfo;
    }

    public void setSoldierMap(Map<Integer, Integer> soldierMap) {
        this.soldierMap = soldierMap;
    }

    public void setWoundedMap(Map<Integer, Integer> woundedMap) {
        this.woundedMap = woundedMap;
    }

    @Override
    public String toString() {
        return String.format("dungeonArmy %d soldiers %s wounded %s ", userId, JsonUtils.toString(soldierMap), JsonUtils.toString(woundedMap));
    }

    public int getIsHaveZombieSoldier() {
        return isHaveZombieSoldier;
    }

    public void setIsHaveZombieSoldier(int isHaveZombieSoldier) {
        this.isHaveZombieSoldier = isHaveZombieSoldier;
    }

    public long getFighterId() {
        return fighterId;
    }

    public void setFighterId(Long fighterId) {
        if (fighterId != null) {
            this.fighterId = fighterId;
        }
    }

    public Map<Integer, Integer> getFighterTech() {
        return fighterTech;
    }

    public void setFighterTech(Map<Integer, Integer> fighterTech) {
        this.fighterTech = fighterTech;
    }

    public List<Integer> getFighterBattleInfo() {
        return fighterBattleInfo;
    }

    public void setFighterBattleInfo(List<Integer> fighterBattleInfo) {
        this.fighterBattleInfo = fighterBattleInfo;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getWoundedSoldierNum() {
        long sum = 0;
        for (Integer woundedNum : woundedMap.values()) {
            sum += woundedNum;
        }
        return sum;
    }

    public long getAliveSoldierNum() {
        long sum = 0;
        for (Integer soldierNum : soldierMap.values()) {
            sum += soldierNum;
        }
        return sum;
    }

    public Integer getFighterAdvanceLevel() {
        return fighterAdvanceLevel;
    }

    public void setFighterAdvanceLevel(Integer fighterAdvanceLevel) {
        this.fighterAdvanceLevel = fighterAdvanceLevel;
    }

    public Integer getFighterSkinGid() {
        return fighterSkinGid;
    }

    public void setFighterSkinGid(Integer fighterSkinGid) {
        this.fighterSkinGid = fighterSkinGid;
    }
}