package com.camelgames.doomsdayserver.service.items.processor;

import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public final class SoliderCardProcessor extends UsableItemProcessor {

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
        int oldPower = ups.getPower();
        ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);

        //        List<Building> barracks = CityService.instance.getBuildings(user, GlobalType.cityBarracks.id());
        //        List<Integer> barrackLvls = Lists.newArrayList();
        //        for (Building b : barracks) {
        //            barrackLvls.add(b.getLevel());
        //        }
        //        int barracksLvl = Math.max(0, GameUtility.max(barrackLvls));
        int cityLevel = CityService.instance.getCityLevel(userId);
        Assertion.isTrue(cityLevel + 1 >= conf.getEffectValue1(), RPCErrorType.ErrorDataError, "user %d max barrack level %d is less than %d", user.getId(),
                cityLevel + 1, conf.getEffectValue1());

        RandomElementFactory<Reward> randoms = new RandomElementFactory<Reward>();
        List<Integer> li = GameUtility.convertStringToList(conf.getEffectValue2().replace(";", ","), Integer.class);
        for (int index = 0; index < li.size(); index += 3) {
            Reward reward = new Reward(li.get(index), li.get(index + 1));
            randoms.add(reward, li.get(index + 2));
        }

        List<Reward> rewardSoliders = Lists.newArrayList();
        for (int i = 0; i < count; i++) {
            RewardUtil.combine(rewardSoliders, randoms.get());
        }

        // 数据更新
        Map<Integer, Integer> solider = Maps.newHashMap();
        for (Reward vew : rewardSoliders) {
            int newCount = solider.containsKey(vew.getId()) ? solider.get(vew.getId()) + vew.getCount() : vew.getCount();
            solider.put(vew.getId(), newCount);
        }
        ArmyService.instance.checkRecruitSoldier(user, solider);
        ArmyService.instance.addSoldiers(user, solider, "useSoldierCard");

        // 任务,活动统计
//        UserTaskService.instance.recordAccumulatedSolider(user.getId(), solider);
//        RandomTaskService.instance.recordRecruitSolider(user.getId(), solider);
        //CycleGroupRankActManager.instance.recordProduceSolider(user, solider);
        UserAchieveService.instance.recordAch(user.getId(), AchieveCate.RecruitSoldier, null, null, solider);

        UserStatisticService.instance.refreshTroop(user);
        
        int newPower = ups.getPower();
        RandomTaskService.instance.recordPowerChange(user.getId(), newPower - oldPower);
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(user, UserPromoteActiveTaskType.power, WarriorConfManager.getInstance().getWarriorPower(solider));
//        UserRealmTaskService.instance.recordSoldierWithCountMap(user.getId(), RealmTaskType.RecruitSoldier, solider);
        UserRealmExciteService.instance.recordRecruit(user.getId(), solider);
        
        LegendWarService.instance.addSoldiers(user.getId(), solider);
        ExpeditionWarService.instance.addSoldiers(user.getId(), solider);
        // 客户端显示数据, 合并
        return rewardSoliders;
    }

    @Override
    public GlobalType type() {
        return GlobalType.itemSoliderCard;
    }

}
