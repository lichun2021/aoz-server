package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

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

/**
 * 勇者峡谷节点数据
 */
@CacheAnnotation(prefix = "valley_war_node_")
public class ValleyWarNode extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "valley_war_node";

    private long id;
    private long warId;
    private int nodeId;
    private long winUserId; // 获胜的userId
    private long winAlliId; // 获胜的alliId
    private long userId; // 防守方userId
    private long alliId; // 防守方alliId
    private Map<Integer, Integer> oldSoliders = Maps.newHashMap();
    private Map<Integer, Integer> newSoliders = Maps.newHashMap();
    private Map<Integer, Integer> killSoliders = Maps.newHashMap();
    private List<Integer> techs = Lists.newArrayList();
    private int defCount = 0;
    private List<Integer> buffList = Lists.newArrayList();
    private int itemId;
    private int itemLevel;
    
    private List<Integer> titanBattleInfo = new ArrayList<>();
   	private List<Integer> titanSkinInfo = new ArrayList<>();
   	private int score;//据点分数
   	private List<Integer> titanPowerList = Lists.newArrayList();
    private long fighterPower;
    private List<Integer> fighterBattleInfo = Lists.newArrayList();
    private  int fighterAdvanceLevel = -1;
    private int fighterSkinGid = -1;
	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.nodeId = rs.getInt("node_id");
        this.winUserId = rs.getLong("win_user_id");
        this.winAlliId = rs.getLong("win_alli_id");
        this.userId = rs.getLong("user_id");
        this.alliId = rs.getLong("alli_id");
        this.oldSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("old_sol"));
        this.newSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("new_sol"));
        this.killSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("kill_sol"));
        this.techs = GameUtility.convertStringToList(rs.getString("techs"), Integer.class);
        this.defCount = rs.getInt("def_count");
        this.buffList = GameUtility.convertStringToList(rs.getString("buff_list"), Integer.class);
        this.itemId = rs.getInt("item_id");
        this.itemLevel = rs.getInt("item_level");
        titanBattleInfo = parseTitanBattleInfo(rs.getString("titan_battle_info"));
        titanSkinInfo = GameUtility.convertStringToList(rs.getString("titan_skin_info"), Integer.class);
        score = rs.getInt("score");
        titanPowerList = GameUtility.convertStringToList(rs.getString("titan_power_list"), Integer.class);
        fighterPower = rs.getLong("fighter_power");
        fighterBattleInfo = parseFighterBattleInfo(rs.getString("fighter_battle_info"));
        fighterAdvanceLevel = rs.getInt("fighter_advance_level");
        fighterSkinGid = rs.getInt("fighter_skin_gid");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "node_id", "win_user_id", "win_alli_id", "user_id", "alli_id", "old_sol", "new_sol", "kill_sol", "techs",
                 "def_count", "buff_list", "item_id", "item_level","titan_battle_info", "titan_skin_info","score","titan_power_list", "fighter_power", "fighter_battle_info", "fighter_advance_level", "fighter_skin_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.nodeId, this.winUserId, this.winAlliId, this.userId, this.alliId, GameUtility.parseTypeCountMapToString(this.oldSoliders), GameUtility
                .parseTypeCountMapToString(this.newSoliders), GameUtility.parseTypeCountMapToString(this.killSoliders), GameUtility.convertListToString(this.techs), this.defCount, GameUtility.convertListToString(this.buffList), this.itemId, this.itemLevel,
                listIntToString(this.titanBattleInfo), listIntToString(this.titanSkinInfo), this.score,GameUtility.convertListToString(this.titanPowerList), this.fighterPower,
                listIntToString(this.fighterBattleInfo), fighterAdvanceLevel, fighterSkinGid};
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
        return new long[] { warId };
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

    public long getWarId() {
        return warId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public long getWinUserId() {
        return winUserId;
    }

    public long getWinAlliId() {
        return winAlliId;
    }

    public long getUserId() {
        return userId;
    }

    public long getAlliId() {
        return alliId;
    }

    public Map<Integer, Integer> getOldSoliders() {
        return oldSoliders;
    }

    public Map<Integer, Integer> getNewSoliders() {
        return newSoliders;
    }

    public List<Integer> getTechs() {
        return techs;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public void setWinUserId(long winUserId) {
        this.winUserId = winUserId;
    }

    public void setWinAlliId(long winAlliId) {
        this.winAlliId = winAlliId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setAlliId(long alliId) {
        this.alliId = alliId;
    }

    public void setOldSoliders(Map<Integer, Integer> oldSoliders) {
        this.oldSoliders = oldSoliders;
    }

    public void setNewSoliders(Map<Integer, Integer> newSoliders) {
        this.newSoliders = newSoliders;
    }

    public void setTechs(List<Integer> techs) {
        this.techs = techs;
    }

    public void removeSolider(Map<Integer, Integer> removeSoliderMap) {
        for (int gid : removeSoliderMap.keySet()) {
            if (GlobalType.isPet(gid)) {
                continue;
            }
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
            if (GlobalType.isPet(gid)) {
                continue;
            }
            int addCnt = addSoliderMap.get(gid);
            addCnt += this.newSoliders.containsKey(gid) ? this.newSoliders.get(gid) : 0;
            this.newSoliders.put(gid, addCnt);
        }
    }

    public int getDefCount() {
        return defCount;
    }

    public void setDefCount(int defCount) {
        this.defCount = defCount;
    }

    public Map<Integer, Integer> getKillSoliders() {
        return killSoliders;
    }

    public void setKillSoliders(Map<Integer, Integer> killSoliders) {
        this.killSoliders = killSoliders;
    }

    public void addKillSoliders(Map<Integer, Integer> addSoliderMap) {
        for (int gid : addSoliderMap.keySet()) {
            if (GlobalType.isPet(gid)) {
                continue;
            }
            int addCnt = addSoliderMap.get(gid);
            addCnt += this.killSoliders.containsKey(gid) ? this.killSoliders.get(gid) : 0;
            this.killSoliders.put(gid, addCnt);
        }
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

    public int getItemLevel() {
        return itemLevel;
    }

    public void setItemLevel(int itemLevel) {
        this.itemLevel = itemLevel;
    }
    
    /**
     * 格式是 titanGid:spellgid,level,..., spellgid, level;
     * titanGid:spellgid,level,......
     */
    private List<Integer> parseTitanBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }

    private List<Integer> parseFighterBattleInfo(String s) {
        return GameUtility.convertStringToList(s, Integer.class);
    }
    
    private String listIntToString(List<Integer> list) {
        if (list == null || list.size() == 0) {
            return "";
        }
        return StringUtils.join(list, ",");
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
	
	public int getScore() {
		return score;
	}

	public void setScore(int score) {
		this.score = score;
	}
	
	public List<Integer> getTitanPowerList() {
		return titanPowerList;
	}

	public void setTitanPowerList(List<Integer> titanPowerList) {
		this.titanPowerList = titanPowerList;
	}

    public List<Integer> getFighterBattleInfo() {
        return fighterBattleInfo;
    }

    public void setFighterBattleInfo(List<Integer> fighterBattleInfo) {
        this.fighterBattleInfo = fighterBattleInfo;
    }

    public long getFighterPower() {
        return fighterPower;
    }

    public void setFighterPower(long fighterPower) {
        this.fighterPower = fighterPower;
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

    public int getFighterAdvanceLevel() {
        return fighterAdvanceLevel;
    }

    public void setFighterAdvanceLevel(int fighterAdvanceLevel) {
        this.fighterAdvanceLevel = fighterAdvanceLevel;
    }

    public int getFighterSkinGid() {
        return fighterSkinGid;
    }

    public void setFighterSkinGid(int fighterSkinGid) {
        this.fighterSkinGid = fighterSkinGid;
    }
}
