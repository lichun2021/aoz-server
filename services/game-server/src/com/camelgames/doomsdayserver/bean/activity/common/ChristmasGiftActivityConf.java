package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.Assertion;
import com.camelgames.GameEnum;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardLottoRandomPool;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;

public class ChristmasGiftActivityConf {

    public static enum ChristmasGiftActType implements GameEnum {
        Default(1), AnniversaryCake(2)
        ;

        ChristmasGiftActType(int id) {
            this.id = id;
        }

        private final int id;

        @Override
        public int id() {
            return id;
        }
    }

    protected ActivityBaseConf base;

    /**
     * 刷新间隔时间，单位是毫秒
     */
    protected long refreshIntervalInMills;
    protected List<RewardLottoRandomPool> rewardPools;
    //活动主题类型标识
    protected int actTheme;
    protected int actType; // 标识活动领奖类型
    protected Map<Integer, List<RewardLottoRandomPool>> levelRewardPools = Maps.newHashMap();
    protected Map<Integer, List<Reward>> levelUnlockRewards = Maps.newHashMap();
    protected List<Reward> clientRewardPools = Lists.newArrayList();
    private int levelRewardMax = 0;

    public ChristmasGiftActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseConstants();
        parseRewardConf(); //不同奖励任务的积分配置
        parseLevelReward();
    }

    public long getId() {
        return base.getId();
    }

    private void parseLevelReward() {
        Element root = base.getXml().getRootElement().element("level_reward");
        if (root == null) return;
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element element : childElements) {
            Row row = new Row(element);
            int level = row.getInt("level");
            List<RewardLottoRandomPool> rewardPools = Lists.newArrayList();
            for (int index = 1;; index++) {
                String rewardStr = row.getCellByName("Reward" + index).getString(null);
                String countStr = row.getCellByName("Count" + index).getString(null);
                if (StringUtils.isEmpty(rewardStr) || StringUtils.isEmpty(countStr)) {
                    break;
                }
                RewardLottoRandomPool pool = new RewardLottoRandomPool();
                pool.setRewardProbability(rewardStr, countStr);
                rewardPools.add(pool);
            }
            String unlockRewardStr = row.getString("unlockReward", "");
            if (!Strings.isNullOrEmpty(unlockRewardStr)) {
                levelUnlockRewards.put(level, ConfUtil.parseRewardStr(unlockRewardStr));
            }

            levelRewardPools.put(level, rewardPools);
            levelRewardMax = Math.max(levelRewardMax, level);
        }
    }

    private void parseConstants() {
        Element root = base.getXml().getRootElement().element("constants");
        Element child = (Element) root.elements().get(0);
        Row row = new Row(child);
        refreshIntervalInMills = row.getInt("interval") * Time.Minute;
        Assertion.isTrue(refreshIntervalInMills > 0, "config error! interval must > 0!");
        actTheme = row.getInt("theme", 1);
        actType = row.getInt("type", 1);
        clientRewardPools = ConfUtil.parseRewardStr(row.getString("rewardPool"));
    }

    private void parseRewardConf() {
        Element root = base.getXml().getRootElement().element("task");
        Element child = (Element)root.elements().get(0);
        Row row = new Row(child);

        rewardPools = Lists.newArrayList();
        for (int index = 1;; index++) {
            String rewardStr = row.getCellByName("Reward" + index).getString(null);
            String countStr = row.getCellByName("Count" + index).getString(null);
            if (StringUtils.isEmpty(rewardStr) || StringUtils.isEmpty(countStr)) {
                break;
            }
            RewardLottoRandomPool pool = new RewardLottoRandomPool();
            pool.setRewardProbability(rewardStr, countStr);
            rewardPools.add(pool);
        }
    }

    public List<Reward> getRewards() {
        List<Reward> result = Lists.newArrayList();
        for (RewardLottoRandomPool pool : rewardPools) {
            result.addAll(pool.getRandomReward());
        }
        return result;
    }

    public List<Reward> getLevelRewards(int level) {
        List<Reward> result = Lists.newArrayList();
        List<RewardLottoRandomPool> rewardPools = this.levelRewardPools.get(level);
        if (rewardPools == null) {
            return result;
        }
        for (RewardLottoRandomPool pool : rewardPools) {
            result.addAll(pool.getRandomReward());
        }
        return result;
    }

    public List<Reward> getRewardsForClient() {
        List<Reward> result = Lists.newArrayList();
        for (RewardLottoRandomPool pool : rewardPools) {
            result.addAll(pool.getRewards());
        }
        return result;
    }

    public List<Reward> getLevelRewardForClient(int level) {
        List<Reward> result = Lists.newArrayList();
        List<RewardLottoRandomPool> rewardPools = this.levelRewardPools.get(level);
        for (RewardLottoRandomPool pool : rewardPools) {
            result.addAll(pool.getRewards());
        }
        return result;
    }

    public List<Reward> getLevelUnlockReward(int level) {
        return this.levelUnlockRewards.get(level);
    }

    public Map<Integer, List<Reward>> getLevelUnlockRewards() {
        return levelUnlockRewards;
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        return null;
    }

    public long getGiftIntervalTime(long t) {
        return t / this.refreshIntervalInMills * this.refreshIntervalInMills;
    }

    public long getRefreshIntervalInMills() {
        return refreshIntervalInMills;
    }

    public int getNextGiftLeftTime(long now) {
        LoggerService.debug(" getGiftIntervalTime(now) :{}, this.base.getEndTime() * Time.second = {}", getGiftIntervalTime(now), this.base.getEndTime() * Time.Second);
        long nextGiftIntervalTime = getGiftIntervalTime(now) + this.refreshIntervalInMills;
        if (nextGiftIntervalTime < this.base.getEndTime() * Time.Second) { //只有下一个窗口活动合法才会返回倒计时
            return (int) ((nextGiftIntervalTime - now) / 1000) + 1;
        } else if (nextGiftIntervalTime > this.base.getEndTime() * Time.Second) {
            return -2;
        } else {
            return -1;
        }
    }

    public int getActTheme() {
        return actTheme;
    }

    public ChristmasGiftActType getActType() {
        return IdEnum.get(ChristmasGiftActType.class, actType);
    }

    public int getLevelRewardMax() {
        return levelRewardMax;
    }

    public List<Reward> getClientRewardPools() {
        return clientRewardPools;
    }
}
