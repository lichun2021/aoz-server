package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardLottoRandomPool;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardRandomPool;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;

public class LoginRewardActivityConf extends CommonActivityConf {
    private final String mail_activity_title_text_id="4";
    private final String activity_time_text_id="5";

    private final String mail_title_text_id="6";
    private final String mail_content_text_id="7";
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

    public List<Reward> getRewards(int level) {
        for (int i = this.probValues.size() - 1; this.probValues.size() > 0 && i >= 0; i--) {
            if (this.probValues.get(i).isInProbability(level)) {
                return this.probValues.get(i).getRandomReward();
            }
        }
        return new ArrayList<Reward>();
    }

    private class Probability {
        public List<RewardRandomPool> rewardProbs = new ArrayList<RewardRandomPool>();
        public int minBase;
        public int maxBase;
        public Probability(Row row) {
            minBase = ConfUtil.getDataLevel(row.getCellByName("min_lv").getInt());
            maxBase = ConfUtil.getDataLevel(row.getCellByName("max_lv").getInt());
            if (!StringUtils.isEmpty(row.getCellByName("Reward1").getString(""))) {
                // 新版本配置
                for (int i = 1; i <= 60; i++) {
                    if (!StringUtils.isEmpty(row.getCellByName("Reward" + i).getString("")) && !StringUtils.isEmpty(row.getCellByName("Count" + i).getString())) {
                        RewardLottoRandomPool lottoPool = new RewardLottoRandomPool();
                        lottoPool.setRewardProbability(row.getCellByName("Reward" + i).getString(), row.getCellByName("Count" + i).getString());
                        rewardProbs.add(lottoPool);
                    }
                }
            }
        }

        public boolean isInProbability(int level) {
            return level >= minBase && level<=maxBase;
        }

        public List<Reward> getRandomReward() {
            List<Reward> rewards = new ArrayList<Reward>();
            for (RewardRandomPool prob : rewardProbs) {
                rewards.addAll(prob.getRandomReward());
            }
            return rewards;
        }

       
    }
    public String getMailTitle(GameLanguage language){
        String activityTitle = base.getl10nText(mail_activity_title_text_id,language);
        String activityTime = base.getl10nText(this.activity_time_text_id, language);
       return this.base.getl10nText(this.mail_title_text_id, language,activityTitle,activityTime);
    }
    public String getMailContent(GameLanguage language){
        String activityTitle = base.getl10nText(mail_activity_title_text_id,language);
        String activityTime = base.getl10nText(this.activity_time_text_id, language);
        return this.base.getl10nText(this.mail_content_text_id, language, activityTitle,activityTime); 
    }
}
