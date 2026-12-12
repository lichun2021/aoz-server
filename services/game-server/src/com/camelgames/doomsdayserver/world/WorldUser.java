package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.GameEnums.DestroyIosState;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserVip;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.PopularitySeasonConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCityBuff;
import com.camelgames.doomsdayserver.nppa.schedule.LoadNppaLogEvent;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopularityManager;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.mina.core.session.AbstractIoSession;
import org.apache.mina.core.session.IoSession;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class WorldUser extends WorldEntity {

    private String name;
    private long viewportNodeId = -1;
    private long cityNodeId = -1;
    private int createTime;
    private int lastSyncTime;
    private IoSession session;
    private List<Long> watchingBattleIds = new ArrayList<Long>();
    private long allianceId = 0;
    private int power = 0;
    private int vip = UserVip.NOT_OPEN;
    private long customIcon = 0;
    private long systemIcon;
    private int lastUpdateHelpCount = 0;
    private Map<Integer, Integer> techEffects;
    private long killCount;
    private GameLanguage language;
    private int level;
    private int xp;
    private int buildingPower;
    private String signature = UserInfoExt.DefaultSignature;
    private int militaryLevel;
    private int militaryXp;
    private boolean inCaptcha;
    private int cityEffect; //玩家城堡皮肤效果
    private int cityDecorationEffect; //玩家城堡挂饰效果
    private int chatEffect; //玩家聊天气泡效果
    private int titleEffect; //玩家对应的称号皮肤效果
    private int marchEffect; //玩家行军效果
    private int fireworkEffect;//烟花
    private int fromServerId = ConstantConfig.server_id;
    private long vipExpireTime;
    private boolean jumpedCrossWar = false;
    private int jumpedServerId = -1;
    private boolean joinCrossWar = false;
    private long jumpedCityNodeId = -1;
    private int cityLevel;
    private int realX; // 永远表示玩家所在服务器的x
    private int realY;// 永远表示玩家所在服务器的y
    private int dayOnlineTime = 0;
    private int dayLastSyncTime = 0;
    //private long refreshWeekCardShopTime;
    ViewCityBuff weakCityBuff ;
    ViewCityBuff defendWeakCityBuff;

    private long lastDailyRefreshTime;
    
    private int iconBox = UserIcon.DEFAULT_ICON_BOX;
    
    private long legendWar = 0;
    private int legendWarX;
    private int legendWarY;
    
    private long expeditionWarId = 0;
    private int expeditionWarX = 0;
    private int expeditionWarY = 0;
    private String pi = "";
    private String loginChannel = "";
    private String di = "";
    private int monsterLevel;
    private List<Integer> titanSkinInfo = Lists.newArrayList();
    private DestroyIosState destroyIosState = DestroyIosState.None; // 账号被销毁的状
    private String loginIp;
    @Deprecated
    private int curPopularity;
    @Deprecated
	private int maxPopularity;
//    private int seasonId;
    private Map<String, Integer> seasonMthPopularity = new HashMap<>();
    private int seasonPopularity;
    private int annualPopularity;
    private long popularityCD;

    private long royalWarId = 0;
    private int royalBattleField = 0;
    private int royalWarX = 0;
    private int royalWarY = 0;
    private boolean joinRoyalWar = false;
    private long survivalWarId = 0;
	private long survivalAlliNodeId = 0;
	public WorldUser() {
    }

    public long getBattleArmySourceId() {
        if (hasAlliance())
            return getAllianceId();
        else {
            return -getId();
        }
    }

    @Override
    protected WorldEntity copyTo() {
        WorldUser obj = new WorldUser();
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        WorldUser obj = (WorldUser) entity;
        this.id = obj.id;
        this.name = obj.name;
        this.viewportNodeId = obj.viewportNodeId;
        this.cityNodeId = obj.cityNodeId;
        this.session = obj.session;
        this.watchingBattleIds = new ArrayList<Long>(obj.watchingBattleIds);
        this.allianceId = obj.allianceId;
        this.power = obj.power;
        this.vip = obj.vip;
        this.customIcon = obj.customIcon;
        this.systemIcon = obj.systemIcon;
        this.createTime = obj.createTime;
        this.lastSyncTime = obj.lastSyncTime;
        this.lastUpdateHelpCount = obj.lastUpdateHelpCount;
        this.techEffects = obj.techEffects;
        this.killCount = obj.killCount;
        this.language = obj.language;
        this.level = obj.level;
        this.buildingPower = obj.buildingPower;
        this.xp = obj.xp;
        this.signature = obj.signature;
        this.militaryLevel = obj.militaryLevel;
        this.militaryXp = obj.militaryXp;
        this.inCaptcha = obj.inCaptcha;
        this.cityEffect = obj.cityEffect;
        this.cityDecorationEffect = obj.cityDecorationEffect;
        this.chatEffect = obj.chatEffect;
        this.fromServerId = obj.fromServerId;
        this.vipExpireTime = obj.vipExpireTime;
        this.jumpedCrossWar = obj.jumpedCrossWar;
        this.jumpedServerId = obj.jumpedServerId;
        this.joinCrossWar = obj.joinCrossWar;
        this.jumpedCityNodeId = obj.jumpedCityNodeId;
        this.cityLevel = obj.cityLevel;
        this.realX = obj.realX;
        this.realY = obj.realY;
        this.dayOnlineTime = obj.dayOnlineTime;
        this.dayLastSyncTime = obj.dayLastSyncTime;
        this.iconBox = obj.iconBox;
        this.weakCityBuff = obj.weakCityBuff;
        this.defendWeakCityBuff = obj.defendWeakCityBuff;
        this.titleEffect = obj.titleEffect;
        this.marchEffect = obj.marchEffect;
        this.fireworkEffect = obj.fireworkEffect;
        this.lastDailyRefreshTime = obj.lastDailyRefreshTime;
        //this.refreshWeekCardShopTime = obj.refreshWeekCardShopTime;
        
        this.legendWar = obj.legendWar;
        this.legendWarX = obj.legendWarX;
        this.legendWarY = obj.legendWarY;
        
        this.expeditionWarId = obj.expeditionWarId;
        this.expeditionWarX = obj.expeditionWarX;
        this.expeditionWarY = obj.expeditionWarY;
        this.pi = obj.pi;
        this.di = obj.di;
        this.loginChannel = obj.loginChannel;
        this.monsterLevel = obj.monsterLevel;
        this.titanSkinInfo = obj.titanSkinInfo;
        this.destroyIosState = obj.destroyIosState;
        this.loginIp = obj.loginIp;
        this.curPopularity = obj.curPopularity;
        this.maxPopularity = obj.maxPopularity;
//        this.seasonId = obj.seasonId;
        this.seasonMthPopularity = new HashMap<>(obj.seasonMthPopularity);
        this.seasonPopularity = obj.seasonPopularity;
        this.annualPopularity = obj.annualPopularity;
        this.popularityCD = obj.popularityCD;
        this.royalWarId = obj.royalWarId;
        this.royalBattleField = obj.royalBattleField;
        this.royalWarX = obj.royalWarX;
        this.royalWarY = obj.royalWarY;
        this.joinRoyalWar = obj.joinRoyalWar;
        this.survivalWarId = obj.survivalWarId;
        this.survivalAlliNodeId = obj.survivalAlliNodeId;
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

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public String getLoginIp() {
        return loginIp;
    }

    public void setLoginIp(String loginIp) {
        this.loginIp = loginIp;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public void setOnline(IoSession session) {
        this.setOffline();
        this.session = session;
        session.setAttribute("user_id", id);
        this.lastSyncTime = Time.nowInt();
    }

    public IoSession getSession() {
        return session;
    }

    public boolean isOnline() {
        if (Time.nowInt() - lastSyncTime > ConstantConfig.session_keepalive_time && session != null && isLocalUser()) {
            LoggerService.debug("session close for keepalive, {}", session);
            WorldUserManager.getInstance().setOffline(id);
        }
        return session != null && session.isConnected();
    }

    public boolean send(MessageBase message) {
        if (!isOnline()) {
            return false;
        }
        session.write(message);
        return true;
    }

    public int getCreateTime() {
        return createTime;
    }
    
    public int getLastSyncTime() {
        return lastSyncTime;
    }

    public void setOffline() {
        if (isLocalUser()) {
            if (session != null && session.isConnected()) {
            	LoadNppaLogEvent.setOffline(session.getId());
                session.close(true);
                ((AbstractIoSession) session).suspendRead();
            }
        }
        session = null;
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

    public int getPower() {
        return power;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public int getVip() {
        return vip;
    }

    public void setVip(int vip) {
        this.vip = vip;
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

    public void setCreateTime(int createTime) {
        this.createTime = createTime;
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

    public int getLastUpdateHelpCount() {
        return lastUpdateHelpCount;
    }

    public void setLastUpdateHelpCount(int lastUpdateHelpCount) {
        this.lastUpdateHelpCount = lastUpdateHelpCount;
    }

    public int getTechEffect(int gid) {
        return techEffects.containsKey(gid) ? techEffects.get(gid) : 0;
    }

    public Map<Integer, Integer> getTechEffects() {
        return techEffects == null ? null : Collections.unmodifiableMap(techEffects);
    }

    public void setTechEffects(Map<Integer, Integer> tectEffects) {
        this.techEffects = tectEffects;
    }

    public long getKillCount() {
        return this.killCount;
    }

    public void setKillCount(long killCount) {
        this.killCount = killCount;
    }

    public GameLanguage getLanguage() {
        return language;
    }

    public void setLanguage(GameLanguage language) {
        this.language = language;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getBuildingPower() {
        return buildingPower;
    }

    public void setBuildingPower(int buildingPower) {
        this.buildingPower = buildingPower;
    }

    public int getXp() {
        return xp;
    }

    public void setXp(int xp) {
        this.xp = xp;
    }
    
    public int getIconBox() {
        return iconBox;
    }

    public void setIconBox(int iconBox) {
        this.iconBox = iconBox;
    }


    public int getMilitaryLevel() {
        return militaryLevel;
    }

    public int getMilitaryXp() {
        return militaryXp;
    }

    public void setMilitaryLevel(int militaryLevel) {
        this.militaryLevel = militaryLevel;
    }

    public void setMilitaryXp(int militaryXp) {
        this.militaryXp = militaryXp;
    }

    public boolean isInCaptcha() {
        return inCaptcha;
    }

    public void setInCaptcha(boolean isInCaptcha) {
        this.inCaptcha = isInCaptcha;
    }

    public int getCityEffect() {
        return cityEffect;
    }

    public int getCityDecorationEffect() {
        return cityDecorationEffect;
    }

    public int getChatEffect() {
        return chatEffect;
    }

    public WorldUser setCityEffect(int cityEffect) {
        this.cityEffect = cityEffect;
        return this;
    }

    public WorldUser setCityDecorationEffect(int cityDecorationEffect) {
        this.cityDecorationEffect = cityDecorationEffect;
        return this;
    }

    public WorldUser setChatEffect(int chatEffect) {
        this.chatEffect = chatEffect;
        return this;
    }

    public boolean isLocalUser() {
        return fromServerId == ConstantConfig.server_id;
    }

    public int getFromServerId() {
        return fromServerId;
    }

    public void setFromServerId(int fromServerId) {
        this.fromServerId = fromServerId;
    }

    public long getVipExpireTime() {
        return vipExpireTime;
    }

    public void setVipExpireTime(long vipExpireTime) {
        this.vipExpireTime = vipExpireTime;
    }

    public boolean isActiveVip() {
        return this.vipExpireTime >= Time.nowLong();
    }

    public boolean isJumpedCrossWar() {
        return jumpedCrossWar;
    }

    public void setJumpedCrossWar(boolean jumpedCrossWar) {
        this.jumpedCrossWar = jumpedCrossWar;
    }

    public int getJumpedServerId() {
        return jumpedServerId;
    }

    public void setJumpedServerId(int jumpedServerId) {
        this.jumpedServerId = jumpedServerId;
    }

    public boolean isJumpedToServer(int serverId) {
        return isJumpedCrossWar() && getJumpedServerId() == serverId;
    }

    public boolean isJoinCrossWar() {
        return joinCrossWar;
    }

    public void setJoinCrossWar(boolean joinCrossWar) {
        this.joinCrossWar = joinCrossWar;
    }
    
    public long getJumpedCityNodeId() {
        return jumpedCityNodeId;
    }
    
    public void setJumpedCityNodeId(long jumpedCityNodeId) {
        this.jumpedCityNodeId = jumpedCityNodeId;
    }
    
    public int getCityLevel() {
        return cityLevel;
    }

    public void setCityLevel(int cityLevel) {
        this.cityLevel = cityLevel;
    }

    public int getRealX() {
        return realX;
    }

    public int getRealY() {
        return realY;
    }

    public void setRealX(int realX) {
        this.realX = realX;
    }

    public void setRealY(int realY) {
        this.realY = realY;
    }
    
    public ViewCityBuff getWeakCityBuff() {
        return weakCityBuff;
    }

    public void setWeakCityBuff(ViewCityBuff weakCityBuff) {
        this.weakCityBuff = weakCityBuff;
    }

    public ViewCityBuff getDefendWeakCityBuff() {
        return defendWeakCityBuff;
    }

    public void setDefendWeakCityBuff(ViewCityBuff defendWeakCityBuff) {
        this.defendWeakCityBuff = defendWeakCityBuff;
    }


    public void setDayOnlineTime(int syncTime) {
        if (!GameUtility.isIntTimeSameDate(this.dayLastSyncTime, syncTime)) {
            this.dayOnlineTime = 0;
        //    LoggerService.debug("set last online time user=" + this.id + " oldsync=" + this.dayLastSyncTime + " sync =" + syncTime + " clear total= 0");
        } else {
            int cTime = syncTime - this.dayLastSyncTime;
            cTime = cTime < 0 ? 0 : cTime;
            cTime = cTime > 60 ? 60 : cTime;
            this.dayOnlineTime = this.dayOnlineTime + cTime;
            RequestContext.addOnlineTime(cTime);
        }
        this.dayLastSyncTime = lastSyncTime;
    }

    public int getDayOnlineTime() {
        return dayOnlineTime;
    }

    public int getTitleEffect() {
        return titleEffect;
    }

    public int getValidMarchEffect() {
        return this.marchEffect > 0 ? marchEffect : titleEffect;
    }

    public void setTitleEffect(int titleEffect) {
        this.titleEffect = titleEffect;
    }

    public int getMarchEffect() {
        return marchEffect;
    }

    public void setMarchEffect(int marchEffect) {
        this.marchEffect = marchEffect;
    }

    public int getFireworkEffect() {
        return fireworkEffect;
    }

    public void setFireworkEffect(int fireworkEffect) {
        this.fireworkEffect = fireworkEffect;
    }

    public long getLastDailyRefreshTime() {
        return lastDailyRefreshTime;
    }

    public void setLastDailyRefreshTime(long lastDailyRefreshTime) {
        this.lastDailyRefreshTime = lastDailyRefreshTime;
    }
    /* TODO:周卡商店暂不移植，暂无weekcard_shop.xml配置
    public long getRefreshWeekCardShopTime() {
        return refreshWeekCardShopTime;
    }

    public void setRefreshWeekCardShopTime(long refrshWeekCardShopTime) {
        this.refreshWeekCardShopTime = refrshWeekCardShopTime;
    }
    */
    public long getLegendWar() {
        return legendWar;
    }

    public void setLegendWar(long legendWar) {
        this.legendWar = legendWar;
    }

    public int getLegendWarX() {
        return legendWarX;
    }

    public int getLegendWarY() {
        return legendWarY;
    }

    public void setLegendWarX(int legendWarX) {
        this.legendWarX = legendWarX;
    }

    public void setLegendWarY(int legendWarY) {
        this.legendWarY = legendWarY;
    }
    
    public long getExpeditionWarId() {
        return expeditionWarId;
    }

    public void setExpeditionWarId(long expeditionWarId) {
        this.expeditionWarId = expeditionWarId;
    }

    public int getExpeditionWarX() {
        return expeditionWarX;
    }

    public void setExpeditionWarX(int expeditionWarX) {
        this.expeditionWarX = expeditionWarX;
    }

    public int getExpeditionWarY() {
        return expeditionWarY;
    }

    public void setExpeditionWarY(int expeditionWarY) {
        this.expeditionWarY = expeditionWarY;
    }
    
    public String getPi() {
        return pi;
    }

    public void setPi(String pi) {
        this.pi = pi;
    }
    
    public String getDi() {
        return di;
    }

    public void setDi(String di) {
        this.di = di;
    }
    
    public String getLoginChannel() {
        return loginChannel;
    }

    public void setLoginChannel(String loginChannel) {
        this.loginChannel = loginChannel;
    }
    
    public int getMonsterLevel() {
        return monsterLevel;
    }
    
    public void setMonsterLevel(int monsterLevel) {
        this.monsterLevel = monsterLevel;
    }
    
    public List<Integer> getTitanSkinInfo() {
		return titanSkinInfo;
	}

	public void setTitanSkinInfo(List<Integer> titanSkinInfo) {
		this.titanSkinInfo = titanSkinInfo;
	}

    public boolean isDestroyIos() {
        return destroyIosState == DestroyIosState.FinishDestroy;
    }

    public void setDestroyIosState(DestroyIosState destroyIosState) {
        this.destroyIosState = destroyIosState;
    }
    
    @Deprecated
    public int getCurPopularity() {
		return curPopularity;
	}

    @Deprecated
	public void setCurPopularity(int curPopularity) {
		this.curPopularity = curPopularity;
	}

    @Deprecated
	public int getMaxPopularity() {
		return maxPopularity;
	}

    @Deprecated
	public void setMaxPopularity(int maxPopularity) {
		this.maxPopularity = maxPopularity;
	}

//    public int getSeasonId() {
//        return seasonId;
//    }
//
//    public void setSeasonId(int seasonId) {
//        this.seasonId = seasonId;
//    }

    public Map<String, Integer> getSeasonMthPopularity() {
        return seasonMthPopularity;
    }

    public void setSeasonMthPopularity(Map<String, Integer> monthPopularity) {
        this.seasonMthPopularity.putAll(monthPopularity);
    }

    public int getSeasonPopularity(long now) {
        long time = now == 0L ? Time.nowLong() : now;
        PopularitySeasonConf conf = PopularityManager.instance.getCurrSeasonConf(time);
        if (PopularityManager.instance.isTest()) {
            conf = PopularityManager.instance.getSeasonConf(PopularityManager.instance.getTestSeasonId());
        }
        return getSeasonPopularity(now, conf.getMonths());
    }

    public int getSeasonPopularity(long time, Map<Integer, List<Integer>> months) {
        if (time != 0L && isPopularityCd(time)) {
            return 0;
        }
        int count = 0;
        for (Map.Entry<Integer, List<Integer>> month : months.entrySet()) {
            for (Integer m : month.getValue()) {
                count += this.seasonMthPopularity.getOrDefault(PopularityService.instance.seasonId(month.getKey(), m), 0);
            }
        }
        return count;
    }

    public void setSeasonPopularity(int seasonPopularity) {
        this.seasonPopularity = seasonPopularity;
    }

    public int getAnnualPopularity(long time) {
        if (isPopularityCd(time)) {
            return 0;
        }
        return annualPopularity;
    }

    public void setAnnualPopularity(int annualPopularity) {
        this.annualPopularity = annualPopularity;
    }

    public long getPopularityCD() {
        return popularityCD;
    }

    public void setPopularityCD(long popularityCD) {
        this.popularityCD = popularityCD;
    }
    
    public boolean isPopularityCd(long time) {
        return time > 0 && this.popularityCD > time;
    }

    public long getRoyalWarId() {
        return royalWarId;
    }

    public void setRoyalWarId(long royalWarId) {
        this.royalWarId = royalWarId;
    }

    public int getRoyalBattleField() {
        return royalBattleField;
    }

    public void setRoyalBattleField(int royalBattleField) {
        this.royalBattleField = royalBattleField;
    }

    public int getRoyalWarX() {
        return royalWarX;
    }

    public void setRoyalWarX(int royalWarX) {
        this.royalWarX = royalWarX;
    }

    public int getRoyalWarY() {
        return royalWarY;
    }

    public void setRoyalWarY(int royalWarY) {
        this.royalWarY = royalWarY;
    }

    public boolean isJoinRoyalWar() {
        return joinRoyalWar;
    }

    public void setJoinRoyalWar(boolean joinRoyalWar) {
        this.joinRoyalWar = joinRoyalWar;
    }
    
    public long getSurvivalWarId() {
		return survivalWarId;
	}

	public void setSurvivalWarId(long survivalWarId) {
		this.survivalWarId = survivalWarId;
	}

	public long getSurvivalAlliNodeId() {
		return survivalAlliNodeId;
	}

	public void setSurvivalAlliNodeId(long survivalAlliNodeId) {
		this.survivalAlliNodeId = survivalAlliNodeId;
	}
}
