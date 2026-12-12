package com.camelgames.doomsdayserver.service.building;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FadeCardService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public class RedFarmOperator extends BuildingOperator {

    private void checkCondition(List<BuildingProduction> newProdList) {
        for (BuildingProduction bp : newProdList) {
            Assertion.isTrue(ConfigManager.getInstance().getMaterialConfMap().containsKey(bp.getProductionType()), RPCErrorType.ErrorDataError, "material %d not exists", bp.getProductionType());
            Assertion.isTrue(GlobalConf.instance.getRedFarmProduceTimeMap().containsKey(bp.getProductionCount()), RPCErrorType.ErrorDataError, "material level %d not exists", bp.getProductionCount());
        }
    }

    private int calcTime(UserInfo user, int materialLevel) {
        int useTime = GlobalConf.instance.getRedFarmProduceTimeMap().get(materialLevel);
        int speedRate = 0;
        if (FadeCardService.instance.hasFadeCard(user.getId())) {
            speedRate += GlobalConf.instance.getFadeCardRedFarmSpeedRate();
        }
        if (PaymentService.instance.hasMonthCard(user.getId())) {
            speedRate += GlobalConf.instance.getRedFarmProductionSpeedRate();
        }
        useTime = (int) (useTime * (1 - ((float) speedRate) / 100));
        return useTime;
    }

    /**
     * gid, lvl, gid, lvl
     */
    @Override
    protected Building doProduce(List<BuildingProduction> newProdList, boolean directComplete, boolean useMojo, Long syncEquipId) {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());

        Building soulForge = CityService.instance.getBuilding(user, GlobalType.citySoulForge.id());
        int soulForgelevel = soulForge == null ? 0 : soulForge.getLevel();
        Assertion.isTrue(soulForgelevel >= GlobalConf.instance.getRedFarmUnlockLevel(), RPCErrorType.ErrorDataError, "user %d soul forge level is %d less than %d", user.getId(), soulForgelevel,
                GlobalConf.instance.getRedFarmUnlockLevel());

        checkCondition(newProdList);

        int useTime = calcTime(user, newProdList.get(0).getProductionCount());
        for (BuildingProduction temp : newProdList) {
            building.addProduction(temp.getProductionType(), temp.getProductionCount());
        }
        CityService.instance.update(building);

        List<Reward> cost = Lists.newArrayList();
        doProduceCommon(user, useTime, cost, directComplete, useMojo);
        return building;
    }

    public void changeProduce(List<BuildingProduction> newProdList) {
        checkCondition(newProdList);

        if (building.getStatus() == BuildingStatus.producing || building.getStatus() == BuildingStatus.harvest) {
            BuildingProduction currentProduct = building.getProduction().get(0);
            BuildingProduction firstProduct = newProdList.get(0);
            Assertion.isTrue(currentProduct.getProductionType() == firstProduct.getProductionType() && currentProduct.getProductionCount() == firstProduct.getProductionCount(),
                    RPCErrorType.ErrorDataError, "");
            building.clearProduction();
            for (BuildingProduction bp : newProdList) {
                building.addProduction(bp.getProductionType(), bp.getProductionCount());
            }
            CityService.instance.update(building);
        }
    }

    @Override
    public void continueProducing() {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());

        List<Integer> prods = building.getProductionData();
        List<BuildingProduction> produceList = new ArrayList<BuildingProduction>();
        for (int x = 0; x < prods.size(); x = x + 2) {
            produceList.add(new BuildingProduction(prods.get(x), prods.get(x + 1)));
        }

        BuildingProduction currentProduct = produceList.remove(0);
        building.clearProduction();

        if (produceList.size() == 0) {
            building.setStatus(GameEnums.BuildingStatus.idle);
            CityService.instance.update(building);
        } else {// 继续生产
            for (BuildingProduction bp : produceList) {
                building.addProduction(bp.getProductionType(), bp.getProductionCount());
            }
            int useTime = calcTime(user, produceList.get(0).getProductionCount());

            List<Reward> cost = Lists.newArrayList();
            doProduceCommon(user, useTime, cost, false, false);
        }

        building.addUnHarvest(currentProduct.getProductionType(), currentProduct.getProductionCount());

        CityService.instance.update(building);
    }

    @Override
    protected void doHarvestProduce() {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());

        List<BuildingProduction> unharvest = building.getUnHarvestList();
        for (BuildingProduction currentProduct : unharvest) {
            RewardService.getInstance().giveReward(user, currentProduct.getProductionType(), 1, currentProduct.getProductionCount());
        }

        CommonResponse.getMessage(building.getUserId()).setHarvestData(building.getId(), building.getUnharvestData());
        building.clearUnharvest();
        CityService.instance.update(building);
        
    }
}
