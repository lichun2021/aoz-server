package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class InCityWarActivityMonsterConf extends MessageBase {
    int gid;
    int type;
    int hp;
    float moveSpeed;
    float animSpeed;
    int energy;
    int points;
    int hpDeduct;
    int priority;
    String resName;
    float scale;
    float radius;
    List<Integer> deathCallData;

    //计算召唤物以后这个怪物能够贡献的总积分
    int totalPoints;

    //这个怪物被击杀以后可能生成的所有怪物,包含了怪物的子怪物，格式是 gid, count
    List<Integer> totalDeathCallData;

    public InCityWarActivityMonsterConf() {

    }

    public InCityWarActivityMonsterConf(Row row) {
        this.gid = row.getInt("gid");
        this.type =  row.getCellByName("type").getInt();
        this.hp = row.getInt("hp");
        this.moveSpeed = row.getFloat("moveSpeed");
        this.animSpeed = row.getFloat("animSpeed");
        this.energy = row.getInt("energy");
        this.points = row.getInt("points");
        this.hpDeduct = row.getInt("hp_deduct");
        this.priority = row.getInt("priority");
        this.resName = row.getString("resName", "");
        this.scale = row.getFloat("scale");
        this.radius = row.getFloat("radius");
        this.deathCallData = Collections.unmodifiableList(GameUtility.splitAsIntegerList(row.getString("deathCall", null), ","));
    }

    @MessageField(name = "t", comments = "类型")
    public int getType() {
        return type;
    }

    @MessageField(name = "hp", comments = "血量")
    public int getHp() {
        return hp;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "m_s", comments = "移动速度")
    public float getMoveSpeed() {
        return moveSpeed;
    }

    @MessageField(name = "p", comments = "寻路优先级")
    public int getPriority() {
        return priority;
    }

    @MessageField(name = "name", comments = "资源名")
    public String getResName() {
        return resName;
    }

    @MessageField(name = "s", comments = "体型大小")
    public float getScale() {
        return scale;
    }

    @MessageField(name = "radius", comments = "占地半径")
    public float getRadius() {
        return radius;
    }

    @MessageField(name = "e", comments = "能量")
    public int getEnergy() {
        return energy;
    }

    @MessageField(name = "po", comments = "击杀加分")
    public int getPoints() {
        return points;
    }

    @MessageField(name = "h_d", comments = "漏怪扣血")
    public int getHpDeduct() {
        return hpDeduct;
    }

    @MessageField(name = "a_s", comments = "动画播放速度")
    public float getAnimSpeed() {
        return animSpeed;
    }

    @MessageField(name = "d_cd", comments = "死亡召唤")
    public List<Integer> getDeathCallData() {
        return deathCallData;
    }

    public int getTotalPoints() {
        return totalPoints;
    }

    public void setTotalPoints(int totalPoints) {
        this.totalPoints = totalPoints;
    }

    public List<Integer> getTotalDeathCallData() {
        return totalDeathCallData;
    }

    public void setTotalDeathCallData(List<Integer> totalDeathCallData) {
        this.totalDeathCallData = totalDeathCallData;
    }
}
