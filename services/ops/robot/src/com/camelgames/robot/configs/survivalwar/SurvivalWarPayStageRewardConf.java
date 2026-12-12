package com.camelgames.robot.configs.survivalwar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.robot.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;

import java.util.List;

public class SurvivalWarPayStageRewardConf {
    private int score;
    private List<Reward> rewards;

    public void init(Row row) {
        this.score = row.getInt("points");
        this.rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
    }

    public int getScore() {
        return score;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public ViewStageReward toView() {
        ViewStageReward view = new ViewStageReward();
        view.stageId = this.score;
        view.rewards = this.rewards;
        return view;
    }
}
