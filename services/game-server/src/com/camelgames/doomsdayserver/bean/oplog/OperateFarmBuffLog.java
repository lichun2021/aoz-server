package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;

/*
67239940 1   50397195    伐木场提升(1天)
67239945    1   50397197    采石场提升(1天)
67239950    1   50397199    铁矿场提升(1天)
67239955    1   50397201    农场提升(1天)
67239960    1   50397244    采集加成(1H)
67239960    2   50397244    采集加成(8H)
67239960    3   50397244    采集加成(24H)
 */
@CacheAnnotation(prefix = "OperateFarmBuffLog_")
public class OperateFarmBuffLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_farm_buff_log";

    private long food;
    private long foodAdd;
    private long foodUse;
    private long oil;
    private long oilAdd;
    private long oilUse;
    private long iron;
    private long ironAdd;
    private long ironUse;
    private long rareEarth;
    private long rareEarthAdd;
    private long rareEarthUse;
    private long farm1;
    private long farm1Add;
    private long farm1Use;
    private long farm2;
    private long farm2Add;
    private long farm2Use;
    private long farm3;
    private long farm3Add;
    private long farm3Use;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        food = rs.getLong("food");
        foodAdd = rs.getLong("food_add");
        foodUse = rs.getLong("food_use");
        oil = rs.getLong("oil");
        oilAdd = rs.getLong("oil_add");
        oilUse = rs.getLong("oil_use");
        iron = rs.getLong("iron");
        ironAdd = rs.getLong("iron_add");
        ironUse = rs.getLong("iron_use");
        rareEarth = rs.getLong("rare_earth");
        rareEarthAdd = rs.getLong("rare_earth_add");
        rareEarthUse = rs.getLong("rare_earth_use");
        farm1 = rs.getLong("farm1");
        farm1Add = rs.getLong("farm1_add");
        farm1Use = rs.getLong("farm1_use");
        farm2 = rs.getLong("farm2");
        farm2Add = rs.getLong("farm2_add");
        farm2Use = rs.getLong("farm2_use");
        farm3 = rs.getLong("farm3");
        farm3Add = rs.getLong("farm3_add");
        farm3Use = rs.getLong("farm3_use");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "food", "food_add", "food_use", "oil", "oil_add", "oil_use",
                "rare_earth", "rare_earth_add", "rare_earth_use", "iron",
                "iron_add", "iron_use", "farm1", "farm1_add", "farm1_use", "farm2", "farm2_add", "farm2_use", "farm3", "farm3_add", "farm3_use" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, food, foodAdd, foodUse, oil, oilAdd, oilUse, rareEarth, rareEarthAdd,
                rareEarthUse, iron, ironAdd, ironUse, farm1, farm1Add,
                farm1Use, farm2, farm2Add, farm2Use, farm3, farm3Add, farm3Use };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "food", "food_add", "food_use", "oil", "oil_add", "oil_use", "rare_earth", "rare_earth_add", "rare_earth_use", "iron", "iron_add",
                "iron_use", "farm1", "farm1_add", "farm1_use",
                "farm2", "farm2_add", "farm2_use", "farm3", "farm3_add", "farm3_use" };
    }

    public void init(int gid, int level, long count) {
        if (gid == GlobalType.itemFoodProductionAdd.id()) {
            this.food = count;
        } else if (gid == GlobalType.itemOilProductionAdd.id()) {
            this.oil = count;
        } else if (gid == GlobalType.itemIronProductionAdd.id()) {
            this.iron = count;
        } else if (gid == GlobalType.itemRareEarthProductionAdd.id()) {
            this.rareEarth = count;
        } else if (gid == GlobalType.itemFarmSpeed.id()) {
            switch (level) {
            case 0:
                this.farm1 = count;
                break;
            case 1:
                this.farm2 = count;
                break;
            case 2:
                this.farm3 = count;
                break;
            }
        }
    }

    public void change(int gid, int level, long current, int cityLevel) {
        if (gid == GlobalType.itemFoodProductionAdd.id()) {
            if (this.food <= current) {
                this.foodAdd = this.foodAdd + current - this.food;
            } else {
                this.foodUse = this.foodUse + this.food - current;
            }
            this.food = current;
        } else if (gid == GlobalType.itemOilProductionAdd.id()) {
            if (this.oil <= current) {
                this.oilAdd = this.oilAdd + current - this.oil;
            } else {
                this.oilUse = this.oilUse + this.oil - current;
            }
            this.oil = current;
        } else if (gid == GlobalType.itemIronProductionAdd.id()) {
            if (this.iron <= current) {
                this.ironAdd = this.ironAdd + current - this.iron;
            } else {
                this.ironUse = this.ironUse + this.iron - current;
            }
            this.iron = current;
        } else if (gid == GlobalType.itemRareEarthProductionAdd.id()) {
            if (this.rareEarth <= current) {
                this.rareEarthAdd = this.rareEarthAdd + current - this.rareEarth;
            } else {
                this.rareEarthUse = this.rareEarthUse + this.rareEarth - current;
            }
            this.rareEarth = current;
        } else if (gid == GlobalType.itemFarmSpeed.id()) {
            switch (level) {
            case 0:
                if (this.farm1 <= current) {
                    this.farm1Add = this.farm1Add + current - this.farm1;
                } else {
                    this.farm1Use = this.farm1Use + this.farm1 - current;
                }
                this.farm1 = current;
                break;
            case 1:
                if (this.farm2 <= current) {
                    this.farm2Add = this.farm2Add + current - this.farm2;
                } else {
                    this.farm2Use = this.farm2Use + this.farm2 - current;
                }
                this.farm2 = current;
                break;
            case 2:
                if (this.farm3 <= current) {
                    this.farm3Add = this.farm3Add + current - this.farm3;
                } else {
                    this.farm3Use = this.farm3Use + this.farm3 - current;
                }
                this.farm3 = current;
                break;
            }
        }
        lastTime = Time.nowInt();
        this.cityLevel = cityLevel;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getFarm1() {
        return farm1;
    }

    public void setFarm1(long farm1) {
        this.farm1 = farm1;
    }

    public long getFarm1Add() {
        return farm1Add;
    }

    public void setFarm1Add(long farm1Add) {
        this.farm1Add = farm1Add;
    }

    public long getFarm1Use() {
        return farm1Use;
    }

    public void setFarm1Use(long farm1Use) {
        this.farm1Use = farm1Use;
    }

    public long getFarm2() {
        return farm2;
    }

    public void setFarm2(long farm2) {
        this.farm2 = farm2;
    }

    public long getFarm2Add() {
        return farm2Add;
    }

    public void setFarm2Add(long farm2Add) {
        this.farm2Add = farm2Add;
    }

    public long getFarm2Use() {
        return farm2Use;
    }

    public void setFarm2Use(long farm2Use) {
        this.farm2Use = farm2Use;
    }

    public long getFarm3() {
        return farm3;
    }

    public void setFarm3(long farm3) {
        this.farm3 = farm3;
    }

    public long getFarm3Add() {
        return farm3Add;
    }

    public void setFarm3Add(long farm3Add) {
        this.farm3Add = farm3Add;
    }

    public long getFarm3Use() {
        return farm3Use;
    }

    public void setFarm3Use(long farm3Use) {
        this.farm3Use = farm3Use;
    }

}