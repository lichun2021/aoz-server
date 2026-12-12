package com.camelgames.doomsdayserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.AchieveRank;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Maps;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;

@CacheAnnotation(prefix = "user_achieve_")
public class UserAchieve extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_achieve";

    private long id;
    private long userId;
    private AchieveCate cate;
    private AchieveRank rank = AchieveRank.One;
    private long current1;
    private long target1;
    private long currentCount1;
    private long targetCount1;
    private boolean reward1;
    private long current2;
    private long target2;
    private long currentCount2;
    private long targetCount2;
    private boolean reward2;
    private long current3;
    private long target3;
    private long currentCount3;
    private long targetCount3;
    private boolean reward3;
    private long current4;
    private long target4;
    private long currentCount4;
    private long targetCount4;
    private boolean reward4;
    private long current5;
    private long target5;
    private long currentCount5;
    private long targetCount5;
    private boolean reward5;
    private boolean display;
    private boolean wear;
    private Map<Integer, Integer> survivalWarExt = Maps.newHashMap(); // 用于67829797成就的特殊数据 key:1,2,3,4,5 value:activityId

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.cate = IdEnum.get(AchieveCate.class, rs.getInt("cate"));
        this.rank = IdEnum.get(AchieveRank.class, rs.getInt("rank"));
        this.current1 = rs.getLong("c1");
        this.target1 = rs.getLong("t1");
        this.currentCount1 = rs.getLong("cc1");
        this.targetCount1 = rs.getLong("tc1");
        this.reward1 = rs.getBoolean("r1");
        this.current2 = rs.getLong("c2");
        this.target2 = rs.getLong("t2");
        this.currentCount2 = rs.getLong("cc2");
        this.targetCount2 = rs.getLong("tc2");
        this.reward2 = rs.getBoolean("r2");
        this.current3 = rs.getLong("c3");
        this.target3 = rs.getLong("t3");
        this.currentCount3 = rs.getLong("cc3");
        this.targetCount3 = rs.getLong("tc3");
        this.reward3 = rs.getBoolean("r3");
        this.current4 = rs.getLong("c4");
        this.target4 = rs.getLong("t4");
        this.currentCount4 = rs.getLong("cc4");
        this.targetCount4 = rs.getLong("tc4");
        this.reward4 = rs.getBoolean("r4");
        this.current5 = rs.getLong("c5");
        this.target5 = rs.getLong("t5");
        this.currentCount5 = rs.getLong("cc5");
        this.targetCount5 = rs.getLong("tc5");
        this.reward5 = rs.getBoolean("r5");
        this.display = rs.getBoolean("display");
        this.wear = rs.getBoolean("wear");
        this.survivalWarExt = GameUtility.convertListStringToMap(rs.getString("survival_war_ext"));
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "cate", "`rank`", "c1", "t1", "cc1", "tc1", "r1", "c2", "t2", "cc2", "tc2", "r2", "c3", "t3", "cc3", "tc3", "r3", "c4", "t4", "cc4", "tc4", "r4", "c5", "t5", "cc5", "tc5", "r5",
                "display", "wear", "survival_war_ext" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.cate.id(), this.rank.id(), this.current1, this.target1, this.currentCount1, this.targetCount1, this.reward1, this.current2, this.target2, this.currentCount2, this.targetCount2, this.reward2, this.current3, this.target3,
                this.currentCount3, this.targetCount3, this.reward3, this.current4, this.target4, this.currentCount4, this.targetCount4, this.reward4, this.current5, this.target5, this.currentCount5, this.targetCount5, this.reward5, this.display, this.wear, GameUtility.convertIntMapToStr(this.survivalWarExt) };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return this.id;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public long getId() {
        return id;
    }

    public long getUserId() {
        return userId;
    }

    public AchieveRank getRank() {
        return rank;
    }

    public long getCurrent1() {
        return current1;
    }

    public boolean isReward1() {
        return reward1;
    }

    public boolean isReward2() {
        return reward2;
    }

    public boolean isReward3() {
        return reward3;
    }

    public boolean isReward4() {
        return reward4;
    }

    public boolean isReward5() {
        return reward5;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public AchieveCate getCate() {
        return cate;
    }

    public void setCate(AchieveCate cate) {
        this.cate = cate;
    }

    public void setRank(AchieveRank rank) {
        this.rank = rank;
    }

    public void setCurrent1(long target1) {
        this.current1 = target1;
    }

    public void setReward1(boolean reward1) {
        this.reward1 = reward1;
    }

    public void setReward2(boolean reward2) {
        this.reward2 = reward2;
    }

    public void setReward3(boolean reward3) {
        this.reward3 = reward3;
    }

    public void setReward4(boolean reward4) {
        this.reward4 = reward4;
    }

    public void setReward5(boolean reward5) {
        this.reward5 = reward5;
    }

    public long getCurrent2() {
        return current2;
    }

    public long getCurrent3() {
        return current3;
    }

    public long getCurrent4() {
        return current4;
    }

    public long getCurrent5() {
        return current5;
    }

    public void setCurrent2(long current2) {
        this.current2 = current2;
    }

    public void setCurrent3(long current3) {
        this.current3 = current3;
    }

    public void setCurrent4(long current4) {
        this.current4 = current4;
    }

    public void setCurrent5(long current5) {
        this.current5 = current5;
    }

    public long getTarget1() {
        return target1;
    }

    public long getTarget2() {
        return target2;
    }

    public long getTarget3() {
        return target3;
    }

    public long getTarget4() {
        return target4;
    }

    public long getTarget5() {
        return target5;
    }

    public void setTarget1(long target1) {
        this.target1 = target1;
    }

    public void setTarget2(long target2) {
        this.target2 = target2;
    }

    public void setTarget3(long target3) {
        this.target3 = target3;
    }

    public void setTarget4(long target4) {
        this.target4 = target4;
    }

    public void setTarget5(long target5) {
        this.target5 = target5;
    }

    public void setReward(AchieveRank rank) {
        switch (rank) {
        case One:
            this.reward1 = true;
            break;
        case Two:
            this.reward2 = true;
            break;
        case Three:
            this.reward3 = true;
            break;
        case Four:
            this.reward4 = true;
            break;
        case Five:
            this.reward5 = true;
            break;
        default:
            break;
        }
    }

    public boolean isReward(AchieveRank rank) {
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
        return true;
    }

    public long getCurrent(AchieveRank rank) {
        switch (rank) {
        case One:
            return this.current1;
        case Two:
            return this.current2;
        case Three:
            return this.current3;
        case Four:
            return this.current4;
        case Five:
            return this.current5;
        default:
            break;
        }
        return 0;
    }

    public long getCurrentCount(AchieveRank rank) {
        switch (rank) {
            case One:
                return this.currentCount1;
            case Two:
                return this.currentCount2;
            case Three:
                return this.currentCount3;
            case Four:
                return this.currentCount4;
            case Five:
                return this.currentCount5;
            default:
                break;
        }
        return 0;
    }

    public void setCurrent(AchieveRank rank, long current) {
        switch (rank) {
        case One:
            this.current1 = current;
            break;
        case Two:
            this.current2 = current;
            break;
        case Three:
            this.current3 = current;
            break;
        case Four:
            this.current4 = current;
            break;
        case Five:
            this.current5 = current;
            break;
        default:
            break;
        }
    }

    public void addCurrent(AchieveRank rank, long current) {
        switch (rank) {
        case One:
            this.current1 += current;
            break;
        case Two:
            this.current2 += current;
            break;
        case Three:
            this.current3 += current;
            break;
        case Four:
            this.current4 += current;
            break;
        case Five:
            this.current5 += current;
            break;
        default:
            break;
        }
    }

    public void addCurrentCount(AchieveRank rank, long current) {
        switch (rank) {
            case One:
                if (current <= target1) {
                    this.currentCount1 = Math.min(this.targetCount1, this.currentCount1 + 1);
                }
                break;
            case Two:
                if (current <= target2) {
                    this.currentCount2 = Math.min(this.targetCount2, this.currentCount2 + 1);
                }
                break;
            case Three:
                if (current <= target3) {
                    this.currentCount3 = Math.min(this.targetCount3, this.currentCount3 + 1);
                }
                break;
            case Four:
                if (current <= target4) {
                    this.currentCount4 = Math.min(this.targetCount4, this.currentCount4 + 1);
                }
                break;
            case Five:
                if (current <= target5) {
                    this.currentCount5 = Math.min(this.targetCount5, this.currentCount5 + 1);
                }
                break;
            default:
                break;
        }
    }

    public void addCurrentScore(AchieveRank rank, long current) {
        switch (rank) {
            case One:
                if (current >= target1) {
                    this.currentCount1 = Math.min(this.targetCount1, this.currentCount1 + 1);
                }
                break;
            case Two:
                if (current >= target2) {
                    this.currentCount2 = Math.min(this.targetCount2, this.currentCount2 + 1);
                }
                break;
            case Three:
                if (current >= target3) {
                    this.currentCount3 = Math.min(this.targetCount3, this.currentCount3 + 1);
                }
                break;
            case Four:
                if (current >= target4) {
                    this.currentCount4 = Math.min(this.targetCount4, this.currentCount4 + 1);
                }
                break;
            case Five:
                if (current >= target5) {
                    this.currentCount5 = Math.min(this.targetCount5, this.currentCount5 + 1);
                }
                break;
            default:
                break;
        }
    }

    public void addSurvivalScore(AchieveRank rank, long current, int activityId) {
        switch (rank) {
            case One:
                if (current >= target1) {
                    int key1 = AchieveRank.One.id();
                    int lastActivityId = this.survivalWarExt.getOrDefault(key1, 0);
                    if (lastActivityId != activityId) {
                        this.currentCount1 = Math.min(this.targetCount1, this.currentCount1 + 1);
                        this.survivalWarExt.put(key1, activityId);
                    }
                }
                break;
            case Two:
                if (current >= target2) {
                    int key2 = AchieveRank.Two.id();
                    int lastActivityId = this.survivalWarExt.getOrDefault(key2, 0);
                    if (lastActivityId != activityId) {
                        this.currentCount2 = Math.min(this.targetCount2, this.currentCount2 + 1);
                        this.survivalWarExt.put(key2, activityId);
                    }
                }
                break;
            case Three:
                if (current >= target3) {
                    int key3 = AchieveRank.Three.id();
                    int lastActivityId = this.survivalWarExt.getOrDefault(key3, 0);
                    if (lastActivityId != activityId) {
                        this.currentCount3 = Math.min(this.targetCount3, this.currentCount3 + 1);
                        this.survivalWarExt.put(key3, activityId);
                    }
                }
                break;
            case Four:
                if (current >= target4) {
                    int key4 = AchieveRank.Four.id();
                    int lastActivityId = this.survivalWarExt.getOrDefault(key4, 0);
                    if (lastActivityId != activityId) {
                        this.currentCount4 = Math.min(this.targetCount4, this.currentCount4 + 1);
                        this.survivalWarExt.put(key4, activityId);
                    }
                }
                break;
            case Five:
                if (current >= target5) {
                    int key5 = AchieveRank.Five.id();
                    int lastActivityId = this.survivalWarExt.getOrDefault(key5, 0);
                    if (lastActivityId != activityId) {
                        this.currentCount5 = Math.min(this.targetCount5, this.currentCount5 + 1);
                        this.survivalWarExt.put(key5, activityId);
                    }
                }
                break;
            default:
                break;
        }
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
                return this.targetCount1;
            case Two:
                return this.targetCount2;
            case Three:
                return this.targetCount3;
            case Four:
                return this.targetCount4;
            case Five:
                return this.targetCount5;
            default:
                break;
        }
        return 0;
    }

    public void setTarget(AchieveRank rank, long target) {
        switch (rank) {
        case One:
            this.target1 = target;
            break;
        case Two:
            this.target2 = target;
            break;
        case Three:
            this.target3 = target;
            break;
        case Four:
            this.target4 = target;
            break;
        case Five:
            this.target5 = target;
            break;
        default:
            break;
        }
    }

    public void setTargetCount(AchieveRank rank, long target) {
        switch (rank) {
            case One:
                this.targetCount1 = target;
                break;
            case Two:
                this.targetCount2 = target;
                break;
            case Three:
                this.targetCount3 = target;
                break;
            case Four:
                this.targetCount4 = target;
                break;
            case Five:
                this.targetCount5 = target;
                break;
            default:
                break;
        }
    }

    public int getStarCount() {
        if (!this.reward1)
            return 0;
        if (!this.reward2)
            return 1;
        if (!this.reward3)
            return 2;
        if (!this.reward4)
            return 3;
        if (!this.reward5)
            return 4;
        return 5;
    }

    public boolean isDisplay() {
        return display;
    }

    public void setDisplay(boolean display) {
        this.display = display;
    }

    public boolean isWear() {
        return wear;
    }

    public void setWear(boolean wear) {
        this.wear = wear;
    }

}