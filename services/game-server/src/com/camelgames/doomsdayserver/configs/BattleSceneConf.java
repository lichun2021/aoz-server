package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameEnums.BattleCharacter;

public class BattleSceneConf {
    BattleCharacter character;
    int gid;
    int lostRate;
    int woundRate;
    int battleType; // 0:普通的战斗损兵 1:跨服王战王城，守护塔损兵
    boolean pvp; //激战狂欢日活动的pvp判断

    public static BattleSceneConf getDefaultConf() {
        BattleSceneConf conf = new BattleSceneConf();
        conf.lostRate = 1000;
        conf.woundRate = 0;
        conf.battleType = 0;
        return conf;
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        character = BattleCharacter.valueOf(row.getCellByName("type").getString());
        lostRate = row.getCellByName("lostRate").getInt();
        woundRate = row.getCellByName("woundRate").getInt();
        battleType = row.getCellByName("battleType").getInt(0);
        pvp = row.getCellByName("pvp").getInt(0) != 0;
    }

    public BattleCharacter getCharacter() {
        return character;
    }

    public void setCharacter(BattleCharacter character) {
        this.character = character;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLostRate() {
        return lostRate;
    }

    public void setLostRate(int lostRate) {
        this.lostRate = lostRate;
    }

    public int getWoundRate() {
        return woundRate;
    }

    public void setWoundRate(int woundRate) {
        this.woundRate = woundRate;
    }

    public int getBattleType() {
        return battleType;
    }

    public void setBattleType(int battleType) {
        this.battleType = battleType;
    }

    public boolean isPvp() {
        return pvp;
    }

}
