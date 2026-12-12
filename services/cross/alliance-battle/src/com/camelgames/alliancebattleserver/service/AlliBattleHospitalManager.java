package com.camelgames.alliancebattleserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.service.RewardService;
import com.google.common.collect.Lists;

public class AlliBattleHospitalManager {

    public static int calcHealSpeedupCost(int currentMojo, int currentCount, int timeLeft, int gid, int level, int useCount, boolean useMojo, List<Reward> cost) {
        int speedTime = 0;
        if (gid == 0) {
            speedTime = timeLeft;

            int costMojo = RewardService.getInstance().getMojoByTime(null, speedTime);
            cost.add(new Reward(GlobalType.freeMojo.id(), 0, costMojo));
        } else {
            Assertion.isTrue(gid == GlobalType.itemCureSpeedUp.id() || gid == GlobalType.itemSpeedUp.id(), RPCErrorType.ErrorDataError, "");

            int itemTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getEffectValue1();
            int realCount = 0;
            for (int i = 1; i <= useCount; i++) {
                realCount = i;
                if (realCount * itemTime >= timeLeft) {
                    break;
                }
            }

            cost.addAll(getCostItem(currentMojo, currentCount, useMojo, gid, level, realCount));
            speedTime = itemTime * realCount;
        }
        return speedTime;
    }

    private static List<Reward> getCostItem(int currentMojo, int currentCount, boolean useMojo, int gid, int level, int useCount) {
        if (useCount < 0)
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        if (useMojo) {
            int itemMojo = ItemConfManager.getInstance().getItemConf(gid).getLevelConf(level).getMojo();
            if (useCount > currentMojo / itemMojo) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        } else {
            Assertion.isTrue(currentCount > 0, RPCErrorType.ErrorDataError, "Item :[%d] left num %d must greater than 0", gid, currentCount);
            Assertion.isTrue(currentCount - useCount >= 0, RPCErrorType.ErrorDataError, "Item :[%d, %d, %d]  num not enough %d", gid, level, currentCount, useCount);

            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
            Assertion.notNull(conf, "ItemLevelConf Gid : %d     Level: %d not exist", RPCErrorType.ErrorDataError, gid, level);
        }

        List<Reward> cost = Lists.newArrayList();
        if (useMojo) {
            int mojo = ItemConfManager.getInstance().getItemConf(gid).getLevelConf(level).getMojo() * useCount;
            cost.add(new Reward(GlobalType.freeMojo.id(), 0, mojo));
        } else {
            cost.add(new Reward(gid, level, useCount));
        }
        return cost;
    }

}
