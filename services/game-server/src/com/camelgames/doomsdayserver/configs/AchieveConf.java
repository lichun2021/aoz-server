package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.AchieveRank;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class AchieveConf extends MessageBase {

    private int gid;
    private int rank;
    private int tag;
    private int wearStar;
    private int type;
    private int param1;
    private int target1;
    private int count1;
    private List<Reward> reward1 = Lists.newArrayList();
    private int target2;
    private List<Reward> reward2 = Lists.newArrayList();
    private int count2;
    private int target3;
    private List<Reward> reward3 = Lists.newArrayList();
    private int count3;
    private int target4;
    private List<Reward> reward4 = Lists.newArrayList();
    private int count4;
    private int target5;
    private List<Reward> reward5 = Lists.newArrayList();
    private int count5;

    private int showDay; // 开服多少天开始展示

    public AchieveConf() {

    }

    public void init(Row row) {
        this.gid = row.getCellByName("gid").getInt(0);
        this.rank = row.getCellByName("rank").getInt(0);
        this.tag = row.getCellByName("tag").getInt(0);
        this.wearStar = row.getCellByName("wearStar").getInt(0);
        this.type = row.getCellByName("type").getInt(0);
        this.param1 = row.getCellByName("param1").getInt(0);
        this.target1 = row.getCellByName("target1").getInt();
        this.reward1 = ConfUtil.parseRewardStr(row.getCellByName("reward1").getString());
        this.count1 = row.getCellByName("count1").getInt();
        this.target2 = row.getCellByName("target2").getInt();
        this.reward2 = ConfUtil.parseRewardStr(row.getCellByName("reward2").getString());
        this.count2 = row.getCellByName("count2").getInt();
        this.target3 = row.getCellByName("target3").getInt();
        this.reward3 = ConfUtil.parseRewardStr(row.getCellByName("reward3").getString());
        this.count3 = row.getCellByName("count3").getInt();
        this.target4 = row.getCellByName("target4").getInt();
        this.reward4 = ConfUtil.parseRewardStr(row.getCellByName("reward4").getString());
        this.count4 = row.getCellByName("count4").getInt();
        this.target5 = row.getCellByName("target5").getInt();
        this.reward5 = ConfUtil.parseRewardStr(row.getCellByName("reward5").getString());
        this.count5 = row.getCellByName("count5").getInt();
        this.showDay = row.getInt("showday", 0);
    }

    public int getGid() {
        return gid;
    }

    public int getParam1() {
        return param1;
    }

    public int getTarget1() {
        return target1;
    }

    public List<Reward> getReward1() {
        return reward1;
    }

    public int getTarget2() {
        return target2;
    }

    public List<Reward> getReward2() {
        return reward2;
    }

    public int getTarget3() {
        return target3;
    }

    public List<Reward> getReward3() {
        return reward3;
    }

    public int getTarget4() {
        return target4;
    }

    public List<Reward> getReward4() {
        return reward4;
    }

    public int getTarget5() {
        return target5;
    }

    public List<Reward> getReward5() {
        return reward5;
    }

    public int getType() {
        return type;
    }

    public int getRank() {
        return rank;
    }

    public int getTag() {
        return tag;
    }

    public int getWearStar() {
        return wearStar;
    }

    public int getCount1() {
        return count1;
    }

    public int getCount2() {
        return count2;
    }

    public int getCount3() {
        return count3;
    }

    public int getCount4() {
        return count4;
    }

    public int getCount5() {
        return count5;
    }

    public AchieveCate cate() {
        return IdEnum.get(AchieveCate.class, this.gid);
    }

    public long getTarget(AchieveRank rank) {
        switch (rank) {
        case One:
            return this.target1;
        case Two:
            return this.target2;
        case Three:
            return this.target3;
        case Four:
            return this.target4;
        case Five:
            return this.target5;
        default:
            break;
        }
        return 0;
    }

    public long getTargetCount(AchieveRank rank) {
        switch (rank) {
            case One:
                return this.count1;
            case Two:
                return this.count2;
            case Three:
                return this.count3;
            case Four:
                return this.count4;
            case Five:
                return this.count5;
            default:
                break;
        }
        return 0;
    }
    
    public long getMaxTarget() {
        return target5;
    }
    
    public List<Reward> getReward(AchieveRank rank) {
        switch (rank) {
        case One:
            return this.reward1;
        case Two:
            return this.reward2;
        case Three:
            return this.reward3;
        case Four:
            return this.reward4;
        case Five:
            return this.reward5;
        default:
            break;
        }
        return new ArrayList<Reward>();
    }

    public int getShowDay() {
        return showDay;
    }
}
