package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AlliancePopularity;
import com.camelgames.doomsdayserver.bean.AlliancePopularityHistoryRewardLog;
import com.camelgames.doomsdayserver.bean.AlliancePopularityReward;
import com.camelgames.doomsdayserver.bean.PopularityChangeLog;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPopularity;
import com.camelgames.doomsdayserver.bean.UserPopularityNew;
import com.camelgames.doomsdayserver.bean.UserPopularityReward;
import com.camelgames.doomsdayserver.configs.AlliancePopularityEffectConf;
import com.camelgames.doomsdayserver.configs.AlliancePopularityRewardConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.PopularitySeasonConf;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.PopularityCheckCdEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.List;
import java.util.Map;

public class PopularityService {

    private List<Long> allianceIdList;
    private final int groupSize = 1;

    public static PopularityService instance;

    private GameStorageManager storageManager;

    public PopularityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public AlliancePopularityReward getAlliancePopularityReward(long allianceId, int yearId, int seasonId) {
        List<AlliancePopularityReward> entryList = this.storageManager.query(AlliancePopularityReward.class, allianceId);
        for (AlliancePopularityReward ent : entryList) {
            if (ent.getYearId() == yearId && ent.getSeasonId() == seasonId) {
                return ent;
            }
        }
        return null;
    }

    public AlliancePopularityReward getOrCreateAlliancePopularityReward(long allianceId, int yearId, int seasonId) {
        AlliancePopularityReward alliancePopularityReward = getAlliancePopularityReward(allianceId, yearId, seasonId);
        if (alliancePopularityReward == null) {
            alliancePopularityReward = new AlliancePopularityReward();
            alliancePopularityReward.setAllianceId(allianceId);
            alliancePopularityReward.setYearId(yearId);
            alliancePopularityReward.setSeasonId(seasonId);
            this.storageManager.create(alliancePopularityReward);
        }
        return alliancePopularityReward;
    }
    
    public List<UserPopularityReward> getUserPopularityRewards(long userId) {
        return this.storageManager.query(UserPopularityReward.class, userId);
    }

    public UserPopularityReward getUserPopularityReward(long userId, int yearId, int seasonId) {
        List<UserPopularityReward> entryList = getUserPopularityRewards(userId);
        for (UserPopularityReward ent : entryList) {
            if (ent.getYearId() == yearId && ent.getSeasonId() == seasonId) {
                return ent;
            }
        }
        return null;
    }
    
    public UserPopularityReward getOrCreateUserPopularityReward(long userId, int yearId, int seasonId) {
        UserPopularityReward userPopularityReward = getUserPopularityReward(userId, yearId, seasonId);
        if (userPopularityReward == null) {
            userPopularityReward = new UserPopularityReward();
            userPopularityReward.setUserId(userId);
            userPopularityReward.setYearId(yearId);
            userPopularityReward.setSeasonId(seasonId);
            this.storageManager.create(userPopularityReward);
        }
        return userPopularityReward;
    }

    public AlliancePopularity createAlliancePopularity(long allianceId) {
        AlliancePopularity alliancePopularity = new AlliancePopularity();
        alliancePopularity.setAllianceId(allianceId);
        alliancePopularity.setYearId(PopularityManager.instance.getYearId(Time.nowLong()));
        this.storageManager.create(alliancePopularity);
        //WorldAllianceManager.getInstance().refreshAlliance(allianceId);
        return alliancePopularity;
    }

    public AlliancePopularity getAlliancePopularity(long allianceId) {
        return getAlliancePopularity(allianceId, PopularityManager.instance.getYearId(Time.nowLong()));
    }

    public AlliancePopularity getAlliancePopularity(long allianceId, int year) {
        List<AlliancePopularity> objects = this.storageManager.query(AlliancePopularity.class, allianceId);
        for (AlliancePopularity obj : objects) {
            if (obj.getYearId() == year) {
                return obj;
            }
        }
        return null;
    }

    public void update(AlliancePopularity alliancePopularity) {
        this.storageManager.update(alliancePopularity);
        WorldAllianceManager.getInstance().refreshAlliance(alliancePopularity.getAllianceId());
    }

    public UserPopularityNew createUserPopularity(long userId) {
    	UserPopularityNew userPopularity = new UserPopularityNew();
        userPopularity.setYearId(PopularityManager.instance.getYearId(Time.nowLong()));
		userPopularity.setUserId(userId);
        this.storageManager.create(userPopularity);
        //CommonResponse.updateUserSimpleView(userId);
        return userPopularity;
    }
    
