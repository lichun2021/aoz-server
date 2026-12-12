package com.camelgames.doomsdayserver.service.building;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSwitch;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.UserSwitchService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class HospitalOperator extends BuildingOperator {

    protected Building doProduce(List<BuildingProduction> newProdList, boolean directComplete, boolean useMojo, Long syncEquipId) {
        building.clearProduction();
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());
        Map<Integer, Integer> woundedMap = CityService.instance.getNormalHospitalMap(user);

        for (int i = 0; i < newProdList.size(); i++) {
            BuildingProduction bp = newProdList.get(i);
            Integer totalWounded = woundedMap.get(bp.getProductionType());
            if (totalWounded == null || totalWounded < bp.getProductionCount()) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
            addProduction(bp.getProductionType(), bp.getProductionCount());

        }
        int useTime = WarriorConfManager.getInstance().calcFinishTime(building.getProduction());
        float offs = CityService.instance.getUserEffectValue(user, TechEffectType.woundedConsumption) / ConstantConfig.base_percent_value;
        List<Reward> cost = WarriorConfManager.getInstance().calcHospitalCost(building.getProduction(), (1 - GlobalConf.instance.getCureConsumPercent() / ConstantConfig.base_percent_value));
        cost = RewardUtil.multiRewards(cost, 1 - offs);
        useTime = CityService.instance.getAllUpRecruit(user, building.getGid(), building.getLevel(), useTime);

        UserSwitch swi = UserSwitchService.instance.findByUserId(user.getId());
        building.setCanRequestHelp(swi != null && swi.getAcceptHelpCount() > 0);
        CityService.instance.update(building);
        doProduceCommon(user, useTime, cost, directComplete, useMojo);

        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.CureWounded, 1);
        return building;
    }

    private void addProduction(int productionGid, int addCount) {
        if (addCount <= 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "productionCount:" + addCount);
        }
        building.addProduction(productionGid, addCount);
        return;
    }

    protected void doHarvestProduce() {
        List<BuildingProduction> pList = new ArrayList<BuildingProduction>(building.getProduction());
        building.clearProduction();
        building.setStatus(GameEnums.BuildingStatus.idle);
        CityService.instance.update(building);
        if (pList == null || pList.size() == 0) {
            return;
        }
        UserInfo uInfo = AccountService.instance.getUserInfo(building.getUserId());
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        for (BuildingProduction bp : pList) {
            map.put(bp.getProductionType(), bp.getProductionCount());
        }
        ArmyService.instance.cureWoundedSoldiers(uInfo, map);
        UserStatisticService.instance.refreshTroop(uInfo);
        CommonResponse.getMessage(building.getUserId()).setHarvestData(building.getId(), map);

        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);

        UserDailyTaskService.instance.record(uInfo, DailyTaskType.CureWounded, UserDailyTaskLog.DefaultTimes);
        
        LegendWarService.instance.addSoldiers(uInfo.getId(), map);
        ExpeditionWarService.instance.addSoldiers(uInfo.getId(), map);
    }

}
