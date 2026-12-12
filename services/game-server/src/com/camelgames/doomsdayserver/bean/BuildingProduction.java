package com.camelgames.doomsdayserver.bean;

import java.io.Serializable;

public class BuildingProduction implements Serializable {
    private static final long serialVersionUID = 7782683874748781573L;
    private int type;
    private int count;

    public BuildingProduction(int type, int count) {
        this.count = count;
        this.type = type;
    }

    public int getProductionType() {
        return type;
    }

    public int getProductionCount() {
        return count;
    }

    @Override
    public String toString() {
        return type + "," + count;
    }
}
