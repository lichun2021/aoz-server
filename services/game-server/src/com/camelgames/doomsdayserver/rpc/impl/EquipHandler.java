package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.items.DiamondInfo;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.items.MaterialInfo;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DiamondConf;
import com.camelgames.doomsdayserver.configs.EquipConfManager;
import com.camelgames.doomsdayserver.configs.EquipSynthesisConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCComposeDiamond;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDecomposeDiamond;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDecomposeEquip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDecomposePaper;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCResetUserTech;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnWearDiamond;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUnwearEquip;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeDiamond;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeMaterial;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWearDiamond;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCWearEquip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMaterial;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.BattlePassService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EquipService;
import com.camelgames.doomsdayserver.service.ExpeditionWarPrepareService;
import com.camelgames.doomsdayserver.service.MaterialService;
import com.camelgames.doomsdayserver.service.MonopolyService;
import com.camelgames.doomsdayserver.service.RandomTaskService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.UserRealmTaskService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.HashMap;
import java.util.List;

@RPCAnnotation
public class EquipHandler {

    @RPCMethodAnnotation
    public void wearEquip(RequestContext context, RPCWearEquip.Request request) {
        UserInfo user = context.getUser();
        if (request.clearEquip != null && request.clearEquip) {
            List<EquipInfo> equips = EquipService.instance.findEquipList(user.getId());
            for (EquipInfo equip : equips) {
                equip.setWear(false);
                EquipService.instance.update(equip);
            }
        }
        if (request.id != null) {
            for (long equipId : request.id) {
                EquipService.instance.wear(user, equipId);
            }
        }
        EquipService.instance.updateWearEquipIds(user.getId());
        UserStatisticService.instance.refreshEquip(user);
        CityService.instance.refreshUserEffects(user);
    }

    @RPCMethodAnnotation
    public void unwearEquip(RequestContext context, RPCUnwearEquip.Request request) {
        UserInfo user = context.getUser();
        EquipService.instance.unwear(user, request.id);
        EquipService.instance.updateWearEquipIds(user.getId());
        UserStatisticService.instance.refreshEquip(user);
        CityService.instance.refreshUserEffects(user);
    }

    @RPCMethodAnnotation
    public void resetUserTech(RequestContext context, RPCResetUserTech.Request request) {
        ItemService.instance.useItem(context.getUser(), request.useMojo, GlobalType.itemResetUserTech.id(), 0);
    }

    @RPCMethodAnnotation
    public RPCDecomposeEquip.Response decomposeEquip(RequestContext context, RPCDecomposeEquip.Request request) {
        UserInfo user = context.getUser();
        List<Long> wears = EquipService.instance.getWearEquipIds(user.getId());

        // 判断数量是否足够分解
        EquipInfo decomposeEquip = EquipService.instance.findById(user.getId(), request.id);
        Assertion.notNull(decomposeEquip, RPCErrorType.ErrorDataError, "user %d equip id %d not exists", user.getId(), request.id);
//        Assertion.isTrue(decomposeEquip.getDiamond0() == 0 && decomposeEquip.getDiamond1() == 0 && decomposeEquip.getDiamond2() == 0, RPCErrorType.ErrorDataError, "user %d equip have diamond", user
//                .getId());
        
        if(decomposeEquip.getDiamond0() > 0){
            DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(decomposeEquip.getDiamond0());
            RewardService.getInstance().giveReward(user, decomposeEquip.getDiamond0(), 1, diamondConf.getLevel());
        }
        if(decomposeEquip.getDiamond1() > 0){
            DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(decomposeEquip.getDiamond1());
            RewardService.getInstance().giveReward(user, decomposeEquip.getDiamond1(), 1, diamondConf.getLevel());
        }
        if(decomposeEquip.getDiamond2() > 0){
            DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(decomposeEquip.getDiamond2());
            RewardService.getInstance().giveReward(user, decomposeEquip.getDiamond2(), 1, diamondConf.getLevel());
        }

        if (wears.contains(request.id))
            Assertion.isTrue(decomposeEquip.getCount() - 1 >= request.count, RPCErrorType.ErrorDataError, "equip count not enough");
        else
            Assertion.isTrue(decomposeEquip.getCount() >= request.count, RPCErrorType.ErrorDataError, "equip count not enough");

        // 分解后的材料品质
        int decomposeRank = Math.max(GlobalConf.instance.getMinUserEquipRank(), decomposeEquip.getLevel() - 1);
        // 添加分解后生成的材料
        EquipSynthesisConf conf = ConfigManager.getInstance().getEquipSynthesisConfMap().get(decomposeEquip.getGid());
        // 2、作为材料装备的返还，折合成材料，不同等级的装备返还不同数量的材料。
        List<Reward> rewards = Lists.newArrayList();
        int num = conf.getMaterials().size();
        num = num/2;
        for (int temp = 0; temp < num; temp++) {
            int tempGid = EquipConfManager.getInstance().getRandomMaterialGid();
            if (decomposeEquip.getLevel() == GlobalConf.instance.getMinUserEquipRank()) {
                rewards.add(new Reward(tempGid, decomposeRank, 1));
            } else {
                rewards.add(new Reward(tempGid, decomposeRank, 3));
            }
        }

        rewards.add(new Reward(GlobalType.highEnergeOre.id(), 0, conf.getResourceReturn()));
        rewards = RewardUtil.combine(rewards);
        RewardService.getInstance().giveRewards(user, rewards);
        
        EquipService.instance.unwear(user, request.id);
        EquipService.instance.delete(decomposeEquip);
        
        EquipService.instance.addDecomposeEquipLog(decomposeEquip);

        RPCDecomposeEquip.Response response = new RPCDecomposeEquip.Response();
        for (Reward r : rewards) {
            ViewMaterial vm = new ViewMaterial();
            vm.gid = r.getId();
            vm.rank = r.getLevel();
            vm.count = r.getCount();

            response.materials.add(vm);
        }
        return response;
    }

