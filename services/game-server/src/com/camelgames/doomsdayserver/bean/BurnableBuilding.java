package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;

public abstract class BurnableBuilding extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -4281547962824511578L;
    boolean burning;
    boolean recovering;
    int finishBurnTime;
    int startBurnTime;
    int startRecoverTime;
    int hp = 0;

    public int getHp() {
        int currentHp = hp;
        if (burning) {
            long temp = ((long) (Math.min(Time.nowInt(), finishBurnTime) - startBurnTime)) * GlobalConf.instance.getBuildingHpBurnSpeed();
            currentHp = (int) Math.ceil(hp - temp / 3600.0f);
        } else if (recovering) {
            long temp = ((long) (Time.nowInt() - startRecoverTime)) * GlobalConf.instance.getBuildingHpRecoverSpeed();
            currentHp = (int) Math.floor(hp + temp / 3600.0f);
        }
        currentHp = Math.max(currentHp, 0);
        currentHp = Math.min(maxHp(), currentHp);
        return (int) currentHp;
    }

    public void refreshHp() {
        hp = getHp();
    }

    public void damageWithPower(long totalPower) {
        long buildingHpBurnSpeed = GlobalConf.instance.getBuildingHpBurnSpeed();
        long burnTime = totalPower / GlobalConf.instance.getAllianceBuildingBurnTimeRatio();
        burnTime = Math.max(GlobalConf.instance.getAllianceBuildingMinBurnTime(), burnTime);
        burnTime = Math.min(GlobalConf.instance.getBurningTime(), burnTime);

        long burnHp = (long) (buildingHpBurnSpeed * burnTime / 3600.0f);
        damage(burnHp, buildingHpBurnSpeed);
    }

    public void damage() {
        long buildingHpBurnSpeed = GlobalConf.instance.getBuildingHpBurnSpeed();
        long burnHp = (long) (buildingHpBurnSpeed * GlobalConf.instance.getBurningTime() / 3600.0f);
        damage(burnHp, buildingHpBurnSpeed);
    }

    public void damageFlagInBoss() {
        damage(hp, GlobalConf.instance.getAllianceBossAttackFlagDamagePerHour());
    }

    public void damage(long burnHp, long buildingHpBurnSpeed) {
        int currentHp = this.getHp();
        float burnHpFloat = burnHp * 1.f;
        if (burning) {
            burnHpFloat += Math.max(finishBurnTime - Time.nowInt(), 0) * buildingHpBurnSpeed / 3600.0f;
        }
        if (currentHp != hp || !burning) {
            startBurnTime = Time.nowInt();
        }
        hp = currentHp;
        finishBurnTime = (int) (startBurnTime + Math.ceil(Math.min(hp, burnHpFloat) * 3600.0f / buildingHpBurnSpeed));
        burning = true;
        recovering = false;
    }

    public void resetHp(int hp) {
        finishBurning();
        this.hp = hp;
    }

    public void finishBurning() {
        refreshHp();
        burning = false;
    }

    public void startRecover() {
        startRecoverTime = startBurnTime = finishBurnTime = Time.nowInt();
        recovering = true;
    }

    public boolean isBurning() {
        return burning;
    }

    public boolean isRecovering() {
        return recovering;
    }

    public void setBurning(boolean burning) {
        this.burning = burning;
    }

    public int getFinishBurnTime() {
        return finishBurnTime;
    }

    public void setFinishBurnTime(int finishBurnTime) {
        this.finishBurnTime = finishBurnTime;
    }

    public int getStartBurnTime() {
        return startBurnTime;
    }

    public void setStartBurnTime(int startBurnTime) {
        this.startBurnTime = startBurnTime;
    }

    public int getStartRecoverTime() {
        return startRecoverTime;
    }

    public void setStartRecoverTime(int startRecoverTime) {
        this.startRecoverTime = startRecoverTime;
    }

    public void deltaHp(int hp) {
        this.hp += hp;
    }

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        finishBurnTime = rs.getInt("finish_burn_time");
        startBurnTime = rs.getInt("start_burn_time");
        startRecoverTime = rs.getInt("start_recover_time");

        hp = rs.getInt("hp");
        burning = rs.getBoolean("burning");
        recovering = rs.getBoolean("recovering");
    }

    public void restoreFromBak(BurnableBuilding bak, int bakTime) {
        this.burning = bak.burning;
        this.recovering = bak.recovering;
        this.hp = bak.hp;
        int now = Time.nowInt();
        if (bak.burning) {
            this.startBurnTime = now - (bakTime - bak.startBurnTime);
            this.finishBurnTime = this.startBurnTime + (bak.finishBurnTime - bak.startBurnTime);
        }

        if (bak.recovering) {
            this.startRecoverTime = now - (bakTime - bak.startRecoverTime);
        }
    }

    public void restAllianceBossFlagHp(int hp) {
        this.hp = hp;
        this.startBurnTime = 0;
        this.finishBurnTime = 0;
        this.burning = false;
    }

    abstract public int maxHp();

}
