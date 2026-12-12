package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardLottoRandomPool;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardRandomPool;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;

public class NPC4ExtraActivityConf  extends CommonActivityConf {

    protected List<Probability> probValues = new ArrayList<Probability>();

    public void init() {
        Element root = base.getXml().getRootElement().element("task");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            probValues.add(new Probability(row));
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
        public int wave;

        public Probability(Row row) {
            wave = ConfUtil.getDataLevel(row.getCellByName("wave").getInt());
           
                for (int i = 1; i <= 3; i++) {
                    if (!StringUtils.isEmpty(row.getCellByName("Reward" + i).getString("")) && !StringUtils.isEmpty(row.getCellByName("Count" + i).getString())) {
                        RewardLottoRandomPool lottoPool = new RewardLottoRandomPool();
                        lottoPool.setRewardProbability(row.getCellByName("Reward" + i).getString(), row.getCellByName("Count" + i).getString());
                        rewardProbs.add(lottoPool);
                    }
                }
         
        }

        public boolean isInProbability(int wave) {
            return wave >= this.wave;
        }

        public List<Reward> getRandomReward() {
            List<Reward> rewards = new ArrayList<Reward>();
            for (RewardRandomPool prob : rewardProbs) {
                rewards.addAll(prob.getRandomReward());
            }
            return rewards;
        }

    }

}
