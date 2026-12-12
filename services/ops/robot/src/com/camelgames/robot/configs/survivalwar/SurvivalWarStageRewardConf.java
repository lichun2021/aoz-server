package com.camelgames.robot.configs.survivalwar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.robot.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageBase;

import java.util.List;

public class SurvivalWarStageRewardConf extends MessageBase {
    private long score;
    private List<Reward> rewards;

    public void init(Row row) {
        this.score = row.getInt("scores");
        this.rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
    }

    public long getScore() {
        return score;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public ViewStageReward toView() {
        ViewStageReward view = new ViewStageReward();
        view.stageId = (int) this.score;
        view.rewards = this.rewards;
        return view;
    }
}
