package com.camelgames.doomsdayserver.configs.blackfriday;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.google.common.collect.Lists;

/**
 * @ClassName CumuLoginRwdConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.blackfriday
 * @Description: 付费日登录奖励数据
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/10/17
 * @Version V1.1.0
 */
public class CumuLoginRwdConf {

    private int day;
    private List<Reward> rewards = Lists.newArrayList();


    public int getDay() {
        return day;
    }

    public void setDay(int day) {
        this.day = day;
    }

    public List<Reward> getRewards() {
        return rewards;
    }

    public void setRewards(List<Reward> rewards) {
        this.rewards = rewards;
    }
}
