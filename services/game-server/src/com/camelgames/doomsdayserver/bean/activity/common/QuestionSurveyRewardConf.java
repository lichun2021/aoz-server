package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;

public class QuestionSurveyRewardConf extends CommonActivityConf {
    List<List<Reward>> rewards;

    @Override
    public void init() {
        Element root = base.getXml().getRootElement().element("task");
        List<List<Reward>> rewards = new ArrayList<List<Reward>>();
        for (Object paramElement : root.elements()) {
            Row row = new Row((Element) paramElement);
            List<Reward> rewardList = ConfUtil.parseRewardStr(row.getCellByName("Reward1").getString());
            rewards.add(rewardList);
        }
        this.rewards = rewards;
    }

    public List<Reward> getReward(int index) {
        return rewards.get(Math.min(rewards.size() - 1, index));
    }
}
