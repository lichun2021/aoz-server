package com.camelgames.doomsdayserver.world;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoginChannelService;
import com.camelgames.doomsdayserver.service.UserReviewPopService;

public class UserReviewPopManager {

    public static UserReviewPopManager instance = new UserReviewPopManager();

    private ScheduledExecutorService scheduleExecutor = Executors.newScheduledThreadPool(4);

    public void recordFirstKillMonster(final long userId, final int level, final List<Reward> normalReward, final List<Reward> extraRewards, final List<Reward> firstKillReward,
            final List<Reward> activityReward) {
        if (LoginChannelService.instance.isTaiQiChannel(userId))
            return;
        this.scheduleExecutor.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                UserReviewPopService.instance.recordFirstKillMonster(userId, level, normalReward, extraRewards, firstKillReward, activityReward);
            }
        });
    }

    public void recordCityLevelUp(final long userId, final int level) {
        if (LoginChannelService.instance.isTaiQiChannel(userId))
            return;
        this.scheduleExecutor.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                UserReviewPopService.instance.recordCityLevelUp(userId, level);
            }
        });
    }

    public void recordAttackVictory(final long userId, final Map<Long, PvpUser> attackerMap, final Map<Long, PvpUser> defenderMap, final Map<Integer, Integer> totalRobRes) {
        if (LoginChannelService.instance.isTaiQiChannel(userId))
            return;
        this.scheduleExecutor.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                UserReviewPopService.instance.recordAttackVictory(userId, attackerMap, defenderMap, totalRobRes);
            }
        });
    }

    public void recordDefenceVictory(final long userId, final Map<Long, PvpUser> attackerMap, final Map<Long, PvpUser> defenderMap) {
        if (LoginChannelService.instance.isTaiQiChannel(userId))
            return;
        this.scheduleExecutor.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                UserReviewPopService.instance.recordDefenceVictory(userId, attackerMap, defenderMap);
            }
        });
    }

}