    @RPCMethodAnnotation
    public void upgradeMaterial(RequestContext context, RPCUpgradeMaterial.Request request) {
        final int EquipSyntheticUnit = 5;
        // 计算最多合成多少高级材料
        Assertion.isTrue(request.count >= EquipSyntheticUnit, "material min number is %d", EquipSyntheticUnit);
        int num = request.count / EquipSyntheticUnit * EquipSyntheticUnit;

        UserInfo user = context.getUser();

        MaterialInfo material = MaterialService.instance.findById(user.getId(), request.id);
        Assertion.notNull(material, RPCErrorType.ErrorDataError, "user %d material %d  not exists", user.getId(), request.id);
        // 判断是否达到最大品质
        int oldRank = material.getLevel();
        int newRank = oldRank + 1;

        MaterialService.instance.hasEnough(user.getId(), material.getGid(), oldRank, num);
        Assertion.isTrue(oldRank >= GlobalConf.instance.getMinUserEquipRank(), "equip min rank is %d", GlobalConf.instance.getMinUserEquipRank());
        Assertion.isTrue(newRank <= GlobalConf.instance.getMaxUserEquipRank(), "equip max rank is %d", GlobalConf.instance.getMaxUserEquipRank());

        RewardService.getInstance().pay(user, material.getGid(), num, oldRank);
        RewardService.getInstance().giveReward(user, material.getGid(), num / EquipSyntheticUnit, newRank);

//        UserDailyTaskService.instance.record(user, DailyTaskType.SynthMaterial, UserDailyTaskLog.DefaultTimes);
        RandomTaskService.instance.recordSynthesisMaterial(user.getId(), newRank, num / EquipSyntheticUnit);
        UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityLevelCountScore(user, UserPromoteActiveTaskType.syntheticMaterial, newRank, num / EquipSyntheticUnit);
        UserRealmExciteService.instance.recordSynthMaterial(user.getId(), newRank + 1, num / EquipSyntheticUnit);
        UserDailyTaskService.instance.record(user, DailyTaskType.MaterialCompound, 1);
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.MaterialCompound, 0);
        AllianceBountyActivityManager.instance.recordBounty(user.getId(), GameEnums.allianceBountyTaskType.meldMaterials.id(), num / EquipSyntheticUnit);
        EmergencyTrainingActivityService.instance.recordTask(user.getId(), GameEnums.EmergencyTrainingTaskType.meldMaterials, num / EquipSyntheticUnit);
        UserRealmTaskService.instance.recordLog(user.getId(), RealmTaskType.UpgradeMaterials, num / EquipSyntheticUnit);
        ConnectLineActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.MELD_MATERIALS.id(), num / EquipSyntheticUnit);
        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.MELD_MATERIALS.id(), num / EquipSyntheticUnit);
