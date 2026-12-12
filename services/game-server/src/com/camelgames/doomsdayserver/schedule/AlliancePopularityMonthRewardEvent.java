package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPopularity;
import com.camelgames.doomsdayserver.configs.AlliancePopularityEffectConf;
import com.camelgames.doomsdayserver.configs.AlliancePopularityRewardConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class AlliancePopularityMonthRewardEvent extends ScheduleEvent {
	private int offset ;
    public AlliancePopularityMonthRewardEvent(int offset) {
        super(0);
        this.offset = offset;
    }

    @Override
    public void exec() {
        try {
//            long now = Time.nowLong();
//            long monthFirstDay = Time.getFirstDayOfMonth();
//            monthFirstDay += offset*Time.Day;
//            int month = Time.month(Time.getFirstDayOfMonth() - Time.Day);
//            LoggerService.debug("AlliancePopularityMonthRewardEvent monthFirstDay:{}", monthFirstDay);
//            if (now > monthFirstDay + Time.Minute*3 && now < monthFirstDay + Time.Day) {
//                JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
//                Set<Long> allianceIds = Sets.newHashSet();
//                List<Map> list = dbTool.getList("select id, last_popularity_month_reward_time from " + AllianceInfo.EntryTableName, new Object[] {});
//                for (Map<?, ?> row : list) {
//                    long id = ((Number) row.get("id")).longValue();
//                    long lastPopularityMonthRewardTime = ((Number) row.get("last_popularity_month_reward_time")).longValue();
//                    if (Time.isSameDay(now, lastPopularityMonthRewardTime))
//                        continue;
//                    if (allianceIds.size() >= Math.max(200, list.size() / 30))
//                        continue;
//                    allianceIds.add(id);
//                }
//
//                for (long allianceId : allianceIds) {
//                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
//                    long lastRewardTime = alliance.getLastPopularityMonthRewardTime();
//                    alliance.setLastPopularityMonthRewardTime(now);
//                    int alliancePopularity = PopularityService.instance.getAllianceCurPopularity(allianceId);
//                    PopularityService.instance.logAllianceRewardHistory(allianceId, alliancePopularity);
//                    alliance.setMonthPopularity(0);
//                    if (!Time.isSameYear(lastRewardTime, now)) {
//                        alliance.setYearPopularity(0);
//                    }
//                    AllianceService.instance.update(alliance);
//
//                    List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
//                    for (AllianceMember member : members) {
//                        if (!WorldUserManager.getInstance().isActiveUser(member.getUserId())) {
//                            LoggerService.debug("AlliancePopularityMonthRewardEvent, user {} not active user and no territory mail!", member.getUserId());
//                            continue;
//                        }
//                        UserPopularity userPopularity = PopularityService.instance.get(member.getUserId());
//                        UserInfo user = AccountService.instance.getUserInfo(member.getUserId());
//                        if(userPopularity != null && user != null) {
//                            int count = userPopularity.getCurPopularity();
//                            userPopularity.setLastMonthClearTime(now);
//                            userPopularity.setCurPopularity(0);
//                            if (!Time.isSameYear(userPopularity.getLastYearClearTime(), now)) {
//                                userPopularity.setMaxPopularity(0);
//                                userPopularity.setLastYearClearTime(now);
//                            }
//                            PopularityService.instance.updateUserPopularity(userPopularity);
//                            PopularityService.instance.refreshUserPopularity(member.getUserId());
//                            if(user.hasAlliance()) {
//                                PopularityService.instance.refreshAlliancePopularity(user.getAllianceId());
//                            }
//                            LoggerService.debug("ClearUserPopularityEvent in AlliancePopularityMonthRewardEvent monthclear user:{},count:{}",member.getUserId(),count);
//                        }
//                    }
//                    
//                    LoggerService.debug("AlliancePopularityMonthRewardEvent allianceId:{}, alliancePopularity:{}",allianceId,alliancePopularity);
//                    if(alliancePopularity == 0)
//                    	continue;
//                    
//                    List<AlliancePopularityRewardConf> rewardConfs = ConfigManager.getInstance().getAlliancePopularityRewardConfs();
//                    AlliancePopularityRewardConf rewardConf = null;
//                    for(AlliancePopularityRewardConf conf : rewardConfs) {
//                    	if(alliancePopularity >= conf.getCount())
//                    		rewardConf = conf;
//                    }
//                    if(rewardConf == null)
//                    	continue;
//                    int allianceBuffGid = rewardConf.getAllianceBuffGid();
//                    AlliancePopularityEffectConf conf = ConfigManager.getInstance().getAlliancePopularityEffectConfMap().get(allianceBuffGid);
//                    if(conf != null) {
//                    	int color = conf.getPickColor().get(conf.getPickColor().size() -1);
//                    	int effect = conf.getPickEffect().get(conf.getPickEffect().size() - 1);
//                    	AllianceService.instance.setAllianceFlagIconBox(allianceId, color, effect);
//                    }
//                    if(allianceBuffGid > 0) {
//                    	AllianceBuffService.instance.asyncAddAllianceBuff(allianceId, allianceBuffGid, 0);
//                    }
//                    for (AllianceMember member : members) {
//                        if (!WorldUserManager.getInstance().isActiveUser(member.getUserId())) {
//                            LoggerService.debug("AlliancePopularityMonthRewardEvent, user {} not active user and no territory mail!", member.getUserId());
//                            continue;
//                        }
//                        Mails.sendAlliancePopularityMail(allianceId, member.getUserId(), rewardConf.getRewards(), month, alliancePopularity, (int) (now / Time.Second));
//                        LoggerService.debug("AlliancePopularityMonthRewardEvent userId:{} sent rewardMail",member.getUserId());
//                    }
//                    LoggerService.debug("AlliancePopularityMonthRewardEvent alliance:{},alliancePopularity :{},buffId:{}",allianceId,alliancePopularity,allianceBuffGid);
//                }
//            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }
    
    @Override
    public String getId() {
        return getEventId();
    }

    public static String getEventId() {
        return AlliancePopularityMonthRewardEvent.class.getSimpleName();
    }
}
