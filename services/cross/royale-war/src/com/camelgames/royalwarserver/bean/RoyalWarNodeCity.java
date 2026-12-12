package com.camelgames.royalwarserver.bean;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

@CacheAnnotation(prefix = "royal_war_node_city")
public class RoyalWarNodeCity extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -7120254335691776996L;

    private static TypeReference<List<SpyHero>> heroListType = new TypeReference<List<SpyHero>>(){
    };

    private static TypeReference<List<SpyEquip>> equipListType = new TypeReference<List<SpyEquip>>(){
    };

    private static TypeReference<List<SpyTitan>> titanListType = new TypeReference<List<SpyTitan>>(){
    };

    private static TypeReference<List<SpyFighter>> fighterListType = new TypeReference<List<SpyFighter>>() {
    };

    public static int InitWallHp = 1000;
    public static int LoseWallHp = 5;

    public static final String EntryTableName = "royal_war_node_city";
    public static final long NoneCityNodeId = -1;

    private long userId;
    private long warId;
    private int battleField;
    private long nodeId = NoneCityNodeId;
    private int maxHp;
    private int curHp;
    private int cityLevel;
    private int towerLevel;
    private int maxReinforce;
    private int maxRallyTroop;
    private int maxRallySolider;
    private Map<Integer, Integer> buffs = Maps.newHashMap();
    private List<Integer> academyTechs = Lists.newArrayList();
    private List<Integer> userTechs = Lists.newArrayList();
    private List<Integer> equipTechs = Lists.newArrayList();
    private List<Integer> badgeTechs = Lists.newArrayList();
    private List<Integer> magics = Lists.newArrayList();
    private int cityEffect;
    private int cityDecorationEffect;
    private int marchEffect;
    private String petName;
    private int petGid;
    private int petAdvanceLevel;
    private Map<Integer, Integer> petSkill = Maps.newHashMap();
    private long petTroopId;
    private List<Integer> artifacts = Lists.newArrayList();
    private List<Integer> excellentEquips = Lists.newArrayList();
    private String statues = "";
    private List<SpyHero> heros = Lists.newArrayList();//玩家的英雄
    private List<SpyEquip> equips = Lists.newArrayList();//玩家的装备（带外设的）
    private List<SpyTitan> titans = Lists.newArrayList();//玩家的泰坦
    private List<SpyFighter> fighters = Lists.newArrayList();//飞行单位
    private int titleEffect;
    private int nuclearCount;//被核打击次数

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.warId = rs.getLong("war_id");
        this.battleField = rs.getInt("battle_field");
        this.nodeId = rs.getLong("node_id");
        this.maxHp = rs.getInt("max_hp");
        this.curHp = rs.getInt("cur_hp");
        this.cityLevel = rs.getInt("city_level");
        this.towerLevel = rs.getInt("tower_level");
        this.maxReinforce = rs.getInt("max_reinforce");
        this.maxRallyTroop = rs.getInt("max_rally_troop");
        this.maxRallySolider = rs.getInt("max_rally_solider");
        this.buffs = GameUtility.parseTypeCountStringToMap(rs.getString("buffs"));
        this.academyTechs = GameUtility.convertStringToList(rs.getString("academy_techs"), Integer.class);
        this.userTechs = GameUtility.convertStringToList(rs.getString("user_techs"), Integer.class);
        this.equipTechs = GameUtility.convertStringToList(rs.getString("equip_techs"), Integer.class);
        this.badgeTechs = GameUtility.convertStringToList(rs.getString("badge_techs"), Integer.class);
        this.magics = GameUtility.convertStringToList(rs.getString("magics"), Integer.class);
        this.cityEffect = rs.getInt("city_effect");
        this.cityDecorationEffect = rs.getInt("city_decoration_effect");
        this.marchEffect = rs.getInt("march_effect");
        this.petName = rs.getString("pet_name");
        this.petGid = rs.getInt("pet_gid");
        this.petAdvanceLevel = rs.getInt("pet_advance_level");
        this.petSkill = GameUtility.parseTypeCountStringToMap(rs.getString("pet_skill"));
        this.petTroopId = rs.getLong("pet_troop_id");
        this.artifacts = GameUtility.convertStringToList(rs.getString("artifacts"), Integer.class);
        this.excellentEquips = GameUtility.convertStringToList(rs.getString("excellent_equips"), Integer.class);
        this.statues = rs.getString("statues");
        this.heros = JSON.parseObject(rs.getString("heros"), heroListType);
        this.equips = JSON.parseObject(rs.getString("equips"), equipListType);
        this.titans = JSON.parseObject(rs.getString("titans"), titanListType);
        this.fighters = JSON.parseObject(rs.getString("fighters"), fighterListType);
        this.titleEffect = rs.getInt("title_effect");
        this.nuclearCount = rs.getInt("nuclear_count");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "war_id", "battle_field", "node_id", "max_hp", "cur_hp", "city_level", "tower_level", "max_reinforce", "max_rally_troop", "max_rally_solider", "buffs", "academy_techs",
                "user_techs", "equip_techs", "badge_techs", "magics", "city_effect", "city_decoration_effect", "march_effect", "pet_name", "pet_gid", "pet_advance_level", "pet_skill", "pet_troop_id", "artifacts",
                "excellent_equips", "statues","heros","equips","titans" , "fighters", "title_effect","nuclear_count"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.warId, this.battleField, this.nodeId, this.maxHp, this.curHp, this.cityLevel, this.towerLevel, this.maxReinforce, this.maxRallyTroop, this.maxRallySolider, GameUtility
                .parseTypeCountMapToString(this.buffs), GameUtility.convertListToString(this.academyTechs), GameUtility.convertListToString(this.userTechs), GameUtility.convertListToString(
                this.equipTechs), GameUtility.convertListToString(this.badgeTechs), GameUtility.convertListToString(this.magics), this.cityEffect, this.cityDecorationEffect, this.marchEffect, this.petName, this.petGid,
                this.petAdvanceLevel, GameUtility.parseTypeCountMapToString(petSkill), this.petTroopId, GameUtility.convertListToString(this.artifacts), GameUtility.convertListToString(
                this.excellentEquips), this.statues, JSON.toJSONString(this.heros),
                JSON.toJSONString(this.equips),JSON.toJSONString(this.titans) , JSON.toJSONString(this.fighters), this.titleEffect, this.nuclearCount};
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
        return EntryTableName;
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurHp() {
        return curHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public void setCurHp(int curHp) {
        this.curHp = curHp;
    }

    public void resetWallHp() {
        this.curHp = this.maxHp;
    }

    public void damage() {
        this.curHp = (int) Math.max(0, this.curHp - GlobalConf.instance.getLegendWarBurnHp());
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public int getTowerLevel() {
        return towerLevel;
    }

    public void setTowerLevel(int towerLevel) {
        this.towerLevel = towerLevel;
    }

    public int getMaxReinforce() {
        return maxReinforce;
    }

    public void setMaxReinforce(int maxReinforce) {
        this.maxReinforce = maxReinforce;
    }

    public int getMaxRallyTroop() {
        return maxRallyTroop;
    }

    public void setMaxRallyTroop(int maxRallyTroop) {
        this.maxRallyTroop = maxRallyTroop;
    }

    public int getMaxRallySolider() {
        return maxRallySolider;
    }

    public void setMaxRallySolider(int maxRallySolider) {
        this.maxRallySolider = maxRallySolider;
    }

    public Map<Integer, Integer> getBuffs() {
        return Maps.newHashMap(buffs);
    }

    public void setBuffs(Map<Integer, Integer> buffs) {
        this.buffs = buffs;
    }

    public void deltaHp(int hp) {
        this.curHp = Math.min(this.curHp + hp, this.maxHp);
    }

    public boolean isBurning() {
        return this.maxHp > this.curHp;
    }

    public List<Integer> getAcademyTechs() {
        return academyTechs;
    }

    public List<Integer> getUserTechs() {
        return userTechs;
    }

    public List<Integer> getEquipTechs() {
        return equipTechs;
    }

    public List<Integer> getBadgeTechs() {
        return badgeTechs;
    }

    public void setAcademyTechs(List<Integer> academyTechs) {
        this.academyTechs = academyTechs;
    }

    public void setUserTechs(List<Integer> userTechs) {
        this.userTechs = userTechs;
    }

    public void setEquipTechs(List<Integer> equipTechs) {
        this.equipTechs = equipTechs;
    }

    public void setBadgeTechs(List<Integer> badgeTechs) {
        this.badgeTechs = badgeTechs;
    }

    public boolean hasMapCity() {
        return this.nodeId > NoneCityNodeId;
    }

    public void leaveWar() {
        this.nodeId = NoneCityNodeId;
    }

    public List<Integer> getMagics() {
        return magics;
    }

    public void setMagics(List<Integer> magics) {
        this.magics = magics;
    }

    public int getCityEffect() {
        return cityEffect;
    }

    public void setCityEffect(int cityEffect) {
        this.cityEffect = cityEffect;
    }

    public int getCityDecorationEffect() {
        return cityDecorationEffect;
    }

    public void setCityDecorationEffect(int cityDecorationEffect) {
        this.cityDecorationEffect = cityDecorationEffect;
    }

    public int getMarchEffect() {
        return marchEffect;
    }

    public void setMarchEffect(int marchEffect) {
        this.marchEffect = marchEffect;
    }

    public int getPetGid() {
        return petGid;
    }

    public int getPetAdvanceLevel() {
        return petAdvanceLevel;
    }

    public Map<Integer, Integer> getPetSkill() {
        return petSkill;
    }

    public long getPetTroopId() {
        return petTroopId;
    }

    public void setPetGid(int petGid) {
        this.petGid = petGid;
    }

    public void setPetAdvanceLevel(int petAdvanceLevel) {
        this.petAdvanceLevel = petAdvanceLevel;
    }

    public void setPetSkill(Map<Integer, Integer> petSkill) {
        this.petSkill = petSkill;
    }

    public void setPetTroopId(long petTroopId) {
        this.petTroopId = petTroopId;
    }

    public String getPetName() {
        return petName;
    }

    public void setPetName(String petName) {
        this.petName = petName;
    }

    public boolean isPetIdle() {
        return this.petTroopId == 0l;
    }

    public boolean hasPet() {
        return this.petGid > 0;
    }

    public List<Integer> getArtifacts() {
        return artifacts;
    }

    public void setArtifacts(List<Integer> artifacts) {
        this.artifacts = artifacts;
    }

    public List<Integer> getExcellentEquips() {
        return excellentEquips;
    }

    public void setExcellentEquips(List<Integer> excellentEquips) {
        this.excellentEquips = excellentEquips;
    }

    public String getStatues() {
        return statues;
    }

    public void setStatues(String statues) {
        this.statues = statues;
    }

    public List<SpyHero> getHeros() {
        return heros;
    }

    public void setHeros(List<SpyHero> heros) {
        this.heros = heros;
    }

    public List<SpyEquip> getEquips() {
        return equips;
    }

    public void setEquips(List<SpyEquip> equips) {
        this.equips = equips;
    }

    public List<SpyTitan> getTitans() {
        return titans;
    }

    public void setTitans(List<SpyTitan> titans) {
        this.titans = titans;
    }

    public List<SpyFighter> getFighters() {
        return fighters;
    }

    public void setFighters(List<SpyFighter> fighters) {
        this.fighters = fighters;
    }

    public int getTitleEffect() {
        return titleEffect;
    }

    public void setTitleEffect(int titleEffect) {
        this.titleEffect = titleEffect;
    }

    public int getBattleField() {
        return battleField;
    }

    public void setBattleField(int battleField) {
        this.battleField = battleField;
    }
    
    public int getNuclearCount() {
		return nuclearCount;
	}

	public void setNuclearCount(int nuclearCount) {
		this.nuclearCount = nuclearCount;
	}
}
