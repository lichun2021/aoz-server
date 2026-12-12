package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import com.camelgames.messages.MessageBase;

/**
 * @ClassName DungeonBossIdWeight
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 地图bossId随机数据
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/29
 * @Version V1.1.0
 */
public class DungeonIdWeight extends MessageBase {
    private int gid;
    private int level;
    private int count;
    private int actualEachNum;//每count个购买到的每个对应实际道具个数
    private int weight;
    private int index;

    public DungeonIdWeight() {
    }

    public DungeonIdWeight(int gid, int level, int weight) {
        this.gid = gid;
        this.level = level;
        this.weight = weight;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public int getWeight() {
        return weight;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public int getActualEachNum() {
        return actualEachNum;
    }

    public void setActualEachNum(int actualEachNum) {
        this.actualEachNum = actualEachNum;
    }

    @Override
    public int hashCode() {
        return gid;
    }

    @Override
    public boolean equals(Object obj) {
        if(obj == null){
            return false;
        }

        if(!(obj instanceof DungeonIdWeight)){
            return false;
        }

        DungeonIdWeight o = (DungeonIdWeight)obj;
        return gid == o.getGid() && level == o.getLevel();
    }
}
