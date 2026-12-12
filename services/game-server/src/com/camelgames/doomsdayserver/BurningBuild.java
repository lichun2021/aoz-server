package com.camelgames.doomsdayserver;

public class BurningBuild {

    private int curHp;

    private int maxHp;

    private int burnTime;

    private BurningBuild(int curHp, int maxHp, int burnTime) {
        this.curHp = curHp;
        this.maxHp = maxHp;
        this.burnTime = burnTime;
    }

    public static BurningBuild of(int curHp, int maxHp, int burnTime) {
        return new BurningBuild(curHp, maxHp, burnTime);
    }

    public int getCurHp() {
        return curHp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getBurnTime() {
        return burnTime;
    }

}
