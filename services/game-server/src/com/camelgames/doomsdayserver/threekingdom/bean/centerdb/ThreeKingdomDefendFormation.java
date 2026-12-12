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

@CacheAnnotation(prefix = "tk_def_formation_")
public class ThreeKingdomDefendFormation extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "three_kingdom_defend_formation";

    public static final int IDLE = 0;
    
    private long id;
    private long userId;
    private long actId;// 索引,活动Id
    private long allianceId;
    private int nodeId;
    private Map<Integer, Integer> soldiers = Maps.newHashMap();
    private List<Integer> techs = Lists.newArrayList();
    private List<Integer> buffList = Lists.newArrayList();
    private List<Integer> titanBattleInfo = new ArrayList<>();
    private List<Integer> titanSkinInfo = new ArrayList<>();
    private List<Integer> titanPowerList = Lists.newArrayList();
    private int fighterPower;
    private List<Integer> fighterBattleInfo = Lists.newArrayList();
    private Integer fighterAdvanceLevel = -1;
    private Integer fighterSkinGid = -1;
    
	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.soldiers = GameUtility.parseTypeCountStringToMap(rs.getString("soldiers"));
        this.techs = GameUtility.convertStringToList(rs.getString("techs"), Integer.class);
        this.actId = rs.getLong("act_id");
        this.nodeId = rs.getInt("node_id");
        this.buffList = GameUtility.convertStringToList(rs.getString("buff_list"), Integer.class);
        titanBattleInfo = parseTitanBattleInfo(rs.getString("titan_battle_info"));
        titanSkinInfo = GameUtility.convertStringToList(rs.getString("titan_skin_info"), Integer.class);
        titanPowerList = GameUtility.convertStringToList(rs.getString("titan_power_list"), Integer.class);
        fighterPower = rs.getInt("fighter_power");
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
        return new String[] { "id", "user_id", "alliance_id", "soldiers", "techs", "act_id", "node_id", "buff_list",
                "titan_battle_info", "titan_skin_info" , "titan_power_list", "fighter_power", "fighter_battle_info", "fighter_advance_level", "fighter_skin_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.allianceId,
                GameUtility.parseTypeCountMapToString(this.soldiers), GameUtility.convertListToString(this.techs),
                this.actId, this.nodeId, GameUtility.convertListToString(this.buffList),
                listIntToString(this.titanBattleInfo), listIntToString(this.titanSkinInfo),GameUtility.convertListToString(this.titanPowerList), this.fighterPower, listIntToString(this.fighterBattleInfo), fighterAdvanceLevel, fighterSkinGid };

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
        return new String[] { "alliance_id" };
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
        return new long[] { this.allianceId };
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

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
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

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public Map<Integer, Integer> getSoldiers() {
        return soldiers;
    }

    public void setSoldiers(Map<Integer, Integer> soldiers) {
        this.soldiers = soldiers;
    }

    public List<Integer> getTechs() {
        return techs;
    }

    public void setTechs(List<Integer> techs) {
        this.techs = techs;
    }

    public List<Integer> getBuffList() {
        return buffList;
    }

    public void setBuffList(List<Integer> buffList) {
        this.buffList = buffList;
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
    
    public boolean isIdle() {
        return nodeId == ThreeKingdomDefendFormation.IDLE;
    }
    
    public List<Integer> getTitanPowerList() {
		return titanPowerList;
	}

	public void setTitanPowerList(List<Integer> titanPowerList) {
		this.titanPowerList = titanPowerList;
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

    public int getPower() {
		int power = WarriorConfManager.getInstance().getWarriorPowerWithoutTitanAndFighter(soldiers);
        if(getTitanPowerList().size() > 0) {
        	for(int m = 0; m< getTitanPowerList().size(); m += 2) {
        		if(soldiers.containsKey(getTitanPowerList().get(m))) {
        			power += getTitanPowerList().get(m + 1);
        		}
        	}
        }
        for (Integer gid : getSoldiers().keySet()) {
            if (GlobalType.isFighter(gid)) {
                power += fighterPower;
                break;
            }
        }
	    return power;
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
