package com.camelgames.robot.configs;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import org.msgpack.annotation.Message;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class BlockCheckPointConf extends MessageBase {
    int gid;
    int type;
    int xp;
    List<Reward> rewards = new ArrayList<>();
    List<Reward> allRewards = new ArrayList<>();

    List<BlockCheckPointLevelConf> levelConfs = new ArrayList<>();
    int power;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        type = row.getCellByName("type").getInt();
    }

    @Message
    public static class BlockCheckPointLevelConf extends MessageBase {
        int gid;
        int level;
        int time;
        long arriveTimeInMills;
        int type;
        int xp;
        Map<Integer, Integer> soldiers;
        List<Reward> rewards = new ArrayList<>();
        int power;

        public BlockCheckPointLevelConf() {

        }

        public BlockCheckPointLevelConf(Row row, long preArriveTimeInMills) {
            gid = row.getCellByName("gid").getInt();
            type = row.getCellByName("type").getInt();
            level = row.getCellByName("lv").getInt();
            time = row.getCellByName("time").getInt();
            arriveTimeInMills = time * 1000L + preArriveTimeInMills;
            xp = row.getCellByName("xp").getInt(0);
            String soldierStr = row.getCellByName("soldiers").getString();
            soldiers = GameUtility.convertListStringToMap(soldierStr.replace(';', ','));
            soldiers = WarriorConfManager.getInstance().converPopToCountMap(soldiers);
            String rewardStr = row.getCellByName("Reward").getString();
            if (!StringUtil.isNullOrTrimEmpty(rewardStr)) {
                ConfUtil.parseReward(rewardStr, rewards);
            }
            power = row.getCellByName("amount").getInt();
        }

        public Map<Integer, Integer> getSoldiers() {
            return Collections.unmodifiableMap(soldiers);
        }

        public int getTime() {
            return time;
        }

        public long getArriveTimeInMills() {
            return arriveTimeInMills;
        }

    }


    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "xp")
    public int getXp() {
        return xp;
    }

    public void addLevelConf(Row row) {
        long preArriveTime = levelConfs.size() > 0 ? levelConfs.get(levelConfs.size() - 1).arriveTimeInMills : 0;
        BlockCheckPointLevelConf levelConf = new BlockCheckPointLevelConf(row, preArriveTime);
        if (this.levelConfs.size() == 0) {
            Assertion.isTrue(levelConf.level == 1, "block check point error!gid=%d , level=%d", gid, levelConf.level);
        } else {
            Assertion.isTrue(levelConf.level == this.levelConfs.size() + 1, "block check point error!gid=%d , level=%d", gid, levelConf.level);
        }

        levelConfs.add(levelConf);
        Assertion.isTrue(xp == 0 || levelConf.xp == 0, "block check point xp error!gid=%d , level=%d", gid, levelConf.level);
        Assertion.isTrue(type == levelConf.type, "block check point type error!gid=%d , level=%d", gid, levelConf.level);
        this.xp = levelConf.xp;
        this.rewards = levelConf.rewards;
        this.power = levelConf.power;

        this.allRewards = new ArrayList<Reward>(this.rewards);
        Reward.combine(allRewards, new Reward(GlobalType.xp.id(), this.xp));
    }

    @MessageField(name = "r")
    public List<Reward> getRewards() {
        return rewards;
    }

    public List<Reward> getAllRewards() {
        return allRewards;
    }

    @MessageField(name = "p")
    public int getPower() {
        return power;
    }

    public List<BlockCheckPointLevelConf> getLevelConfs() {
        return levelConfs;
    }
}
