package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.WeekCardConfType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWeekCardVipReward;
import com.camelgames.doomsdayserver.service.UserVipService;
import com.google.common.collect.Lists;

public class WeekCardVipConfManager {

    public static List<Reward> getWeekCardVipReward(long userId, WeekCardConf weekCardConf) {
        List<Reward> list = Lists.newArrayList();
        WeekCardVipConf conf = ConfigManager.getInstance().getWeekCardVipConfMap().get(UserVipService.instance.getWeekCardVipLevel(userId));
        if (conf != null) {
            if (weekCardConf.getType() == WeekCardConfType.food.id()) { // 粮食供应
                list = conf.getFood();
            } else if (weekCardConf.getType() == WeekCardConfType.wood.id()) { // 木材供应
                list = conf.getWood();
            } else if (weekCardConf.getType() == WeekCardConfType.stone.id()) { // 石料供应
                list = conf.getStone();
            } else if (weekCardConf.getType() == WeekCardConfType.iron.id()) {// 铁矿供应
                list = conf.getIron();
            } else if (weekCardConf.getType() == WeekCardConfType.speed.id()) { // 加速供应
                list = conf.getSpeed();
            } else if (weekCardConf.getType() == WeekCardConfType.crystal.id()) { // 魔晶供应
                list = conf.getMagicCrystal();
            } else if (weekCardConf.getType() == WeekCardConfType.autoKM.id()) { // 自动打怪 2020.08.11 自动打怪type改为41
                list = conf.getAutoKM();
            }
        }
        return list;
    }

    public static List<ViewWeekCardVipReward> getWeekCardVipRewardList(WeekCardConf weekCardConf) {
        List<ViewWeekCardVipReward> list = Lists.newArrayList();
        for (WeekCardVipConf conf : ConfigManager.getInstance().getWeekCardVipConfMap().values()) {
            ViewWeekCardVipReward view = new ViewWeekCardVipReward();
            view.lvl = conf.getLevel();
            view.rewards.addAll(weekCardConf.getRewards());
            if (weekCardConf.getType() == WeekCardConfType.food.id()) { // 粮食供应
                view.rewards.addAll(conf.getFood());
                view.mojo = conf.getFoodGems();
            } else if (weekCardConf.getType() == WeekCardConfType.wood.id()) { // 木材供应
                view.rewards.addAll(conf.getWood());
                view.mojo = conf.getWoodGems();
            } else if (weekCardConf.getType() == WeekCardConfType.stone.id()) { // 石料供应
                view.rewards.addAll(conf.getStone());
                view.mojo = conf.getStoneGems();
            } else if (weekCardConf.getType() == WeekCardConfType.iron.id()) {// 铁矿供应
                view.rewards.addAll(conf.getIron());
                view.mojo = conf.getIronGems();
            } else if (weekCardConf.getType() == WeekCardConfType.speed.id()) { // 加速供应
                view.rewards.addAll(conf.getSpeed());
                view.mojo = conf.getSpeedGems();
            } else if (weekCardConf.getType() == WeekCardConfType.crystal.id()) { // 魔晶供应
                view.rewards.addAll(conf.getMagicCrystal());
                view.mojo = conf.getMagicCrystalGems();
            } else if (weekCardConf.getType() == WeekCardConfType.autoKM.id()) {  // 自动打怪 2020.08.11 自动打怪type改为41
                view.rewards.addAll(conf.getAutoKM());
                view.mojo = conf.getAutoKMGems();
            }
            list.add(view);
        }
        Collections.sort(list, new Comparator<ViewWeekCardVipReward>() {
            @Override
            public int compare(ViewWeekCardVipReward o1, ViewWeekCardVipReward o2) {
                return Integer.compare(o1.lvl, o2.lvl);
            }
        });
        return list;
    }

    public static int maxLvl() {
        return GameUtility.max(ConfigManager.getInstance().getWeekCardVipConfMap().keySet());
    }

    public static int maxXp() {
        List<Integer> list = Lists.newArrayList();
        for (WeekCardVipConf conf : ConfigManager.getInstance().getWeekCardVipConfMap().values()) {
            list.add(conf.getXp());
        }
        return GameUtility.max(list);
    }

}
