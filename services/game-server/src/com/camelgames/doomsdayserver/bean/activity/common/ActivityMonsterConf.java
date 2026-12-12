package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.ActivityMonsterState;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewActivityMonsterLevelReward;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.base.Strings;

public class ActivityMonsterConf extends CommonActivityConf {
    List<ActivityMonsterLevelRewardConf> levelRewardConfList = new ArrayList<ActivityMonsterLevelRewardConf>();
    private ActivityDamageRatioCountConf damageRatioCountConf;
    protected int maxTimes = 0;
    public List<ActivityMonsterLevelRewardConf> getLevelRewardConfList() {
        return levelRewardConfList;
    }

    public void setLevelRewardConfList(List<ActivityMonsterLevelRewardConf> levelRewardConfList) {
        this.levelRewardConfList = levelRewardConfList;
    }

    public void parseConstants() {
        Element root = base.getXml().getRootElement().element("constants");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String s = row.getCellByName("maxTimes").getString();
            if (Strings.isNullOrEmpty(s))
                return;
            maxTimes = row.getCellByName("maxTimes").getInt();
        }
    }
    
    public void parseDamageRatio() {
        this.damageRatioCountConf = new ActivityDamageRatioCountConf(base.getXml().getRootElement().element("reward_num"));

    }

    public ActivityMonsterLevelRewardConf getKillRewardByLevel(int level) {
        for (ActivityMonsterLevelRewardConf rewardConf : levelRewardConfList) {
            if (rewardConf.getLevel() == level) {
                return rewardConf;
            }
        }
        return null;
    }

    @Override
    public void init() {
    }

    public List<List<Reward>> getAllKilledRewardList() {
        List<List<Reward>> retList = new ArrayList<List<Reward>>();
        for (ActivityMonsterLevelRewardConf r : levelRewardConfList) {
            retList.add(r.killedRandomRewards);
        }
        return retList;

    }

    public List<ViewActivityMonsterLevelReward> getAllLevelRewardList() {
        List<ViewActivityMonsterLevelReward> retList = new ArrayList<ViewActivityMonsterLevelReward>();
        for (ActivityMonsterLevelRewardConf r : levelRewardConfList) {
            ViewActivityMonsterLevelReward view = new ViewActivityMonsterLevelReward();
            view.rewards = r.randomRewards;
            retList.add(view);
        }
        return retList;
    }
    public int getMaxTimes() {
        return maxTimes;
    }

    public List<Reward> getScoreRewards(double damageRatio, int level) {
        ActivityMonsterState bossState = ActivityService.instance.getCurrentActivityBossState();
        ActivityMonsterLevelRewardConf conf = getKillRewardByLevel(level);
        if (conf == null || bossState == null) {
            LoggerService.error("getScoreRewards level:{},damageScore:{}", level, damageRatio);
            return new ArrayList<Reward>();
        } else {
            int count = damageRatioCountConf.getRewardCount(damageRatio);
            int index = ActivityService.instance.getMonsterPoolIndex(bossState.getStartTime());
            return RewardUtil.combine(conf.getRewardByCount(count, index));
        }
    }
}
