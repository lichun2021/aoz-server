package com.camelgames.doomsdayserver.bean;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class Reward extends MessageBase implements Serializable {
    // 为了防止误修改 奖励配置数据, Reward 的字段为final 如果要生成 新的Reward
    private static final long serialVersionUID = -2865698211662520956L;

    private final int id;
    private final int count;
    private final int level;

    public Reward(GlobalType type, int count) {
        this(type.getId(), count);
    }

    public Reward(int id, int count) {
        this.id = id;
        this.count = count;
        this.level = 0;
    }

    public Reward(int id, int level, int count) {
        this.id = id;
        this.count = count;
        this.level = level;
    }

    public Reward() {
        this.id = 0;
        this.count = 0;
        this.level = 0;
    }

    @MessageField(name = "t")
    public int getId() {
        return id;
    }

    @MessageField(name = "c")
    public int getCount() {
        return count;
    }

    @MessageField(name = "l")
    public int getLevel() {
        return level;
    }

    public String toString() {
        return "{id:" + this.id + ",count:" + this.count + ",level:" + level + "}";
    }

    public static List<Reward> getCombineRewards(List<Reward> rewards) {
        List<Reward> result = new ArrayList<Reward>();
        for (Reward r : rewards) {
            combine(result, r);
        }
        return result;
    }

    public static void combine(List<Reward> rewards, Reward addReward) {
        Reward sameReward = null;
        for (Reward r : rewards) {
            if (r.id == addReward.id && r.level == addReward.level) {
                sameReward = r;
                break;
            }
        }
        if (sameReward == null) {
            rewards.add(addReward);
        } else {
            rewards.remove(sameReward);
            rewards.add(new Reward(sameReward.id, sameReward.level, sameReward.count + addReward.count));
        }
    }

    @Override
    public Reward clone() {
        return new Reward(id, level, count);
    }

    public static String getRewardKey(int gid, int level) {
        return gid + "_" + level;
    }

    public static String toStringFromList(List<Reward> rewards) {
        StringBuilder sb = new StringBuilder();
        for (Reward r : rewards) {
            sb.append(r.toString());
            sb.append(",");
        }
        return sb.toString();
    }
}
