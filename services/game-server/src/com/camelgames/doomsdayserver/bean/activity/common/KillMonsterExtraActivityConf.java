package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardLottoRandomPool;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardRandomCountPool;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardRandomPool;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardRandomTypeCountPool;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class KillMonsterExtraActivityConf extends CommonActivityConf {

    protected List<Probability> probValues = new ArrayList<Probability>();
    protected Map<Integer, Integer> expiredItem = new HashMap<>();
    protected Map<String, Reward> stringRewardMap = Maps.newHashMap();
    protected int btnVisiable = 0;
    
    public void init() {
        parseTask();
        parseExpiredItem();
        parseOnOrOff();
    }

    public void parseTask() {
        Element root = base.getXml().getRootElement().element("task");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            Probability probability = new Probability(row);
            //增加
            for (RewardRandomPool rewardRandom : probability.rewardProbs) {
                for (Reward reward : rewardRandom.rewards) {
                    String key = reward.getId() + reward.getLevel() + reward.getCount() + "";
                    if (!stringRewardMap.containsKey(key)) {
                        stringRewardMap.put(key, reward);
                    }
                }
            }
            probValues.add(probability);
        }
    }
    
    public void parseExpiredItem() {
        Element root = base.getXml().getRootElement().element("expired_item");
        if (root == null) return;

        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int itemGid = row.getCellByName("itemGid").getInt(-1);
            int isExpired = row.getCellByName("expired").getInt(0);
            expiredItem.put(itemGid, isExpired);
        }
    }

    public void parseOnOrOff() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) return;

        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            btnVisiable = row.getCellByName("btnvisible").getInt(0);
            break;
        }
    }

    public boolean isFinished() {
        return Time.nowInt() > base.getEndTime();
    }

    public boolean isInActivity() {
        if (base.getBeginTime() <= Time.nowInt() && Time.nowInt() <= base.getEndTime()) {
            return true;
        }

        return false;
    }
    public Map<Integer, Integer> getExpiredItem() {
        return expiredItem;
    }
    
    public List<Reward> getRewards(int monsLevel) {
        for (int i = this.probValues.size() - 1; this.probValues.size() > 0 && i >= 0; i--) {
            if (this.probValues.get(i).isInProbability(monsLevel)) {
                return this.probValues.get(i).getRandomReward();
            }
        }
        return new ArrayList<Reward>();
    }

    private class Probability {
        public List<RewardRandomPool> rewardProbs = new ArrayList<RewardRandomPool>();
        public int minBase;

        public Probability(Row row) {
            minBase = ConfUtil.getDataLevel(row.getCellByName("min_lv").getInt());
            if (!StringUtils.isEmpty(row.getCellByName("Reward1").getString(""))) {
                // 新版本配置
                for (int i = 1; i <= 3; i++) {
                    if (!StringUtils.isEmpty(row.getCellByName("Reward" + i).getString("")) && !StringUtils.isEmpty(row.getCellByName("Count" + i).getString())) {
                        RewardLottoRandomPool lottoPool = new RewardLottoRandomPool();
                        lottoPool.setRewardProbability(row.getCellByName("Reward" + i).getString(), row.getCellByName("Count" + i).getString());
                        rewardProbs.add(lottoPool);
                    }
                }
            } else if(!StringUtils.isEmpty(row.getCellByName("bonus_reward").getString(""))){
                //  060628之前老版本配置
                RewardRandomCountPool pool1 = new RewardRandomCountPool();
                pool1.setRewardProbability(row.getCellByName("bonus_reward").getString(), row.getCellByName("probability").getString());
                rewardProbs.add(pool1);
                String bonusReward2 = row.getCellByName("bonus_reward2").getString();
                String probability2 = row.getCellByName("probability2").getString();
                if (bonusReward2 != null && probability2 != null) {
                    RewardRandomTypeCountPool pool2 = new RewardRandomTypeCountPool();
                    pool2.setRewardProbability(bonusReward2, probability2);
                    rewardProbs.add(pool2);
                }
            }
        }

        public boolean isInProbability(int resourceCount) {
            return resourceCount >= minBase;
        }

        public List<Reward> getRandomReward() {
            List<Reward> rewards = new ArrayList<Reward>();
            for (RewardRandomPool prob : rewardProbs) {
                rewards.addAll(prob.getRandomReward());
            }
            return rewards;
        }

    }

    public Map<String, Reward> getStringRewardMap() {
        return stringRewardMap;
    }

    public int getBtnVisiable() {
        return btnVisiable;
    }
}
