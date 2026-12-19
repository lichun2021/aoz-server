package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.ZombiePet;
import com.camelgames.doomsdayserver.bean.ZombiePetExporeReward;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.bean.ZombiePetSkill;
import com.camelgames.doomsdayserver.bean.ZombieTech;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveTask;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.ZombiePetCollectConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf.ZombiePetHealthLevelConf;
import com.camelgames.doomsdayserver.configs.ZombiePetConf.ZombiePetIntimacyLevelConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCChangeZombiePetName;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectZombiePetStory;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDateZombiePet;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCExchangeZombieFluid;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHealZombieHospitalArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCHealZombiePet;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCIntimacyZombiePet;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCOperateZombiePet;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryAngelCount;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryZombiePetExploreRewards;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRefreshZombiePetExploreRewards;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCResetZombieTech;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCRewardZombieCollect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateZombieSoliderDefence;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateZombieStoryStep;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeZombieGene;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpgradeZombieTech;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUseZombiePetSkill;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCZombieGeneTutorialReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCZombiePetExplore;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCZombiePetExploreHarvest;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewZombiePetSkill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishZombiePetExploreEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GuardianService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OpenPowerImproveActivityService;
import com.camelgames.doomsdayserver.service.OperateLogService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserStageTaskService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.ZombiePetService;
import com.camelgames.doomsdayserver.service.alliance.AllianceHelpService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RPCAnnotation
public class ZombiePetHandler {

    @RPCMethodAnnotation
    public void changePetName(RequestContext context, RPCChangeZombiePetName.Request request) {
        UserInfo user = context.getUser();
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.gid);
        Assertion.notNull(pet, RPCErrorType.ErrorFrequentOperation, "ZombiePet is null userId %d petGid %d", user.getId(), request.gid);
        String newName = request.name;
        String oldName = pet.getName();
        newName = StringUtils.trim(newName);
        newName = newName.replace("%", "");
        newName = GameUtility.eraseEmojis(newName);

        BadWordManager.instance.checkInvalidName(user.getId(), newName);

        Assertion.isTrue(newName.length() <= 16 && newName.length() >= 2, RPCErrorType.ErrorDataError, "user pet name length must in range [2,16]");
        Assertion.isTrue(!oldName.equals(newName), RPCErrorType.ErrorDataError, "user  %d pet %d can't reset name", user.getId() , request.gid);
        Assertion.isTrue(ServerUtility.checkInvalidChar(newName), RPCErrorType.ErrorSetNameInvalidChar, "user %d zombiePet %d invalid name", user.getId(), request.gid);
        
        if(pet.getChangeNameCount() > 0){
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getPetChangeNameMojo()); // 扣Mojo
        }
        
        pet.setName(newName);
        pet.setChangeNameCount(pet.getChangeNameCount() + 1);
        
        ZombiePetService.instance.updateZombiePet(pet);
    }
    
    @RPCMethodAnnotation
    public void healZombiePet(RequestContext context, RPCHealZombiePet.Request request) {
        UserInfo user = context.getUser();
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.gid);
        Assertion.notNull(pet, "ZombiePet is null userId %d petGid %d", RPCErrorType.ErrorFrequentOperation, user.getId(), request.gid);
        
        ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(request.gid);
        ZombiePetHealthLevelConf currHealthLvConf = petConf.getHealthLevelConf(pet.getHealthLevel());
        
        int currentHealthLv = pet.getHealthLevel();
        int currentHealthExp = pet.getHealthExp();