//        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.SynthMaterial, newRank + 1, num / EquipSyntheticUnit);
        BuildActivityService.instance.recordTask(user.getId(), TaskTypeEnum.MELD_MATERIALS, num / EquipSyntheticUnit);
        MonopolyService.instance.recordTask(user.getId(), TaskTypeEnum.MELD_MATERIALS, num / EquipSyntheticUnit);
        ExpeditionWarPrepareService.instance.recordPrepareTask(user.getId(), TaskTypeEnum.MELD_MATERIALS, num / EquipSyntheticUnit);
    }
    
    
    @RPCMethodAnnotation
    public void wearDiamond(RequestContext context, RPCWearDiamond.Request request) {
        UserInfo user = context.getUser();
        EquipService.instance.wearDiamond(user, request.equipId, request.diamondId, request.pos);
        UserStatisticService.instance.refreshEquip(user);
        CityService.instance.refreshUserEffects(user);
        
        CityService.instance.syncEnterWildMap(user.getId());
    }
    
    @RPCMethodAnnotation
    public void unwearDiamond(RequestContext context, RPCUnWearDiamond.Request request){
        UserInfo user = context.getUser();
        EquipService.instance.unwearDiamond(user, request.equipId, request.pos);
        UserStatisticService.instance.refreshEquip(user);
        CityService.instance.refreshUserEffects(user);
        
        CityService.instance.syncEnterWildMap(user.getId());
    }
    
    @RPCMethodAnnotation
    public void upgradeDiamond(RequestContext context, RPCUpgradeDiamond.Request request){
        UserInfo user = context.getUser();
        if(request.equipId != 0 ){//升级已经镶嵌到装备上的宝石
            EquipInfo equip = EquipService.instance.findById(user.getId(), request.equipId);
            Assertion.notNull(equip, RPCErrorType.ErrorDataError, "user %d has no equip %d", user.getId(), request.equipId);
            Assertion.isTrue(equip.getUserId() == user.getId(), RPCErrorType.ErrorDataError, "user %d cann't upgrade equip %d that belongs to user %d", user.getId(), equip.getId(), equip.getUserId());
            int wearedDiamond = EquipService.instance.getWearedDiamondByPos(equip, request.pos);
            
            DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(wearedDiamond);
            Assertion.notNull(diamondConf, RPCErrorType.ErrorDataError, "user %d wear no diamond %d", user.getId(), wearedDiamond);
            
            int upgradeGid = diamondConf.getUpgradeGid();
            Assertion.isTrue(upgradeGid > 0, RPCErrorType.ErrorDataError, "user %d diamond %d can not upgrade", user.getId(), wearedDiamond);
            DiamondConf upgradeConf = ConfigManager.getInstance().getDiamondConfMap().get(upgradeGid);
            Assertion.notNull(upgradeConf, RPCErrorType.ErrorDataError, "upgradeConf is null gid %d ",upgradeGid);
            
            List<Integer> upgradeCost = diamondConf.getUpgradeCost();
            int gid = upgradeCost.get(0);
            int count = upgradeCost.get(2);
            
            RewardService.getInstance().pay(user, gid, count);
            
            
            if(request.pos == 0){
                equip.setDiamond0(upgradeGid);
            }else if(request.pos == 1){
                equip.setDiamond1(upgradeGid);
            }else if(request.pos == 2){
                equip.setDiamond2(upgradeGid);
            }
            EquipService.instance.update(equip);
            UserStatisticService.instance.refreshEquip(user);
            CityService.instance.refreshUserEffects(user);
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.UpgradeDiamond, 1);
        }else if(request.diamondId != 0){//升级背包中的宝石
            DiamondInfo diamondInfo = EquipService.instance.findDiamondById(user.getId(), request.diamondId);
            Assertion.isTrue(diamondInfo != null && diamondInfo.getCount() > 0, RPCErrorType.ErrorDataError, "user %d has no diamond %d", user.getId(), request.diamondId);
            
            DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(diamondInfo.getGid());
            DiamondConf upgradeConf = ConfigManager.getInstance().getDiamondConfMap().get(diamondConf.getUpgradeGid());
            Assertion.notNull(upgradeConf, RPCErrorType.ErrorDataError, "upgradeConf is null gid %d ",diamondConf.getUpgradeGid());
            
            List<Integer> upgradeCost = diamondConf.getUpgradeCost();
            int gid = upgradeCost.get(0);
            int count = upgradeCost.get(2);
            int upLevel = diamondInfo.getLevel() + 1;
            
            RewardService.getInstance().pay(user, gid, count);
            
            RewardService.getInstance().pay(user, diamondInfo.getGid(), 1, diamondInfo.getLevel());
            
            RewardService.getInstance().giveReward(user, upgradeConf.getGid(), 1, upLevel);
            BattlePassService.instance.asynRecord(user, BattlePassTaskType.UpgradeDiamond, 1);
        }
    }
    
    @RPCMethodAnnotation
    public void composeDiamond(RequestContext context, RPCComposeDiamond.Request request){
        UserInfo user = context.getUser();
        int gid = request.gid;
        DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(gid);
        Assertion.notNull(diamondConf, RPCErrorType.ErrorDataError, "diamondConf is null gid %d ",diamondConf.getGid());
        
        List<Reward> composeItems = diamondConf.getComposeCost();
        Assertion.isTrue(composeItems != null && composeItems.size() > 0, RPCErrorType.ErrorDataError, "diamond cannot compose gid %d ",diamondConf.getGid());
        
        RewardService.getInstance().pay(user, composeItems);
        
        RewardService.getInstance().giveReward(user, gid, 1, diamondConf.getLevel());
        BattlePassService.instance.asynRecord(user, BattlePassTaskType.ComposeDiamond, 1);
    }
    
    @RPCMethodAnnotation
    public void decomposeDiamond(RequestContext context, RPCDecomposeDiamond.Request request){
        UserInfo user = context.getUser();
        List<Long> decomDiamonds = request.diamonds;
        List<Reward> rewards = Lists.newArrayList();
        for(int i = 0;i<decomDiamonds.size();i+=2){
            long diamondId = decomDiamonds.get(i);
            int count = (int)decomDiamonds.get(i+1).longValue();
            
            DiamondInfo diamondInfo = EquipService.instance.findDiamondById(user.getId(), diamondId);
            Assertion.isTrue(diamondInfo != null && count > 0 && diamondInfo.getCount() > 0, RPCErrorType.ErrorDataError, "user %d has no diamond %d", user.getId(), diamondId);
            DiamondConf diamondConf = ConfigManager.getInstance().getDiamondConfMap().get(diamondInfo.getGid());
            
            List<Integer> returnItems = diamondConf.getReturnList();
            Assertion.isTrue(returnItems != null && returnItems.size() > 0, RPCErrorType.ErrorDataError, "diamond cannot decompose gid %d ",diamondConf.getGid());
            
            for (int index = 0; index < returnItems.size(); index += 3) {
                Reward reward = new Reward(returnItems.get(index), returnItems.get(index + 1), returnItems.get(index + 2)*count);
                RewardUtil.combine(rewards, reward);
            }
            
            RewardService.getInstance().pay(user, diamondInfo.getGid(), count, diamondInfo.getLevel());
        }
        
        RewardService.getInstance().giveRewards(user,rewards);
    }
    
    
    @RPCMethodAnnotation
    public void decomposePaper(RequestContext context, RPCDecomposePaper.Request request){
        UserInfo user = context.getUser();
        List<Integer> decomsPapers = request.papers;
        
        List<Integer> decomposePaperConf = GlobalConf.instance.getPeripheralPaperToPcoin();
        HashMap<String, Integer> decomposePaperMap = new HashMap<String, Integer>();
        for(int i = 0;i<decomposePaperConf.size();i+=3){
            String key = decomposePaperConf.get(i).toString() +"_" + decomposePaperConf.get(i+1).toString();
            int value = decomposePaperConf.get(i+2); 
            decomposePaperMap.put(key, value);
        }
        
        int rewardCount = 0;
        
        for(int i = 0;i<decomsPapers.size();i+=3){
            int gid = decomsPapers.get(i);
            int level = decomsPapers.get(i+1);
            int count = decomsPapers.get(i+2);

            String g_level = gid + "_" + level;
            Assertion.isTrue(decomposePaperMap.containsKey(g_level), RPCErrorType.ErrorDataError,  "paper cant decompose gid %d level %d ",gid, level);
            
            RewardService.getInstance().pay(user, gid, count, level);
            
            
            rewardCount += count * decomposePaperMap.get(g_level);
        }
        
        RewardService.getInstance().giveReward(user,GlobalType.pcoin.id(),rewardCount);
    }

}
