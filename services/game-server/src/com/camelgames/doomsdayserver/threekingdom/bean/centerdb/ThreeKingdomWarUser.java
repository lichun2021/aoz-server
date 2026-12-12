package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.threekingdom.TKDiceBuffConf;
import com.camelgames.doomsdayserver.service.LoggerService;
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
 * 三国争霸玩家积分数据
 */
@CacheAnnotation(prefix = "three_kingdom_war_user_")
public class ThreeKingdomWarUser extends EntryObject implements SqlObject, Comparable<Object> {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "three_kingdom_war_user";

    private long id;
    private long activityId;
    private long warId;
    private long userId;
    private long allianceId;
    private int serverId;
    private long score = 0;
    private Map<Integer, Integer> killSoliders = Maps.newHashMap();

    private Map<Integer, Integer> oldSoliders = Maps.newHashMap();
    private Map<Integer, Integer> newSoliders = Maps.newHashMap();
    private List<Integer> techs = Lists.newArrayList();
    private int spyCount = 0;
    private long operateNodeId = 0;//defendAllianceId * 1000 + nodeId 
    private int itemId;
    private int itemLevel;
    private int openDiceCount;
    // 历史最高连杀次数
    private long maxWinCountUpdateTime;
    private int maxWinCount;
    private int winCount;
	private int stormItemCount;
	private int reviveCount;
    
	private List<Integer> titanBattleInfo = new ArrayList<>();
	private List<Integer> titanSkinInfo = new ArrayList<>();
	private List<Integer> buffList = Lists.newArrayList();
	private List<Integer> diceBuffGids = Lists.newArrayList();
	private List<Integer> titanPowerList = Lists.newArrayList();

    private int fighterPower;
    private List<Integer> fighterBattleInfo = Lists.newArrayList();
    private int fighterAdvanceLevel;
    private int fighterSkinGid;