    public Integer getCurrSeasonAlliRewardStage(long allianceId) {
        long now = Time.nowLong();
        int yearId = PopularityManager.instance.getYearId(now);
        int seasonId = PopularityManager.instance.getSeasonId(now);
        AlliancePopularityReward alliancePopularityReward = getAlliancePopularityReward(allianceId, yearId, seasonId);
        if (alliancePopularityReward == null || alliancePopularityReward.getStage().isEmpty()) {
            return 0;
        }
        return Collections.max(alliancePopularityReward.getStage());
    }
    
    public void log(long userId,long allianceId,PopularityLogType type,PopularityLogSource source,int monthPopularity,int yearPopularity) {
    	PopularityChangeLog log = new PopularityChangeLog();
    	log.setUserId(userId);
    	log.setAllianceId(allianceId);
    	log.setType(type);
    	log.setSource(source);
    	log.setMonthPopularity(monthPopularity);
    	log.setYearPopularity(yearPopularity);
    	log.setTime(Time.nowInt());
        this.storageManager.create(log);
    }
    
    @Deprecated
    public void logAllianceRewardHistory(long allianceId,int monthPopularity) {
    	AlliancePopularityHistoryRewardLog log = new AlliancePopularityHistoryRewardLog();
    	log.setAllianceId(allianceId);
    	log.setMonthPopularity(monthPopularity);
    	log.setTime(Time.nowInt());
        this.storageManager.create(log);
    }

    public void logAllianceRewardHistory(long allianceId, int seasonId, int seasonPopularity, int stage, int buffGid) {
        AlliancePopularityHistoryRewardLog log = new AlliancePopularityHistoryRewardLog();
        log.setAllianceId(allianceId);
        log.setSeasonId(seasonId);
        log.setSeasonPopularity(seasonPopularity);
        log.setStage(stage);
        log.setBuffGid(buffGid);
        log.setTime(Time.nowInt());
        this.storageManager.create(log);
    }
    
    public int getRewardsPopularityCount(List<Reward> rewards) {
    	if(rewards == null || rewards.size() == 0)
    		return 0;
    	for(Reward reward : rewards) {
    		if(reward.getId() == GlobalType.userPopularity.id()) {
    			return reward.getCount();
    		}
    	}
    	return 0;
    }
    
    @Deprecated
    public UserPopularity get(long userId) {
    	UserPopularity userPopularity = this.storageManager.getCross(UserPopularity.class, userId);
        return userPopularity;
    }
    
    public List<UserPopularityNew> getUserPopularityNew(long userId) {
        return this.storageManager.query(UserPopularityNew.class, userId);
    }

    public UserPopularityNew getUserPopularityNew(long userId, int yearId) {
        List<UserPopularityNew> objs = getUserPopularityNew(userId);
        for (UserPopularityNew ent : objs) {
            if (ent.getYearId() == yearId) {
                return ent;
            }
        }
        return null;
    }

    public UserPopularityNew getCurrYearUserPopularityNew(long userId) {
        return getUserPopularityNew(userId, PopularityManager.instance.getYearId(Time.nowLong()));
    }

    // 附带刷新内存和排行榜
    public void update(UserPopularityNew userPopularityNew) {
        this.storageManager.update(userPopularityNew);
        refreshUserPopularity(userPopularityNew.getUserId());
    }

