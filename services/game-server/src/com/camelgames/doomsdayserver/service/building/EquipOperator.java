package com.camelgames.doomsdayserver.service.building;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.BuildingProduction;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.DiamondConf;
import com.camelgames.doomsdayserver.configs.EquipConfManager;
import com.camelgames.doomsdayserver.configs.EquipSynthesisConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishBuildingEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EquipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MaterialService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class EquipOperator extends BuildingOperator {

    @Override
    protected Building doProduce(List<BuildingProduction> newProdList, boolean directComplete, boolean useMojo, Long syncEquipId) {
        building.clearProduction();
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());

        List<Integer> oldList = Lists.newArrayList();
        for (BuildingProduction bp : newProdList) {
            oldList.add(bp.getProductionType());
            oldList.add(bp.getProductionCount());
        }

        BuildingProduction first = newProdList.remove(0);
        EquipSynthesisConf conf = ConfigManager.getInstance().getEquipSynthesisConfMap().get(first.getProductionType()); // 需要合成的装备
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "config error");
        int firstConfLevel = ConfigManager.getInstance().getEquipConfMap().get(conf.getGid()).getMinLevel();

        for (Reward condition : conf.getPreBuildingData()) {
            int maxLvl = CityService.instance.getMaxLevelBuilding(user, condition.getId()).getLevel();
            Assertion.isTrue(maxLvl >= condition.getLevel(), RPCErrorType.ErrorDataError,
                    "pre buidling lvl error conditionGid: %d conditionLv : %d maxLvl : %d" ,condition.getId(),condition.getLevel(),maxLvl);
        }

        List<BuildingProduction> origion = Lists.newArrayList();
        for (BuildingProduction t : newProdList) {
            origion.add(new BuildingProduction(t.getProductionType(), t.getProductionCount()));
        }
        building.setUnHarvestList(origion);

        int equipRank = -1; // -1表示客户端合成材料时没有使用装备,比如合成1级材料,不需要装备
        BuildingProduction second = newProdList.remove(0);
        String oldEquipLog = "";
        if (second.getProductionType() != 0) {
            equipRank = second.getProductionCount();
            EquipService.instance.hasEnough(this.building.getUserId(), second.getProductionType(), second.getProductionCount(), 1);
            EquipInfo useEquip = EquipService.instance.findById(this.building.getUserId(), syncEquipId);
            Assertion.notNull(useEquip, RPCErrorType.ErrorDataError, "user %d synth equip error", user.getId());
            Assertion.isTrue(useEquip.getGid() == second.getProductionType() && useEquip.getLevel() == second.getProductionCount(), RPCErrorType.ErrorDataError, "user %d synth equip error", user
                    .getId());
            // 判断等级
            int secondConfLevel = ConfigManager.getInstance().getEquipConfMap().get(useEquip.getGid()).getMinLevel();
            int over = EquipConfManager.getInstance().getMinLevelList().indexOf(firstConfLevel) - EquipConfManager.getInstance().getMinLevelList().indexOf(secondConfLevel);
            Assertion.isTrue(over == 0 || over == 1, RPCErrorType.ErrorDataError, "");
            
            if(useEquip.getDiamond0() > 0){
                DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(useEquip.getDiamond0());
                RewardService.getInstance().giveReward(user, useEquip.getDiamond0(), 1, diamondConf.getLevel());
            }
            if(useEquip.getDiamond1() > 0){
                DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(useEquip.getDiamond1());
                RewardService.getInstance().giveReward(user, useEquip.getDiamond1(), 1, diamondConf.getLevel());
            }
            if(useEquip.getDiamond2() > 0){
                DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(useEquip.getDiamond2());
                RewardService.getInstance().giveReward(user, useEquip.getDiamond2(), 1, diamondConf.getLevel());
            }

//            RewardService.getInstance().pay(user, second.getProductionType(), 1, second.getProductionCount());
            EquipService.instance.delete(useEquip);
            oldEquipLog = useEquip.getGid() + "," + useEquip.getLevel();
        }

        List<Reward> cost = Lists.newArrayList();
        for (BuildingProduction bp : newProdList) {
            RewardUtil.combine(cost, new Reward(bp.getProductionType(), bp.getProductionCount(), conf.getMaterialCount(bp.getProductionType())));
        }
        for (Reward temp : cost) {
            MaterialService.instance.hasEnough(user.getId(), temp.getId(), temp.getLevel(), temp.getCount());
        }

        int useTime = conf.getTime();
        // 设置合成完成时间
        float timeOff = CityService.instance.getUserEffectValue(user, TechEffectType.forgingTime) / ConstantConfig.base_percent_value;
        int realNeedTime = (int) (useTime * (1 - timeOff));
        building.setFinishTime(Time.nowInt() + realNeedTime);
        building.setStatus(BuildingStatus.producing);
        building.setCanRequestHelp(true);

        // 扣除材料, 计算产出
        List<Integer> materialRankList = Lists.newArrayList();
        for (BuildingProduction bp : newProdList) {
            materialRankList.add(bp.getProductionCount());
        }
        int rank = synthEquipRule(equipRank, materialRankList);
        building.addProduction(conf.getGid(), rank);
        String newEquipLog = conf.getGid() + "," + rank;
        // 通知客户端删除材料
        RewardService.getInstance().pay(user, cost);
        Assertion.isTrue(user.getHighEnergeOre() >= conf.getResourceCost(), "HighEnergeOre not enougt current: %d need : %d", user.getHighEnergeOre(),conf.getResourceCost());
        RewardService.getInstance().pay(user, GlobalType.highEnergeOre.id(), conf.getResourceCost(), 0);

        CityService.instance.update(building);

        addProduceEquipLog(building, oldList);
        addEquipLog(user.getId(), oldEquipLog, newEquipLog, cost);
        List<Reward> costs = Lists.newArrayList();
        if (directComplete) {
            building.setStatus(BuildingStatus.harvest);
            building.setFinishTime(Time.nowInt());
            costs.add(new Reward(GlobalType.mojo.getId(), RewardService.getInstance().getMojoByTime(user, realNeedTime)));
            LoggerService.debug("cost {}", new Object[] { JsonUtils.toString(costs) });
            RewardService.getInstance().payBuyNotEnoughResource(user, costs);
            CityService.instance.finishBuildingProduce(building.getUserId(), building.getId());
        } else {
            FinishBuildingEvent event = new FinishBuildingEvent(user.getId(), building.getId(), building.getFinishTime(), building.getStatus());
            ScheduleEventManager.instance.submit(event);
        }
        
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.ProduceEquip, 0);
        return building;
    }

    /**
     * 领取奖励
     */
    @Override
    protected void doHarvestProduce() {
        UserInfo user = AccountService.instance.getUserInfo(building.getUserId());

        Assertion.isTrue(building.getProduction().size() > 0, RPCErrorType.ErrorDataError, "user %d building %d equip is been taken", user.getId(), building.getId());
        BuildingProduction bp = building.getProduction().get(0);
        int gid = bp.getProductionType();
        int rank = bp.getProductionCount();

        RewardService.getInstance().giveReward(user, gid, 1, rank);

        building.setStatus(BuildingStatus.idle);
        building.clearProduction();
        building.clearUnharvest();
        CityService.instance.update(building);

        // 通知客户端合成的装备消息
        CommonResponse.getMessage(building.getUserId()).setHarvestData(building.getId(), Lists.newArrayList(gid, rank));

        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);
        BattlePassService.instance.asynRecord(user, BattlePassTaskType.ProduceEquip, 1);
