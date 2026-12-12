package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "tk_war_node_")
public class ThreeKingdomWarNode extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_war_node";

    private long id;
    private long warId;
    private long warRealmId;
    private int nodeId;
    private long winUserId; // 获胜的userId
    private long winAlliId; // 获胜的alliId
    private long defUserId; // 防守方userId
    private long defAlliId; // 防守方alliId
    private long atkAlliId; // 进攻方alliId
    private Map<Integer, Integer> oldSoliders = Maps.newHashMap();
    private Map<Integer, Integer> newSoliders = Maps.newHashMap();
    private Map<Integer, Integer> killSoliders = Maps.newHashMap();
    private List<Integer> techs = Lists.newArrayList();
    private int defCount = 0;
    private List<Integer> buffList = Lists.newArrayList();
    private int itemId;
    private long itemUserId;

	private List<Integer> titanBattleInfo = new ArrayList<>();
    private List<Integer> titanSkinInfo = new ArrayList<>();
    private int nodeOpen;//格子是否翻开 1表示已翻开
    private int inheritCount;//传承之力次数
    private List<Integer> titanPowerList = Lists.newArrayList();

    private int fighterPower;
    private List<Integer> fighterBattleInfo = Lists.newArrayList();
    private Integer fighterAdvanceLevel = -1;
    private Integer fighterSkinGid = -1;
    private long lastAttackTime;

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.warRealmId = rs.getLong("war_realm_id");
        this.nodeId = rs.getInt("node_id");
        this.winUserId = rs.getLong("win_user_id");
        this.winAlliId = rs.getLong("win_alli_id");
        this.defUserId = rs.getLong("def_user_id");
        this.defAlliId = rs.getLong("def_alli_id");
        this.atkAlliId = rs.getLong("atk_alli_id");
        this.oldSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("old_sol"));
        this.newSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("new_sol"));
        this.killSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("kill_sol"));
        this.techs = GameUtility.convertStringToList(rs.getString("techs"), Integer.class);
        this.defCount = rs.getInt("def_count");
        this.buffList = GameUtility.convertStringToList(rs.getString("buff_list"), Integer.class);
        this.itemId = rs.getInt("item_id");
        this.itemUserId = rs.getLong("item_user_id");
        titanBattleInfo = parseBattleInfo(rs.getString("titan_battle_info"));
        titanSkinInfo = GameUtility.convertStringToList(rs.getString("titan_skin_info"), Integer.class);
        this.nodeOpen = rs.getInt("node_open");
        this.inheritCount = rs.getInt("inherit_count");
        titanPowerList = GameUtility.convertStringToList(rs.getString("titan_power_list"), Integer.class);
        this.lastAttackTime = rs.getLong("last_attack_time");
        fighterPower = rs.getInt("fighter_power");
        fighterBattleInfo = parseBattleInfo(rs.getString("fighter_battle_info"));
        fighterAdvanceLevel = rs.getInt("fighter_advance_level");
        fighterSkinGid = rs.getInt("fighter_skin_gid");
    }

	@Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "war_realm_id", "node_id", "win_user_id", "win_alli_id", "def_user_id", "def_alli_id",
                "atk_alli_id", "old_sol", "new_sol", "kill_sol", "techs", "def_count", "buff_list", "item_id","item_user_id",
                "titan_battle_info", "titan_skin_info", "node_open","inherit_count","titan_power_list","last_attack_time", "fighter_power", "fighter_battle_info", "fighter_advance_level", "fighter_skin_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.warRealmId, this.nodeId, this.winUserId, this.winAlliId, this.defUserId,
                this.defAlliId, this.atkAlliId, GameUtility.parseTypeCountMapToString(this.oldSoliders),
                GameUtility.parseTypeCountMapToString(this.newSoliders),
                GameUtility.parseTypeCountMapToString(this.killSoliders), GameUtility.convertListToString(this.techs),
                this.defCount, GameUtility.convertListToString(this.buffList), this.itemId,this.itemUserId,
                listIntToString(this.titanBattleInfo), listIntToString(this.titanSkinInfo), this.nodeOpen, this.inheritCount,
                GameUtility.convertListToString(this.titanPowerList),this.lastAttackTime, this.fighterPower, listIntToString(this.fighterBattleInfo), fighterAdvanceLevel, fighterSkinGid };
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
        return new String[] { "war_realm_id" };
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
        return new long[] { warRealmId };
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

    private List<Integer> parseBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private String listIntToString(List<Integer> list) {
        if (list == null || list.size() == 0) {
            return "";
        }
        return StringUtils.join(list, ",");
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getWarRealmId() {
        return warRealmId;
    }

    public void setWarRealmId(long warRealmId) {
        this.warRealmId = warRealmId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public long getWinUserId() {
        return winUserId;
    }

    public void setWinUserId(long winUserId) {
        this.winUserId = winUserId;
    }

    public long getWinAlliId() {
        return winAlliId;
    }

    public void setWinAlliId(long winAlliId) {
        this.winAlliId = winAlliId;
    }

    public long getDefUserId() {
        return defUserId;
    }

    public void setDefUserId(long defUserId) {
        this.defUserId = defUserId;
    }

    public long getDefAlliId() {
        return defAlliId;
    }

    public void setDefAlliId(long defAlliId) {
        this.defAlliId = defAlliId;
    }

    public long getAtkAlliId() {
        return atkAlliId;
    }

    public void setAtkAlliId(long atkAlliId) {
        this.atkAlliId = atkAlliId;
    }

    public Map<Integer, Integer> getOldSoliders() {
        return oldSoliders;
    }

    public void setOldSoliders(Map<Integer, Integer> oldSoliders) {
        this.oldSoliders = oldSoliders;
    }

    public Map<Integer, Integer> getNewSoliders() {
        return newSoliders;
    }

    public void setNewSoliders(Map<Integer, Integer> newSoliders) {
        this.newSoliders = newSoliders;
    }

    public Map<Integer, Integer> getKillSoliders() {
        return killSoliders;
    }

    public void setKillSoliders(Map<Integer, Integer> killSoliders) {
        this.killSoliders = killSoliders;
    }

    public List<Integer> getTechs() {
        return techs;
    }

    public void setTechs(List<Integer> techs) {
        this.techs = techs;
    }

    public int getDefCount() {
        return defCount;
    }

    public void setDefCount(int defCount) {
        this.defCount = defCount;
    }

    public List<Integer> getBuffList() {
        return buffList;
    }

    public void setBuffList(List<Integer> buffList) {
        this.buffList = buffList;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }
    
    public long getItemUserId() {
		return itemUserId;
	}

	public void setItemUserId(long itemUserId) {
		this.itemUserId = itemUserId;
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
    
    public int getNodeOpen() {
		return nodeOpen;
	}

	public void setNodeOpen(int nodeOpen) {
		this.nodeOpen = nodeOpen;
	}
	
	public boolean isOpen() {
	    return nodeOpen == 1;
	}
	
    public void removeSolider(Map<Integer, Integer> removeSoliderMap) {
        for (int gid : removeSoliderMap.keySet()) {
            int useCnt = removeSoliderMap.get(gid);
            int curCnt = this.newSoliders.containsKey(gid) ? this.newSoliders.get(gid) : 0;
            if (useCnt < curCnt) {
                this.newSoliders.put(gid, curCnt - useCnt);
            } else {
                this.newSoliders.remove(gid);
            }
        }
    }

    public void addSolider(Map<Integer, Integer> addSoliderMap) {
        for (int gid : addSoliderMap.keySet()) {
            int addCnt = addSoliderMap.get(gid);
            addCnt += this.newSoliders.containsKey(gid) ? this.newSoliders.get(gid) : 0;
            this.newSoliders.put(gid, addCnt);
        }
    }

    public void addKillSoliders(Map<Integer, Integer> addSoliderMap) {
        for (int gid : addSoliderMap.keySet()) {
            int addCnt = addSoliderMap.get(gid);
            addCnt += this.killSoliders.containsKey(gid) ? this.killSoliders.get(gid) : 0;
            this.killSoliders.put(gid, addCnt);
        }
    }
    
    public int getInheritCount() {
		return inheritCount;
	}

	public void setInheritCount(int inheritCount) {
		this.inheritCount = inheritCount;
	}
	
	public List<Integer> getTitanPowerList() {
		return titanPowerList;
	}

	public void setTitanPowerList(List<Integer> titanPowerList) {
		this.titanPowerList = titanPowerList;
	}
	
	public int getPower() {
		int power = WarriorConfManager.getInstance().getWarriorPowerWithoutTitanAndFighter(newSoliders);
        if(getTitanPowerList().size() > 0) {
        	for(int m = 0; m< getTitanPowerList().size(); m += 2) {
        		if(getNewSoliders().containsKey(getTitanPowerList().get(m))) {
        			power += getTitanPowerList().get(m + 1);
        		}
        	}
        }
        for (Integer gid : getNewSoliders().keySet()) {
            if (GlobalType.isFighter(gid)) {
                power += fighterPower;
                break;
            }
        }
	    return power;
	 }
	
	public long getLastAttackTime() {
		return lastAttackTime;
	}

	public void setLastAttackTime(long lastAttackTime) {
		this.lastAttackTime = lastAttackTime;
	}

    public int getFighterPower() {
        return fighterPower;
    }

    public void setFighterPower(int fighterPower) {
        this.fighterPower = fighterPower;
    }

    public List<Integer> getFighterBattleInfo() {
        return fighterBattleInfo;
    }

    public void setFighterBattleInfo(List<Integer> fighterBattleInfo) {
        this.fighterBattleInfo = fighterBattleInfo;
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
