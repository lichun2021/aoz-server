package com.camelgames.doomsdayserver;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.service.AlliBattleItemService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.rpc.RPCErrorType;

import java.util.List;

public class AllianceHospitalManager {

    public static int calcHealCost(UserInfo user, List<BuildingProduction> prods, boolean directComplete, List<Reward> cost) {
        int useTime = WarriorConfManager.getInstance().calcFinishTime(prods);
        useTime = CityService.instance.getAllUpRecruit(user, GlobalType.cityHospital.id(), CityService.instance.getHospitalLevel(user), useTime);
        useTime = (int) (GlobalConf.instance.getAlliBattleCureRateFloat() * useTime);
        if (directComplete) {
            cost.add(new Reward(GlobalType.freeMojo.getId(), RewardService.getInstance().getMojoByTime(user, useTime)));
            useTime = 0;
        }
        return useTime;
    }
    
    public static int calcHealCost(UserInfo user, List<BuildingProduction> prods) {
        int useTime = WarriorConfManager.getInstance().calcFinishTime(prods);
        useTime = CityService.instance.getAllUpRecruit(user, GlobalType.cityHospital.id(), CityService.instance.getHospitalLevel(user), useTime);
        useTime = (int) (GlobalConf.instance.getAlliBattleCureRateFloat() * useTime);
        return useTime;
    }

    public static int calcHealCost(UserInfo user, List<BuildingProduction> prods, boolean directComplete, List<Reward> cost, float cureRate) {
        int useTime = WarriorConfManager.getInstance().calcFinishTime(prods);
        useTime = CityService.instance.getAllUpRecruit(user, GlobalType.cityHospital.id(), CityService.instance.getHospitalLevel(user), useTime);
        useTime = (int) (cureRate * useTime);
        if (directComplete) {
            cost.add(new Reward(GlobalType.freeMojo.getId(), RewardService.getInstance().getMojoByTime(user, useTime)));
            useTime = 0;
        }
        return useTime;
    }

    public static int calcHealSpeedupCost(UserInfo user, int timeLeft, int gid, int level, int count, boolean useMojo, List<Reward> cost) {
        int speedTime = 0;
        if (gid == 0) {
            speedTime = timeLeft;

            int costMojo = RewardService.getInstance().getMojoByTime(user, speedTime);
            cost.add(new Reward(GlobalType.freeMojo.id(), 0, costMojo));
        } else {
            Assertion.isTrue(gid == GlobalType.itemCureSpeedUp.id() || gid == GlobalType.itemSpeedUp.id(), RPCErrorType.ErrorDataError, "");

            int itemTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1();
            int realCount = 0;
            for (int i = 1; i <= count; i++) {
                realCount = i;
                if (realCount * itemTime >= timeLeft) {
                    break;
                }
            }

            cost.addAll(AlliBattleItemService.instance.getCostItem(user, useMojo, gid, level, realCount));
            speedTime = itemTime * realCount;
        }
        return speedTime;
    }

}
