package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "OperateResLog_")
public class OperateResLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_res_log";

    private long mojo;
    private long mojoAdd;
    private long mojoUse;
    private long food;
    private long foodAdd;
    private long foodUse;
    private long oil;
    private long oilAdd;
    private long oilUse;
    private long rareEarth;
    private long rareEarthAdd;
    private long rareEarthUse;
    private long iron;
    private long ironAdd;
    private long ironUse;
    private long highEnergeOre;
    private long highEnergeOreAdd;
    private long highEnergeOreUse;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        mojo = rs.getLong("mojo");
        mojoAdd = rs.getLong("mojo_add");
        mojoUse = rs.getLong("mojo_use");
        food = rs.getLong("food");
        foodAdd = rs.getLong("food_add");
        foodUse = rs.getLong("food_use");

        oil = rs.getLong("oil");
        oilAdd = rs.getLong("oil_add");
        oilUse = rs.getLong("oil_use");
        rareEarth = rs.getLong("rare_earth");
        rareEarthAdd = rs.getLong("rare_earth_add");
        rareEarthUse = rs.getLong("rare_earth_use");
        iron = rs.getLong("iron");
        ironAdd = rs.getLong("iron_add");
        ironUse = rs.getLong("iron_use");
        highEnergeOre = rs.getLong("high_energe_ore");
        highEnergeOreAdd = rs.getLong("high_energe_ore_add");
        highEnergeOreUse = rs.getLong("high_energe_ore_use");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "mojo", "mojo_add", "mojo_use", "food", "food_add", "food_use",
                "oil", "oil_add", "oil_use", "rare_earth", "rare_earth_add", "rare_earth_use", "iron", "iron_add", "iron_use", "high_energe_ore",
                "high_energe_ore_add", "high_energe_ore_use" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, mojo, mojoAdd, mojoUse, food, foodAdd, foodUse, oil, oilAdd, oilUse, rareEarth,
                rareEarthAdd, rareEarthUse, iron, ironAdd,
                ironUse, highEnergeOre, highEnergeOreAdd, highEnergeOreUse };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "mojo", "mojo_add", "mojo_use", "food", "food_add", "food_use", "oil", "oil_add", "oil_use", "rare_earth", "rare_earth_add",
                "rare_earth_use", "iron", "iron_add", "iron_use", "high_energe_ore", "high_energe_ore_add", "high_energe_ore_use" };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getMojo() {
        return mojo;
    }

    public long getMojoAdd() {
        return mojoAdd;
    }

    public long getMojoUse() {
        return mojoUse;
    }

    public long getFood() {
        return food;
    }

    public long getFoodAdd() {
        return foodAdd;
    }

    public long getFoodUse() {
        return foodUse;
    }

    public long getIron() {
        return iron;
    }

    public long getIronAdd() {
        return ironAdd;
    }

    public long getIronUse() {
        return ironUse;
    }

    public void setMojo(long mojo) {
        this.mojo = mojo;
    }

    public void setMojoAdd(long mojoAdd) {
        this.mojoAdd = mojoAdd;
    }

    public void setMojoUse(long mojoUse) {
        this.mojoUse = mojoUse;
    }

    public void setFood(long food) {
        this.food = food;
    }

    public void setFoodAdd(long foodAdd) {
        this.foodAdd = foodAdd;
    }

    public void setFoodUse(long foodUse) {
        this.foodUse = foodUse;
    }

    public void setIron(long iron) {
        this.iron = iron;
    }

    public void setIronAdd(long ironAdd) {
        this.ironAdd = ironAdd;
    }

    public void setIronUse(long ironUse) {
        this.ironUse = ironUse;
    }


    public long getOil() {
        return oil;
    }

    public void setOil(long oil) {
        this.oil = oil;
    }

    public long getOilAdd() {
        return oilAdd;
    }

    public void setOilAdd(long oilAdd) {
        this.oilAdd = oilAdd;
    }

    public long getOilUse() {
        return oilUse;
    }

    public void setOilUse(long oilUse) {
        this.oilUse = oilUse;
    }

    public long getRareEarth() {
        return rareEarth;
    }

    public void setRareEarth(long rareEarth) {
        this.rareEarth = rareEarth;
    }

    public long getRareEarthAdd() {
        return rareEarthAdd;
    }

    public void setRareEarthAdd(long rareEarthAdd) {
        this.rareEarthAdd = rareEarthAdd;
    }

    public long getRareEarthUse() {
        return rareEarthUse;
    }

    public void setRareEarthUse(long rareEarthUse) {
        this.rareEarthUse = rareEarthUse;
    }

    public long getHighEnergeOre() {
        return highEnergeOre;
    }

    public void setHighEnergeOre(long highEnergeOre) {
        this.highEnergeOre = highEnergeOre;
    }

    public long getHighEnergeOreAdd() {
        return highEnergeOreAdd;
    }

    public void setHighEnergeOreAdd(long highEnergeOreAdd) {
        this.highEnergeOreAdd = highEnergeOreAdd;
    }

    public long getHighEnergeOreUse() {
        return highEnergeOreUse;
    }

    public void setHighEnergeOreUse(long highEnergeOreUse) {
        this.highEnergeOreUse = highEnergeOreUse;
    }

    public void change(int gt, long current, int cityLevel) {
        GlobalType type = IdEnum.get(GlobalType.class, gt);
        switch (type) {
        case mojo:
        case freeMojo:
        case itemMojoGiftPackage:
            if (this.mojo <= current) {
                this.mojoAdd = this.mojoAdd + current - this.mojo;
            } else {
                this.mojoUse = this.mojoUse + this.mojo - current;
            }
            this.mojo = current;
            break;
        case food:
        case itemFoodPack:
            if (this.food <= current) {
                this.foodAdd = this.foodAdd + current - this.food;
            } else {
                this.foodUse = this.foodUse + this.food - current;
            }
            this.food = current;
            break;
        case oil:
        case itemOilPack:
            if (this.oil <= current) {
                this.oilAdd = this.oilAdd + current - this.oil;
            } else {
                this.oilUse = this.oilUse + this.oil - current;
            }
            this.oil = current;
            break;
        case rareEarth:
        case itemRareEarthPack:
            if (this.rareEarth <= current) {
                this.rareEarthAdd = this.rareEarthAdd + current - this.rareEarth;
            } else {
                this.rareEarthUse = this.rareEarthUse + this.rareEarth - current;
            }
            this.rareEarth = current;
            break;
        case iron:
        case itemIronPack:
            if (this.iron <= current) {
                this.ironAdd = this.ironAdd + current - this.iron;
            } else {
                this.ironUse = this.ironUse + this.iron - current;
            }
            this.iron = current;
            break;
        case highEnergeOre:
        case itemHighEnergeOrePack:
            if (this.highEnergeOre <= current) {
                this.highEnergeOreAdd = this.highEnergeOreAdd + current - this.highEnergeOre;
            } else {
                this.highEnergeOreUse = this.highEnergeOreUse + this.highEnergeOre - current;
            }
            this.highEnergeOre = current;
            break;
        default:
            break;
        }
        lastTime = Time.nowInt();
        this.cityLevel = cityLevel;
    }

    public void logUseResPack(GlobalType g, Map<Integer, Integer> rewards, int cityLevel) {
        for (Entry<Integer, Integer> ent : rewards.entrySet()) {
            switch (g) {
            case itemMojoGiftPackage: {
                if (ent.getKey() == GlobalType.mojo.id() || ent.getKey() == GlobalType.freeMojo.id()) {
                    this.mojoAdd -= ent.getValue();
                    this.mojoUse -= ent.getValue();
                }
            }
                break;
            case itemFoodPack: {
                if (ent.getKey() == GlobalType.food.id()) {
                    this.foodAdd -= ent.getValue();
                    this.foodUse -= ent.getValue();
                }
            }
                break;
            case itemOilPack: {
                if (ent.getKey() == GlobalType.oil.id()) {
                    this.oilAdd -= ent.getValue();
                    this.oilUse -= ent.getValue();
                }
            }
                break;
            case itemRareEarthPack: {
                if (ent.getKey() == GlobalType.rareEarth.id()) {
                    this.rareEarthAdd -= ent.getValue();
                    this.rareEarthUse -= ent.getValue();
                }
            }
                break;
            case itemIronPack: {
                if (ent.getKey() == GlobalType.iron.id()) {
                    this.ironAdd -= ent.getValue();
                    this.ironUse -= ent.getValue();
                }
            }
                break;
            case highEnergeOre: {
                if (ent.getKey() == GlobalType.highEnergeOre.id()) {
                    this.highEnergeOreAdd -= ent.getValue();
                    this.highEnergeOreUse -= ent.getValue();
                }
            }
                break;
            default:
                break;
            }
        }
        lastTime = Time.nowInt();
        this.cityLevel = cityLevel;
    }

}