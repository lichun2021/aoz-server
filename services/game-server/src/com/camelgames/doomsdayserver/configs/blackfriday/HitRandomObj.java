package com.camelgames.doomsdayserver.configs.blackfriday;

/**
 * @ClassName HitRandomObj
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 概率随机对象
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/15
 * @Version V1.1.0
 */
public class HitRandomObj {

    private float rate;
    private int weight;

    public float getRate() {
        return rate;
    }

    public void setRate(float rate) {
        this.rate = rate;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }
}
