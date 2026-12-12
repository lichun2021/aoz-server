package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

public class LegendWarConstantConf extends MessageBase {

    private List<Reward> lsKillReward = Lists.newArrayList();
    private List<Reward> gsKillReward = Lists.newArrayList();

    private int t1 = 30;
    private int t2 = 50;
    private int t3 = 60;
    private int t4 = 80;
    private List<Integer> marchCoupon = Lists.newArrayList();
    private Reward marchMojo = null;
    private List<Float> fightTime = Lists.newArrayList();
    private int maxMarchTime = 180;
    private List<Integer> protectPrice = Lists.newArrayList();

    public void init(Map<String, Row> rowMap) {
        lsKillReward = ConfUtil.parseRewardStr(rowMap.get("lsKillReward").getCellByName("value").getString());
        gsKillReward = ConfUtil.parseRewardStr(rowMap.get("gsKillReward").getCellByName("value").getString());
        t1 = rowMap.get("t1").getCellByName("value").getInt(30);
        t2 = rowMap.get("t2").getCellByName("value").getInt(50);
        t3 = rowMap.get("t3").getCellByName("value").getInt(60);
        t4 = rowMap.get("t4").getCellByName("value").getInt(80);
        marchCoupon = GameUtility.convertStringToList(rowMap.get("marchCoupon").getCellByName("value").getString(), Integer.class);
        List<Integer> list = GameUtility.convertStringToList(rowMap.get("marchCoupon").getCellByName("value").getString(), Integer.class);
        marchMojo = new Reward(GlobalType.freeMojo.id(), 0, list.get(2));
        fightTime = GameUtility.convertStringToList(rowMap.get("fightTime").getCellByName("value").getString(), Float.class);
        maxMarchTime = rowMap.get("maxMarchTime").getCellByName("value").getInt(180);
        protectPrice = GameUtility.convertStringToList(rowMap.get("protectPrice").getCellByName("value").getString(), Integer.class);
    }

    public List<Reward> getLsKillReward() {
        return lsKillReward;
    }

    public List<Reward> getGsKillReward() {
        return gsKillReward;
    }

    public List<Reward> getClientKillReward() {
        List<Reward> list = Lists.newArrayList();
        for (Reward r : this.lsKillReward) {
            list.add(r.clone());
        }
        for (Reward r : this.gsKillReward) {
            list.add(r.clone());
        }
        return list;
    }

    public int getT1() {
        return t1 * 60;
    }

    public int getT2() {
        return t2 * 60;
    }

    public int getT3() {
        return t3 * 60;
    }

    public int getT4() {
        return t4 * 60;
    }

    public List<Reward> getFightBossCoupon(int fightBossCnt) {
        int cnt = 0;
        if (this.marchCoupon.size() > fightBossCnt) {
            cnt = this.marchCoupon.get(fightBossCnt);
        } else {
            cnt = this.marchCoupon.get(this.marchCoupon.size() - 1);
        }
        return Lists.newArrayList(new Reward(GlobalType.lwCoupons.id(), 0, cnt));
    }

    public List<Reward> getFightBossMojo(boolean showClientIcon) {
        if (showClientIcon) {
            return Lists.newArrayList(new Reward(GlobalType.mojo.id(), 0, this.marchMojo.getCount()));
        } else {
            return Lists.newArrayList(new Reward(GlobalType.freeMojo.id(), 0, this.marchMojo.getCount()));
        }
    }

    public List<Float> getFightTime() {
        return fightTime;
    }

    public int getMaxMarchTime() {
        return maxMarchTime;
    }

    public int getProtectPrice(int count) {
        return protectPrice.get(Math.min(count, protectPrice.size() - 1));
    }

    @MessageField(name = "p")
    public List<Integer> getProtectPrice() {
        return protectPrice;
    }

}
