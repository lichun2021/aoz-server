package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class NewLotteryActivityPoolConf extends MessageBase {
    private int gid;
    private int place;
    private int quality;
    private String icon;
    private Reward reward;
    private int weight;
    private int weight1;
    private String res;
    
    public NewLotteryActivityPoolConf() {}
    
    public NewLotteryActivityPoolConf(Row row) {
        gid = row.getCellByName("gid").getInt();
        place = row.getCellByName("place").getInt();
        quality = row.getCellByName("placeQuality").getInt(0);
        icon = row.getCellByName("placeIcon").getString("");
        weight = row.getCellByName("weight").getInt();
        weight1 = row.getCellByName("weight1").getInt();
        if (gid != NewLotteryActivityConf.BigRewardGid) {
            String[] arr = row.getCellByName("rewards").getString().split(",");
            reward = new Reward(Integer.parseInt(arr[0]), ConfUtil.getDataLevel(Integer.parseInt(arr[1])), Integer.parseInt(arr[2]));
        }
        res = row.getCellByName("res").getString("");
    }
    
    @MessageField(name = "gid", comments = "位置的gid")
    public int getGid() {
        return gid;
    }
    
    @MessageField(name = "pl", comments = "转盘上的位置")
    public int getPlace() {
        return place;
    }

    @MessageField(name = "qua", comments = "位置的品质")
    public int getPlaceQuality() {
        return quality;
    }
    
    @MessageField(name = "icon", comments = "位置图标")
    public String getPlaceIcon() {
        return icon;
    }

    @MessageField(name = "rwd", comments = "奖品")
    public Reward getReward() {
        return reward;
    }

    @MessageField(name = "w", comments = "奖品的权重")
    public int getWeight() {
        return weight;
    }

    @MessageField(name = "res", comments = "奖品的图标资源")
    public String getRes() {
        return res;
    }

    public int getWeight1() {
        return weight1;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setPlace(int place) {
        this.place = place;
    }

    public int getQuality() {
        return quality;
    }

    public void setQuality(int quality) {
        this.quality = quality;
    }

    public String getIcon() {
        return icon;
    }

    public void setIcon(String icon) {
        this.icon = icon;
    }

    public void setReward(Reward reward) {
        this.reward = reward;
    }

    public void setWeight(int weight) {
        this.weight = weight;
    }

    public void setWeight1(int weight1) {
        this.weight1 = weight1;
    }

    public void setRes(String res) {
        this.res = res;
    }
}
