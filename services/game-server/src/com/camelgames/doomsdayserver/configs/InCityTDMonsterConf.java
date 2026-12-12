package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityTDMonsterConf extends MessageBase {
    int gid;
    int type;
    int hp;
    float moveSpeed;
    float animSpeed;
    int energy;
    int points;
    int pointsDeduct;
    int priority;
    String resName;
    float scale;
    float radius;

    List<Integer> deathCallData;

    public InCityTDMonsterConf() {

    }

    public InCityTDMonsterConf(Row row) {
        this.gid = row.getInt("gid");
        this.type =  row.getCellByName("type").getInt();
        this.hp = row.getInt("hp");
        this.moveSpeed = row.getFloat("moveSpeed");
        this.animSpeed = row.getFloat("animSpeed");
        this.energy = row.getInt("energy");
        this.points = row.getInt("points");
        this.pointsDeduct = row.getInt("points_deduct");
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

    @MessageField(name = "d_cd")
    public List<Integer> getDeathCallData() {
        return deathCallData;
    }

    @MessageField(name = "e")
    public int getEnergy() {
        return energy;
    }

    @MessageField(name = "po")
    public int getPoints() {
        return points;
    }

    @MessageField(name = "p_d")
    public int getPointsDeduct() {
        return pointsDeduct;
    }

    @MessageField(name = "a_s")
    public float getAnimSpeed() {
        return animSpeed;
    }

}
