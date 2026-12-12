package com.camelgames.doomsdayserver.bean;

import java.util.List;

/**
 * @ClassName EndlessDamageBuffOfClient
 * @BelongPackage com.camelgames.doomsdayserver.bean
 * @Description: 客户端上行的检查科技伤害的数据包装对象
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/3/23
 * @Version V1.1.0
 */
public class EndlessDamageBuffOfClient {
    //=[{"level":1,"damageBuffCheck":true,"index":2,"type":1,"attackData":[0.10000000149012,40,19]}
    private List<Float> damageBuff;
    private int index;// = self.towerIndex,
    private int type;// = self.towerType,
    private int level;// = self.level,
    private List<Float> attackData;// = {self.damageRange[1], self.damageRange[2],  self.damageTime, self.addDamageRate}

    public List<Float> getDamageBuff() {
        return damageBuff;
    }

    public void setDamageBuff(List<Float> damageBuff) {
        this.damageBuff = damageBuff;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public List<Float> getAttackData() {
        return attackData;
    }

    public void setAttackData(List<Float> attackData) {
        this.attackData = attackData;
    }
}
