package com.camelgames.doomsdayserver.bean.activity.teamracing;

import java.util.List;

/**
 * @ClassName TeamRacingFightObj
 * @BelongPackage com.camelgames.doomsdayserver.bean.activity.teamracing
 * @Description: 赛车跑车结果对象
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/9/8
 * @Version V1.1.0
 */
public class TeamRacingFightObj {

    /**
     * dis = self.moveDistance:GetValue(),         --行驶距离
     * gd = self.gold, --金币数
     * b_gd = self.bossGold, --boss金币数
     * k_zc = self.killZombieCount:GetValue(),     --击杀丧失个数
     * k_bbc = self.killBossBallCount:GetValue(),      --击破丧尸球个数
     * k_bbcd = TableToListExt(self.bossBallRounds),   --击破丧尸球 每次计数
     * k_bc = self.killBossBallCount:killBossCount(),  --击破boss弱点数
     * k_bcd = TableToListExt(self.bossRounds),   --boss弱点数 每次计数
     * cc = self.hitCoinCount:killBossCount(),         --碰撞金币数
     * k_gt = self.hitGoldZombieTime:GetValue(),       --击杀金币怪的时间
     */

    private int lvl;
    private double dis;
    private double k_zc;
    private Double k_bbc;
    private Double k_bc;
    private List<Double> k_bbcd;
    private List<Double> k_bcd;
    private double cc;
    private double k_gt;
    private List<Integer> lvls;
    private int gd;
    private int b_gd;

    public int getLvl() {
        return lvl;
    }

    public void setLvl(int lvl) {
        this.lvl = lvl;
    }

    public double getDis() {
        return dis;
    }

    public void setDis(double dis) {
        this.dis = dis;
    }

    public double getK_zc() {
        return k_zc;
    }

    public void setK_zc(double k_zc) {
        this.k_zc = k_zc;
    }



    public double getCc() {
        return cc;
    }

    public void setCc(double cc) {
        this.cc = cc;
    }

    public double getK_gt() {
        return k_gt;
    }

    public void setK_gt(double k_gt) {
        this.k_gt = k_gt;
    }

    public Double getK_bbc() {
        return k_bbc;
    }

    public void setK_bbc(Double k_bbc) {
        this.k_bbc = k_bbc;
    }

    public Double getK_bc() {
        return k_bc;
    }

    public void setK_bc(Double k_bc) {
        this.k_bc = k_bc;
    }

    public List<Double> getK_bbcd() {
        return k_bbcd;
    }

    public void setK_bbcd(List<Double> k_bbcd) {
        this.k_bbcd = k_bbcd;
    }

    public List<Double> getK_bcd() {
        return k_bcd;
    }

    public void setK_bcd(List<Double> k_bcd) {
        this.k_bcd = k_bcd;
    }

    public List<Integer> getLvls() {
        return lvls;
    }

    public void setLvls(List<Integer> lvls) {
        this.lvls = lvls;
    }

    public int getGd() {
        return gd;
    }

    public void setGd(int gd) {
        this.gd = gd;
    }

    public int getB_gd() {
        return b_gd;
    }

    public void setB_gd(int b_gd) {
        this.b_gd = b_gd;
    }
}
