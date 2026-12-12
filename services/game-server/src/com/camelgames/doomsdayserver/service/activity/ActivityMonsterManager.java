package com.camelgames.doomsdayserver.service.activity;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.ActivityMonsterState;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.ActivityMonsterConf;
import com.camelgames.doomsdayserver.bean.activity.common.ActivityMonsterLevelRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityMonster;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityMonsterLevelReward;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.SingleActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;

public class ActivityMonsterManager extends SingleActivityManager<ActivityMonsterConf> {
    public static ActivityMonsterManager instance;
    ActivityMonsterConf conf;
    @SuppressWarnings("unused")
    private ActivityMonsterState lastState;
    @SuppressWarnings("unused")
    private ActivityMonsterState currentState;
    private volatile boolean refresh;

    public ActivityMonsterManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.activityMonster;
    }

    private void refreshState() {
        currentState = ActivityService.instance.getCurrentActivityBossState();
        lastState = ActivityService.instance.getNewetActivityMonsterState();
        refresh = false;
    }

    @Override
    protected ActivityMonsterConf createCustomActivityConf(ActivityBaseConf baseConf) {
        try {
            Element root = baseConf.getXml().getRootElement().element("task");
            List<Element> childElements = root.elements();
            List<ActivityMonsterLevelRewardConf> ruleList = new ArrayList<ActivityMonsterLevelRewardConf>();
            for (Element child : childElements) {
                Row row = new Row(child);
                ruleList.add(new ActivityMonsterLevelRewardConf(row));
            }

            ActivityMonsterConf monsterConf = new ActivityMonsterConf();
            monsterConf.setBase(baseConf);
            monsterConf.setLevelRewardConfList(ruleList);
            monsterConf.parseConstants();
            monsterConf.parseDamageRatio();
            return monsterConf;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public void checkStatus() {
        if (refresh) {
            refreshState();
        }
        super.checkStatus();
        ActivityMonsterState state = ActivityService.instance.getCurrentActivityBossState();
        // state==null 代表一次怪物活动都没有发生过
        if (!hasValidAct()) {
            if (state != null && state.isValid()) {
                // 活动过期,处理id==0的state
                ActivityService.instance.createNewestState(state);
                state.reset();
                ActivityService.instance.update(state);
                refresh = true;
            }
        } else {
            if (state == null) {
                state = ActivityService.instance.createCurrentState(currentConf);
                refresh = true;
            } else if (!state.isValid()) {
                state = ActivityService.instance.resetStateByConf(state, currentConf);
                refresh = true;
            } else if (state.isValid() && state.getActivityId() != currentConf.getBase().getId()) {
                // 活动配置直接做了修改
                ActivityService.instance.createNewestState(state);
                ActivityService.instance.resetStateByConf(state, currentConf);
                refresh = true;
            }
        }
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        ActivityMonsterConf act = ActivityMonsterManager.instance.getCurrentActivity();
        if (act == null) {
            LoggerService.debug("ActivityMonsterConf is null, uid:{}, activityId :{}", userId, activityId);
            return 0;
        }
        UserActivityMonster info = ActivityService.instance.getUserActivityMonsterActivity(userId, act.getBase().getId());
        if (info == null) {
            LoggerService.debug("UserActivityMonster is null, uid:{}, activityId :{}", userId, activityId);
            return 1;
        }
        int remainNum = act.getMaxTimes() - info.getTodayTimes();
        return remainNum > 0 ? remainNum : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    public List<Reward> getScoreRewards(double damageRatio, int level) {
        ActivityMonsterConf conf = getValidMonsterConf();
        return conf != null ? conf.getScoreRewards(damageRatio, level) : new ArrayList<Reward>();
    }

    public List<Reward> getKilledRandomReward(int gid, int level) {
        ActivityMonsterLevelRewardConf conf = getValidMonsterConf(level);
        if (conf == null) {
            LoggerService.error("getScoreRewards gid:{},level:{}", gid, level);
            return new ArrayList<Reward>();
        } else {
            return RewardUtil.combine(conf.getKilledRewards());
        }

    }

    public ActivityMonsterConf getValidMonsterConf() {
        ActivityMonsterConf retConf = null;
        if (hasValidAct()) {
            retConf = currentConf;
        } else {
            if (currentConf != null) {
                retConf = currentConf;
            } else {
                retConf = oldConf;
            }
        }
        return retConf;
    }

    // 1.找到当前的配置,发奖
    // 2.如果当前配置为null,找到上一次的配置
    // 3.如果没有返回空

    public ActivityMonsterLevelRewardConf getValidMonsterConf(int level) {
        ActivityMonsterConf retConf = getValidMonsterConf();
        if (retConf != null) {
            return retConf.getKillRewardByLevel(level);
        } else {
            return null;
        }
    }

    public List<List<Reward>> getAllKilledMapRewards() {
        if (currentConf == null) {
            return new ArrayList<List<Reward>>();
        } else {
            return currentConf.getAllKilledRewardList();
        }
    }

    public List<ViewActivityMonsterLevelReward> getLevelDamageRewards() {
        if (currentConf == null) {
            return new ArrayList<ViewActivityMonsterLevelReward>();
        } else {
            return currentConf.getAllLevelRewardList();
        }
    }
 }
