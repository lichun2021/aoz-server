package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildQueueType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public class BuildQueueService {

    public static BuildQueueService instance = new BuildQueueService();

    private BuildQueueService() {

    }

    /**
     * 判断条件:总队列数一定大于当前使用的队列数量
     */
    public void checkBuildingBuildQueueNum(UserInfo user) {
        int total = BuildQueueService.instance.getTotalBuildQueueNum(user);

        List<Building> list = CityService.instance.getBuildings(user);
        int used = 0;
        for (Building b : list) {
            if (b.getBuildQueue() != BuildQueueType.None)
                used++;
        }

        Assertion.isTrue(used < total, RPCErrorType.ErrorDataError, "user [%d] , max build queue num [%d], used build queue num [%d]", user.getId(), total, used);
    }

    private int getTotalBuildQueueNum(UserInfo user) {
        int num = 1;
        CityBuff buff = CityBuffService.instance.findBuff(user.getId(), GlobalType.itemBuildQueue);
        if (buff != null && buff.isTakeEffect()) {
            num += 1;
        }
        return num;
    }

    public BuildQueueType getIdleBuildQueue(UserInfo user) {
        List<BuildQueueType> queues = Lists.newArrayList(BuildQueueType.values());

        List<Building> list = CityService.instance.getBuildings(user);
        for (Building b : list)
            queues.remove(b.getBuildQueue());

        if (queues.contains(BuildQueueType.NormalQueue))
            return BuildQueueType.NormalQueue;
        if (queues.contains(BuildQueueType.GoldQueue))
            return BuildQueueType.GoldQueue;
        return BuildQueueType.None;
    }

    /**
     * 
     */
    public void setBuildingQueue(UserInfo uInfo, Building building) {
        // 设置建筑队列
        BuildQueueType buildQueue = BuildQueueService.instance.getIdleBuildQueue(uInfo);
        Assertion.isTrue(buildQueue != BuildQueueType.None, "build queue num not enough");
        if (buildQueue == BuildQueueType.GoldQueue) {
            // 检查buff剩余时间是否足够
            CityBuff buff = CityBuffService.instance.findBuff(uInfo.getId(), GlobalType.itemBuildQueue);
            Assertion.isTrue(buff.isPermanentSkin() || buff.getExpireTimeInt() >= building.getFinishTime(), RPCErrorType.ErrorDataError,
                    "gold build queue time not enough, please expend time");
        }
        building.setBuildQueue(buildQueue);
    }

}
