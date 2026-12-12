package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "u_td_l")
public class UserTowerDefenceLevel extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 5936871341956364828L;

    private final transient String EntryTableName = "user_tower_defence_level";
    public static final int MAX_STAR = 3;

    protected transient Object[] oldColumnValue;

    protected long id;
    protected long userId;
    protected int level;
    protected int star;
    protected int rewardStar; //已经领取奖励的星级
    protected int passCityLevel; //过关时候的城市等级
    protected int passFightCount; //通关需要的战斗次数
    protected int pass3StarFightCount; //三星次数
    protected int passAddTechTotal; //通关的战斗力加成，以1000为底的整数

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.level = rs.getInt("level");
        this.star = rs.getInt("star");
        this.rewardStar = rs.getInt("reward_star");
        this.passCityLevel = rs.getInt("pass_city_level");
        this.passFightCount = rs.getInt("pass_fight_count");
        this.pass3StarFightCount = rs.getInt("pass_3star_fight_count");
        this.passAddTechTotal = rs.getInt("pass_add_tech_total");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "level", "star", "reward_star", "pass_city_level", "pass_fight_count", "pass_3star_fight_count",
                "pass_add_tech_total" };

    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, level, star, rewardStar, passCityLevel, passFightCount, pass3StarFightCount, passAddTechTotal };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.userId };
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
    public String getEntryTableName() {
        return EntryTableName;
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

    public int getLevel() {
        return level;
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getStar() {
        return star;
    }

    public void setStar(int star) {
        this.star = star;
    }

    public int getRewardStar() {
        return rewardStar;
    }

    public void setRewardStar(int rewardStar) {
        this.rewardStar = rewardStar;
    }

    public int getPassCityLevel() {
        return passCityLevel;
    }

    public void setPassCityLevel(int passCityLevel) {
        this.passCityLevel = passCityLevel;
    }

    public int getPassFightCount() {
        return passFightCount;
    }

    public void setPassFightCount(int passFightCount) {
        this.passFightCount = passFightCount;
    }

    public int getPass3StarFightCount() {
        return pass3StarFightCount;
    }

    public void setPass3StarFightCount(int pass3StarFightCount) {
        this.pass3StarFightCount = pass3StarFightCount;
    }

    public int getPassAddTechTotal() {
        return passAddTechTotal;
    }

    public void setPassAddTechTotal(int passAddTechTotal) {
        this.passAddTechTotal = passAddTechTotal;
    }

}
