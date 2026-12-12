package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.ActivityInCitywarState;
import com.camelgames.doomsdayserver.bean.activity.common.InCityWarActivityConf;
import com.camelgames.doomsdayserver.service.InCityWarActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.tools.Time;

public class CheckInCitywarActivityEvent extends ScheduleEvent {
    long activityId;

    public CheckInCitywarActivityEvent(long activityId, long delay) {
        super(delay);
        this.activityId = activityId;
    }

    @Override
    public String getId() {
        return String.format("%s_%d", this.getClass().getName(), activityId);
    }

    @SuppressWarnings("unchecked")
    @Override
    public void exec() {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getActivity(activityId);
        if (conf == null) {
            LoggerService.error("CheckInCitywarActivityEvent can not find conf!id=%d", activityId);
            return;
        }

        GameStorageManager storage = GameStorageManager.getInstance();
        ActivityInCitywarState state = storage.get(ActivityInCitywarState.class, activityId);
        if (state == null) {
            state = new ActivityInCitywarState();
            state.setActivityId(activityId);
            state.setDailyScoreRewardTime(0);
            state.setFinalRankTime(0);
            state.setGroupId(conf.getGroupId());
            storage.create(state);
        }
        if (state.getFinalRankTime() > 0) { //已经完成了最后的奖励发放
            LoggerService.debug("CheckInCitywarActivityEvent activity already finish rank mail! activityId={}", this.activityId);
            return;
        }

        long now = Time.nowLong();
        long nowScoreRewardTime = Time.startOfDay(now);

//        long activityBeginTime = conf.getBase().getBeginTime() * Time.Second;
//        long beginDailyScoreRewardTime = Time.startOfDay(activityBeginTime) + Time.Day;
//        if (nowScoreRewardTime >= beginDailyScoreRewardTime) {
//            long scoreRewardTime = beginDailyScoreRewardTime;
//            while (state.getDailyScoreRewardTime() >= scoreRewardTime && scoreRewardTime <= nowScoreRewardTime) {
//                scoreRewardTime += Time.Day;
//            }
//            if (scoreRewardTime <= nowScoreRewardTime) {
//                state.setDailyScoreRewardTime(scoreRewardTime);
//                storage.update(state);
//                boolean hasRewardEvent = InCityWarActivityService.instance.addDailyRewardEvent(conf, state.getDailyScoreRewardTime());
//                if (scoreRewardTime < nowScoreRewardTime) { //可能连续缺了好几天的结算，如果有要补的数据就延时10分钟
//                    long delay = hasRewardEvent ? 10 * Time.Minute : 0;
//                    ScheduleEventManager.instance.submit(new CheckInCitywarActivityEvent(this.activityId, delay));
//                    LoggerService.debug("CheckInCitywarActivityEvent maybe miss some daily reward! activityId={}, rewardTime={}, delay={}", this.activityId,
//                            scoreRewardTime, delay);
//                } else {
//                    addNextCheckEvent(conf, now, nowScoreRewardTime);
//                }
//                return;
//            }
//        }

        if (now > conf.getBase().getEndTime() * Time.Second + 5 * Time.Minute) {
//            if (state.getDailyScoreRewardTime() < nowScoreRewardTime + Time.Day) {
//                state.setDailyScoreRewardTime(nowScoreRewardTime + Time.Day);
//                storage.update(state);
//                InCityWarActivityService.instance.addDailyRewardEvent(conf, state.getDailyScoreRewardTime());
//                LoggerService.debug("CheckInCitywarActivityEvent final daily reward! activityId={}, rewardTime={}", this.activityId,
//                        state.getDailyScoreRewardTime());
//                addNextCheckEvent(conf, now, nowScoreRewardTime);
//                return;
//            }

            state.setFinalRankTime(now);
            storage.update(state);
            InCityWarActivityService.instance.addFinalRankRewardEvent(conf);
            LoggerService.debug("CheckInCitywarActivityEvent final rank reward! activityId={}, finalranktime={}", this.activityId, state.getFinalRankTime());

            return;
        }
        addNextCheckEvent(conf, now, nowScoreRewardTime);
    }

    private void addNextCheckEvent(InCityWarActivityConf conf, long now, long nowScoreRewardTime) {
        long nextDailyRewardDelay = nowScoreRewardTime + Time.Day - now;
        long activityEndDelay = Math.max(0, conf.getBase().getEndTime() * Time.Second - now);
        long delay = Math.min(activityEndDelay, nextDailyRewardDelay) + 5 * Time.Minute;
        if (activityEndDelay <= nextDailyRewardDelay) { //考虑到多个服务器同时访问中心数据库，设置一个随机时间把访问分开
            delay += (long) (Math.random() * 10 * Time.Minute);
        }
        ScheduleEventManager.instance.submit(new CheckInCitywarActivityEvent(this.activityId, delay));
        LoggerService.debug("CheckInCitywarActivityEvent add normal next check time! activityId={}, delay={}", this.activityId, delay);
    }
}