//        UserDailyTaskService.instance.record(user, DailyTaskType.SynthEquip, UserDailyTaskLog.DefaultTimes);
    }

    @Override
    public void cancelProduce() {
        throw RPCExceptions.unknow();
    }

    /**
     * 装备合成规则
     */
    private int synthEquipRule(int equipRank, Collection<Integer> materialRanks) {
        int minRank = GameUtility.min(materialRanks);
        int maxRank = GameUtility.max(materialRanks);
        if (equipRank != -1) {
            minRank = Math.min(minRank, equipRank);
            maxRank = Math.max(maxRank, equipRank);
        }

        Map<Integer, Integer> weightMap = Maps.newHashMap();
        for (int rank = minRank; rank <= maxRank; rank++) {
            int weight = 100 / materialRanks.size() * getCountInList(materialRanks, rank) + GlobalConf.instance.getEquipRankWeight().get(rank);
            weightMap.put(rank, weight);
        }

        if (equipRank != -1) {
            int weight = weightMap.containsKey(equipRank) ? weightMap.get(equipRank) + 60 : 60;
            weightMap.put(equipRank, weight);
        }

        RandomElementFactory<Integer> randoms = new RandomElementFactory<Integer>();
        for (Entry<Integer, Integer> ent : weightMap.entrySet()) {
            randoms.add(ent.getKey(), ent.getValue());
        }
        return randoms.get();
    }

    private int getCountInList(Collection<Integer> list, int rank) {
        int count = 0;
        for (int l : list) {
            if (l == rank)
                count++;
        }
        return count;
    }

    public void addProduceEquipLog(Building building, List<Integer> materials) {
        try {
            RewardLog log = new RewardLog(building.getGid(), building.getLevel(), 0, String.valueOf(building.getId()), String.valueOf(building.getTimeLeft()), GameUtility.convertListToString(
                    materials), GameUtility.convertListToString(building.getProductionData()));
            log.setLogName("produce_equip");
            RequestContext.addRewardLog(building.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add produce_equip log error");
        }
    }

    public void addEquipLog(long userId, String oldEquip, String newEquip, List<Reward> rewards) {
        try {
            RewardLog log = new RewardLog(0, 0, oldEquip, newEquip, RewardUtil.to(rewards));
            log.setLogName("change_equip");
            RequestContext.addRewardLog(building.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add change__equip log error");
        }
    }

}
