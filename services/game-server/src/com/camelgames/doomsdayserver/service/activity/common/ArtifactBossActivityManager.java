package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossAct;
import com.camelgames.doomsdayserver.bean.activity.artifactboss.ArtifactBossUser;
import com.camelgames.doomsdayserver.bean.activity.common.ArtifactBossActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.ArtifactBossService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ArtifactBossActivityManager extends ActivityManager {

    public static ArtifactBossActivityManager instance;

    public ArtifactBossActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<ArtifactBossActivityConf> activityList = new CopyOnWriteArrayList<ArtifactBossActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.ArtifactBoss;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        ArtifactBossActivityConf conf = new ArtifactBossActivityConf(newConf);
        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
        }
        sendActivity(conf);
        return isExist;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        ArtifactBossActivityConf removeConf = null;
        for (ArtifactBossActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
                removeActivity(removeConf);
                break;
            }
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        return addActivityConf(newConf);
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        ArtifactBossActivityConf conf = getCurrentActivity();
        if (conf == null) {

            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }

        long bossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossUser bossUser = ArtifactBossService.instance.findArtifactBossUser(userId, activityId, bossWeek);
        int remainFightCount = 0;
        if (bossUser == null) {
            remainFightCount = conf.getMaxFightNum();
        } else {
            remainFightCount = conf.getMaxFightNum() - bossUser.getFightCount();
        }
        return remainFightCount > 0 ? remainFightCount : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        ArtifactBossActivityConf conf = getCurrentActivity();
        if (conf != null) {
            long curBossWeek = ArtifactBossService.instance.getCurBossWeek();
            ArtifactBossAct curAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), curBossWeek);
            if (curAct != null) {
                ArtifactBossAct validAct = curAct;
                if (System.currentTimeMillis() > curAct.getEndTime()) {
                    long nextBossWeek = curBossWeek + Time.Week;
                    ArtifactBossAct nextAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), nextBossWeek);
                    if (nextAct != null) {
                        validAct = nextAct;
                    }
                }
                ActivityExhibitionItem item = conf.toExhibitonItem(language, validAct.getStartTime(), validAct.getEndTime());
                if (item != null) {
                    list.add(item);
                }
            }
        }
        return list;
    }

    public void sendActivity(ArtifactBossActivityConf activity) {

    }

    protected void removeActivity(ArtifactBossActivityConf activity) {

    }

    public ArtifactBossActivityConf getCurrentActivity() {
        for (ArtifactBossActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                return conf;
        }
        return null;
    }

    public int getMaxRallyTroopNum() {
        ArtifactBossActivityConf conf = this.getCurrentActivity();
        return conf == null ? 5 : conf.getMaxRallyNum();
    }

    public int getMaxFightNum() {
        ArtifactBossActivityConf conf = this.getCurrentActivity();
        return conf == null ? 0 : conf.getMaxFightNum();
    }

    public int getStamina() {
        ArtifactBossActivityConf conf = this.getCurrentActivity();
        return conf == null ? 10 : conf.getStamina();
    }

    public List<Reward> getUserKillReward(long userId, long activityId, int gid, int level, int troopNum, long damagePercent) {
        long bossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossUser bossUser = ArtifactBossService.instance.findArtifactBossUser(userId, activityId, bossWeek);

        for (ArtifactBossActivityConf conf : this.activityList) {
            if (conf.getId() == activityId) {
                return conf.getUserKillRewards(gid, level, troopNum, damagePercent, bossUser.getCommon(), bossUser.getSenior());
            }
        }
        return new ArrayList<Reward>();
    }

    public boolean hasValidAct() {
        ArtifactBossActivityConf conf = ArtifactBossActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            return false;
        }
        long openTime = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second;
        if (openTime == 0 || openTime + Time.Day * conf.getShowDays() > Time.nowLong()) {
            return false;
        }
        long curBossWeek = ArtifactBossService.instance.getCurBossWeek();
        ArtifactBossAct curAct = ArtifactBossService.instance.findArtifactBossAct(conf.getId(), curBossWeek);
        return curAct != null && curAct.isValid();
    }

}
