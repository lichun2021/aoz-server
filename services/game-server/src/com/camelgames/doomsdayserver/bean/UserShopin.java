package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.RandomElementFactory;

@CacheAnnotation(prefix = "u_shopin")
public class UserShopin extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -7120254335691776996L;

    public static final String EntryTableName = "user_shopin";

    private long userId;
    private int refreshTime = 0;
    private int totalNum;
    private int freeNum;
    private int food;
    private int foodNum;
    private int oil;
    private int oilNum;
    private int iron;
    private int ironNum;
    private int rareEarth;
    private int rareEarthNum;
    private int highEnergeOre;
    private int highEnergeOreNum;

    transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.refreshTime = rs.getInt("refresh_time");
        this.totalNum = rs.getInt("total_num");
        this.freeNum = rs.getInt("free_num");
        this.food = rs.getInt("food");
        this.foodNum = rs.getInt("food_num");
        this.oil = rs.getInt("oil");
        this.oilNum = rs.getInt("oil_num");
        this.iron = rs.getInt("iron");
        this.ironNum = rs.getInt("iron_num");
        this.rareEarth = rs.getInt("rare_earth");
        this.rareEarthNum = rs.getInt("rare_earth_num");
        this.highEnergeOre = rs.getInt("high_energe_ore");
        this.highEnergeOreNum = rs.getInt("high_energe_ore_num");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "refresh_time", "total_num", "free_num", "food", "food_num", "oil", "oil_num", "iron", "iron_num", "rare_earth",
                "rare_earth_num" ,"high_energe_ore" , "high_energe_ore_num"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.userId, this.refreshTime, this.totalNum, this.freeNum, this.food, this.foodNum, this.oil, this.oilNum, this.iron, this.ironNum, this.rareEarth, this.rareEarthNum,
                this.highEnergeOre,  this.highEnergeOreNum};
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;
    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    public long getUserId() {
        return userId;
    }

    public int getRefreshTime() {
        return refreshTime;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getTotalNum() {
        return totalNum;
    }

    public int getFreeNum() {
        return freeNum;
    }

    public int getFood() {
        return food;
    }

    public int getFoodNum() {
        return foodNum;
    }

    public int getOil() {
        return oil;
    }

    public int getOilNum() {
        return oilNum;
    }

    public int getIron() {
        return iron;
    }

    public int getIronNum() {
        return ironNum;
    }

    public int getRareEarth() {
        return rareEarth;
    }

    public int getRareEarthNum() {
        return rareEarthNum;
    }

    public void setRefreshTime(int refreshTime) {
        this.refreshTime = refreshTime;
    }

    public void setTotalNum(int totalNum) {
        this.totalNum = totalNum;
    }

    public void setFreeNum(int freeNum) {
        this.freeNum = freeNum;
    }

    public void setFood(int food) {
        this.food = food;
    }

    public void setFoodNum(int foodNum) {
        this.foodNum = foodNum;
    }

    public void setOil(int oil) {
        this.oil = oil;
    }

    public void setOilNum(int oilNum) {
        this.oilNum = oilNum;
    }

    public void setIron(int iron) {
        this.iron = iron;
    }

    public void setIronNum(int ironNum) {
        this.ironNum = ironNum;
    }

    public void setRareEarth(int rareEarth) {
        this.rareEarth = rareEarth;
    }

    public void setRareEarthNum(int ironNum) {
        this.rareEarthNum = ironNum;
    }
    
    public int getHighEnergeOre() {
        return highEnergeOre;
    }

    public void setHighEnergeOre(int highEnergeOre) {
        this.highEnergeOre = highEnergeOre;
    }

    public int getHighEnergeOreNum() {
        return highEnergeOreNum;
    }

    public void setHighEnergeOreNum(int highEnergeOreNum) {
        this.highEnergeOreNum = highEnergeOreNum;
    }

    public int getResAmount(int gid) {
        if (GlobalType.food.id() == gid) {
            return this.food;
        } else if (GlobalType.oil.id() == gid) {
            return this.oil;
        } else if (GlobalType.iron.id() == gid) {
            return this.iron;
        } else if (GlobalType.rareEarth.id() == gid) {
            return this.rareEarth;
        } else if (GlobalType.highEnergeOre.id() == gid) {
            return this.highEnergeOre;
        } else {
            throw RPCExceptions.unknow();
        }
    }

    public int getResPrices(int gid) {
        if (this.freeNum > 0) {
            return 0;
        }
        if (GlobalType.food.id() == gid) {
            return GlobalConf.instance.getShopinMojo() * (this.foodNum + 1);
        } else if (GlobalType.oil.id() == gid) {
            return GlobalConf.instance.getShopinMojo() * (this.oilNum + 1);
        } else if (GlobalType.iron.id() == gid) {
            return GlobalConf.instance.getShopinMojo() * (this.ironNum + 1);
        } else if (GlobalType.rareEarth.id() == gid) {
            return GlobalConf.instance.getShopinMojo() * (this.rareEarthNum + 1);
        }else if (GlobalType.highEnergeOre.id() == gid) {
            return GlobalConf.instance.getShopinMojo() * (this.highEnergeOreNum + 1);
        }  else {
            throw RPCExceptions.unknow();
        }
    }

    public void buyRes(int gid) {
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        boolean free = this.freeNum > 0;
        if (free) {
            this.freeNum--;
            for (int i = GlobalConf.instance.getShopinRisingRangeMinFree(); i <= GlobalConf.instance.getShopinRisingRangeMaxFree(); i++) {
                fac.add(i, 100);
            }
        } else {
            for (int i = GlobalConf.instance.getShopinRisingRangeMinMojo(); i <= GlobalConf.instance.getShopinRisingRangeMaxMojo(); i++) {
                fac.add(i, 100);
            }
        }
        int rising = (fac.isEmpty() ? 0 : fac.get()) / GlobalConf.instance.getResChangeRateMap().get(gid);

        this.totalNum--;
        if (GlobalType.food.id() == gid) {
            this.food += rising;
            this.foodNum += free ? 0 : 1;
        } else if (GlobalType.oil.id() == gid) {
            this.oil += rising;
            this.oilNum += free ? 0 : 1;
        } else if (GlobalType.iron.id() == gid) {
            this.iron += rising;
            this.ironNum += free ? 0 : 1;
        } else if (GlobalType.rareEarth.id() == gid) {
            this.rareEarth += rising;
            this.rareEarthNum += free ? 0 : 1;
        }else if (GlobalType.highEnergeOre.id() == gid) {
            this.highEnergeOre += GlobalConf.instance.getShopinRisingHighEnergeOreValue();
            this.highEnergeOreNum += free ? 0 : 1;
        }  else {
            throw RPCExceptions.unknow();
        }
    }

}