    public void checkPopularity(long userId) {
        UserPopularityNew userPopularity = getCurrYearUserPopularityNew(userId);
        if (userPopularity == null) {
            return;
        }
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu.hasAlliance()) {
            return;
        }
    }
    
    public void setCd(UserPopularityNew userPopularity) {
        if (userPopularity == null) {
            return;
        }
        UserInfo userInfo = AccountService.instance.getUserInfo(userPopularity.getUserId());
        if (userInfo == null || !userInfo.hasAlliance()) {
            return;
        }
        AllianceMember member = AllianceService.instance.getAllianceMember(userInfo.getAllianceId(), userPopularity.getUserId());
        if (member == null) {
            return;
        }
        userPopularity.setCd(member.getJoinTime() * 1000L + GlobalConf.instance.getAlliPopularityCd() * Time.Day);
        this.storageManager.update(userPopularity);
        //update(userPopularity, false);
        //long delay = userPopularity.getCd() - Time.nowLong();
        //if (delay >= 0) {
        //    ScheduleEventManager.instance.submit(new PopularityCheckCdEvent(delay, userPopularity.getUserId()));
        //}
    }
    
    public void joinAlliance(long userId, int time) {
        int yearId = PopularityManager.instance.getYearId(Time.nowLong());
        UserPopularityNew userPopularityNew = getUserPopularityNew(userId, yearId);
        if (userPopularityNew == null) {
            userPopularityNew = new UserPopularityNew();
            userPopularityNew.setYearId(yearId);
            userPopularityNew.setUserId(userId);
            this.storageManager.create(userPopularityNew);
        }
        userPopularityNew.setCd(time * 1000L + GlobalConf.instance.getAlliPopularityCd() * Time.Day);
        update(userPopularityNew);
        long delay = userPopularityNew.getCd() - Time.nowLong();
        if (delay >= 0) {
            ScheduleEventManager.instance.submit(new PopularityCheckCdEvent(delay, userId));
        }
    }
    
    public void processLogin(UserInfo user) {
    	UserPopularityNew userPopularity = getCurrYearUserPopularityNew(user.getId());
        if(userPopularity == null) {
        	userPopularity = createUserPopularity(user.getId());
        }
        if (userPopularity.getCd() <= 0) {
            setCd(userPopularity);
        }
        long delay = userPopularity.getCd() - Time.nowLong();
        if (user.hasAlliance() && delay >= 0) {
            ScheduleEventManager.instance.submit(new PopularityCheckCdEvent(delay, userPopularity.getUserId()));
        }
    }
    
    public void popularityChange(UserInfo user, int growPopularity) {
        if (growPopularity == 0)
            return;
        
        WorldUserManager.getInstance().refreshUser(user.getId());
        if (user.hasAlliance()) {
            WorldAllianceManager.getInstance().deltaAlliancePopularity(user.getAllianceId(), growPopularity);
        }
        
        RankingManager.instance.recordRanking(RankInfoType.UserPopularity, user.getId());
        
    }
    
    public void addAlliancePopularity(long allianceId,int value) {
    	AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
    	if(allianceInfo != null) {
            WorldAllianceLockManager.getInstance().lockAlliance(allianceId);
            AlliancePopularity alliancePopularity = getAlliancePopularity(allianceId);
            if (alliancePopularity == null) {
                alliancePopularity = createAlliancePopularity(allianceId);
            }
            alliancePopularity.addPopularity(value);
            update(alliancePopularity);
            refreshAlliancePopularity(allianceId);
            sendAllianceReward(allianceId);
        }
    }
    
    // 刷新个人声望内存数据并更新排行榜
    public void refreshUserPopularity(long userId) {
        WorldUserManager.getInstance().refreshUser(userId);
        CommonResponse.getUpdate(userId).userInfo = ViewService.instance.createUserInfoView(userId);
    	RankingManager.instance.recordRanking(RankInfoType.UserPopularity, userId);
    }
    
    // 刷新联盟声望内存数据并更新排行榜
    public void refreshAlliancePopularity(long allianceId) {
    	 WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceWrite(allianceId);
         if (alliance == null) {
             return;
         }
         alliance.setSeasonPopularity(getAllianceSeasonPopularity(alliance.getId()));
         alliance.setAnnualPopularity(getAllianceAnnualPopularity(alliance.getId()));
         alliance.setAlliIndiSeasonPopularity(getAllianceIndiSeasonPopularity(alliance.getId()));
         alliance.setAlliIndiAnnualPopularity(getAllianceIndiAnnualPopularity(alliance.getId()));
         alliance.update();
         RankingManager.instance.recordRanking(RankInfoType.AlliancePopularity, allianceId);
    }
    
    /**
     * huo取联盟月度声望
     * @param id
     * @return
     */
    @Deprecated
    public int getAllianceCurPopularity(long id) {
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(id);
        int popularity = 0;
        for (AllianceMember member : members) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(member.getUserId());
            if(user != null) {
            	 int userCurPopularity = user.getCurPopularity();
                 popularity += userCurPopularity;
            }
        }
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(id);
        if(allianceInfo != null) {
        	popularity += allianceInfo.getMonthPopularity();
        }
        return popularity;
    }

    /**
     * 联盟赛季声望=所有成员的赛季声望+联盟专属赛季声望
     */
    public int getAllianceSeasonPopularity(long allianceId) {
        int popularity = 0;
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo == null) {
            return popularity;
        }
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(member.getUserId());
            if (user != null) {
//                int currSeasonId = PopularityManager.instance.getCurrSeasonId();
//                if (user.getSeasonId() != currSeasonId) {
//                    refreshUserPopularity(user.getId());
//                }
                popularity += user.getSeasonPopularity(Time.nowLong());
            }
        }
        popularity += getAllianceIndiSeasonPopularity(allianceId);
        return popularity;
    }
    
    public int getAllianceAnnualPopularity(long allianceId) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo == null) {
            return 0;
        }
        int popularity = 0;
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(member.getUserId());
            if(user != null) {
                popularity += user.getAnnualPopularity(Time.nowLong());
            }
        }
        popularity += getAllianceIndiAnnualPopularity(allianceId);
        return popularity;
    }
    
    /**
     * 获取联盟专属季度声望
     *
     * @param allianceId 联盟id
     * @return
     */
    public int getAllianceIndiSeasonPopularity(long allianceId) {
        int popularity = 0;
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo == null) {
            return popularity;
        }
        PopularitySeasonConf seasonConf = PopularityManager.instance.getCurrSeasonConf();
        for (Map.Entry<Integer, List<Integer>> months : seasonConf.getMonths().entrySet()) {
            int year = months.getKey();
            AlliancePopularity alliancePopularity = getAlliancePopularity(allianceId, year);
            if (alliancePopularity == null) {
                continue;
            }
            for (Integer month : months.getValue()) {
                popularity += alliancePopularity.getPopularity(month);
            }
        }
        return popularity;
    }
    
    public int getAllianceIndiAnnualPopularity(long allianceId) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo == null) {
            return 0;
        }
        AlliancePopularity alliancePopularity = getAlliancePopularity(allianceId);
        if (alliancePopularity == null) {
            return 0;
        }
        return alliancePopularity.getAnnualPopularity();
    }

    public int getUserSeasonPopularity(UserInfo user) {
        int popularity = 0;
        PopularitySeasonConf seasonConf = PopularityManager.instance.getCurrSeasonConf();
        for (Map.Entry<Integer, List<Integer>> months : seasonConf.getMonths().entrySet()) {
            UserPopularityNew userPopularity = getUserPopularityNew(user.getId(), months.getKey());
            if (userPopularity == null) {
                continue;
            }
            for (Integer month : months.getValue()) {
                popularity += userPopularity.getPopularity(month);
            }
        }
        return popularity;
    }
    
    public Map<String, Integer> getUserSeasonMthPopularity(UserInfo user) {
        Map<String, Integer> mthPopularity = Maps.newHashMap();
        PopularitySeasonConf seasonConf = PopularityManager.instance.getCurrSeasonConf();
        for (Map.Entry<Integer, List<Integer>> months : seasonConf.getMonths().entrySet()) {
            UserPopularityNew userPopularity = getUserPopularityNew(user.getId(), months.getKey());
            if (userPopularity == null) {
                continue;
            }
            for (Integer month : months.getValue()) {
                mthPopularity.put(seasonId(months.getKey(), month), userPopularity.getPopularity(month));
            }
        }
        return mthPopularity;
    }
    
    public String seasonId(int year, int month0) {
        return year + "_" + month0;
    }

    public void onBootstrap() {
//    	ScheduleEventManager.instance.submitWithFixedDelay(new AlliancePopularityMonthRewardEvent(0), 3 * Time.Minute, 5 * Time.Minute);
//    	ScheduleEventManager.instance.submitWithFixedDelay(new ClearUserPopularityEvent(0), 3 * Time.Minute, 5 * Time.Minute);
//        ScheduleEventManager.instance.submit(new PopularitySeasonRewardEvent(3 * Time.Minute));
    }

    // 调用发奖的地方需要锁联盟
    public void sendAllianceReward(long allianceId) {
//        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
//        if (allianceInfo == null) {
//            return;
//        }
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceWrite(allianceId);
        if (alliance == null) {
            return;
        }
        int allianceSeasonPopularity = alliance.getSeasonPopularity();
        List<AlliancePopularityRewardConf> rewardConfList = ConfigManager.getInstance().getAlliancePopularityRewardConfs();
        long now = Time.nowLong();
        int yearId = PopularityManager.instance.getYearId(now);
        int seasonId = PopularityManager.instance.getSeasonId(now);
        AlliancePopularityReward alliancePopularityReward = getOrCreateAlliancePopularityReward(allianceId, yearId, seasonId);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AlliancePopularityRewardConf rewardConf : rewardConfList) {
            if (allianceSeasonPopularity < rewardConf.getCount() || alliancePopularityReward.haveStage(rewardConf.getCount())) {
                continue;
            }
            alliancePopularityReward.addStage(rewardConf.getCount());
            this.storageManager.update(alliancePopularityReward);
            int allianceBuffGid = rewardConf.getAllianceBuffGid();
            AlliancePopularityEffectConf effectConf = ConfigManager.getInstance().getAlliancePopularityEffectConfMap().get(allianceBuffGid);
            if(effectConf != null) {
                int color = effectConf.getPickColor().get(effectConf.getPickColor().size() - 1);
                int effect = effectConf.getPickEffect().get(effectConf.getPickEffect().size() - 1);
                AllianceService.instance.setAllianceFlagIconBox(allianceId, color, effect);
            }
            if(allianceBuffGid > 0) {
                long end = PopularityManager.instance.getSeasonConf(seasonId + 1).getEnd();
                AllianceBuffService.instance.asyncAddAllianceBuff(allianceId, allianceBuffGid, 0, end);
            }
            logAllianceRewardHistory(allianceId, seasonId, allianceSeasonPopularity, rewardConf.getCount(), allianceBuffGid);
            for (AllianceMember member : members) {
                if (!WorldUserManager.getInstance().isActiveUser(member.getUserId())) {
                    LoggerService.debug("sendAllianceReward alliance {} user {} is not an active user.", allianceId, member.getUserId());
                    continue;
                }
                UserPopularityReward userPopularityReward = getOrCreateUserPopularityReward(member.getUserId(), yearId, seasonId);
                if (userPopularityReward.haveStage(rewardConf.getCount())) {
                    continue;
                }
                userPopularityReward.addStage(rewardConf.getCount());
                this.storageManager.update(userPopularityReward);
                Mails.sendAllianceSeasonPopularityMail(allianceId, member.getUserId(), rewardConf.getRewards(), seasonId, rewardConf.getCount());
                LoggerService.debug("sendAllianceReward alliance {} userId {} sent alliance season {} stage {} popularity reward mail", allianceId, member.getUserId(), seasonId, rewardConf.getCount());
            }
            LoggerService.debug("sendAllianceReward alliance {} alliance popularity {}, buffId {}.", allianceId, allianceSeasonPopularity, allianceBuffGid);
        }

    }
    
    public void leaveAlliance(long userId, long allianceId) {
        refreshUserPopularity(userId);
        refreshAlliancePopularity(allianceId);
    }
    
    public void loadAllianceIdForFirstReward() {
        if (this.allianceIdList == null) {
            this.allianceIdList = Lists.newArrayList();
            List<Long> allianceIds = AllianceService.instance.getAllAllianceIds();
            this.allianceIdList.addAll(allianceIds);
            List<Long> alreadyGetRewardId = AllianceExtService.instance.getPopularityFirstRewardId();
            if (!alreadyGetRewardId.isEmpty()) {
                this.allianceIdList.removeAll(alreadyGetRewardId);
            }
            LoggerService.debug("loadAllianceIdForFirstReward size {}", this.allianceIdList.size());
        }
    }

    public List<Long> getAllianceIdList() {
        return allianceIdList;
    }

    public int getGroupSize() {
        return groupSize;
    }

    // 重新加载联盟的声望
    // test修改当前赛季ID时需要重新加载一下用于测试的联盟的声望
    public void forceRefreshPopularity(long allianceId) {
        AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
        if (allianceInfo == null) {
            return;
        }
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            long userId = member.getUserId();
            WorldUserManager.getInstance().refreshUser(userId);
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser.isOnline()) {
                CommonResponse.getUpdate(userId).seasonPopularityId = PopularityManager.instance.getSeasonId(Time.nowLong());
                CommonResponse.getUpdate(userId).seasonPopularityEndTime = (int) (PopularityManager.instance.getSeasonEndTime() / Time.Second);
            }
            RankingManager.instance.recordRanking(RankInfoType.UserPopularity, userId);
        }
    }
}
