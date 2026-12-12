package com.camelgames.doomsdayserver.bean.goldfarmer;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "GoldFarmerCollect_")
public class GoldFarmerCollect extends GoldFarmer {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "gold_farmer_collect";

    private long cityNode;
    private long farmNode;
    private long food;
    private long oil;
    private long iron;
    private long rareEarth;
    private long mojo;
    

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.cityNode = rs.getLong("city_node");
        this.farmNode = rs.getLong("farm_node");
        this.food = rs.getLong("food");
        this.oil = rs.getLong("oil");
        this.iron = rs.getLong("iron");
        this.rareEarth = rs.getLong("rare_earth");
        this.mojo = rs.getLong("mojo");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "city_node", "farm_node", "food", "oil", "iron","rare_earth", "mojo" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { this.cityNode, this.farmNode, this.food, this.oil, this.iron,this.rareEarth ,this.mojo };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getCityNode() {
        return cityNode;
    }

    public long getFarmNode() {
        return farmNode;
    }

    public long getFood() {
        return food;
    }

    public long getOil() {
        return oil;
    }

    public long getRareEarth() {
        return rareEarth;
    }

    public long getIron() {
        return iron;
    }

    public long getMojo() {
        return mojo;
    }

    public void setCityNode(long cityNode) {
        this.cityNode = cityNode;
    }

    public void setFarmNode(long farmNode) {
        this.farmNode = farmNode;
    }

    public void setFood(long food) {
        this.food = food;
    }

    public void setOil(long oil) {
        this.oil = oil;
    }

    public void setRareEarth(long rareEarth) {
        this.rareEarth = rareEarth;
    }

    public void setIron(long iron) {
        this.iron = iron;
    }

    public void setMojo(long mojo) {
        this.mojo = mojo;
    }

    public void addResource(int gid, int count) {
        if (gid == GlobalType.food.id()) {
            this.food = count;
        } else if (gid == GlobalType.oil.id()) {
            this.oil = count;
        } else if (gid == GlobalType.rareEarth.id()) {
            this.rareEarth = count;
        } else if (gid == GlobalType.iron.id()) {
            this.iron = count;
        } else if (gid == GlobalType.mojo.id() || gid == GlobalType.freeMojo.id()) {
            this.mojo = count;
        }
    }

}