package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCErrorType;

public class NewLotteryActivityRankConf extends MessageBase  {
    private int minRank;
    private int maxRank;
    List<Reward> rewards;
    
    public NewLotteryActivityRankConf() {}
    
    public NewLotteryActivityRankConf(Row row) {
        Integer[] rankRange = GameUtility.splitAsIntegerArray(row.getCellByName("ind").getString(), ",");
        minRank = rankRange[0];
        maxRank = rankRange[1];
        rewards = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
        Assertion.isTrue(minRank <= maxRank, RPCErrorType.ErrorDataError, "minRank "+minRank+" > maxRank "+maxRank);
    }
    
    @MessageField(name = "s_ind", comments = "排名区间起始排名")
    public int getMinRank() {
        return minRank;
    }
    
    @MessageField(name = "e_ind", comments = "排名区间终止排名")
    public int getMaxRank() {
        return maxRank;
    }
    
    @MessageField(name = "r", comments = "在排名区间的奖励")
    public List<Reward> getRewards() {
        return rewards;
    }
    
    public boolean inRank(int rank) {
        return rank >= minRank && rank <= maxRank;
    }
}
