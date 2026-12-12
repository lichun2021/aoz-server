package com.camelgames.survialwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class WorldSurvivalAlliance extends WorldSurvivalEntity {

    private String name;
    private String shortName;
    private GameLanguage language;
    private String flag;
    private long customFlag;
    private int customFlagEffect;
    private long power;
    private int serverId;
    private boolean demolish;
    private int memberCount;
    private boolean dismiss;
    private long chiefId;
    private List<Long> members = Lists.newArrayList();
    private int mainCityLevel;//联盟主城等级
	private int citySkinEffect;//联盟主城皮肤特效
    // 据点积分
    private Map<Long, Long> terriScore = Maps.newHashMap();
    // 段位分
    private int ladderXp;

    public WorldSurvivalAlliance(long id) {
        this.id = id;
        this.warId = WorldSurvivalEntity.NoWar;
    }

    @Override
    protected WorldSurvivalEntity copyTo() {
        WorldSurvivalAlliance obj = new WorldSurvivalAlliance(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldSurvivalEntity entity) {
        WorldSurvivalAlliance obj = (WorldSurvivalAlliance) entity;
        this.id = obj.id;
        this.warId = obj.warId;
        this.name = obj.name;
        this.shortName = obj.shortName;
        this.language = obj.language;
        this.flag = obj.flag;
        this.customFlag = obj.customFlag;
        this.customFlagEffect = obj.customFlagEffect;
        this.power = obj.power;
        this.serverId = obj.serverId;
        this.demolish = obj.demolish;
        this.memberCount = obj.memberCount;
        this.dismiss = obj.dismiss;
        this.chiefId = obj.chiefId;
        this.members = Lists.newArrayList(obj.members);
        this.terriScore = obj.terriScore;
        this.ladderXp = obj.ladderXp;
        this.mainCityLevel = obj.mainCityLevel;
        this.citySkinEffect = obj.citySkinEffect;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public long getPower() {
        return power;
    }

    public void setPower(long power) {
        this.power = power;
    }

    public int getMemberCount() {
        return memberCount;
    }

    public void setMemberCount(int memberCount) {
        this.memberCount = memberCount;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public long getCustomFlag() {
        return customFlag;
    }

    public void setCustomFlag(long customFlag) {
        this.customFlag = customFlag;
    }

    public int getCustomFlagEffect() {
        return customFlagEffect;
    }

    public void setCustomFlagEffect(int customFlagEffect) {
        this.customFlagEffect = customFlagEffect;
    }

    public String getAllianceCustomFlagStr() {
        if (this.customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = this.customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : this.customFlagEffect;
            return this.flag + ";" + this.customFlag + "," + flagEffect;
        }
        return this.flag;
    }

    public int getServerId() {
        return serverId;
    }

    public boolean isDemolish() {
        return demolish;
    }

    public boolean isDismiss() {
        return dismiss;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setDemolish(boolean demolish) {
        this.demolish = demolish;
    }

    public void setDismiss(boolean dismiss) {
        this.dismiss = dismiss;
    }

    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }

    public List<Long> getMembers() {
        return members;
    }

    public void setMembers(List<Long> members) {
        this.members = members;
    }

    public Map<Long, Long> getTerriScore() {
        return terriScore;
    }

    public List<Long> getTerriScoreList() {
        return GameUtility.convertMapToLongList(terriScore);
    }

    public void setTerriScore(Map<Long, Long> terriScore) {
        this.terriScore = terriScore;
    }

    public void updateTerriScore(long allianceId, long score) {
        this.terriScore.put(allianceId, score);
    }

    public int getLadderXp() {
        return ladderXp;
    }

    public void setLadderXp(int ladderXp) {
        this.ladderXp = ladderXp;
    }
    
    public int getMainCityLevel() {
		return mainCityLevel;
	}

	public void setMainCityLevel(int mainCityLevel) {
		this.mainCityLevel = mainCityLevel;
	}

	public int getCitySkinEffect() {
		return citySkinEffect;
	}

	public void setCitySkinEffect(int citySkinEffect) {
		this.citySkinEffect = citySkinEffect;
	}

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (int) (chiefId ^ (chiefId >>> 32));
        result = prime * result + (int) (customFlag ^ (customFlag >>> 32));
        result = prime * result + customFlagEffect;
        result = prime * result + (demolish ? 1231 : 1237);
        result = prime * result + (dismiss ? 1231 : 1237);
        result = prime * result + ((flag == null) ? 0 : flag.hashCode());
        result = prime * result + ((language == null) ? 0 : language.hashCode());
        result = prime * result + memberCount;
        result = prime * result + ((name == null) ? 0 : name.hashCode());
        result = prime * result + (int) (power ^ (power >>> 32));
        result = prime * result + serverId;
        result = prime * result + ((shortName == null) ? 0 : shortName.hashCode());
        result = prime * result + ladderXp;
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        WorldSurvivalAlliance other = (WorldSurvivalAlliance) obj;
        if (chiefId != other.chiefId)
            return false;
        if (customFlag != other.customFlag)
            return false;
        if (customFlagEffect != other.customFlagEffect)
            return false;
        if (demolish != other.demolish)
            return false;
        if (dismiss != other.dismiss)
            return false;
        if (flag == null) {
            if (other.flag != null)
                return false;
        } else if (!flag.equals(other.flag))
            return false;
        if (language != other.language)
            return false;
        if (memberCount != other.memberCount)
            return false;
        if (name == null) {
            if (other.name != null)
                return false;
        } else if (!name.equals(other.name))
            return false;
        if (power != other.power)
            return false;
        if (serverId != other.serverId)
            return false;
        if (shortName == null) {
            if (other.shortName != null)
                return false;
        } else if (!shortName.equals(other.shortName))
            return false;
        if (ladderXp != other.ladderXp)
            return false;
        return true;
    }

}