	private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.activityId = rs.getLong("activity_id");
        this.warId = rs.getLong("war_id");
        this.userId = rs.getLong("user_id");
        this.allianceId = rs.getLong("alliance_id");
        this.serverId = rs.getInt("server_id");
        this.score = rs.getLong("score");
        this.killSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("kill_sol"));

        this.oldSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("old_sol"));
        this.newSoliders = GameUtility.parseTypeCountStringToMap(rs.getString("new_sol"));
        this.techs = GameUtility.convertStringToList(rs.getString("techs"), Integer.class);
        this.spyCount = rs.getInt("spy_count");
        this.operateNodeId = rs.getLong("operate_node_id");
        this.itemId = rs.getInt("item_id");
        this.itemLevel = rs.getInt("item_level");
        this.openDiceCount = rs.getInt("open_dice_count");
        this.maxWinCountUpdateTime = rs.getLong("max_win_count_update_time");
        this.maxWinCount = rs.getInt("max_win_count");
        this.winCount = rs.getInt("win_count");
        this.stormItemCount = rs.getInt("storm_item_count");
        this.reviveCount = rs.getInt("revive_count");
        titanBattleInfo = parseTitanBattleInfo(rs.getString("titan_battle_info"));
        titanSkinInfo = GameUtility.convertStringToList(rs.getString("titan_skin_info"), Integer.class);
        this.buffList = GameUtility.convertStringToList(rs.getString("buff_list"), Integer.class);
        this.diceBuffGids = GameUtility.convertStringToList(rs.getString("dice_buff_gids"), Integer.class);
        titanPowerList = GameUtility.convertStringToList(rs.getString("titan_power_list"), Integer.class);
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
        return new String[] { "id", "activity_id", "war_id", "user_id", "alliance_id", "server_id", "score", "kill_sol", "old_sol", "new_sol", "techs", 
                "spy_count", "operate_node_id",  "item_id", "item_level" ,"open_dice_count","max_win_count_update_time","max_win_count","win_count","storm_item_count","revive_count","titan_battle_info",
                "titan_skin_info","buff_list","dice_buff_gids", "titan_power_list", "fighter_power", "fighter_battle_info", "fighter_advance_level", "fighter_skin_gid"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.activityId,this.warId, this.userId, this.allianceId, this.serverId, score, GameUtility.parseTypeCountMapToString(this.killSoliders), GameUtility
                .parseTypeCountMapToString(this.oldSoliders), GameUtility.parseTypeCountMapToString(this.newSoliders), GameUtility.convertListToString(this.techs), this.spyCount, this.operateNodeId, this.itemId, this.itemLevel,this.openDiceCount,this.maxWinCountUpdateTime, this.maxWinCount, this.winCount,this.stormItemCount,this.reviveCount,
                listIntToString(this.titanBattleInfo), listIntToString(this.titanSkinInfo),GameUtility.convertListToString(this.buffList),
                GameUtility.convertListToString(this.diceBuffGids),GameUtility.convertListToString(this.titanPowerList), this.fighterPower, listIntToString(this.fighterBattleInfo), this.fighterAdvanceLevel, this.fighterSkinGid};
    }

    public long getActivityId() {
		return activityId;
	}

	public void setActivityId(long activityId) {
		this.activityId = activityId;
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
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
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

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }


    public Map<Integer, Integer> getKillSoliders() {
        return killSoliders;
    }


    public void setKillSoliders(Map<Integer, Integer> killSoliders) {
        this.killSoliders = killSoliders;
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


    public void setOldSoliders(Map<Integer, Integer> oldSoliders) {
        this.oldSoliders = oldSoliders;
    }

    public void setNewSoliders(Map<Integer, Integer> newSoliders) {
        this.newSoliders = newSoliders;
    }

    public void setTechs(List<Integer> techs) {
        this.techs = techs;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public boolean hasEnoughSolider(Map<Integer, Integer> checkSoliderMap) {
    	if(checkSoliderMap.isEmpty())
    		return false;
        for (int gid : checkSoliderMap.keySet()) {
            int useCnt = checkSoliderMap.get(gid);
            int curCnt = this.newSoliders.containsKey(gid) ? this.newSoliders.get(gid) : 0;
            if (useCnt > curCnt) {
            	LoggerService.debug("hasEnoughSolider false gid :{},useCnt:{},curCnt:{}",gid,useCnt,curCnt);
                return false;
            }
        }
        return true;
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
            if(addCnt > 0) {
            	this.newSoliders.put(gid, addCnt);
            }else {
				LoggerService.debug("tkwaruser addSolider is 0 user:{} gid:{}",userId,gid);
			}
            
        }
    }

    public void setSolider(Map<Integer, Integer> addSoliderMap) {

        this.newSoliders = addSoliderMap;
    }

    public int getSpyCount() {
        return spyCount;
    }

    public void setSpyCount(int spyCount) {
        this.spyCount = spyCount;
    }

    public long getOperateNodeId() {
        return operateNodeId;
    }

    public void setOperateNodeId(long operateNodeId) {
        this.operateNodeId = operateNodeId;
    }

    public long getMaxWinCountUpdateTime() {
        return maxWinCountUpdateTime;
    }

    public void setMaxWinCountUpdateTime(long maxWinCountUpdateTime) {
        this.maxWinCountUpdateTime = maxWinCountUpdateTime;
    }

    public int getMaxWinCount() {
        return maxWinCount;
    }

    public void setMaxWinCount(int maxWinCount) {
        this.maxWinCount = maxWinCount;
    }

    public int getWinCount() {
		return winCount;
	}

	public void setWinCount(int winCount) {
		this.winCount = winCount;
        if (this.winCount > this.maxWinCount) {
            this.maxWinCount = this.winCount;
            this.maxWinCountUpdateTime = Time.nowLong();
        }
	}

	public int getStormItemCount() {
		return stormItemCount;
	}

	public void setStormItemCount(int stormItemCount) {
		this.stormItemCount = stormItemCount;
	}

    public void addKillSoliders(Map<Integer, Integer> addSoliderMap) {
        for (int gid : addSoliderMap.keySet()) {
            int addCnt = addSoliderMap.get(gid);
            this.score += addCnt;
            addCnt += this.killSoliders.containsKey(gid) ? this.killSoliders.get(gid) : 0;
            this.killSoliders.put(gid, addCnt);
        }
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

    private List<Integer> parseBattleInfo(String s) {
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
	
	public List<Integer> getBuffList() {
		return buffList;
	}

	public void setBuffList(List<Integer> buffList) {
		this.buffList = buffList;
	}
	
	public List<Integer> getDiceBuffGids() {
		return diceBuffGids;
	}

	public void setDiceBuffGids(List<Integer> diceBuffGids) {
		this.diceBuffGids = diceBuffGids;
	}
	
	public int getOpenDiceCount() {
		return openDiceCount;
	}

	public void setOpenDiceCount(int openDiceCount) {
		this.openDiceCount = openDiceCount;
	}
	
	public int getReviveCount() {
		return reviveCount;
	}

	public void setReviveCount(int reviveCount) {
		this.reviveCount = reviveCount;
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

    public void setFighterBattleInfo(List<Integer> fighterBattleInfo) {
        this.fighterBattleInfo = fighterBattleInfo;
    }

    public boolean isArmyFull() {
		return WarriorConfManager.getInstance().getWarriorPopulation(newSoliders) >= WarriorConfManager.getInstance().getWarriorPopulation(oldSoliders);
	}
	
	public int getKillSoliderPop() {
		int pop = 0;
		if(killSoliders != null) {
			pop = WarriorConfManager.getInstance().getWarriorPopulation(killSoliders);
		}
		
		return pop;
	}

    public long getAllPop() {
        long pop = 0;
        if(newSoliders != null) {
            pop = WarriorConfManager.getInstance().getWarriorPopulation(newSoliders);
        }

        return pop;
    }

	 @Override
	 public int compareTo(Object o) {
		ThreeKingdomWarUser warUser = (ThreeKingdomWarUser) o;
        double dValue = warUser.getKillSoliderPop() - this.getKillSoliderPop();
        if (dValue > 0) {
            return 1;
        } else if (dValue < 0) {
            return -1;
        } else {
            long idDvalue = warUser.getUserId() - this.getUserId();
            if (idDvalue > 0) {
                return 1;
            } else
                return -1;
            } 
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
	 
	 public double getDiceBuffAddSoldierRate() {
		 double rate = 0;
		 if(diceBuffGids.size() > 0) {
			 for(Integer gid : diceBuffGids) {
				 if(GlobalType.isTkDiceBuffAdd(gid)) {
					 TKDiceBuffConf conf = ConfigManager.getInstance().getTkDiceBuffConfMap().get(gid);
					 rate += conf.getEffect().get(1) * 0.001d;
				 }
			 }
		 }
		 
		 return rate;
	 }
	 
	 public int getMaxSoldierPop() {
		 int population = WarriorConfManager.getInstance().getWarriorPopulation(oldSoliders);
		 double rate = getDiceBuffAddSoldierRate();
		 population = (int)(population * (1 + rate));
		 
		 return population;
	 }
	 
	 public Map<Integer, Integer> getDiceBuffEffects(){
		 Map<Integer,Integer> diceBuffEffectsMap = Maps.newHashMap();
		 
		 for(int i = 0;i< diceBuffGids.size();i+=2) {
			 int buffGid = diceBuffGids.get(i+1);
			 if(GlobalType.isTkDiceBuffAdd(buffGid) || GlobalType.isTkDiceBuffHeal(buffGid)) {
				 continue;
			 }
			 TKDiceBuffConf conf = ConfigManager.getInstance().getTkDiceBuffConfMap().get(buffGid);
			 List<Integer> effects = conf.getEffect();
			 GameUtility.addAnyValue(diceBuffEffectsMap, effects);
		 }
		 
		 return diceBuffEffectsMap;
	 }
}