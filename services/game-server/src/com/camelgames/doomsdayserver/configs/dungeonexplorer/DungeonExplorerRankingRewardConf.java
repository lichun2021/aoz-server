package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.Collections;
import java.util.List;

/**
 * @ClassName DungeonExplorerRankingRewardConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 地牢探索排行奖励
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/29
 * @Version V1.1.0
 */
public class DungeonExplorerRankingRewardConf extends MessageBase {
    int minRank;

    int maxRank;

    List<Reward> rewards;

    public void init(Row row){
        List<Integer> rankingRange = GameUtility.convertStringToList(row.getString("ind"), Integer.class);
        if(rankingRange!=null && rankingRange.size() ==2){
            this.minRank = rankingRange.get(0);
            this.maxRank = rankingRange.get(1);
        }
        this.rewards = ConfUtil.parseRewardStr(row.getString("reward"));
        rewards = Collections.unmodifiableList(rewards);
    }

    @MessageField(name="mi", comments = "等级的开始区间")
    public int getMinRank() {
        return minRank;
    }

    @MessageField(name="mx", comments = "等级的结束区间")
    public int getMaxRank()  {
        return maxRank;
    }

    @MessageField(name="rs",comments = "奖励数据")
    public List<Reward> getRewards() {
        return rewards;
    }

    public boolean inRank(int rank) {
        return rank >= minRank && rank <= maxRank;
    }
}
