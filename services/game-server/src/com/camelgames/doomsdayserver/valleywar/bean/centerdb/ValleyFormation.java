package com.camelgames.doomsdayserver.valleywar.bean.centerdb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.valleywar.view.ViewFormation;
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
import java.util.List;
import java.util.Map;

/**
 * 防守方阵型设置, user_id, act_id为唯一索引,防止退盟入盟问题
 */
@CacheAnnotation(prefix = "valley_formation")
public class ValleyFormation extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "valley_formation";

    private long id;
    private long userId;
    private long allianceId;
    private Map<Integer, Integer> soldiers = Maps.newHashMap();
    private List<Integer> techs = Lists.newArrayList();
    private long joinTime = Time.nowLong();
    private boolean battled; // 是否参加过战斗
    private int serverId;
    private long actId;// 索引,活动Id
    private int nodeId;
    private List<Integer> buffList = Lists.newArrayList();
    private long useUser;
    private int itemId;
    
    private List<Integer> titanBattleInfo = new ArrayList<>();
   	private List<Integer> titanSkinInfo = new ArrayList<>();
   	private List<Integer> titanPowerList = Lists.newArrayList();
    private int fighterPower;
    private List<Integer> fighterBattleInfo = Lists.newArrayList();
    private int fighterAdvanceLevel = -1;
    private int fighterSkinGid = 0;
    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.soldiers = GameUtility.parseTypeCountStringToMap(rs.getString("soldiers"));
        this.techs = GameUtility.convertStringToList(rs.getString("techs"), Integer.class);
        this.joinTime = rs.getLong("join_time");
        this.battled = rs.getBoolean("battled");
        this.serverId = rs.getInt("server_id");
        this.actId = rs.getLong("act_id");
        this.nodeId = rs.getInt("node_id");
        this.buffList = GameUtility.convertStringToList(rs.getString("buff_list"), Integer.class);
        this.useUser = rs.getLong("use_user");
        this.itemId = rs.getInt("item_id");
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
        return new String[] { "id", "user_id", "alliance_id", "soldiers", "techs", "join_time", "battled", "server_id",
                 "act_id", "node_id", "buff_list",  "use_user", "item_id", "titan_battle_info", "titan_skin_info", "titan_power_list", "fighter_power", "fighter_battle_info", "fighter_advance_level", "fighter_skin_gid" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.allianceId, GameUtility.parseTypeCountMapToString(this.soldiers), GameUtility.convertListToString(this.techs), this.joinTime, this.battled,
                this.serverId, this.actId, this.nodeId, GameUtility.convertListToString(this.buffList), this.useUser, this.itemId, listIntToString(this.titanBattleInfo),
                listIntToString(this.titanSkinInfo),GameUtility.convertListToString(this.titanPowerList), fighterPower, listIntToString(this.fighterBattleInfo), fighterAdvanceLevel, fighterSkinGid };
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

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public Map<Integer, Integer> getSoldiers() {
        return Maps.newHashMap(soldiers);
    }

    public List<Integer> getTechs() {
        return Lists.newArrayList(techs);
    }

    public long getJoinTime() {
        return joinTime;
    }

    public ValleyFormation setId(long id) {
        this.id = id;
        return this;
    }

    public ValleyFormation setUserId(long userId) {
        this.userId = userId;
        return this;
    }

    public ValleyFormation setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public ValleyFormation setSoldiers(Map<Integer, Integer> soldiers) {
        this.soldiers = soldiers;
        return this;
    }

    public ValleyFormation setTechs(List<Integer> techs) {
        this.techs = techs;
        return this;
    }

    public ValleyFormation setJoinTime(long joinTime) {
        this.joinTime = joinTime;
        return this;
    }

    public boolean isBattled() {
        return battled;
    }

    public ValleyFormation setBattled(boolean battled) {
        this.battled = battled;
        return this;
    }

    public int getServerId() {
        return serverId;
    }

    public ValleyFormation setServerId(int serverId) {
        this.serverId = serverId;
        return this;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }



    public long getActId() {
        return actId;
    }

    public void setActId(long actId) {
        this.actId = actId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public ViewFormation toView() {
        ViewFormation view = new ViewFormation();
        view.nodeId = this.nodeId;
        view.userId = this.userId;
        view.soldiers = GameUtility.convertMapToIntList(this.soldiers);
        view.titanSkinInfo = this.titanSkinInfo;
        return view;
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

    public long getUseUser() {
        return useUser;
    }

    public void setUseUser(long useUser) {
        this.useUser = useUser;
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

    public int getFighterPower() {
        return fighterPower;
    }

    public void setFighterPower(int fighterPower) {
        this.fighterPower = fighterPower;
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