package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.ReportType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.configs.AllianceBuildingConfManager;
import com.camelgames.doomsdayserver.configs.AllianceBuildingHonourConf;
import com.camelgames.doomsdayserver.configs.AlliancePopularityEffectConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConf;
import com.camelgames.doomsdayserver.configs.MapBuildingConfManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceLogger;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.locks.ReentrantLock;

public class WorldAlliance extends WorldEntity {
    private long power;
    private int memberCount;
    private GameLanguage language;
    private String name;
    private String shortName;
    private String flag;
    private boolean needVerify;
    private long chiefId;
    private AllianceLogger allianceLogger;
    private long killCount;
    private long customFlag;
    private int customFlagEffect;
    private boolean isFull;
    private int fromServerId;
    private long minPower;
    private int minCityLevel;
    private int lastAgendaTime;
    Map<Integer, Integer> buffBuildingEffectMap = Maps.newHashMap();
    private int curDayInviteCount;
    private long lastInviteTime;
    private int allianceCitySkin;
    private long allianceCityExpireTime;
    private int allianceFlagSkin;
    private long allianceFlagExpireTime;
    private Map<Integer, Integer> allianceHonorBuilding = Maps.newHashMap();
    private int allianceEffectSkin;
    private long allianceEffectSkinExpireTime;
	private int seasonPopularity;
    private int annualPopularity;
    private int alliIndiSeasonPopularity;
    private int alliIndiAnnualPopularity;
	
	private String flagBuffIcon;//color,effect
	private int flagBuffIconGid;//获得的联盟buffgid
	private long allianceFlagIconBoxExpireTime;
    private Map<Integer, Long> allianceFlagIconBox = Maps.newHashMap();
    
    public WorldAlliance() {
    }

