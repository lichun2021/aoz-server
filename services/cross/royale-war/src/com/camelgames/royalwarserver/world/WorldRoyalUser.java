package com.camelgames.royalwarserver.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.mail.SpyEquip;
import com.camelgames.doomsdayserver.bean.mail.SpyFighter;
import com.camelgames.doomsdayserver.bean.mail.SpyHero;
import com.camelgames.doomsdayserver.bean.mail.SpyTitan;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCityBuff;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class WorldRoyalUser extends WorldRoyalEntity {
    private String name;
    private GameLanguage language;
    private long allianceId = 0;
    private long systemIcon;
    private long customIcon = 0;
    private int serverId;
    private int kingdomMemberGid;
    private int power = 0;
    private int cityLevel;
    private int userLevel;
    private int allianceRank;
    private int lastSyncTime;
    private List<Long> watchingBattleIds = new ArrayList<Long>();
    private long viewportNodeId = -1;
    private long cityNodeId = -1;
    private int towerLevel;
    private int maxHp;
    private int curHp;
    private long shield;
    private long fog;
    private long joinWarId;
    private int joinBattleField;
    private int maxReinforce;
    private int maxRallyTroop;
    private int maxRallySolider;
    private Map<Integer, Integer> buffs = Maps.newHashMap();
    private int winNum;
    private List<Integer> academyTechs = Lists.newArrayList();
    private List<Integer> userTechs = Lists.newArrayList();
    private List<Integer> equipTechs = Lists.newArrayList();
    private List<Integer> badgeTechs = Lists.newArrayList();
    private List<Integer> magics = Lists.newArrayList();
    private int iconBox;
    private int cityEffect;
    private int cityDecorationEffect;
    private int marchEffect;
    private int titleEffect;
    private String petName = "";
    private int petGid;
    private int petAdvanceLevel;
    private Map<Integer, Integer> petSkill = Maps.newHashMap();
    private List<Integer> artifacts = Lists.newArrayList();
    private List<Integer> excellentEquips = Lists.newArrayList();
    private int kingdomHelperGid;
    private String statues = "";

    private List<SpyHero> heros = Lists.newArrayList();//玩家的英雄
    private List<SpyEquip> equips = Lists.newArrayList();//玩家的装备（带外设的）
    private List<SpyTitan> titans = Lists.newArrayList();//玩家的泰坦 侦查用
    private List<SpyFighter> fighters = Lists.newArrayList();
    private int queen;
    private List<Integer> titanSkinInfo = Lists.newArrayList();
    private List<Integer> armamentBattleInfo = Lists.newArrayList();
    private long sendTickerTime;
    private int curOutState; // 当前阶段状态 -1 未参加 0 淘汰 1 晋级
    private int fireworkEffect;//烟花
    private List<ViewCityBuff> itemBuffs = Lists.newArrayList();//核弹喝黑客攻击buff 用于显示在城堡下方
    private int nuclearCount;

	@Override
    protected void copyFrom(WorldRoyalEntity entity) {
        WorldRoyalUser obj = (WorldRoyalUser) entity;
        this.id = obj.id;
        this.warId = obj.warId;
        this.battleField = obj.battleField;
        this.name = obj.name;
        this.language = obj.language;
        this.allianceId = obj.allianceId;
        this.systemIcon = obj.systemIcon;
        this.customIcon = obj.customIcon;
        this.serverId = obj.serverId;
        this.kingdomMemberGid = obj.kingdomMemberGid;
        this.queen = obj.queen;
        this.power = obj.power;
        this.cityLevel = obj.cityLevel;
        this.userLevel = obj.userLevel;
        this.allianceRank = obj.allianceRank;
        this.lastSyncTime = obj.lastSyncTime;
        this.watchingBattleIds = new ArrayList<Long>(obj.watchingBattleIds);
        this.viewportNodeId = obj.viewportNodeId;
        this.cityNodeId = obj.cityNodeId;
        this.towerLevel = obj.towerLevel;
        this.maxHp = obj.maxHp;
        this.curHp = obj.curHp;
        this.shield = obj.shield;
        this.fog = obj.fog;
        this.joinWarId = obj.joinWarId;
        this.joinBattleField = obj.joinBattleField;
        this.maxReinforce = obj.maxReinforce;
        this.maxRallyTroop = obj.maxRallyTroop;
        this.maxRallySolider = obj.maxRallySolider;
        this.buffs = Maps.newHashMap(obj.buffs);
        this.winNum = obj.winNum;
        this.academyTechs = Lists.newArrayList(obj.academyTechs);
        this.userTechs = Lists.newArrayList(obj.userTechs);
        this.equipTechs = Lists.newArrayList(obj.equipTechs);
        this.badgeTechs = Lists.newArrayList(obj.badgeTechs);
//        this.magics = Lists.newArrayList(obj.magics);
        this.iconBox = obj.iconBox;
        this.cityEffect = obj.cityEffect;
        this.cityDecorationEffect = obj.cityDecorationEffect;
        this.marchEffect = obj.marchEffect;
        this.titleEffect = obj.titleEffect;
        this.heros = obj.heros;
        this.equips = obj.equips;
        this.titans = obj.titans;
        this.fighters = obj.fighters;
        this.statues = obj.statues;
        this.titanSkinInfo = obj.titanSkinInfo;
        this.armamentBattleInfo = obj.armamentBattleInfo;
        this.sendTickerTime = obj.sendTickerTime;
        this.fireworkEffect = obj.fireworkEffect;
        this.itemBuffs = obj.itemBuffs;
        this.nuclearCount = obj.nuclearCount;
    }

    public WorldRoyalUser(long userId) {
        this.id = userId;
        this.warId = WorldRoyalEntity.NoWar;
        this.battleField = WorldRoyalEntity.NoBattleField;
    }

    public long getBattleArmySourceId(long warId) {
        // 第三阶段特殊修改 防守方联盟ID
        WorldRoyalWar war = WorldRoyalWarManager.getInstance().getWarRead(warId);
        if (war != null && war.inS3()) {
            return getId();
        } else {
            if (hasAlliance())
                return getAllianceId();
            else {
                return -getId();
            }
        }
    }

    @Override
    protected WorldRoyalEntity copyTo() {
        WorldRoyalUser obj = new WorldRoyalUser(this.id);
        obj.copyFrom(this);
        return obj;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public long getViewportNodeId() {
        return viewportNodeId;
    }

    public void setViewportNodeId(long viewportNodeId) {
        this.viewportNodeId = viewportNodeId;
    }

    public long getCityNodeId() {
        return cityNodeId;
    }

    public void setCityNodeId(long positionNodeId) {
        this.cityNodeId = positionNodeId;
    }

    public boolean isInCity() {
        return viewportNodeId == -1;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public int getLastSyncTime() {
        return lastSyncTime;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public boolean hasAlliance() {
        return allianceId != 0;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public long getCustomIcon() {
        return customIcon;
    }

    public void setCustomIcon(long customIcon) {
        this.customIcon = customIcon;
    }

    public long getSystemIcon() {
        return systemIcon;
    }

    public void setSystemIcon(long systemIcon) {
        this.systemIcon = systemIcon;
    }

    public void setLastSyncTime(int lastSyncTime) {
        this.lastSyncTime = lastSyncTime;
    }

    public List<Long> getWatchBattleIds() {
        return Collections.unmodifiableList(watchingBattleIds);
    }

    public void clearWatchBattleIds() {
        watchingBattleIds.clear();
    }

    public void removeWatchBattleId(long id) {
        watchingBattleIds.remove(id);
    }

    public void addWatchBattleId(long id) {
        watchingBattleIds.add(id);
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public int getServerId() {
        return serverId;
    }

    public int getKingdomMemberGid() {
        return kingdomMemberGid;
    }

    public int getPower() {
        return power;
    }

    public int getUserLevel() {
        return userLevel;
    }

    public List<Long> getWatchingBattleIds() {
        return watchingBattleIds;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setKingdomMemberGid(int kingdomMemberGid) {
        this.kingdomMemberGid = kingdomMemberGid;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public void setUserLevel(int userLevel) {
        this.userLevel = userLevel;
    }

    public void setWatchingBattleIds(List<Long> watchingBattleIds) {
        this.watchingBattleIds = watchingBattleIds;
    }

    public int getAllianceRank() {
        return allianceRank;
    }

    public void setAllianceRank(int allianceRank) {
        this.allianceRank = allianceRank;
    }

    public int getTowerLevel() {
        return towerLevel;
    }

    public void setTowerLevel(int towerLevel) {
        this.towerLevel = towerLevel;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCurHp() {
        return curHp;
    }

    public long getShield() {
        return shield;
    }

    public long getFog() {
        return fog;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public void setCurHp(int curHp) {
        this.curHp = curHp;
    }

    public void setShield(long shield) {
        this.shield = shield;
    }

    public void setFog(long fog) {
        this.fog = fog;
    }

    public long getJoinWarId() {
        return joinWarId;
    }

    public void setJoinWarId(long joinWarId) {
        this.joinWarId = joinWarId;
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
        return buffs;
    }

    public void setBuffs(Map<Integer, Integer> buffs) {
        this.buffs = buffs;
    }

    public int getWinNum() {
        return winNum;
    }

    public void setWinNum(int winNum) {
        this.winNum = winNum;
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

    public List<Integer> getMagics() {
        return magics;
    }

    public void setMagics(List<Integer> magics) {
        this.magics = magics;
    }

    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }

    public int getCityEffect() {
        return cityEffect;
    }

    public int getMarchEffect() {
        return marchEffect;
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

    public void setMarchEffect(int marchEffect) {
        this.marchEffect = marchEffect;
    }

    public int getTitleEffect() {
        return titleEffect;
    }

    public void setTitleEffect(int titleEffect) {
        this.titleEffect = titleEffect;
    }

    public String getPetName() {
        return petName;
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

    public void setPetName(String petName) {
        this.petName = petName;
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

    public int getKingdomHelperGid() {
        return kingdomHelperGid;
    }

    public void setKingdomHelperGid(int kingdomHelperGid) {
        this.kingdomHelperGid = kingdomHelperGid;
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

    public int getQueen() {
        return queen;
    }

    public void setQueen(int queen) {
        this.queen = queen;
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

    public long getSendTickerTime() {
        return sendTickerTime;
    }

    public void setSendTickerTime(long sendTickerTime) {
        this.sendTickerTime = sendTickerTime;
    }

    public int getJoinBattleField() {
        return joinBattleField;
    }

    public void setJoinBattleField(int joinBattleField) {
        this.joinBattleField = joinBattleField;
    }

    public int getCurOutState() {
        return curOutState;
    }

    public void setCurOutState(int curOutState) {
        this.curOutState = curOutState;
    }
    
    public int getFireworkEffect() {
        return fireworkEffect;
    }

    public void setFireworkEffect(int fireworkEffect) {
        this.fireworkEffect = fireworkEffect;
    }
    
    public List<ViewCityBuff> getItemBuffs() {
		return itemBuffs;
	}

	public void setItemBuffs(List<ViewCityBuff> itemBuffs) {
		this.itemBuffs = itemBuffs;
	}
	
	public int getNuclearCount() {
		return nuclearCount;
	}

	public void setNuclearCount(int nuclearCount) {
		this.nuclearCount = nuclearCount;
	}

    public List<SpyFighter> getFighters() {
        return fighters;
    }

    public void setFighters(List<SpyFighter> fighters) {
        this.fighters = fighters;
    }
}
