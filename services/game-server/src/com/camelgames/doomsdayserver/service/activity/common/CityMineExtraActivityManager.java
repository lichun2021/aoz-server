package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.CityMineExtraActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;

public class CityMineExtraActivityManager extends CommonActivityManager {
    public static CityMineExtraActivityManager instance;

    public CityMineExtraActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.cityMineExtra;
    }


    public List<Reward> getReward(UserInfo user, Building building) {
        List<Reward> rewards = new ArrayList<Reward>();
        try {
            int cityLeve = CityService.instance.getCityLevel(building.getUserId());
            GlobalType buildingType = GlobalType.get(building.getGid());
            GlobalType productionType = GlobalType.getResourceTypeByBuildingType(buildingType);
            String prefix = productionType.name();
            TechEffectType amountAddType = TechEffectType.valueOf(prefix + "Production");
            TechEffectType stockType = TechEffectType.valueOf(prefix + "Stock");
            int stock = BuildingConfManager.getInstance().getBuildingEffect(building, stockType);
            int time = Math.max(0, Time.nowInt() - building.getFinishTime());

            int amountAddValue = BuildingConfManager.getInstance().getBuildingEffect(building, amountAddType);
            int stockTime = (int) (stock / (amountAddValue) * ConstantConfig.seconds_per_hour);

            time = Math.min(time, stockTime);

            for (CommonActivityConf commConf : activityList) {
                CityMineExtraActivityConf conf = (CityMineExtraActivityConf) commConf;
                if (conf.isValidResource(productionType.getId()) && (conf.timeIsInActivity(building.getFinishTime()) || conf.timeIsInActivity(Time.nowInt()))) {
                    rewards.addAll(conf.getRewards(cityLeve, building.getGid(), time));
                }
            }
        } catch (Exception e) {
            LoggerService.error("CityMineExtraActivityManager。getReward error. uid:" + user.getId() + " buildid=" + building.getId(), e);
        }
        rewards = RewardUtil.combine(rewards);
        return rewards;
    }
}
