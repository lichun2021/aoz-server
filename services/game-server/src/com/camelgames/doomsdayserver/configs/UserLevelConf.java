package com.camelgames.doomsdayserver.configs;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class UserLevelConf extends MessageBase {

    private int lvl;
    private int xp;
    private int techCount;
    private int totalTechCount;
    private List<Reward> rewards = Lists.newArrayList();
    private int fightPower;

    public void init(Row row) {
        this.lvl = ConfUtil.getDataLevel(row.getCellByName("lvl").getInt());
        this.xp = row.getCellByName("xp").getInt();
        this.techCount = row.getCellByName("techCount").getInt();

        String rewardStr = row.getCellByName("reward").getString();
        if (!StringUtil.isNullOrTrimEmpty(rewardStr)) {
            ConfUtil.parseReward(rewardStr, rewards);
        }

        this.totalTechCount = row.getCellByName("totalTechCount").getInt();
        this.fightPower = row.getCellByName("fightPower").getInt(0);
    }

    @MessageField(name = "lvl")
    public int getLvl() {
        return lvl;
    }

    @MessageField(name = "xp")
    public int getXp() {
        return xp;
    }

    @MessageField(name = "tc")
    public int getTechCount() {
        return techCount;
    }

    @MessageField(name = "ttc")
    public int getTotalTechCount() {
        return totalTechCount;
    }

    @MessageField(name = "p")
    public int getFightPower() {
        return fightPower;
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

}
