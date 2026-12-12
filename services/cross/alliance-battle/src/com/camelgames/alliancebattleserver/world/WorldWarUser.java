package com.camelgames.alliancebattleserver.world;

import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.bean.CrossUser;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WorldWarUser {
    public long userId;
    private String name;
    private long allianceId;
    private String allianceName;
    private String allianceShortName;
    private List<Integer> techs;
    private int serverId;
    private int kingdomGid;
    private long cusIcon;
    private long icon;
    private String petName = "";
    private List<Integer> magics = Lists.newArrayList();
    private List<Integer> titanBattleInfo = Lists.newArrayList();
    private List<Integer> titanSkinBattleInfo = Lists.newArrayList();
    private List<Integer> armamentBattleInfo = Lists.newArrayList();
    private Map<Integer, List<Integer>> fighterTech = Maps.newHashMap();
	private Map<Integer, List<Integer>> fighterBattleInfo = Maps.newHashMap();

    private Map<Integer, Integer> fighterAdvanceLevels = Maps.newHashMap();
    private Map<Integer, Integer> fighterSkinGids = Maps.newHashMap();

	public WorldWarUser() {

    }

    public int getKingdomGid() {
        return kingdomGid;
    }

    public long getCustomIcon() {
        return cusIcon;
    }

    public WorldWarUser(CrossUser user, CrossUserArmy army, CrossAlliance alliance) {
        this.userId = user.getId();
        this.allianceId = user.getAllianceId();
        this.name = user.getName();
        if (army != null) {
            this.techs = army.getTechsList();
        }
        this.serverId = user.getServerId();
        this.allianceName = alliance.getName();
        this.allianceShortName = alliance.getShortName();
        this.kingdomGid = user.getKingdomMemberGid();
        this.cusIcon = user.getCustomIcon();
        this.icon = user.getSystemIcon();
        if(army != null) {
        	this.titanBattleInfo = army.getTitanBattleInfo();
        	this.titanSkinBattleInfo = army.getTitanSkinBattleInfo();
        	this.armamentBattleInfo = army.getArmamentBattleInfo();
            this.fighterTech = parseFighterEffect(army.getFighterTech());
            this.fighterBattleInfo = parseFighterEffect(army.getFighterBattleInfo());
            this.fighterAdvanceLevels = parseFighterAdvanceLevel(army.getFighterAdvanceLevel());
            this.fighterSkinGids = parseFighterSkinGids(army.getFighterSkinGid());
        }
    }

    public Map<Integer, List<Integer>> parseFighterEffect(List<Integer> effect) {
        Map<Integer, List<Integer>> fighterEffect = Maps.newHashMap();
        List<Integer> effectInfo = null;
        if (effect != null) {
            for (int v : effect) {
                if (v == -100) {
                    effectInfo = null;
                } else if (effectInfo == null) {
                    effectInfo = new ArrayList<Integer>();
                    fighterEffect.put(v, effectInfo);
                } else {
                    effectInfo.add(v);
                }
            }
        }
        return fighterEffect;
    }

    public Map<Integer, Integer> parseFighterAdvanceLevel(List<Integer> levels) {
        Map<Integer, Integer> fighterLevels = Maps.newHashMap();
        if (levels != null) {
            for (int i = 0; i < levels.size(); i += 2) {
                fighterLevels.put(levels.get(i), levels.get(i + 1));
            }
        }
        return fighterLevels;
    }

    private Map<Integer, Integer> parseFighterSkinGids(List<Integer> levels) {
        Map<Integer, Integer> fighterSkinGids = Maps.newHashMap();
        if (levels != null) {
            for (int i = 0; i < levels.size(); i += 2) {
                fighterSkinGids.put(levels.get(i), levels.get(i + 1));
            }
        }
        return fighterSkinGids;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public String getName() {
        return name;
    }

    public long getId() {
        return userId;
    }

    public static String getKey(long uid) {
        return WorldWarUser.class.getSimpleName() + "_" + uid;
    }

    public List<Integer> getTechs() {
        return techs;
    }

    public int getServerId() {
        return serverId;
    }

    public String getAllianceShortName() {
        return allianceShortName;
    }

    public String getAllianceName() {
        return allianceName;
    }

    public long getCusIcon() {
        return cusIcon;
    }

    public long getIcon() {
        return icon;
    }

    public void setTech(List<Integer> techs) {
        this.techs = techs;
    }

    public String getPetName() {
        return petName;
    }

    public List<Integer> getMagics() {
        return magics;
    }

    public void setMagics(List<Integer> magics) {
        this.magics = magics;
    }
    
    public List<Integer> getTitanBattleInfo() {
		return titanBattleInfo;
	}
    
	public void setTitanBattleInfo(List<Integer> titanBattleInfo) {
		this.titanBattleInfo = titanBattleInfo;
	}
	
	public List<Integer> getTitanSkinBattleInfo() {
		return titanSkinBattleInfo;
	}
	
	public void setTitanSkinBattleInfo(List<Integer> titanSkinBattleInfo) {
		this.titanSkinBattleInfo = titanSkinBattleInfo;
	}

	public List<Integer> getArmamentBattleInfo() {
		return armamentBattleInfo;
	}

	public void setArmamentBattleInfo(List<Integer> armamentBattleInfo) {
		this.armamentBattleInfo = armamentBattleInfo;
	}

    public List<Integer> getFighterTech(int fighterNumber) {
        List<Integer> fighterTech = Lists.newArrayList();
        if (this.fighterTech.containsKey(fighterNumber)) {
            fighterTech.addAll(this.fighterTech.get(fighterNumber));
        }
        return fighterTech;
    }

    public List<Integer> getFighterBattleInfo(int fighterNumber) {
        List<Integer> fighterBattleInfo = Lists.newArrayList();
        if (this.fighterBattleInfo.containsKey(fighterNumber)) {
            fighterBattleInfo.addAll(this.fighterBattleInfo.get(fighterNumber));
        }
        return fighterBattleInfo;
    }

    public Integer getFighterAdvanceLevel(int fightNumber) {
        if (this.fighterAdvanceLevels.containsKey(fightNumber)) {
            return this.fighterAdvanceLevels.get(fightNumber);
        }
        return -1;
    }
    
    public Map<Integer, Integer> getFighterAdvanceLevels() {
		return fighterAdvanceLevels;
	}

	public void setFighterAdvanceLevels(Map<Integer, Integer> fighterAdvanceLevels) {
		this.fighterAdvanceLevels = fighterAdvanceLevels;
	}

    public Integer getFighterSkinGid(int fightNumber) {
        if (this.fighterSkinGids.containsKey(fightNumber)) {
            return this.fighterSkinGids.get(fightNumber);
        }
        return 0;
    }

    public void setFighterSkinGids(Map<Integer, Integer> fighterSkinGids) {
        this.fighterSkinGids = fighterSkinGids;
    }
    
    public Map<Integer, List<Integer>> getFighterTech() {
		return fighterTech;
	}

	public void setFighterTech(Map<Integer, List<Integer>> fighterTech) {
		this.fighterTech = fighterTech;
	}

	public Map<Integer, List<Integer>> getFighterBattleInfo() {
		return fighterBattleInfo;
	}

	public void setFighterBattleInfo(Map<Integer, List<Integer>> fighterBattleInfo) {
		this.fighterBattleInfo = fighterBattleInfo;
	}
}
