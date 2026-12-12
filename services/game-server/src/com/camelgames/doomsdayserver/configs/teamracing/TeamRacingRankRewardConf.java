package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

/**
 * @ClassName TeamRacingRankConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 组队竞赛的排行奖励
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/15
 * @Version V1.1.0
 */
public class TeamRacingRankRewardConf extends MessageBase {


    int minRank;
    int maxRank;
    List<Reward> mvpRewards;
    List<Reward> memberRewards;

    public TeamRacingRankRewardConf() {
    }

    public TeamRacingRankRewardConf(Row row) {
        minRank = row.getCellByName("min").getInt();
        maxRank = row.getCellByName("max").getInt();
        mvpRewards = ConfUtil.parseRewardStr(row.getCellByName("leaderReward").getString());
        mvpRewards = Collections.unmodifiableList(mvpRewards);

        memberRewards = ConfUtil.parseRewardStr(row.getCellByName("memberReward").getString());
        memberRewards = Collections.unmodifiableList(memberRewards);
    }

    @MessageField(name = "s_ind", comments = "开始排名")
    public int getMinRank() {
        return minRank;
    }

    @MessageField(name = "e_ind", comments = "结束排名")
    public int getMaxRank() {
        return maxRank;
    }

    @MessageField(name = "l_r", comments = "队长奖励")
    public List<Reward> getMvpRewards() {
        return mvpRewards;
    }

    @MessageField(name = "m_r", comments = "组员奖励")
    public List<Reward> getMemberRewards() {
        return memberRewards;
    }

    public boolean inRank(int rank) {
        return rank >= minRank && rank <= maxRank;
    }

    public AllianceBossRankRewardConf toView() {
        AllianceBossRankRewardConf view = new AllianceBossRankRewardConf();
        view.setRank(this.minRank);
        view.setEndRank(this.maxRank);
        view.setChiefRewards(this.mvpRewards);
        view.setRewards(this.memberRewards);
        return view;
    }
}
