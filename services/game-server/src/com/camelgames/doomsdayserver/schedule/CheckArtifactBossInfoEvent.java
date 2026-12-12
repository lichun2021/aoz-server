package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAct;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.ArtifactBossActivityManager;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class CheckArtifactBossInfoEvent extends ScheduleEvent {

    public CheckArtifactBossInfoEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        ArtifactBossActivityConf conf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            return;
        }
        long openTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (openTime == 0 || openTime + Time.Day * conf.getShowDays() > Time.nowLong()) {
            return;
        }
        long curBossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossAct curAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), curBossWeek);
        if (curAct == null) {
            curAct = new ArtifactBossAct();
            curAct.setActivityId(conf.getId());
            curAct.setBossWeek(curBossWeek);
            curAct.setStartTime(curBossWeek + (conf.getEventDay() - 1) * Time.Day);
            curAct.setEndTime(curAct.getStartTime() + conf.getLastHour() * Time.Hour);
            ArtifactBossService.instance.createArtifactBossAct(curAct);
        }

        if (curAct.getTodayGid() < 0 && curAct.isValid()) {
            int diff = NpcService.instance.getMaxOpenMonsterLevel();
            curAct.setDiff(diff + 1);
            curAct.setGids(conf.randomMonsterGids(diff));
            ArtifactBossService.instance.updateArtifactBossAct(curAct);

            List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : allUser) {
                WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                if (wu == null) {
                    continue;
                }
                ActivityExhibitionItem item = conf.toExhibitonItem(wu.getLanguage(), curAct.getStartTime(), curAct.getEndTime());
                if (item != null) {
                    CommonResponse.addCreateView(userId, item);
                }
                CommonResponse.getUpdate(userId).artifactBossMaxTimes = ArtifactBossService.instance.getArtifactBossMaxNum(userId);
                CommonResponse.getUpdate(userId).artifactBossCurTimes = ArtifactBossService.instance.getArtifactBossCurNum(userId);
            }
            ScheduleEventManager.instance.submit(new RefreshAllRamdonNodeEvent());
        }

        long nextBossWeek = curBossWeek + Time.Week;
        ArtifactBossAct nextAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), nextBossWeek);
        if (nextAct == null) {
            nextAct = new ArtifactBossAct();
            nextAct.setActivityId(conf.getId());
            nextAct.setBossWeek(nextBossWeek);
            nextAct.setStartTime(nextBossWeek + (conf.getEventDay() - 1) * Time.Day);
            nextAct.setEndTime(nextAct.getStartTime() + conf.getLastHour() * Time.Hour);
            ArtifactBossService.instance.createArtifactBossAct(nextAct);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
