package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class TowerDefenceMonsterConf extends MessageBase {
    int gid;
    int type;
    int hp;
    float moveSpeed;
    float rotateSpeed;
    float animSpeed;
    float attack;
    int reward;
    int point;
    int priority;
    String resName;
    float scale;
    float radius;

    List<Integer> deathCallData;

    public TowerDefenceMonsterConf() {

    }

    public TowerDefenceMonsterConf(Row row) {
        this.gid = row.getInt("gid");
        this.type =  row.getCellByName("type").getInt();
        this.hp = row.getInt("hp");
        this.moveSpeed = row.getFloat("moveSpeed");
        this.rotateSpeed = row.getFloat("rotateSpeed");
        this.animSpeed = row.getFloat("animSpeed");
        this.attack = row.getFloat("attack");
        this.reward = row.getInt("reward");
        this.point = row.getInt("point");
        this.priority = row.getInt("priority");
        this.resName = row.getString("resName", "");
        this.scale = row.getFloat("scale");
        this.radius = row.getFloat("radius");
        this.deathCallData = Collections.unmodifiableList(GameUtility.splitAsIntegerList(row.getString("deathCall", null), ","));
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "hp")
    public int getHp() {
        return hp;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "m_s")
    public float getMoveSpeed() {
        return moveSpeed;
    }

    @MessageField(name = "r_s")
    public float getRotateSpeed() {
        return rotateSpeed;
    }

    @MessageField(name = "a_s")
    public float getAnimSpeed() {
        return animSpeed;
    }

    @MessageField(name = "att")
    public float getAttack() {
        return attack;
    }

    @MessageField(name = "r")
    public int getReward() {
        return reward;
    }

    @MessageField(name = "p")
    public int getPriority() {
        return priority;
    }

    @MessageField(name = "name")
    public String getResName() {
        return resName;
    }

    @MessageField(name = "s")
    public float getScale() {
        return scale;
    }

    @MessageField(name = "radius")
    public float getRadius() {
        return radius;
    }

    @MessageField(name = "po")
    public int getPoint() {
        return point;
    }

    public List<Integer> getDeathCallData() {
        return deathCallData;
    }

}
