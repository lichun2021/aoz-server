package com.camelgames.doomsdayserver.bean.mail;

import java.io.Serializable;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.alibaba.fastjson.annotation.JSONField;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class PvpUser implements Serializable {
    private static final long serialVersionUID = -6046335111944522785L;

    @JSONField(name = "uid")
    private long userId;

    @JSONField(name = "p")
    private int powerLose; // 下发给客户端数值取负数

    @JSONField(name = "r")
    private List<Integer> resource = Lists.newArrayList(); // 玩家自己获得或损失的资源，可以为正，0，负

    @JSONField(name = "s")
    private Map<Integer, Integer> survivals = Maps.newHashMap();

    @JSONField(name = "d")
    private Map<Integer, Integer> deaths = Maps.newHashMap();

    @JSONField(name = "w")
    private Map<Integer, Integer> wounded = Maps.newHashMap();

    @JSONField(name = "k")
    private Map<Integer, Integer> kills = Maps.newHashMap();

    @JSONField(name = "kp")
    private Map<Integer, Integer> killsPop = Maps.newHashMap();
    
    @JSONField(name = "tscm")
    private Map<Integer, Integer> titanStaminaCostMap = Maps.newHashMap();

	@JSONField(name = "t")
    private List<Integer> techs = Lists.newArrayList();

    @JSONField(name = "tbi")
    private List<Integer> titanBattleInfo = Lists.newArrayList();

    @JSONField(name = "tsi")
    private List<Integer> titanSkinInfo = Lists.newArrayList();

    @JSONField(name = "fbi")
    private List<Integer> fightBattleInfo = Lists.newArrayList();

    @JSONField(name = "n")
    private Long nodeId = 0L;
    
    //地格争夺用 上面的nodeid通用的 都和x y相关地格的特殊处理
    @JSONField(name = "sur_nid")
    private Long survivalNodeId = 0L;

	@JSONField(name = "aid")
    private Long allianceId = -1L;

    @JSONField(name = "dif")
    private Integer difficulty;

    @JSONField(name = "tid")
    private long troopId;

    @JSONField(name = "fd")
    private int fullData = 0;

    @JSONField(name = "un")
    private String userName = "";

    @JSONField(name = "us")
    private long userSysIcon = 0l;

    @JSONField(name = "uc")
    private long userCusIcon = 0l;

    @JSONField(name = "afn")
    private String allianceFullName = "";

    @JSONField(name = "asn")
    private String allianceShortName = "";

    @JSONField(name = "af")
    private String allianceFlag = "";
    
    @JSONField(name = "ib")
    private int iconBox = 0;
    
    @JSONField(name = "x")
    private int nodex = -1;

    @JSONField(name = "y")
    private int nodey = -1;

    @JSONField(name = "si")
    private int serverId = -1;

    @JSONField(name = "v1")
    private int legendV1 = -1;

    @JSONField(name = "v2")
    private int legendV2 = -1;

    @JSONField(name = "v3")
    private int legendV3 = -1;

    @JSONField(name = "v4")
    private int legendV4 = -1;

    @JSONField(name = "v5")
    private int legendV5 = -1;
    
    @JSONField(name = "statues")
    public String statues = "";
    
    @JSONField(name = "bvui")
    private List<Integer> battleValleyUseItem = Lists.newArrayList(); // 勇者峡谷专用
    
    @JSONField(name = "btkui")
    private List<Integer> battleTkUseItem = Lists.newArrayList(); // 三国争霸专用
    
    @JSONField(name = "inherit_count")
    public Integer inheritCount;//传承之力次数
    
	@JSONField(name = "focus_count")
    public Integer focusCount;//集群攻击次数
	
	@JSONField(name = "siuc")
	public Integer stormItemUseCount;//能量风暴道具使用次数
	
	@JSONField(name = "d_b_g")
	public List<Integer> diceBuffGids = Lists.newArrayList();//幸运骰子增加的buff
	
	@JSONField(name = "royal_i_gids")
	public List<Integer> royalItemGids = Lists.newArrayList();//吃鸡道具，
	
	@JSONField(name = "survival_i_gids")
	public List<Integer> survivalItemGids = Lists.newArrayList();//地格道具，
	
	@JSONField(name = "s_n_bfs")
    public List<Integer> survivalNodeBuffs = Lists.newArrayList();//地格争夺格子上的buff
	
	@JSONField(name = "ew_i_gids")
	public List<Integer> expeditionItemGids = Lists.newArrayList();//远征道具，
	
	@JSONField(name = "ew_b_buffs")
	public List<Integer> expeditionBattleBuffs = Lists.newArrayList();//远征战斗buff,战报显示用
	

	public long getUserId() {
        return userId;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public int getPowerLose() {
        return powerLose;
    }

    public void setPowerLose(int powerLose) {
        this.powerLose = powerLose;
    }

    public List<Integer> getResource() {
        return resource;
    }

    public void setResource(List<Integer> resource) {
        this.resource = resource;
    }

    public Map<Integer, Integer> getSurvivals() {
        return survivals;
    }

    public void setSurvivals(Map<Integer, Integer> survivals) {
        this.survivals = survivals;
    }

    public Map<Integer, Integer> getDeaths() {
        return deaths;
    }

    public void setDeaths(Map<Integer, Integer> deaths) {
        this.deaths = deaths;
    }

    public Map<Integer, Integer> getWounded() {
        return wounded;
    }

    public void setWounded(Map<Integer, Integer> wounded) {
        this.wounded = wounded;
    }

    public Map<Integer, Integer> getKills() {
        return kills;
    }

    public void setKills(Map<Integer, Integer> kills) {
        this.kills = kills;
    }

    public Map<Integer, Integer> getKillsPop() {
        return killsPop;
    }

    public void setKillsPop(Map<Integer, Integer> killsPop) {
        this.killsPop = killsPop;
    }

    public List<Integer> getTechs() {
        return techs;
    }

    public void setTechs(List<Integer> techs) {
        this.techs = techs;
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

    public List<Integer> getFightBattleInfo() {
        return fightBattleInfo;
    }

    public void setFightBattleInfo(List<Integer> fightBattleInfo) {
        this.fightBattleInfo = fightBattleInfo;
    }

    public void addSurvived(Map<Integer, Integer> map) {
        this.survivals.putAll(submap(map));
    }

    public void addDeath(Map<Integer, Integer> map) {
        this.deaths.putAll(submap(map));
    }

    public void addWounded(Map<Integer, Integer> map) {
        this.wounded.putAll(submap(map));
    }

    public void addKill(Map<Integer, Integer> map) {
        this.kills.putAll(submap(map));
    }

    public void addKillPop(Map<Integer, Integer> map) {
        this.killsPop.putAll(submap(map));
    }

    private Map<Integer, Integer> submap(Map<Integer, Integer> map) {
        Map<Integer, Integer> ret = Maps.newHashMap();
        if (map != null)
            for (Entry<Integer, Integer> ent : map.entrySet()) {
                if (ent.getValue() != 0)
                    ret.put(ent.getKey(), ent.getValue());
            }
        return ret;
    }

    public Long getNodeId() {
        return nodeId;
    }

    public void setNodeId(Long nodeId) {
        this.nodeId = nodeId;
    }
    
    public Long getSurvivalNodeId() {
		return survivalNodeId;
	}

	public void setSurvivalNodeId(Long survivalNodeId) {
		this.survivalNodeId = survivalNodeId;
	}


    public Long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(Long allianceId) {
        this.allianceId = allianceId;
    }

    public Integer getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(Integer difficulty) {
        this.difficulty = difficulty;
    }

    public void setTroopId(long troopId2) {
        this.troopId = troopId2;
    }

    public long getTroopId() {
        return this.troopId;
    }

    public int getFullData() {
        return fullData;
    }

    public String getUserName() {
        return userName;
    }

    public long getUserSysIcon() {
        return userSysIcon;
    }

    public long getUserCusIcon() {
        return userCusIcon;
    }

    public String getAllianceFullName() {
        return allianceFullName;
    }

    public String getAllianceFlag() {
        return allianceFlag;
    }

    public void setFullData(int fullData) {
        this.fullData = fullData;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setUserSysIcon(long userSysIcon) {
        this.userSysIcon = userSysIcon;
    }

    public void setUserCusIcon(long userCusIcon) {
        this.userCusIcon = userCusIcon;
    }

    public void setAllianceFullName(String allianceFullName) {
        this.allianceFullName = allianceFullName;
    }

    public void setAllianceFlag(String allianceFlag) {
        this.allianceFlag = allianceFlag;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public void setAllianceShortName(String allianceShortName) {
        this.allianceShortName = allianceShortName;
    }
    
    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

    
    public void setNodex(int nodex) {
        this.nodex = nodex;
    }

    public void setNodey(int nodey) {
        this.nodey = nodey;
    }
    
    public int getNodex() {
        return nodex;
    }

    public int getNodey() {
        return nodey;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getLegendV1() {
        return legendV1;
    }

    public int getLegendV2() {
        return legendV2;
    }

    public int getLegendV3() {
        return legendV3;
    }

    public int getLegendV4() {
        return legendV4;
    }

    public int getLegendV5() {
        return legendV5;
    }

    public void setLegendV1(int legendV1) {
        this.legendV1 = legendV1;
    }

    public void setLegendV2(int legendV2) {
        this.legendV2 = legendV2;
    }

    public void setLegendV3(int legendV3) {
        this.legendV3 = legendV3;
    }

    public void setLegendV4(int legendV4) {
        this.legendV4 = legendV4;
    }

    public void setLegendV5(int legendV5) {
        this.legendV5 = legendV5;
    }
    
    public String getStatues() {
        return statues;
    }

    public void setStatues(String statues) {
        this.statues = statues;
    }
    
    public Map<Integer, Integer> getTitanStaminaCostMap() {
		return titanStaminaCostMap;
	}

	public void setTitanStaminaCostMap(Map<Integer, Integer> titanStaminaCostMap) {
		this.titanStaminaCostMap = titanStaminaCostMap;
	}
	
	public List<Integer> getBattleValleyUseItem() {
	    return battleValleyUseItem;
    }

    public void setBattleValleyUseItem(List<Integer> battleValleyUseItem) {
        this.battleValleyUseItem = battleValleyUseItem;
    }
    
    public List<Integer> getBattleTkUseItem() {
	    return battleTkUseItem;
    }

    public void setBattleTkUseItem(List<Integer> battleTkUseItem) {
        this.battleTkUseItem = battleTkUseItem;
    }
    
    public Integer getInheritCount() {
		return inheritCount;
	}

	public void setInheritCount(Integer inheritCount) {
		this.inheritCount = inheritCount;
	}

	public Integer getFocusCount() {
		return focusCount;
	}

	public void setFocusCount(Integer focusCount) {
		this.focusCount = focusCount;
	}
	
	public List<Integer> getDiceBuffGids() {
		return diceBuffGids;
	}

	public void setDiceBuffGids(List<Integer> diceBuffGids) {
		this.diceBuffGids = diceBuffGids;
	}
	
	public Integer getStormItemUseCount() {
		return stormItemUseCount;
	}

	public void setStormItemUseCount(Integer stormItemUseCount) {
		this.stormItemUseCount = stormItemUseCount;
	}
	
	public List<Integer> getRoyalItemGids() {
		return royalItemGids;
	}

	public void setRoyalItemGids(List<Integer> royalItemGids) {
		this.royalItemGids = royalItemGids;
	}
	
	public List<Integer> getSurvivalItemGids() {
		return survivalItemGids;
	}

	public List<Integer> getSurvivalNodeBuffs() {
		return survivalNodeBuffs;
	}
	
	public List<Integer> getExpeditionItemGids() {
		return expeditionItemGids;
	}
}