//        boolean needOperation = currHealthLvConf.getOperation() == 1 ? true : false;//是否需要手术
//        if(needOperation){
        Assertion.isTrue(currentHealthExp < currHealthLvConf.getExp(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d needOperation cant heal", user.getId(),request.gid);
//        }
        Assertion.isTrue(currentHealthLv < petConf.getHealthLevelConfs().size() - 1, RPCErrorType.ErrorFrequentOperation, "user %d pet %d  healthLv max", user.getId(), request.gid);
//        LoggerService.debug("healZombiePet before user {}  lv {} hp {}",pet.getUserId(), currentHealthLv,currentHealthExp);
        OpenPowerImproveActivityService.instance.initActRank(user, OpenPowerImproveTask.pet);
        int healType = request.type;
        if(healType == 1){//免费治疗
            Assertion.isTrue(pet.getFreeHealCount() < GlobalConf.instance.getZombiePetHealthFreeTimes(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d max freehealCout", user.getId(), request.gid);
            int freecd = pet.getTotalFreeHealCount() > GlobalConf.instance.getZombiePetHealFreecdCount() ? GlobalConf.instance.getZombiePetHealthFreeCd() : 0;
            Assertion.isTrue(pet.getLastFreeHealTime() + freecd <= Time.nowInt(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d freeHeal in cd",
                    user.getId(), request.gid);
            pet.setFreeHealCount(pet.getFreeHealCount() + 1);
            pet.setLastFreeHealTime(Time.nowInt());
            pet.setHealthExp(currentHealthExp + GlobalConf.instance.getZombiePetHealthFreeUpvalue());

            pet.setTotalFreeHealCount(pet.getTotalFreeHealCount() + 1);

            ZombiePetService.instance.logOperateZombiePet(user.getId(), request.gid, 1, 0, 0);
        }else if(healType == 2){ //金币治疗
            Assertion.isTrue(pet.getGoldHealCount() < GlobalConf.instance.getZombiePetHealthGoldTimes(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d max glodhealCout", user.getId(), request.gid);
            int confCostSize = GlobalConf.instance.getZombiePetHealthGoldCost().size();
            int goldCost = pet.getGoldHealCount() >= confCostSize -1 ? GlobalConf.instance.getZombiePetHealthGoldCost().get(confCostSize -1) : GlobalConf.instance.getZombiePetHealthGoldCost().get(pet.getGoldHealCount());
            pet.setHealthExp(pet.getHealthExp() + GlobalConf.instance.getZombiePetHealthGoldUpvalue());
            pet.setGoldHealCount(pet.getGoldHealCount() + 1);
            
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), goldCost);
            
            ZombiePetService.instance.logOperateZombiePet(user.getId(), request.gid, 2, 0, 0);
        }else if(healType == 3){// 仪器治疗
            List<Integer> items = request.items;
            int totalAddXp = 0;
            for (int i = 0; i < items.size(); i += 3) {
                int itemGid = items.get(i);
                int itemLevel = items.get(i + 1);
                int itemCount = items.get(i + 2);
                RewardService.getInstance().pay(user, itemGid, itemCount, itemLevel);
                Assertion.isTrue(itemGid == GlobalType.itemZombiePetHeal.id(), RPCErrorType.ErrorFrequentOperation, "item not zombiePet xp card! gid=%d", itemGid);
                Assertion.isTrue(itemCount > 0, RPCErrorType.ErrorFrequentOperation, "zombieHeal xp card count error! count=%d", itemCount);
                ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(itemGid, itemLevel);
                int addXp = itemCount * levelConf.getEffectValue1();
                totalAddXp += addXp;
            }
            
            pet.setHealthExp(pet.getHealthExp() + totalAddXp);
        }
        pet.setLastOperateTime(Time.nowInt());
//        ZombiePetService.instance.updateZombiePet(pet);
//        LoggerService.debug("healZombiePet after user {}  lv {} hp {}",pet.getUserId(), pet.getHealthLevel(),pet.getHealthExp());
        ZombiePetService.instance.checkLightUpGroupReward(pet);
        OperateLogService.instance.logZombie(user.getId());
        OpenPowerImproveActivityService.instance.updateScore(user, OpenPowerImproveTask.pet);
    }
    
    @RPCMethodAnnotation
    public void operateZombiePet(RequestContext context, RPCOperateZombiePet.Request request){
        UserInfo user = context.getUser();
        int gid = request.gid;
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), gid);

        ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(request.gid);
        ZombiePetHealthLevelConf currHealthLvConf = petConf.getHealthLevelConf(pet.getHealthLevel());
        int maxHealthLevel = petConf.getHealthLevelConfs().size() - 1;

        int currentHealthExp = pet.getHealthExp();
        Assertion.isTrue(pet.getHealthLevel() < maxHealthLevel, RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet health lv is max", user.getId(), gid);
        Assertion.isTrue(currentHealthExp >= currHealthLvConf.getExp(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet cant do operate current" +
                        " exp %d", user.getId()
                , gid,
                currentHealthExp);

        pet.setHealthLevel(pet.getHealthLevel() + 1);
        pet.setHealthExp(currentHealthExp - currHealthLvConf.getExp());

//        ZombiePetService.instance.updateZombiePet(pet);
        ZombiePetService.instance.checkLightUpGroupReward(pet);
        if (pet.getHealthLevel() == ConfUtil.getDataLevel(GlobalConf.instance.getZombiePet2OpenLevel())) {
            ZombiePetService.instance.processLogin(user);
        } else {//processLogin比较重，大部分情况下单独检查一下pet技能就可以
            ZombiePetService.instance.checkZombiePetSkills(pet);
        }
        CityService.instance.refreshUserEffects(user);
        
        List<ViewZombiePetSkill> views = ViewService.instance.createViewZombiePetSkills(pet);
        for (ViewZombiePetSkill view : views) {
            if (currHealthLvConf.isNewSkill(view.gid)) {
                CommonResponse.addCreateView(pet.getUserId(), view);
            } else {
                CommonResponse.addUpdateView(pet.getUserId(), view);
            }
        }
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.PetCureLevel, pet.getHealthLevel());
    }
    /**
     * 刷新探索奖励
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public RPCRefreshZombiePetExploreRewards.Response refreshZombiePetExploreRewards(RequestContext context, RPCRefreshZombiePetExploreRewards.Request request){
        UserInfo user = context.getUser();
        int gid = request.gid;
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), gid);
        Assertion.notNull(pet, RPCErrorType.ErrorFrequentOperation, "ZombiePet is null userId %d petGid %d", user.getId(), gid);
        ZombiePetService.instance.ensureActivatedPetHealthReady(user, pet);

        int petHealthLevel = pet.getHealthLevel();
        Assertion.isTrue(petHealthLevel >= GlobalConf.instance.getZombiePetSearchOpenLevel(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet didnt open explore lv %d", user.getId(), gid, petHealthLevel);
//        Assertion.isTrue(pet.getExploreStatus() == 0, "user %d pet %d zombiepet cant refresh not free status", user.getId(),gid, pet.getExploreStatus());
        Assertion.isTrue(pet.getExploreFreeRefreshCount() < GlobalConf.instance.getZombiePetSearchRefreshFreeTimes()
                || pet.getExploreGoldRefreshCount() < GlobalConf.instance.getZombiePetSearchRefreshGoldTimes(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet refreshCount Max free %d gold %d", user.getId(), gid, pet.getExploreFreeRefreshCount(), pet.getExploreGoldRefreshCount());
        RPCRefreshZombiePetExploreRewards.Response response = new RPCRefreshZombiePetExploreRewards.Response();
        //免费刷新
        if(pet.getExploreFreeRefreshCount() < GlobalConf.instance.getZombiePetSearchRefreshFreeTimes()){
            pet.setExploreFreeRefreshCount(pet.getExploreFreeRefreshCount() + 1);
        }else if(pet.getExploreGoldRefreshCount() < GlobalConf.instance.getZombiePetSearchRefreshGoldTimes()){
            int confCostSize = GlobalConf.instance.getZombiePetSearchRefreshGoldCost().size();
            int goldCost = pet.getExploreGoldRefreshCount() >= confCostSize -1 ? GlobalConf.instance.getZombiePetSearchRefreshGoldCost().get(confCostSize -1) : GlobalConf.instance.getZombiePetSearchRefreshGoldCost().get(pet.getExploreGoldRefreshCount());
            pet.setExploreGoldRefreshCount(pet.getExploreGoldRefreshCount() + 1);
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), goldCost);
        }
        
        ZombiePetService.instance.refreshRewards(user.getId(),pet);
        
        List<ZombiePetExporeReward> exploreRewards = ZombiePetService.instance.getZombiePetExporeRewardsByPetGid(user.getId(), gid);
        
        if(exploreRewards != null && exploreRewards.size() > 0){
            for (ZombiePetExporeReward exploreReward : exploreRewards) {
                response.rewards.add(exploreReward.toView());
            }
        }
        
        pet.setLastOperateTime(Time.nowInt());
        
        ZombiePetService.instance.updateZombiePet(pet);
        
        return response;
    }
    
    private void checkExplore(int gid) {
        Assertion.isTrue(gid == GlobalType.zombiePet1.id(), RPCErrorType.ErrorFrequentOperation, "pet gid %d can not explore!", gid);
    }

    /**
     * 查看僵尸宝宝探索奖励
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public RPCQueryZombiePetExploreRewards.Response queryZombiePetExploreRewards(RequestContext context, RPCQueryZombiePetExploreRewards.Request request){
        UserInfo user = context.getUser();
        int gid = request.gid;
        checkExplore(gid);
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), gid);
        Assertion.notNull(pet, RPCErrorType.ErrorFrequentOperation, "ZombiePet is null userId %d petGid %d", user.getId(), gid);
        ZombiePetService.instance.ensureActivatedPetHealthReady(user, pet);

        int petHealthLevel = pet.getHealthLevel();
        Assertion.isTrue(petHealthLevel >= GlobalConf.instance.getZombiePetSearchOpenLevel(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet didnt open explore lv %d", user.getId(), gid, petHealthLevel);
        RPCQueryZombiePetExploreRewards.Response response = new RPCQueryZombiePetExploreRewards.Response();
        
        List<ZombiePetExporeReward> exploreRewards = ZombiePetService.instance.getZombiePetExporeRewardsByPetGid(user.getId(), gid);
        
        if(exploreRewards == null || exploreRewards.size() == 0){
            ZombiePetService.instance.refreshRewards(user.getId(), pet);
            pet.setLastExploreRewardRefreshTime(Time.nowInt());
            ZombiePetService.instance.updateZombiePet(pet);
        }
        if(exploreRewards != null && exploreRewards.size() > 0 && pet.getLastExploreRewardRefreshTime() + GlobalConf.instance.getZombiePetSearchRefreshTime() <= Time.nowInt()){
            ZombiePetService.instance.refreshZombiePetExploreRewards(user.getId());
        }
        exploreRewards = ZombiePetService.instance.getZombiePetExporeRewardsByPetGid(user.getId(), gid);
        if(exploreRewards != null && exploreRewards.size() > 0){
            for (ZombiePetExporeReward exploreReward : exploreRewards) {
                response.rewards.add(exploreReward.toView());
            }
        }
        
        return response;
    }
    
    /**
     * 僵尸宝宝探索奖励
     */
    
    @RPCMethodAnnotation
    public void zombiePetExplore(RequestContext context, RPCZombiePetExplore.Request request){
        UserInfo user = context.getUser();
        int petGid = request.petGid;
        checkExplore(petGid);
        long rewardId = request.rewardId;
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), petGid);
        Assertion.notNull(pet, RPCErrorType.ErrorFrequentOperation, "ZombiePet is null userId %d petGid %d", user.getId(), petGid);
        ZombiePetService.instance.ensureActivatedPetHealthReady(user, pet);
        ZombiePetExporeReward reward = ZombiePetService.instance.getZombiePetExporeReward(user.getId(), rewardId);

        Assertion.isTrue(reward != null, RPCErrorType.ErrorFrequentOperation, "user %d pet %d explore reward is null rewardId %d", user.getId(), petGid, rewardId);
        
        int petHealthLevel = pet.getHealthLevel();
        Assertion.isTrue(petHealthLevel >= GlobalConf.instance.getZombiePetSearchOpenLevel(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet didnt cant explore lv %d", user.getId(), petGid, petHealthLevel);
        Assertion.isTrue(pet.getExploreStatus() == 0, RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet cant explore not free status", user.getId(), petGid, pet.getExploreStatus());
        int exploreMaxCount =  GlobalConf.instance.getZombiePetSearchInitTimes() + CityService.instance.getUserEffectValue(user, TechEffectType.ZombiePetExploreCount);
        Assertion.isTrue(pet.getExploreCount() < exploreMaxCount, RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet explore count Max  %d", user.getId(), petGid, pet.getExploreCount());
        
        int now = Time.nowInt();
        pet.setExploreCount(pet.getExploreCount() + 1);
        pet.setExploreStatus(1);
        pet.setExploreStartTime(now);
        pet.setExploreEndTime(now + reward.getExploreTime());
        pet.setExploreRewardQuality(reward.getQuality());
        pet.setExploreRewardGid(reward.getGid());
        pet.setExploreRewards(reward.getExploreRewards());
        
        ScheduleEventManager.instance.submit(new FinishZombiePetExploreEvent(user.getId(), pet.getGid(), (long)pet.getExploreEndTime()*1000));
        
        ZombiePetService.instance.updateZombiePet(pet);
        
        Building zombieBuilding = CityService.instance.getBuilding(user, GlobalType.zombiePetBuilding.id());

        Assertion.isTrue(zombieBuilding!=null, RPCErrorType.ErrorDataError, "user %d zombieBuilding %d not exists", user.getId(), GlobalType.zombiePetBuilding.id());

        zombieBuilding.setCanRequestHelp(true);
        CityService.instance.update(zombieBuilding);
        CommonResponse.addUpdateView(zombieBuilding.getUserId(), ViewService.instance.createBuildingView(zombieBuilding));
        
        ZombiePetService.instance.logOperateZombiePet(user.getId(), petGid, 0, 0, reward.getQuality());
        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.PetExplore, 1);
    }
    
    /**
     * 僵尸宝宝探索收获奖励
     */
    @RPCMethodAnnotation
    public void zombiePetExploreHarvest(RequestContext context, RPCZombiePetExploreHarvest.Request request) {
        UserInfo user = context.getUser();
        int petGid = request.petGid;
        checkExplore(petGid);
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), petGid);
        Assertion.isTrue(pet != null && pet.getExploreStatus() == 2, RPCErrorType.ErrorFrequentOperation, "user %d pet %d zombiepet cant harvest not harvest status %d",
                user.getId(), petGid, pet != null ? pet.getExploreStatus() : -1);
        pet.setExploreStatus(0);
        RewardService.getInstance().giveRewards(user, pet.getExploreRewards());

        Building building = CityService.instance.getBuilding(user, GlobalType.zombiePetBuilding.id());

        AllianceHelpService.instance.tryRemoveAllianceHelpRequest(building);

        ZombiePetService.instance.updateZombiePet(pet);
    }
    
    /**
     * 治疗生化医院的士兵
     */
    
    @RPCMethodAnnotation
    public void healZombieHospitalArmy(RequestContext context, RPCHealZombieHospitalArmy.Request request){
        
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());

        ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
        
        List<Integer> healSoliders = request.soliderList;
        if (healSoliders.size() <= 0) {
            LoggerService.debug("healSoliders is null return");
            throw RPCExceptions.unknow();
        }
        
        Map<Integer, Integer> woundedMap = hospital.getWoundedMap();

        for (int i = 0; i < healSoliders.size(); i += 2) {
            int gid = healSoliders.get(i);
            int count = healSoliders.get(i + 1);
            Integer totalWounded = woundedMap.get(gid);
            if (totalWounded == null || totalWounded < count) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        }
        
        int needFluid = WarriorConfManager.getInstance().calcFluidCost(GameUtility.convertIntListToMap(healSoliders));
        List<Reward> cost = Lists.newArrayList();
        if(hospital.getFluid() > 0){
            cost.add(new Reward(GlobalType.zombieHospitalFluid.id() , 0 ,Math.min(hospital.getFluid(), needFluid)));
        }
        Assertion.isTrue(hospital.getFluid() >= needFluid || (hospital.getFluid() < needFluid && request.useMojo), RPCErrorType.ErrorDataError,
                "user %d healZombieHospital fluid %d  not enough, need %d ", user.getId(), hospital.getFluid(), needFluid);
        
        if(hospital.getFluid() < needFluid && request.useMojo){
            int extraFluid = needFluid - hospital.getFluid();
            double temp = 1;
            int needMojo = (int)Math.ceil((extraFluid *temp) / (GlobalConf.instance.getGoldToFluidN()*temp));
            
            cost.add(new Reward(GlobalType.mojo.id() , 0 ,needMojo));
        }
        
        RewardService.getInstance().pay(user, cost);
        
//        Army army = ArmyService.instance.getUserArmy(user.getId());
        LoggerService.debug("healZombieHospitalArmy before user:{},hospital wounded :{},healSoliders:{}",user.getId(),hospital.getWoundedMap(),healSoliders);
        hospital.removeWoundeds(GameUtility.convertIntListToMap(healSoliders));
        ArmyService.instance.addSoldiers(user, GameUtility.convertIntListToMap(healSoliders), "zombieHospitalHeal");
//        ArmyService.instance.cureZombieHospitalWoundedSoldiers(user, GameUtility.convertIntListToMap(healSoliders));
//        LoggerService.debug("healZombieHospitalArmy after user:{},hospital wounded :{},healSoliders:{},armyWounded:{}",user.getId(),hospital.getWoundedMap(),healSoliders,army.getWoundedMap());
        UserStatisticService.instance.refreshTroop(user);
        ZombiePetService.instance.updateZombiePetHospital(hospital);
        CommonResponse.getUpdate(user.getId()).zombieHospital = ViewService.instance.createZombieHospitalView(user.getId());
        
        LegendWarService.instance.addSoldiers(user.getId(), GameUtility.convertIntListToMap(healSoliders));
        ExpeditionWarService.instance.addSoldiers(user.getId(), GameUtility.convertIntListToMap(healSoliders));
    }
    
    
    
    
    /**
     * 提升僵尸宝宝亲密度
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public void intimacyZombiePet(RequestContext context, RPCIntimacyZombiePet.Request request) {
        UserInfo user = context.getUser();
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.gid);
        Assertion.notNull(pet, RPCErrorType.ErrorFrequentOperation, "ZombiePet is null userId %d petGid %d", user.getId(), request.gid);
        ZombiePetService.instance.ensureActivatedPetHealthReady(user, pet);

        ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(request.gid);
        ZombiePetIntimacyLevelConf currIntimacyLvConf = petConf.getIntimacyLevelConf(pet.getIntimacyLevel());
        //开启亲密度等级需要康复度等级
        Assertion.isTrue(pet.getHealthLevel() >= GlobalConf.instance.getIntimacyNeedHealthLv(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d health lv not enough lv %d", user.getId(), pet.getGid(), pet.getHealthLevel());
        int currentIntimacyLv = pet.getIntimacyLevel();
        Assertion.isTrue(pet.getHealthLevel() >= currIntimacyLvConf.getHealthLvel(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d health lv not enough to intimacy lv %d", user.getId(), pet.getGid(), pet.getHealthLevel());
        int currentIntimacyExp = pet.getIntimacyExp();
        int currentLvConfExp = currIntimacyLvConf.getExp();


        Assertion.isTrue(currentIntimacyLv < petConf.getIntimacyLevelConfs().size() - 1, RPCErrorType.ErrorFrequentOperation, "user %d pet %d  intimacyLv max", user.getId(), request.gid);
        OpenPowerImproveActivityService.instance.initActRank(user, OpenPowerImproveTask.pet);
        int intimacyType = request.type;
        if(intimacyType == 1){//免费剧情
//            Assertion.isTrue(pet.getFreeIntimacyCount() < GlobalConf.instance.getZombiePetIntimacyFreeTimes(), "user %d pet %d max freeIntimacyCout", user.getId(), request.gid);
            Assertion.isTrue(pet.getLastFreeIntimacyTime() + pet.getRandomCd() <= Time.nowInt(),RPCErrorType.ErrorFrequentOperation, "user %d pet %d freeIntimacy in cd", user.getId(),request.gid);
//            pet.setFreeIntimacyCount(pet.getFreeIntimacyCount() + 1);
            pet.setLastFreeIntimacyTime(Time.nowInt());
            List<Integer> petIntimacyCds = GlobalConf.instance.getZombiePetIntimacyCd();
            int randomCd = (int)(Math.random()*(petIntimacyCds.get(1) - petIntimacyCds.get(0))) + petIntimacyCds.get(0);
            pet.setRandomCd(randomCd);
            
            int addExp = GlobalConf.instance.getZombiePetIntimacyFreeUpvalue();
            int totalExp = currentIntimacyExp + addExp;
            if(totalExp < currentLvConfExp){
                pet.setIntimacyExp(currentIntimacyExp + GlobalConf.instance.getZombiePetIntimacyFreeUpvalue());
            }else {
                pet.setIntimacyLevel(currentIntimacyLv + 1);
                pet.setIntimacyExp(totalExp - currentLvConfExp);
            }
            
            ZombiePetService.instance.logOperateZombiePet(user.getId(), request.gid, 0, 1, 0);
        }else if(intimacyType == 2){ //触碰 
//        	int pos = request.toughPos;
//        	int dailyExpMax = GlobalConf.instance.getTouchFeeling();
//        	Assertion.isTrue((pos == 1 || pos == 2 || pos == 3 || pos == 4 || pos == 5), "user %d pet %d touch pos wrong pos %d", user.getId(), request.gid, pos);
//        	Assertion.isTrue(pet.getTouchIntimacyExp() < dailyExpMax,RPCErrorType.ErrorFrequentOperation, "user %d pet %d touch exp max ",  user.getId(), request.gid);
//        	ZombiePetTouchLevelConf conf = petConf.getTouchLevelConf(pet.getHealthLevel());
//        	int addExp = conf.getTouchExpByPos(pos);
//        	addExp = Math.min(dailyExpMax - pet.getTouchIntimacyExp(), addExp);
//        	addExp = Math.max(0, addExp);
//        	int totalExp = currentIntimacyExp + addExp;
//        	
//        	
//        	 if(totalExp < currentLvConfExp){
//                 pet.setIntimacyExp(currentIntimacyExp + addExp);
//             }else {
//                 pet.setIntimacyLevel(currentIntimacyLv + 1);
//                 pet.setIntimacyExp(totalExp - currentLvConfExp);
//             }
//             pet.setTouchIntimacyExp(pet.getTouchIntimacyExp() + addExp);
//             ZombiePetService.instance.logOperateZombiePet(user.getId(), request.gid, 0, 2, 0);
        	
        }else if(intimacyType == 3){// 送礼物
            List<Integer> items = request.items;
            int totalAddXp = 0;
            for (int i = 0; i < items.size(); i += 3) {
                int itemGid = items.get(i);
                int itemLevel = items.get(i + 1);
                int itemCount = items.get(i + 2);
                RewardService.getInstance().pay(user, itemGid, itemCount, itemLevel);
                Assertion.isTrue(GlobalType.isZombiePetIntimancyGift(itemGid), RPCErrorType.ErrorFrequentOperation, "item not zombiePet intimacy xp card! gid=%d", itemGid);
                Assertion.isTrue(itemCount > 0, RPCErrorType.ErrorFrequentOperation, "zombieintimacy xp card count error! count=%d", itemCount);
                ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(itemGid, itemLevel);
                int addXp = itemCount * levelConf.getEffectValue1();
                currentIntimacyExp += addXp;
                totalAddXp += addXp;
                while (currentIntimacyLv < petConf.getIntimacyLevelConfs().size() - 1) {
                    int levelUpXp = petConf.getIntimacyLevelConf(currentIntimacyLv).getExp();
                    if (currentIntimacyExp >= levelUpXp) {
                        currentIntimacyLv++;
                        currentIntimacyExp -= levelUpXp;
                    } else {
                        break;
                    }
                }
            }
           
            if (currentIntimacyLv == petConf.getIntimacyLevelConfs().size() - 1) {
                int maxXp = petConf.getIntimacyLevelConf(currentIntimacyLv).getExp();
                if (maxXp < 0) {
                    maxXp = 0;
                }
                if (currentIntimacyExp > maxXp) {
                    currentIntimacyExp = maxXp;
                }
            }
            pet.setIntimacyLevel(currentIntimacyLv);
            pet.setIntimacyExp(currentIntimacyExp);
            
            ZombiePetService.instance.logOperateZombiePet(user.getId(), request.gid, 0, 3, 0);
        }else if(intimacyType == 4){//问答
            Assertion.isTrue(pet.getFreeIntimacyCount() <= GlobalConf.instance.getZombiePetIntimacyFreeTimes(), RPCErrorType.ErrorFrequentOperation, "user %d pet %d max freeIntimacyCout", user.getId(), request.gid);
            int addExp = GlobalConf.instance.getZombiePetIntimacyFreeUpvalue();
            int totalExp = currentIntimacyExp + addExp;
            if(totalExp < currentLvConfExp){
                pet.setIntimacyExp(currentIntimacyExp + GlobalConf.instance.getZombiePetIntimacyFreeUpvalue());
            }else {
                pet.setIntimacyLevel(currentIntimacyLv + 1);
                pet.setIntimacyExp(totalExp - currentLvConfExp);
            }
            
            ZombiePetService.instance.logOperateZombiePet(user.getId(), request.gid, 0, 4, 0);
        }
        
//        updatePetCanDateCount(pet);

        CityService.instance.refreshUserEffects(user);
        CommonResponse.getUpdate(user.getId()).zombiePetPoints = ZombiePetService.instance.calcLeftTechPointWithGene(user.getId());
        pet.setLastOperateTime(Time.nowInt());
//        ZombiePetService.instance.updateZombiePet(pet);
        ZombiePetService.instance.checkLightUpGroupReward(pet);
        OperateLogService.instance.logZombie(user.getId());
        OpenPowerImproveActivityService.instance.updateScore(user, OpenPowerImproveTask.pet);
    }
    
    private void updatePetCanDateCount(ZombiePet pet) {
		int level = pet.getIntimacyLevel();
		int totalExp = 0;
		ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
		for(int lv = 0; lv < level; lv ++) {
			ZombiePetIntimacyLevelConf lvConf = petConf.getIntimacyLevelConf(lv);
			totalExp += lvConf.getExp();
		}
		
		totalExp += pet.getIntimacyExp();
		int canDateCount = totalExp / GlobalConf.instance.getIntimacyExp();
		if(canDateCount != pet.getCanDateCount()) {
			pet.setCanDateCount(canDateCount);
			ZombiePetService.instance.updateZombiePet(pet);
		}
	}

	/**
          * 约会
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public RPCDateZombiePet.Response date(RequestContext context, RPCDateZombiePet.Request request) {
        UserInfo user = context.getUser();
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.gid);
        Assertion.notNull(pet, "ZombiePet is null userId %d petGid %d", user.getId(), request.gid);
        
        ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(request.gid);
        
        
        Assertion.isTrue(pet.getTodayDateCount() < GlobalConf.instance.getDateTimes() , RPCErrorType.ErrorDataError, "date Max Count or not enough canDateCount");
        
        ZombiePetIntimacyLevelConf currIntimacyLvConf = petConf.getIntimacyLevelConf(pet.getIntimacyLevel());
        int currentIntimacyExp = pet.getIntimacyExp();
        int currentLvConfExp = currIntimacyLvConf.getExp();
        int currentIntimacyLv = pet.getIntimacyLevel();
        RPCDateZombiePet.Response response = new RPCDateZombiePet.Response();
        if(currentIntimacyLv == petConf.getIntimacyMaxLevel()) {
        	RandomElementFactory<Reward> randoms = new RandomElementFactory<Reward>();
        	List<Integer> list = GameUtility.convertStringToList(GlobalConf.instance.getDateMaxRewards().replace(";", ","), Integer.class);
            for (int index = 0; index < list.size(); index += 4) {
                Reward reward = new Reward(list.get(index), ConfUtil.getDataLevel(list.get(index + 1)), list.get(index + 2));
                int probs = list.get(index + 3);
                randoms.add(reward, probs);
            }
            Reward giveReward = randoms.get();
            if(giveReward != null) {
            	RewardService.getInstance().giveReward(user, giveReward);
            }
            
            response.maxDateReward = giveReward;
        }else {
        	int addExp = GlobalConf.instance.getDateEXP();
            int totalExp = currentIntimacyExp + addExp;
            if(totalExp < currentLvConfExp){
                pet.setIntimacyExp(currentIntimacyExp + addExp);
            }else {
                pet.setIntimacyLevel(currentIntimacyLv + 1);
                pet.setIntimacyExp(totalExp - currentLvConfExp);
            }
          
            checkLightUpGroupReward(pet);

            CityService.instance.refreshUserEffects(user);
            CommonResponse.getUpdate(user.getId()).zombiePetPoints = ZombiePetService.instance.calcLeftTechPointWithGene(user.getId());
		}
        
        pet.setTodayDateCount(pet.getTodayDateCount() + 1);
        pet.setLastOperateTime(Time.nowInt());
        ZombiePetService.instance.updateZombiePet(pet);
        OpenPowerImproveActivityService.instance.updateScore(user, OpenPowerImproveTask.pet);
        return response;
    }
    
    
    /**
     * 收集剧情
     * @param context
     * @param request
     */
    @RPCMethodAnnotation
    public void collectStory(RequestContext context, RPCCollectZombiePetStory.Request request) {
    	 UserInfo user = context.getUser();
         ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.gid);
        Assertion.notNull(pet, RPCErrorType.ErrorFrequentOperation, "ZombiePet is null userId %d petGid %d", user.getId(), request.gid);
         
         int collectGid = request.collectGid;
         ZombiePetCollectConf collectConf = ConfigManager.getInstance().getZombiePetCollectConfs().get(collectGid);
        Assertion.notNull(collectConf, RPCErrorType.ErrorFrequentOperation, "collectConf is null dateGid : {}", collectGid);
         
         List<Integer> petCollectGids = pet.getCollectGid();
         if(petCollectGids.contains(collectGid)) {
         	return;
         }
         
         petCollectGids.add(collectGid);
         pet.setCollectGid(petCollectGids);
         checkLightUpGroupReward(pet);
         
         ZombiePetService.instance.updateZombiePet(pet);
    }
    
    /**
     * 点亮剧情判断奖励是否解锁
     * @param pet
     */
    private void checkLightUpGroupReward(ZombiePet pet) {
		ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(pet.getGid());
		if(petConf == null)
			return;
		HashMap<Integer,List<ZombiePetCollectConf>> collectGroupConfs = petConf.getCollectGroupConfs();
		for(Integer groupId : collectGroupConfs.keySet()) {
			boolean allCollect = true;
			List<ZombiePetCollectConf> collectConfs = collectGroupConfs.get(groupId);
			for (ZombiePetCollectConf collectConf : collectConfs) {
				if(!pet.getCollectGid().contains(collectConf.getGid())) {
					allCollect = false;
					break;
				}
			}
			if(allCollect) {
				if(!pet.canGroupReward(groupId) && !pet.hasGotGroupReward(groupId)) {
					pet.markGroupReward(groupId, 0);
				}
			}
		}
	}

	@RPCMethodAnnotation
    public void upgradeZombieTech(RequestContext context, RPCUpgradeZombieTech.Request request) {
        UserInfo user = context.getUser();
        ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(user.getId());

        int zombieTechLeftPoint = ZombiePetService.instance.calcLeftTechPointWithGene(user.getId());

        // 判断玩家科技需要的等级
        int curTechLvl = zombieTech.getTechLevel(request.gid);
        zombieTechLeftPoint -= (request.level - curTechLvl);
        Assertion.isTrue(zombieTechLeftPoint >= 0, RPCErrorType.ErrorDataError, "user %d zombieTech point already used up", user.getId());

        int maxTechLevel = ConfigManager.getInstance().getZombieTechConfMap().get(request.gid).getMaxLevel();
        Assertion.isTrue(maxTechLevel >= request.level, RPCErrorType.ErrorDataError, "user %d zombie tech %d max conf level is %d", user.getId(), request.gid, maxTechLevel);
        Assertion.isTrue(curTechLvl < maxTechLevel, RPCErrorType.ErrorDataError, "user zombie tech level is the max level : %d", maxTechLevel);

        // 判断前置条件
        Assertion.isTrue(ZombiePetService.instance.canUpgradeTech(user.getId(), request.gid), RPCErrorType.ErrorFrequentOperation, "pre tech can't satify");

        zombieTech.getTechs().put(request.gid, request.level);
        ZombiePetService.instance.updateZombieTech(zombieTech);

        CityService.instance.refreshUserEffects(user);
    }

    @RPCMethodAnnotation
    public void upgradeZombieGene(RequestContext context, RPCUpgradeZombieGene.Request request) {
        UserInfo user = context.getUser();
        ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(user.getId());

        int zombieTechLeftPoint = ZombiePetService.instance.calcLeftTechPointWithGene(user.getId());

        Assertion.isTrue(zombieTechLeftPoint >= 1, RPCErrorType.ErrorDataError, "pre tech can't satify");

        int nextGid = 0;
        for (Integer gid : ZombiePetService.instance.getGeneConfSet()) {
            if (gid > zombieTech.getGene()) {
                nextGid = gid;
                break;
            }
        }

        Assertion.isTrue(nextGid != 0, RPCErrorType.ErrorDataError, "uid:{} zombie gene is full,,,", user.getId());

        zombieTech.setGene(nextGid);
        ZombiePetService.instance.updateZombieGene(zombieTech);

        CityService.instance.refreshUserEffects(user);
        UserStatisticService.instance.refreshZombireGenePower(user.getId());
    }

    @RPCMethodAnnotation
    public RPCZombieGeneTutorialReward.Response getGeneTutorialReward(RequestContext context, RPCZombieGeneTutorialReward.Request request) {
        UserInfo user = context.getUser();
        ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(user.getId());

        Assertion.isTrue(zombieTech != null && zombieTech.getGeneTutorial() == 1, RPCErrorType.ErrorDataError, "user state is not can get reward state: %d-%d",
                user.getId(), zombieTech != null ? zombieTech.getGeneTutorial() : -1);

        RewardService.getInstance().giveRewards(user, GlobalConf.instance.getZombieGeneReward());
        zombieTech.setGeneTutorial(2);
        ZombiePetService.instance.updateZombieGene(zombieTech);

        RPCZombieGeneTutorialReward.Response response = new RPCZombieGeneTutorialReward.Response();
        response.zombieGeneTutorialState = 0;
        response.rewards = GlobalConf.instance.getZombieGeneReward();
        return response;


    }

    @RPCMethodAnnotation
    public void updateZombieSoliderDefence(RequestContext context, RPCUpdateZombieSoliderDefence.Request request) {
        UserInfo user = context.getUser();
        ZombieTech zombieTech = ZombiePetService.instance.storageManager.getCross(ZombieTech.class, user.getId());

        zombieTech.setUseInCityDefence(request.defence);

        ZombiePetService.instance.updateZombieTech(zombieTech);
        CommonResponse.getUpdate(user.getId()).zombieSoliderUseInDefence = zombieTech.getUseInCityDefence();
    }
    
    @RPCMethodAnnotation
    public void updateZombieStoryStep(RequestContext context, RPCUpdateZombieStoryStep.Request request) {
        UserInfo user = context.getUser();
        ZombieTech zombieTech = ZombiePetService.instance.findTechByUserId(user.getId());
        

        zombieTech.addStoryStep(request.step);
        
        ZombiePetService.instance.updateZombieTech(zombieTech);
        CommonResponse.getUpdate(user.getId()).zombieStory = zombieTech.getStoryStep();
    }
    
    @RPCMethodAnnotation
    public void resetZombieTech(RequestContext context, RPCResetZombieTech.Request request) {
        UserInfo user = context.getUser();
        ZombiePetService.instance.resetZombieTech(user);
    }
    
    @RPCMethodAnnotation
    public void exchangeFluid(RequestContext context, RPCExchangeZombieFluid.Request request) {
        UserInfo user = context.getUser();
        List<Integer> items = request.items;
        ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(user.getId());
        Assertion.notNull(hospital, RPCErrorType.ErrorDataError, "ZombiePetHospital is null userId :%d",user.getId());
        //int maxFluid = Math.min(WarriorConfManager.getInstance().calcFluidCost(hospital.getWoundedMap()), GlobalConf.instance.getZombieHospitalFluidMax() + CityService.instance.getUserEffectValue(user, TechEffectType.ZombieHospitalFluid));
        int maxFluid = WarriorConfManager.getInstance().calcFluidCost(hospital.getWoundedMap());
        int maxAdd = Math.max(0, maxFluid - hospital.getFluid());
        Assertion.isTrue(maxAdd > 0, RPCErrorType.ErrorDataError, "fluid is max userId :{}", maxAdd);
        int totalAddXp = 0;

        int realCostCount = 0;

        int itemGid = items.get(0);
        int itemLevel = items.get(1);
        int itemCount = items.get(2);
        Assertion.isTrue(itemCount > 0, RPCErrorType.ErrorFrequentOperation, "zombieHeal xp card count error! count=%d", itemCount);
        Assertion.isTrue(itemGid == GlobalType.itemZombiePetHeal.id(), RPCErrorType.ErrorFrequentOperation, "item not zombiePet heal xp card! gid=%d", itemGid);
        ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(itemGid, itemLevel);
        int oneItemAddValue = levelConf.getEffectValue1() * GlobalConf.instance.getZombiePetHealthToFluidN();
        LoggerService.debug("exchangeFluid userId :{} ,oneItemAddValue :{} maxAdd :{}", user.getId(), oneItemAddValue, maxAdd);
        for (int i = 1; i <= itemCount; i++) {
            totalAddXp += oneItemAddValue;
            realCostCount++;
            if (totalAddXp >= maxAdd) {
                totalAddXp = maxAdd;
                break;
            }
        }
        LoggerService.debug("exchangeFluid userId :{} ,totaladd :{}",user.getId(),totalAddXp);
        RewardService.getInstance().pay(user, itemGid, realCostCount, itemLevel);
        RewardService.getInstance().giveReward(user, GlobalType.zombieHospitalFluid.getId(), totalAddXp);
    }
    
    @RPCMethodAnnotation
    public void rewardZombieCollect(RequestContext context, RPCRewardZombieCollect.Request request) {
        UserInfo user = context.getUser();
        ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.petGid);
        Assertion.notNull(pet, RPCErrorType.ErrorFrequentOperation, "ZombiePet is null userId %d petGid %d", user.getId(), request.petGid);
        
        int groupId = request.groupId;
        Assertion.isTrue(pet.canGroupReward(groupId), RPCErrorType.ErrorFrequentOperation,"user : %d,group : %d cant reward", user.getId(),groupId);
        ZombiePetConf petConf = ConfigManager.getInstance().getZombiePetConfMap().get(request.petGid);
        HashMap<Integer,List<ZombiePetCollectConf>> collectGroupConfs = petConf.getCollectGroupConfs();
        List<ZombiePetCollectConf> collectConfs = collectGroupConfs.get(groupId);
        List<Integer> rewards = collectConfs.get(0).getRewards();
        
        pet.markGroupReward(groupId, Time.nowLong());
        
        RewardService.getInstance().giveRewards(user, RewardUtil.fromList(rewards));
        
        ZombiePetService.instance.updateZombiePet(pet);
    }
    
    @RPCMethodAnnotation
    public RPCUseZombiePetSkill.Response useZombiePetSkill(RequestContext context, RPCUseZombiePetSkill.Request request) {
        UserInfo user = context.getUser();        
        ZombiePetSkill skill = ZombiePetService.instance.getZombiePetSkill(user.getId(), request.petGid, request.gid);
        if (skill == null && request.petGid != null) {
            ZombiePet pet = ZombiePetService.instance.getZombiePet(user.getId(), request.petGid);
            if (pet != null && ZombiePetService.instance.isPetActivated(user, pet)) {
                ZombiePetService.instance.checkZombiePetSkills(pet);
                skill = ZombiePetService.instance.getZombiePetSkill(user.getId(), request.petGid, request.gid);
            }
        }
        Assertion.notNull(skill, RPCErrorType.ErrorFrequentOperation, "can not find pet skill data!");

        //返回这个错误是防止玩家连续点击
        Assertion.isTrue(!skill.inCD() || skill.getFinishTime() < Time.nowLong(), RPCErrorType.ErrorFrequentOperation, "skill in cd");

        return ZombiePetService.instance.useZombiePetSkill(skill);
    }

    @RPCMethodAnnotation
    public RPCQueryAngelCount.Response queryAngelCount(RequestContext context, RPCQueryAngelCount.Request request) {
        UserInfo user = context.getUser();
        RPCQueryAngelCount.Response response = new RPCQueryAngelCount.Response();
        response.count = GuardianService.instance.getAngleCurNum(user);
        return response;
    }

}