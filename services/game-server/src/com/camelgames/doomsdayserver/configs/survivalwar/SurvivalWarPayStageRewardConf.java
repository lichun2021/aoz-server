package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;

import java.util.List;

public class SurvivalWarPayStageRewardConf {
    private int index;
    private int lock;
    private int score;
    private List<Reward> rewards;

    public void init(Row row) {
        this.index = row.getInt("index");
        this.score = row.getInt("points");
        this.rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
        this.lock = row.getInt("lock", -1);
    }

    public int getScore() {
        return score;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public int getIndex() {
        return index;
    }

    public int getLock() {
        return lock;
    }

    public ViewStageReward toView() {
        ViewStageReward view = new ViewStageReward();
        view.stageId = this.index;
        view.point = this.score;
        view.rewards = this.rewards;
        if (this.lock > 0) {
            view.unlock = this.lock;
        }
        return view;
    }
}
