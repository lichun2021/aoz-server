package com.camelgames.doomsdayserver.configs.survivalwar;

import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewStageReward;
import com.camelgames.messages.MessageBase;

public class SurvivalWarStageRewardConf extends MessageBase {
    private long score;
    private List<Reward> rewards;
    private List<Integer> serverOpenTimes;

    public void init(Row row) {
        this.score = row.getInt("scores");
        this.rewards = ConfUtil.parseRewardStr(row.getString("rewards"));
        this.serverOpenTimes = GameUtility.convertStringToList(row.getCellByName("OpenTime").getString(), Integer.class);
    }

    public long getScore() {
        return score;
    }

    public List<Reward> getRewards() {
        return rewards;
    }
    
    public int getMinServreOpenTime() {
        return serverOpenTimes.get(0);
    }

    public int getMaxServerOpenTime() {
        return serverOpenTimes.get(1);
    }

    public ViewStageReward toView() {
        ViewStageReward view = new ViewStageReward();
        view.stageId = (int) this.score;
        view.rewards = this.rewards;
        return view;
    }
}