    @Override
    protected WorldEntity copyTo() {
        WorldAlliance obj = new WorldAlliance();
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldAlliance obj = (WorldAlliance) entity;
        this.id = obj.id;
        this.name = obj.name;
        this.language = obj.language;
        this.shortName = obj.shortName;
        this.needVerify = obj.needVerify;
        this.allianceLogger = obj.allianceLogger;
        this.chiefId = obj.chiefId;
        this.power = obj.power;
        this.memberCount = obj.memberCount;
        this.flag = obj.flag;
        this.killCount = obj.killCount;
        this.customFlag = obj.customFlag;
        this.customFlagEffect = obj.customFlagEffect;
        this.isFull = obj.isFull;
        this.fromServerId = obj.fromServerId;
        this.minPower = obj.minPower;
        this.minCityLevel = obj.minCityLevel;
        this.buffBuildingEffectMap = obj.buffBuildingEffectMap;
        this.lastAgendaTime = obj.lastAgendaTime;
        this.curDayInviteCount = obj.curDayInviteCount;
        this.lastInviteTime = obj.lastInviteTime;
        this.allianceCitySkin = obj.allianceCitySkin;
        this.allianceFlagSkin = obj.allianceFlagSkin;
        this.allianceCityExpireTime = obj.allianceCityExpireTime;
        this.allianceFlagExpireTime = obj.allianceFlagExpireTime;
        this.allianceHonorBuilding = obj.allianceHonorBuilding;
        this.allianceEffectSkin = obj.allianceEffectSkin;
        this.allianceEffectSkinExpireTime = obj.allianceEffectSkinExpireTime;
        this.seasonPopularity = obj.seasonPopularity;
        this.annualPopularity = obj.annualPopularity;
        this.alliIndiSeasonPopularity = obj.alliIndiSeasonPopularity;
        this.alliIndiAnnualPopularity = obj.alliIndiAnnualPopularity;
        this.flagBuffIcon = obj.flagBuffIcon;
        this.flagBuffIconGid = obj.flagBuffIconGid;
        this.allianceFlagIconBoxExpireTime = obj.allianceFlagIconBoxExpireTime;
        this.allianceFlagIconBox = obj.allianceFlagIconBox;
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

    public boolean isNeedVerify() {
        return needVerify;
    }

    public void setNeedVerify(boolean needVerify) {
        this.needVerify = needVerify;
    }

    public AllianceLogger getAllianceLogger() {
        return allianceLogger;
    }

    public void setAllianceLogger(AllianceLogger allianceLogger) {
        this.allianceLogger = allianceLogger;
    }

    public long getChiefId() {
        return chiefId;
    }

    public void setChiefId(long chiefId) {
        this.chiefId = chiefId;
    }

    public String getFlag() {
        return flag;
    }

    public void setFlag(String flag) {
        this.flag = flag;
    }

    public void setKillCount(long killCount) {
        this.killCount = killCount;
    }

    public long getKillCount() {
        return killCount;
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
        if (this.customFlag != AllianceInfo.NoCustomFlag && !ReportManager.instance.isReport(ReportType.AllianceFlag, this.customFlag)) {
            int flagEffect = this.customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : this.customFlagEffect;
            return this.flag + ";" + this.customFlag + "," + flagEffect;
        }
        return this.flag;
    }

    public boolean isFull() {
        return isFull;
    }

    public void setFull(boolean isFull) {
        this.isFull = isFull;
    }

    public boolean isLocalAlliance() {
        return this.fromServerId == ConstantConfig.server_id;
    }

    public int getFromServerId() {
        return fromServerId;
    }

    public void setFromServerId(int fromServerId) {
        this.fromServerId = fromServerId;
    }

    public long getMinPower() {
        return minPower;
    }

    public void setMinPower(long minPower) {
        this.minPower = minPower;
    }

    public int getMinCityLevel() {
        return minCityLevel;
    }

    public void setMinCityLevel(int minCityLevel) {
        this.minCityLevel = minCityLevel;
    }
    
    public Map<Integer, Integer> getBuffBuildingEffectMap() {
        return buffBuildingEffectMap;
    }

    public void setBuffBuildingEffectMap(Map<Integer, Integer> buffBuildingEffectMap) {
        this.buffBuildingEffectMap = buffBuildingEffectMap;
    }
    
    public static Map<Integer, Integer> computeBuffBuildingEffectMap(long allianceId) {
        Map<Integer, Integer> buffBuildingEffectMap = Maps.newHashMap();
        Map<Integer, List<Long>> sortedBuffBuidingsMap = TerritoryManager.instance.getSortedAllianceBuffBuildMapInAllianceTerritory(allianceId);
        int eachTypeBuffBuildingLimit = GlobalConf.instance.getBuffBuildingsNumberLimit();
        for (Entry<Integer, List<Long>> entry : sortedBuffBuidingsMap.entrySet()) {
            List<Long> buffBuildingNodes = entry.getValue();
            int buildingCount = buffBuildingNodes.size();
            int maxCount = Math.min(buildingCount, eachTypeBuffBuildingLimit);
            for (int i = 0; i < maxCount; i++) {
                MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(buffBuildingNodes.get(i));
                BuffBuildingNode buffBuildingNode = (BuffBuildingNode) mapNode;
                MapBuildingConf mapBuildingConf = MapBuildingConfManager.getInstance().getMapBuildingConf(buffBuildingNode.getTypeId(),
                        buffBuildingNode.getLevel());
                Map<Integer, Integer> effectMap = GameUtility.convertIntListToMap(mapBuildingConf.getBuffEffectList());
                for (Entry<Integer, Integer> effEntry : effectMap.entrySet()) {
                    int oldValue = buffBuildingEffectMap.get(effEntry.getKey()) == null ? 0 : buffBuildingEffectMap.get(effEntry.getKey());
                    buffBuildingEffectMap.put(effEntry.getKey(), oldValue + effEntry.getValue());
                }
            }
        }
        return buffBuildingEffectMap;
    }
    public void refreshBuffBuildingEffectMap(){
        setBuffBuildingEffectMap(computeBuffBuildingEffectMap(this.id));
    }

    public int getLastAgendaTime() {
        return lastAgendaTime;
    }

    public void setLastAgendaTime(int lastAgendaTime) {
        this.lastAgendaTime = lastAgendaTime;
    }

    public int getCurDayInviteCount() {
        return curDayInviteCount;
    }

    public void setCurDayInviteCount(int curDayInviteCount) {
        this.curDayInviteCount = curDayInviteCount;
    }

    public long getLastInviteTime() {
        return lastInviteTime;
    }

    public void setLastInviteTime(long lastInviteTime) {
        this.lastInviteTime = lastInviteTime;
    }

    public int getAllianceCitySkin() {
        return allianceCitySkin;
    }

    public void setAllianceCitySkin(int allianceCitySkin) {
        this.allianceCitySkin = allianceCitySkin;
    }

    public int getAllianceFlagSkin() {
        return allianceFlagSkin;
    }

    public void setAllianceFlagSkin(int allianceFlagSkin) {
        this.allianceFlagSkin = allianceFlagSkin;
    }

    public void setAllianceCityExpireTime(long allianceCityExpireTime) {
        this.allianceCityExpireTime = allianceCityExpireTime;
    }

    public void setAllianceFlagExpireTime(long allianceFlagExpireTime) {
        this.allianceFlagExpireTime = allianceFlagExpireTime;
    }
    
    public String getFlagBuffIcon() {
		return flagBuffIcon;
	}

	public void setFlagBuffIcon(String flagBuffIcon) {
		this.flagBuffIcon = flagBuffIcon;
	}

	public long getAllianceFlagIconBoxExpireTime() {
		return allianceFlagIconBoxExpireTime;
	}

	public void setAllianceFlagIconBoxExpireTime(long allianceFlagIconBoxExpireTime) {
		this.allianceFlagIconBoxExpireTime = allianceFlagIconBoxExpireTime;
	}

    public Map<Integer, Long> getAllianceFlagIconBox() {
        return allianceFlagIconBox;
    }
    
    public List<Integer> getAllianceFlagIconBoxTimeList() {
        Map<Integer, AlliancePopularityEffectConf> confMap = ConfigManager.getInstance().getAlliancePopularityEffectConfMap();
        int num = 4;
        for (AlliancePopularityEffectConf conf : confMap.values()) {
            num = Math.max(num, conf.getPickEffect().size());
        }
        Integer[] timeArr = new Integer[num];
        Arrays.fill(timeArr, 0);
        for (Entry<Integer, Long> buff : allianceFlagIconBox.entrySet()) {
            AlliancePopularityEffectConf buffConf = confMap.get(buff.getKey());
            if (buffConf == null) {
                continue;
            }
            for (int i = 0; i < buffConf.getPickEffect().size(); i++) {
                Integer t = timeArr[i];
                int effectTime = (int) (buff.getValue() / Time.Second);
                if (t == null) {
                    timeArr[i] = effectTime;
                } else {
                    timeArr[i] = Math.max(t, effectTime);
                }
            }
        }
        return Arrays.asList(timeArr);
    }

    public int getAllianceCitySkinLeftTime() {
        return Math.max(0, (int) ((this.allianceCityExpireTime - Time.nowLong()) / 1000));
    }

    public int getAllianceFlagSkinLeftTime() {
        return Math.max(0, (int) ((this.allianceFlagExpireTime - Time.nowLong()) / 1000));
    }

    public int getAllianceHonorBuildingExpireTime() {
        int gid = getAllianceHonorBuildingGid();
        if (gid == -1) {
            return 0;
        }
        return allianceHonorBuilding.get(gid);
    }

    public int getAllianceHonorBuildingGid() {
        int hgid = -1;
        for (int gid : allianceHonorBuilding.keySet()) {
            int expireTime = allianceHonorBuilding.get(gid);
            if (expireTime >= Time.nowInt()) {
                if (hgid == -1) {
                    hgid = gid;
                } else {
                    AllianceBuildingHonourConf lastConf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(hgid).getHonourConf();
                    AllianceBuildingHonourConf conf = AllianceBuildingConfManager.getInstance().getAllianceBuildingConf(gid).getHonourConf();
                    if (conf.getPriority() < lastConf.getPriority()) {
                        hgid = gid;
                    }
                }
            }
        }
        return hgid;
    }

    public void setAllianceHonorBuilding(List<AllianceBuildingInfo> honorBuilding) {
        for (AllianceBuildingInfo building : honorBuilding) {
            allianceHonorBuilding.put(building.getGid(), building.getExpiredTime());
        }
    }

    public int getAllianceEffectSkin() {
        return allianceEffectSkin;
    }

    public void setAllianceEffectSkin(int allianceEffectSkin) {
        this.allianceEffectSkin = allianceEffectSkin;
    }

    public int getAllianceEffectSkinLeftTime() {
        return Math.max(0, (int) ((this.allianceEffectSkinExpireTime - Time.nowLong()) / 1000));
    }

    public void setAllianceEffectSkinExpireTime(long allianceEffectSkinExpireTime) {
        this.allianceEffectSkinExpireTime = allianceEffectSkinExpireTime;
    }
    
    public int getSeasonPopularity() {
        return seasonPopularity;
    }

    public void setSeasonPopularity(int seasonPopularity) {
        this.seasonPopularity = seasonPopularity;
    }

    public int getAnnualPopularity() {
        return annualPopularity;
    }

    public void setAnnualPopularity(int annualPopularity) {
        this.annualPopularity = annualPopularity;
    }

    public int getAlliIndiSeasonPopularity() {
        return alliIndiSeasonPopularity;
    }

    public void setAlliIndiSeasonPopularity(int alliIndiSeasonPopularity) {
        this.alliIndiSeasonPopularity = alliIndiSeasonPopularity;
    }

    public int getAlliIndiAnnualPopularity() {
        return alliIndiAnnualPopularity;
    }

    public void setAlliIndiAnnualPopularity(int alliIndiAnnualPopularity) {
        this.alliIndiAnnualPopularity = alliIndiAnnualPopularity;
    }
	
	public int getFlagBuffIconGid() {
		return flagBuffIconGid;
	}

	public void setFlagBuffIconGid(int flagBuffIconGid) {
		this.flagBuffIconGid = flagBuffIconGid;
	}
}
