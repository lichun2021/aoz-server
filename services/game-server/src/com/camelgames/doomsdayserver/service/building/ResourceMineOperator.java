package com.camelgames.doomsdayserver.service.building;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.CommonResponseMessage;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ResourceMineOperator extends BuildingOperator {
    @Override
    protected void doHarvestProduce() {
        if (!building.isIdle()) {
            return;
        }
        int nowInt = Time.nowInt();
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        int count = CityService.instance.getResourceOfResourceBuilding(user, building);
        //        List<Reward> activityRewards = CityMineExtraActivityManager.instance.getReward(user, building);
        GlobalType buildingType = GlobalType.get(building.getGid());
        if (buildingType == GlobalType.cityMagicCrystalOre && CityService.instance.getCityLevel(building.getUserId()) < activeMagicCrystalOreCityLevel) {
            return;
        }

        int productType = GlobalType.getResourceTypeByBuildingType(buildingType).id();
        RewardService.getInstance().giveReward(user, productType, count);
        //      RewardService.getInstance().giveRewards(user, activityRewards);
        //        ActivityManager.addActivityRewardLog(user.getId(), CommonActivityManager.common_city_mine_extra_reward_name, activityRewards, String.valueOf(productType), String.valueOf(count));
        building.setFinishTime(nowInt);
        building.setStatus(GameEnums.BuildingStatus.idle);
        CityService.instance.update(building);
        CommonResponseMessage commonResponse = CommonResponse.getMessage(building.getUserId());
        switch (buildingType) {
        case cityOilMine:
        case cityIronMine:
        case cityRareEarthMine:
        case cityFoodMine:
            commonResponse.addHarvestResourceData(building.getId(), productType, count);
            break;
        default:
            commonResponse.setHarvestData(building.getId(), Lists.newArrayList(productType, count));
        }
    }
}
