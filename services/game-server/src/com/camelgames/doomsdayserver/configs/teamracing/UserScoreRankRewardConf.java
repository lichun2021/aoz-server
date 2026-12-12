package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class UserScoreRankRewardConf extends MessageBase {


    int minRank;
    int maxRank;
    List<Reward> rwds;

    public UserScoreRankRewardConf() {
    }

    public UserScoreRankRewardConf(Row row) {
        minRank = row.getCellByName("min").getInt();
        maxRank = row.getCellByName("max").getInt();
        rwds = ConfUtil.parseRewardStr(row.getCellByName("Reward").getString());
        rwds = Collections.unmodifiableList(rwds);

    }

    @MessageField(name = "s_ind", comments = "开始排名")
    public int getMinRank() {
        return minRank;
    }

    @MessageField(name = "e_ind", comments = "结束排名")
    public int getMaxRank() {
        return maxRank;
    }

    @MessageField(name = "r_s", comments = "奖励")
    public List<Reward> getRwds() {
        return rwds;
    }


    public boolean inRank(int rank) {
        return rank >= minRank && rank <= maxRank;
    }

}
