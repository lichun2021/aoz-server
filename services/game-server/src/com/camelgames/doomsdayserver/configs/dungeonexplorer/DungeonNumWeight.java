package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import com.camelgames.messages.MessageBase;

/**
 * @ClassName DungeonMonsterNumWeight
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 普通怪数量权重
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/29
 * @Version V1.1.0
 */
public class DungeonNumWeight extends MessageBase {
    private  int num;
    private int weight;

    public int getNum() {
        return num;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }
}
