package com.camelgames.crossmineserver.bean;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

@CacheAnnotation(prefix = "cross_mine_node_info")
public class CrossMineNodeInfo extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -6099387755992252749L;

    public static final transient String EntryTableName = "cross_mine_node";

    private long id;
    private int groupId;
    private int regionId;
    private int level;
    private int nodeIndex;
    private long createTime;
    private long userId;
    private long startTime;
    private long protectTime;
    private long finishTime;
    private int robbedResource;
    private Map<Integer, Integer> soldierMap = Maps.newTreeMap();
    private List<Integer> titanBattleInfo = new ArrayList<>();
    private List<Integer> titanSkinInfo = new ArrayList<>();
    private List<Integer> armamentBattleInfo = new ArrayList<>();
    private List<Integer> fighterTech = new ArrayList<>();
    private List<Integer> fighterBattleInfo = new ArrayList<>();
    private Integer fighterAdvanceLevel = -1;
    private Integer fighterSkinGid = 0;
    private Long fighterId = -1L;

	private long power;
    private int pop;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.groupId = rs.getInt("group_id");
        this.regionId = rs.getInt("region_id");
        this.level = rs.getInt("level");
        this.nodeIndex = rs.getInt("node_index");
        this.createTime = rs.getLong("create_time");
        this.userId = rs.getLong("user_id");
        this.startTime = rs.getLong("start_time");
        this.protectTime = rs.getLong("protect_time");
        this.finishTime = rs.getLong("finish_time");
        this.robbedResource = rs.getInt("robbed_resource");
        soldierMap = new TreeMap<Integer, Integer>(GameUtility.parseTypeCountStringToMap(rs.getString("soldiers")));
        titanBattleInfo = parseTitanBattleInfo(rs.getString("titan_battle_info"));
        titanSkinInfo = GameUtility.convertStringToList(rs.getString("titan_skin_info"), Integer.class);
        armamentBattleInfo = GameUtility.convertStringToList(rs.getString("armament_battle_info"), Integer.class);
        fighterTech = GameUtility.convertStringToList(rs.getString("fighter_tech"), Integer.class);
        fighterBattleInfo = GameUtility.convertStringToList(rs.getString("fighter_battle_info"), Integer.class);
        fighterAdvanceLevel = rs.getInt("fighter_advance_level");
        fighterSkinGid = rs.getInt("fighter_skin_gid");
        fighterId = rs.getLong("fighter_id");
        this.power = rs.getLong("power");
        this.pop = rs.getInt("pop");
         
    }

    /**
     * 格式是 titanGid:spellgid,level,..., spellgid, level;
     * titanGid:spellgid,level,......
     */
    private List<Integer> parseTitanBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private String listIntToString(List<Integer> list) {
        if (list == null || list.size() == 0) {
            return "";
        }
        return StringUtils.join(list, ",");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "group_id", "region_id", "level", "node_index", "create_time", "user_id", "start_time", "protect_time", "finish_time",
                "robbed_resource", "soldiers", "power", "pop", "titan_battle_info", "titan_skin_info","armament_battle_info", "fighter_tech", "fighter_battle_info", "fighter_advance_level", "fighter_skin_gid", "fighter_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, groupId, regionId, level, nodeIndex, createTime, userId, startTime, protectTime, finishTime, robbedResource,
                GameUtility.parseTypeCountMapToString(soldierMap), power, pop, listIntToString(this.titanBattleInfo),
                listIntToString(this.titanSkinInfo),listIntToString(this.armamentBattleInfo), listIntToString(this.fighterTech),
                listIntToString(this.fighterBattleInfo), fighterAdvanceLevel, fighterSkinGid, fighterId };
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
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "" };
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }


    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public int getGroupId() {
        return groupId;
    }

    public void setGroupId(int groupId) {
        this.groupId = groupId;
    }

    public int getRegionId() {
        return regionId;
    }

    public void setRegionId(int regionId) {
        this.regionId = regionId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public long getProtectTime() {
        return protectTime;
    }

    public void setProtectTime(long protectTime) {
        this.protectTime = protectTime;
    }

    public long getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(long finishTime) {
        this.finishTime = finishTime;
    }

    public int getRobbedResource() {
        return robbedResource;
    }

    public void setRobbedResource(int robbedResource) {
        this.robbedResource = robbedResource;
    }

    public Map<Integer, Integer> getSoldierMap() {
        return soldierMap;
    }

    public void setSoldierMap(Map<Integer, Integer> soldierMap) {
        this.soldierMap = soldierMap;
    }

    public long getPower() {
        return power;
    }

    public void setPower(long power) {
        this.power = power;
    }

    public void createId() {
        this.id = generateId(groupId, regionId, level, nodeIndex);
    }

    public int getNodeIndex() {
        return nodeIndex;
    }

    public void setNodeIndex(int nodeIndex) {
        this.nodeIndex = nodeIndex;
    }

    public static long generateId(int groupId, int regionId, int level, int nodeIndex) {
        return groupId * 1000000000L + regionId * 1000000 + (level + 1) * 10000 + (nodeIndex);
    }

    public int getPop() {
        return pop;
    }

    public void setPop(int pop) {
        this.pop = pop;
    }

    public void clear() {
        this.userId = 0;
        this.startTime = 0;
        this.protectTime = 0;
        this.finishTime = 0;
        this.robbedResource = 0;
        this.soldierMap = new TreeMap<>();
        this.power = 0;
        this.pop = 0;
    }

    public List<Integer> getTitanBattleInfo() {
        return titanBattleInfo;
    }

    public void setTitanBattleInfo(List<Integer> titanBattleInfo) {
        this.titanBattleInfo = titanBattleInfo;
    }

    public List<Integer> getTitanSkinInfo() {
        return titanSkinInfo;
    }

    public void setTitanSkinInfo(List<Integer> titanSkinInfo) {
        this.titanSkinInfo = titanSkinInfo;
    }
    
    public List<Integer> getArmamentBattleInfo() {
		return armamentBattleInfo;
	}

	public void setArmamentBattleInfo(List<Integer> armamentBattleInfo) {
		this.armamentBattleInfo = armamentBattleInfo;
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

    public Long getFighterId() {
        return fighterId;
    }

    public void setFighterId(Long fighterId) {
        if (fighterId != null) {
            this.fighterId = fighterId;
        }
    }
}
