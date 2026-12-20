package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.PetSkillType;
import com.camelgames.doomsdayserver.GameEnums.RealmTaskType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.DecorateItem;
import com.camelgames.doomsdayserver.bean.ExpeditionWarItem;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.HeroSkillInfo;
import com.camelgames.doomsdayserver.bean.Pet;
import com.camelgames.doomsdayserver.bean.PetSkill;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SurvivalWarItem;
import com.camelgames.doomsdayserver.bean.TkWarItem;
import com.camelgames.doomsdayserver.bean.UserBadgeItem;
import com.camelgames.doomsdayserver.bean.UserDonateInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPopularityNew;
import com.camelgames.doomsdayserver.bean.ValleyWarItem;
import com.camelgames.doomsdayserver.bean.ZombiePetHospital;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingItem;
import com.camelgames.doomsdayserver.bean.activity.user.UserHeroLotteryActivity;
import com.camelgames.doomsdayserver.bean.items.DiamondInfo;
import com.camelgames.doomsdayserver.bean.items.EquipInfo;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.items.MaterialInfo;
import com.camelgames.doomsdayserver.bean.newminigame.UnrivaledMonthlyActivityItem;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledChallenge;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItem;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.configs.BadgeConf;
import com.camelgames.doomsdayserver.configs.BadgeConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.DecorateConf;
import com.camelgames.doomsdayserver.configs.DecorateConfManager;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.doomsdayserver.configs.HeroLotteryActivityConf;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.PetConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameAlliance;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.log.RewardLog.RewardLogRequestType;
import com.camelgames.doomsdayserver.royalwar.RoyalService;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulateConsumeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AllianceBountyActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.EmergencyTrainingActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpireNotificationActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.HeroLotteryActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.UserPromoteTaskActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsCityDecorationProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsSkinProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsTitleSkinProcessor;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.service.newminigame.UserNewMiniGameService;
import com.camelgames.doomsdayserver.survivalwar.SurvivalWarService;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.valleywar.ValleyWarService;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.rpc.RPCError;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;

public class RewardService {
    private static RewardService instance;

    public RewardService() {
        instance = this;
    }

    public static RewardService getInstance() {
        return instance;
    }

    public void pay(UserInfo user, Map<Integer, Integer> rewardMap) {
        for (Entry<Integer, Integer> ent : rewardMap.entrySet()) {
            pay(user, new Reward(ent.getKey(), ent.getValue()));
        }
    }

    public void pay(UserInfo user, List<Reward> rewards) {
        for (Reward rew : rewards) {
            pay(user, rew);
        }
    }

    public void payBuyNotEnoughResource(UserInfo user, List<Reward> rewards) {
        List<Reward> newRewards = getNotEnoughResourceToMojo(user, rewards);
        this.pay(user, newRewards);
    }

    public List<Reward> getNotEnoughResourceToMojo(UserInfo user, List<Reward> rewards) {
        List<Reward> comb = RewardUtil.combineById(rewards);

        List<Reward> newRewards = new ArrayList<Reward>();
        int mojo = 0;
        for (Reward r : comb) {
            GlobalType type = GlobalType.get(r.getId());
            if (type == GlobalType.mojo) {
                mojo += r.getCount();
            } else if (type.isResource()) {
                int notEnough = 0;
                if (type == GlobalType.food) {
                    notEnough = (int)Math.max(0, (r.getCount() - user.getTotalRes(GlobalType.food)));
                } else if (type == GlobalType.oil) {
                    notEnough = (int)Math.max(0, (r.getCount() - user.getTotalRes(GlobalType.oil)));
                } else if (type == GlobalType.iron) {
                    notEnough = (int)Math.max(0, (r.getCount() - user.getTotalRes(GlobalType.iron)));
                } else if (type == GlobalType.rareEarth) {
                    notEnough = (int)Math.max(0, (r.getCount() - user.getTotalRes(GlobalType.rareEarth)));
                }
                mojo += getMojoByResource(type, notEnough);
                RewardUtil.add(newRewards, type.id(), 0, r.getCount() - notEnough);
            } else {
                RewardUtil.add(newRewards, type.id(), r.getLevel(), r.getCount());
            }
        }
        if (mojo < 0) {
            throw RPCExceptions.unknow();
        }
        newRewards.add(new Reward(GlobalType.mojo, mojo));
        return newRewards;
    }

    // 全部用mojo
    public void payBuyAllResource(UserInfo user, List<Reward> rewards) {
        List<Reward> newRewards = getAllResourceToMojo(rewards);
        this.pay(user, newRewards);
    }

    public List<Reward> getAllResourceToMojo(List<Reward> rewards) {
        List<Reward> newRewards = new ArrayList<Reward>();
        int mojo = 0;
        for (Reward r : rewards) {
            GlobalType type = GlobalType.get(r.getId());
            if (type == GlobalType.mojo) {
                mojo += r.getCount();
            } else if (type.isResource()) {
                mojo += getMojoByResource(type, r.getCount());
            } else {
                newRewards.add(new Reward(type, r.getCount()));
            }
        }
        if (mojo < 0) {
            throw RPCExceptions.unknow();
        }
        newRewards.add(new Reward(GlobalType.mojo, mojo));
        return newRewards;
    }

    private int getMojoByResource(GlobalType resourceType, int count) {
        if (!resourceType.isResource()) {
            throw RPCExceptions.unknow();
        }
        if (resourceType == GlobalType.freeMojo || resourceType == GlobalType.mojo) {
            return count;
        }
        long realCount = count * GlobalConf.instance.getResChangeRateMap().get(resourceType.getId());

        LinkedHashMap<Integer, Double> table = new LinkedHashMap<Integer, Double>();
        table.put(3000000, 0.00175);
        table.put(1000000, 0.002);
        table.put(500000, 0.0022);
        table.put(100000, 0.00265);
        table.put(50000, 0.0032);
        table.put(10000, 0.0035);
        table.put(0, 0.004);
        double mojo = 0;
        for (Entry<Integer, Double> item : table.entrySet()) {
            if (realCount > item.getKey()) {
                mojo += (realCount - item.getKey()) * item.getValue();
                realCount = item.getKey();
            }
        }
        return (int) Math.ceil(mojo);
    }

    public int getUserFreeAccelerationTime(UserInfo user) {
        int vipEffect = UserVipService.instance.getTechEffectValue(user, TechEffectType.freeAccelerationTime);
        return Math.max(vipEffect, GlobalConf.instance.getConstructFreeTime());
    }

    public int getMojoByTime(UserInfo user, int timeInSecond) {
        LinkedHashMap<Integer, Double> table = new LinkedHashMap<Integer, Double>();
        int minites = (int) Math.ceil(timeInSecond / 60.0);
        table.put(1440, 2.5);
        table.put(480, 2.5);
        table.put(120, 2.5);
        table.put(60, 2.5);
        table.put(30, 2.5);
        table.put(0, 3.0);
        double mojo = 0;
        for (Entry<Integer, Double> item : table.entrySet()) {
            if (minites > item.getKey()) {
                mojo += (minites - item.getKey()) * item.getValue();
                minites = item.getKey();
            }
        }
        return (int) Math.ceil(mojo);
    }
    
    public static int getMojoByTime(int timeInSecond) {
        LinkedHashMap<Integer, Double> table = new LinkedHashMap<Integer, Double>();
        int minites = (int) Math.ceil(timeInSecond / 60.0);
        table.put(1440, 2.5);
        table.put(480, 2.5);
        table.put(120, 2.5);
        table.put(60, 2.5);
        table.put(30, 2.5);
        table.put(0, 3.0);
        double mojo = 0;
        for (Entry<Integer, Double> item : table.entrySet()) {
            if (minites > item.getKey()) {
                mojo += (minites - item.getKey()) * item.getValue();
                minites = item.getKey();
            }
        }
        return (int) Math.ceil(mojo);
    }
    
    public void pay(UserInfo uInfo, Reward reward) {
        pay(uInfo, reward.getId(), reward.getCount(), reward.getLevel());
    }

    public void pay(UserInfo uInfo, int id, int count) {
        pay(uInfo, id, count, 0);
    }

    public void pay(UserInfo uInfo, int id, int count, boolean isInActivity) {
        if (count < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorPayNum);
        }

        deltaReward(uInfo, id, -1 * count, 0, isInActivity);
    }

    public void pay(UserInfo uInfo, int gid, int count, int level) {
        if (count < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorPayNum);
        }

        deltaReward(uInfo, gid, -1 * count, level, true);
    }

    public boolean giveRewards(UserInfo uInfo, List<Reward> rewardList) {
        boolean retBool = true;
        if (rewardList == null) {
            retBool = false;
        } else {
            for (Reward r : rewardList) {
                giveReward(uInfo, r);
            }
        }
        return retBool;
    }

    public boolean giveRewards(UserInfo uInfo, List<Reward> rewardList, boolean isInActivity) {
        boolean retBool = true;
        if (rewardList == null) {
            retBool = false;
        } else {
            for (Reward r : rewardList) {
                giveReward(uInfo, r, isInActivity);
            }
        }
        return retBool;
    }

    public void giveReward(UserInfo user, Map<Integer, Integer> rewardsMap) {
        for (Entry<Integer, Integer> ent : rewardsMap.entrySet()) {
            deltaReward(user, ent.getKey(), ent.getValue(), 0, true);
        }
    }

    public void giveReward(UserInfo uInfo, Reward reward, boolean isInActivity) {
        deltaReward(uInfo, reward.getId(), reward.getCount(), reward.getLevel(), isInActivity);
    }

    public void giveReward(UserInfo uInfo, Reward reward) {
        deltaReward(uInfo, reward.getId(), reward.getCount(), reward.getLevel(), true);
    }

    public void giveReward(UserInfo uInfo, int gid, int count) {
        deltaReward(uInfo, gid, count, 0, true);
    }

    /**
     * 使用道具
     */
    public void giveReward(UserInfo uInfo, int gid, int count, int level) {
        deltaReward(uInfo, gid, count, level, true);
    }

    public void giveReward(UserInfo uInfo, int gid, int count, int level, boolean isInActivity) {
        deltaReward(uInfo, gid, count, level, isInActivity);
    }

    /**
     * @param gid
     * @param count
     *            如果是负数 则表明是扣除;
     * @param level
     * @param uInfo
     */
    private void deltaReward(UserInfo uInfo, int gid, int count, int level, boolean isInActivity) {
        try {
            if (count == 0) {
                return;
            }
            if (gid == GlobalType.luckCoin.id()) {
                deltaLuckCoin(count, uInfo);
            } else if (gid == GlobalType.crystalCoin.id()) {
                deltaCrystalCoin(count, uInfo);
            } else if (gid == GlobalType.prayerCard.id()) {
                deltaPrayerCard(count, uInfo);
            } else if (gid == GlobalType.alliancePoint.id()) {
                if (uInfo.hasAlliance()) {
                    int newScore = AllianceService.instance.changeAlliancePoint(uInfo.getAllianceId(), count);
                    RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(newScore), "aid_" + uInfo.getAllianceId()));
                } else {
                    AllianceService.instance.addWasterAlliPointLog(uInfo.getId(), count);
                }
            } else if (gid == GlobalType.food.id()) {
                CityService.instance.refreshUpkeep(uInfo);
                deltaFoods(count, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getTotalRes(GlobalType.food))));
            } else if (gid == GlobalType.oil.id()) {
                deltaOil(count, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getTotalRes(GlobalType.oil))));
            } else if (gid == GlobalType.rareEarth.id()) {
                deltaRareEarth(count, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getTotalRes(GlobalType.rareEarth))));
            }else if (gid == GlobalType.itemMagicCrystal.id()) {
                deltaMagicCrystal(count, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getMagicCrystal())));
            }  else if (gid == GlobalType.iron.id()) {
                deltaIron(count, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getTotalRes(GlobalType.iron))));
            } else if (gid == GlobalType.highEnergeOre.id()) {
                deltaHighEnergeOre(count, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getHighEnergeOre())));
            } else if (gid == GlobalType.beck.id()) {
                deltaBeck(count, uInfo);
            } else if(gid == GlobalType.zcoin.id()){
                deltaZcoin(count,uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getZcoin())));
            } else if(gid == GlobalType.pcoin.id()){
                deltaPcoin(count,uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getPcoin())));
            } else if (gid == GlobalType.endlessCoin.id()) {
                deltaEndlessCoin(count, uInfo);
            } else if (gid == GlobalType.mojo.id()) {
                deltaMojo(count, uInfo, isInActivity);
            } else if (gid == GlobalType.freeMojo.id()) {
                deltaFreeMojo(count, uInfo, isInActivity);
            } else if (gid == GlobalType.xp.id()) {
                deltaXp(count, uInfo);
            } else if (gid == GlobalType.stamina.id()) {
                deltaStamina(count, uInfo, isInActivity);
            } else if (gid == GlobalType.allianceScore.id()) {
                deltaAllianceScore(count, uInfo);
            } else if (gid == GlobalType.militaryXp.id()) {
                deltaMilitaryXp(count, uInfo);
            } else if (gid == GlobalType.guardianXp.id()) {
                deltaGuardianXp(count, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getGuardianXp())));
            } else if (gid == GlobalType.refugee.id()) {
                RefugeeService.instance.deltaRefugee(count, uInfo);
            } else if (gid == GlobalType.itemHeroLotteryCoin.id()) {
                deltaHeroLotteryCoin(uInfo, gid, level, count);
            } else if (gid == GlobalType.expeditionWarAlliancePrepareScore.id()) {
                deltaExpeditionPrepareScore(uInfo, count);
            } else if (ConfigManager.getInstance().getItemConfMap().containsKey(gid)) {
                deltaItem(uInfo, gid, count, level);
            } else if (ConfigManager.getInstance().getEquipConfMap().containsKey(gid)) {
                deltaEquip(uInfo, gid, count, level);
            } else if (ConfigManager.getInstance().getMaterialConfMap().containsKey(gid)) {
                deltaMaterial(uInfo, gid, count, level);
            } else if (GlobalType.isActivityItem(gid)) {
                deltaItem(uInfo, gid, count, level);
            } else if (PetConfManager.getInstance().isPetSkill(gid)) {
                deltaPetSkill(uInfo, gid, count, level);
            } else if (gid == GlobalType.petStamina.id()) {
                deltaPetStamina(count, uInfo);
            } else if (gid == GlobalType.petXp.id()) {
                deltaPetXp(count, uInfo);
            } else if (BadgeConfManager.isBadgeItem(gid)) {
                deltaBadge(uInfo, gid, count);
            } else if (ConfigManager.getInstance().getHeroConfMap().containsKey(gid)) {
                deltaHero(uInfo, gid, count);
            }else if(ConfigManager.getInstance().getHeroSkillConfMap().containsKey(gid)){ 
                deltaHeroSkill(uInfo, gid, count);
            }else if (ConfigManager.getInstance().getDiamondConfMap().containsKey(gid)) {
                deltaDiamond(uInfo, gid, count, level);
            } else if (gid == GlobalType.zombieHospitalFluid.id()) {
                deltaZombieHospitalFluid(count, uInfo);
            } else if (gid == GlobalType.aozCoin.id()) {
//                int oldAOZCoin = uInfo.getAOZCoinAndFreeAOZCoin();
                deltaAOZCoin(count, uInfo, isInActivity);
                // RequestContext.addOperateMojoLog(uInfo,
                // uInfo.getFlameAndFreeFlame() - oldFlame);
            } else if (gid == GlobalType.freeAozCoin.id()) {
//                int oldFlame = uInfo.getAOZCoinAndFreeAOZCoin();
                deltaFreeAOZCoin(count, uInfo, isInActivity);
                // RequestContext.addOperateMojoLog(uInfo,
                // uInfo.getFlameAndFreeFlame() - oldFlame);
            } else if (gid == GlobalType.gmAozCoin.id()) {
//                int oldFlame = uInfo.getAOZCoinAndFreeAOZCoin();
                deltaGmAOZCoin(count, uInfo, isInActivity);
                // RequestContext.addOperateMojoLog(uInfo,
                // uInfo.getFlameAndFreeFlame() - oldFlame);
            } else if (ConfigManager.getInstance().getGvgItemConfMap().containsKey(gid)) {
                deltaGVGItem(uInfo, gid, count);
            } else if (ConfigManager.getInstance().getTKItemConfMap().containsKey(gid)) {
                deltaTkItem(uInfo, gid, count);
            } else if (ConfigManager.getInstance().getDecoConfMap().containsKey(gid)) {
                deltaDecorateItem(uInfo, gid, level, count, isInActivity);
            } else if (gid == GlobalType.userPopularity.id()){
            	deltaUserPopularity(uInfo, count);
            } else if (ConfigManager.getInstance().getRoyalWarItemConfs().containsKey(gid)) {
                deltaRWItem(uInfo, gid, count);
            } else if (ConfigManager.getInstance().getSurvivalWarItemConfMap().containsKey(gid)) {
                deltaSWItem(uInfo, gid, count);
            }else if (ConfigManager.getInstance().getExpeditionItemConfMap().containsKey(gid)) {
                deltaEWItem(uInfo, gid, count);
            } else if (ConfigManager.getInstance().getTrailItemConfMap().containsKey(gid)) {
                deltaTrailItem(uInfo, gid, level, count);
            } else if (gid == GlobalType.UnrivaledTalent.id()) {
                deltaUnrivaledTalent(uInfo, count);
            } else if (ConfigManager.getInstance().getUnrivaledMonthlyItemConf().containsKey(gid)) {
                deltaUnrivaledMonthlyItem(uInfo, gid, count);
            } else {
                throw RPCExceptions.unknow("reward error : " + gid + " , level: " + level + " count: " + count);
            }
            if ((gid == GlobalType.itemWarHorn.id() || gid == GlobalType.itemTowerParts.id()) && level != ItemInfo.DefaultLevel) {
                // 需要记录实际获得道具的产出，这里不再记录高等级道具的产出
            } else if (gid != GlobalType.mojo.id() && gid != GlobalType.freeMojo.id() && gid != GlobalType.food.id() && gid != GlobalType.oil.id() && gid != GlobalType.rareEarth.id()
                    && gid != GlobalType.iron.id() && gid != GlobalType.militaryXp.id() && gid != GlobalType.guardianXp.id() && gid != GlobalType.allianceScore.id()
                    && gid != GlobalType.alliancePoint.id() && gid != GlobalType.zcoin.id() && gid != GlobalType.highEnergeOre.id() && gid != GlobalType.pcoin.id()
                    && gid != GlobalType.itemMagicCrystal.id() && gid != GlobalType.aozCoin.id() && gid != GlobalType.freeAozCoin.id() && gid != GlobalType.gmAozCoin.id()) {
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, RewardLogRequestType.DeltaReward));
            }

            OperateLogService.instance.logRes(uInfo.getId(), gid);
            ExpireNotificationActivityManager.instance.recordItem(uInfo.getId(), gid, count);
        } catch (RPCError e) {
            e.setDetails("reward error : " + "type:" + gid + ",count:" + count + ",level:" + level);
            throw e;
        }

    }

    private void deltaDecorateItem(UserInfo uInfo, int gid, int level, int count, boolean isNotDissamble) {
        DecorateItem item = DecorateService.instance.getDecorateItem(uInfo.getId(), gid, level);
        if (count < 0) {
            Assertion.isTrue(item != null && item.getCount() >= -1 * count, RPCErrorType.ErrorDecorateItemNotEnough, 
                    "decorate item %d not enough need %d has %d", gid, count, item != null ? item.getCount() : 0); 
            item.setCount(item.getCount() + count);
            if (item.getCount() == 0) {
                DecorateService.instance.delete(item);
            } else {
                DecorateService.instance.update(item);
            }
        } else {
            if (item == null) {
                item = new DecorateItem();
                item.setUserId(uInfo.getId());
                item.setGid(gid);
                item.setLevel(level);
                item.setCount(count);
                DecorateService.instance.create(item);
            } else {
                item.setCount(item.getCount() + count);
                DecorateService.instance.update(item);
            }

            try {
                LoggerService.debug("connect line record task progress : isNotDissable = {}, level = {}", isNotDissamble, level);
                if (isNotDissamble) {
                    DecorateConf decorateConf = ConfigManager.getInstance().getDecoConfMap().get(gid);
                    if (decorateConf == null) {
                        LoggerService.debug("Connect line record not find decorateConf:uid:{}, gid:{}, level:{}", uInfo.getId(), gid, level);
                        return;
                    }
                    if (decorateConf.getQuality() >= 2 && decorateConf.getQuality() <= 5) {
                        ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.GET_X_GREEN_QUALITY_DECORAIONS.id() + decorateConf.getQuality() - 2, count);
                        //新手活动合集
                        AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.GET_X_GREEN_QUALITY_DECORAIONS.id() + decorateConf.getQuality() - 2, count);
                    }
                }
            } catch (Exception e) {
                LoggerService.error("connect line error occear.", e);
            }
        }
        CityService.instance.refreshUserEffects(uInfo);
        CommonResponse.getUpdate(uInfo.getId()).decorateLevels = DecorateService.instance.getDecorateLevel(uInfo.getId());
    }
    
    private void deltaGVGItem(UserInfo uInfo, int gid, int count) {
        ValleyWarItem item = ValleyWarService.instance.findValleyWarItem(uInfo.getId(), gid);
        if (count < 0) {
            Assertion.isTrue(item != null && item.getCount() >= -1 * count, RPCErrorType.ErrorValleyWarItemNotEnough, 
                    "valley war item %d not enough need %d has %d", gid, count, item != null ? item.getCount() : 0);
            item.setCount(item.getCount() + count);
            if (item.getCount() == 0) {
                ValleyWarService.instance.deleteValleyWarItem(item);
            } else {
                ValleyWarService.instance.updateValleyWarItem(item);
            }
        } else {
            if (item == null) {
                item = new ValleyWarItem();
                item.setGid(gid);
                item.setCount(count);
                item.setUserId(uInfo.getId());
                ValleyWarService.instance.createValleyWarItem(item);
            } else {
                item.setCount(item.getCount() + count);
                ValleyWarService.instance.updateValleyWarItem(item);
            }
        }
    }

    private void deltaExpeditionPrepareScore(UserInfo user, int count) {
        if (count >= 0 && user.hasAlliance()) {
            ExpeditionWar curWar = ExpeditionWarService.instance.getCurrentWar();
            if (Objects.nonNull(curWar)) {
                ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(curWar.getActivityId());
                if (Objects.nonNull(conf) && conf.isPrepareValid(curWar.getFight1())) {
                    WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
                    ExpeditionWarPrepareGameAlliance alliance = ExpeditionWarPrepareService.instance.getExpeditionWarAlliance(user.getAllianceId(), curWar.getId());
                    if (Objects.isNull(alliance)) {
                        alliance = ExpeditionWarPrepareService.instance.createPrepareAlliance(user.getAllianceId(), curWar);
                    }
                    int payNumber = alliance.getPayUser().size();
                    int realScore = count + count * payNumber * conf.getScoreAddRate() / 1000;
                    alliance.addDonateUser(user.getId(), realScore);
                    alliance.addScore(realScore);
                    ExpeditionWarPrepareService.instance.updateEntryObject(alliance);
                }
            }
        }
    }

    private void deltaUnrivaledTalent(UserInfo user, int count) {
        UserUnrivaledChallenge challenge = UserNewMiniGameService.instance.getOrCreateUnrivaledChallenge(user.getId());
        if (count < 0) {
            Assertion.isTrue(challenge.getTalentPoint() >= -1 * count, RPCErrorType.ErrorNotEnoughUnrivaledTalent, "user %d talent %d", user.getId(), challenge.getTalentPoint());
        }
        challenge.setTalentPoint(challenge.getTalentPoint() + count);
        UserNewMiniGameService.instance.update(challenge);
        CommonResponse.getUpdate(user.getId()).unrivaledPoint = challenge.getTalentPoint();
    }

    private void deltaUnrivaledMonthlyItem(UserInfo user, int gid, int count) {
        UnrivaledMonthlyActivityItem item = UnrivaledMonthlyActivityService.instance.queryUserItem(user.getId(), gid);
        if (count < 0) {
            Assertion.isTrue(item != null && item.getCount() >= -1 * count, RPCErrorType.ErrorValleyWarItemNotEnough,
                    "unrivaled monthly item %d not enough need %d has %d", gid, count, item != null ? item.getCount() : 0);
            item.setCount(item.getCount() + count);
            if (item.getCount() == 0) {
                UnrivaledMonthlyActivityService.instance.deleteUnrivaledMonthlyItem(item);
            } else {
                UnrivaledMonthlyActivityService.instance.updateUnrivaledMonthlyItem(item);
            }
        } else {
            if (item == null) {
                item = new UnrivaledMonthlyActivityItem();
                item.setUserId(user.getId());
                item.setGid(gid);
                item.setLevel(0);
                item.setCount(count);
                UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyItem(item);
            } else {
                item.setCount(item.getCount() + count);
                UnrivaledMonthlyActivityService.instance.updateUnrivaledMonthlyItem(item);
            }
        }
        UnrivaledMonthlyActivityService.instance.updateItem(user.getId());
    }

    // itemHeroLotteryCoin
    private void deltaHeroLotteryCoin(UserInfo user, int gid, int level, int count) {
        HeroLotteryActivityConf activityConf = HeroLotteryActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf, RPCErrorType.ErrorActivityEnded, "user %d HeroLotteryActivity is end.");
        UserHeroLotteryActivity userLottery = HeroLotteryActivityService.instance.getOrCreateUserHeroLotteryActivity(user.getId(), activityConf.id());
        if (count > 0) {
            userLottery.setCoin(userLottery.getCoin() + count);
        } else {
            Assertion.isTrue(userLottery.getCoin() >= -1 * count, RPCErrorType.ErrorNoMoreSource, "user %d HeroLotteryActivity coin=%d not enough, need=%d", user.getId(), userLottery.getCoin(), count);
            userLottery.setCoin(userLottery.getCoin() + count);
        }
        HeroLotteryActivityService.instance.update(userLottery);
    }

    private void deltaTrailItem(UserInfo user, int gid, int level, int count) {
        EmergencyTrainingActivityConf activityConf = EmergencyTrainingActivityManager.instance.getCurrentConf();
        Assertion.notNull(activityConf != null, RPCErrorType.ErrorActivityEnded, "emergency training activity is end");
        if (gid == GlobalType.itemETActionPower.id()) {
            UserEmergencyTrainingActivity userAct = EmergencyTrainingActivityService.instance.findUserActivity(user.getId(), activityConf.id());
            Assertion.notNull(userAct, "user %d et activity %d null", user.getId(), activityConf.id());
            if (count < 0) {
                Assertion.isTrue(userAct.getActionPower() >= count, RPCErrorType.ErrorETActionPowerNotEnough, "user % et activity %d action power not enough", user.getId(),
                        activityConf.id());
            }
            userAct.setActionPower(userAct.getActionPower() + count);
            EmergencyTrainingActivityService.instance.update(userAct);
            CommonResponse.getUpdate(user.getId()).etActionPower = userAct.getActionPower();
            return;
        }
        UserEmergencyTrainingItem item = EmergencyTrainingActivityService.instance.findItem(user.getId(), activityConf.id(), gid, level);
        if (count < 0) {
            Assertion.isTrue(item != null && item.getCount() >= -1 * count, RPCErrorType.ErrorETItemNotEnough,
                    "emergency training activity %d item %d not enough need %d has %d", activityConf.id(), gid, count, item != null ? item.getCount() : 0);
            item.setCount(item.getCount() + count);
            if (item.getCount() == 0) {
                EmergencyTrainingActivityService.instance.delete(item);
            } else {
                EmergencyTrainingActivityService.instance.update(item);
            }
        } else {
            if (item == null) {
                item = new UserEmergencyTrainingItem();
                item.setActivityId(activityConf.id());
                item.setGid(gid);
                item.setLevel(level);
                item.setCount(count);
                item.setUserId(user.getId());
                EmergencyTrainingActivityService.instance.create(item);
            } else {
                item.setCount(item.getCount() + count);
                EmergencyTrainingActivityService.instance.update(item);
            }
        }
    }
    
    private void deltaEWItem(UserInfo user, int gid, int count) {
        ExpeditionWarItem item = ExpeditionWarService.instance.findItem(user.getId(), gid);
        if (count < 0) {
            Assertion.isTrue(item != null && item.getCount() >= -1 * count, RPCErrorType.ErrorValleyWarItemNotEnough, "user %d expedition war item %d not enough need %d has %d", user.getId(), gid, count, item != null ? item.getCount() : 0);
            item.setCount(item.getCount() + count);
            if (item.getCount() <= 0) {
                ExpeditionWarService.instance.delete(item);
            } else {
                ExpeditionWarService.instance.update(item);
            }
        } else {
            if (item == null) {
                item = new ExpeditionWarItem();
                item.setGid(gid);
                item.setCount(count);
                item.setUserId(user.getId());
                ExpeditionWarService.instance.create(item);
            } else {
                item.setCount(item.getCount() + count);
                ExpeditionWarService.instance.update(item);
            }
        }
    }

    private void deltaSWItem(UserInfo user, int gid, int count) {
        SurvivalWarItem item = SurvivalWarService.instance.findItem(user.getId(), gid);
        if (count < 0) {
            Assertion.isTrue(item != null && item.getCount() >= -1 * count, RPCErrorType.ErrorValleyWarItemNotEnough, "user %d survival war item %d not enough need %d has %d", user.getId(), gid, count, item != null ? item.getCount() : 0);
            item.setCount(item.getCount() + count);
            if (item.getCount() == 0) {
                SurvivalWarService.instance.delete(item);
            } else {
                SurvivalWarService.instance.update(item);
            }
            // SurvivalWarService.instance.logItemCount(user.getId(), gid, -count);
        } else {
            if (item == null) {
                item = new SurvivalWarItem();
                item.setGid(gid);
                item.setCount(count);
                item.setUserId(user.getId());
                SurvivalWarService.instance.create(item);
            } else {
                item.setCount(item.getCount() + count);
                SurvivalWarService.instance.update(item);
            }
            // SurvivalWarService.instance.logItemCount(user.getId(), gid, count);
        }
    }

    private void deltaRWItem(UserInfo user, int gid, int count) {
        RoyalWarItem item = RoyalService.instance.findItem(user.getId(), gid);
        if (count < 0) {
            Assertion.isTrue(item != null && item.getCount() >= -1 * count, RPCErrorType.ErrorValleyWarItemNotEnough,
                    "royal war item %d not enough need %d has %d", gid, count, item != null ? item.getCount() : 0);
            item.setCount(item.getCount() + count);
            if (item.getCount() == 0) {
                RoyalService.instance.delete(item);
            } else {
                RoyalService.instance.update(item);
            }
        } else {
            if (item == null) {
                item = new RoyalWarItem();
                item.setGid(gid);
                item.setCount(count);
                item.setUserId(user.getId());
                RoyalService.instance.create(item);
            } else {
                item.setCount(item.getCount() + count);
                RoyalService.instance.update(item);
            }
        }
    }

    private void deltaTkItem(UserInfo uInfo, int gid, int count) {
        TkWarItem item = ThreeKingdomService.instance.findTkWarItem(uInfo.getId(), gid);
        if (count < 0) {
            Assertion.isTrue(item != null && item.getCount() >= -1 * count, RPCErrorType.ErrorValleyWarItemNotEnough, 
                    "tk war item %d not enough need %d has %d", gid, count, item != null ? item.getCount() : 0);
            item.setCount(item.getCount() + count);
            if (item.getCount() == 0) {
            	ThreeKingdomService.instance.deleteTkWarItem(item);
            } else {
            	ThreeKingdomService.instance.updateTkWarItem(item);
            }
        } else {
            if (item == null) {
                item = new TkWarItem();
                item.setGid(gid);
                item.setCount(count);
                item.setUserId(uInfo.getId());
                ThreeKingdomService.instance.createTkWarItem(item);
            } else {
                item.setCount(item.getCount() + count);
                ThreeKingdomService.instance.updateTkWarItem(item);
            }
        }
    }
    
    private void deltaGmAOZCoin(int count, UserInfo uInfo, boolean isInActivity) {
        if (count < 0) {
            deltaAOZCoin(count, uInfo, isInActivity);
        } else {
            uInfo.setGmAozCoin(uInfo.getGmAozCoin() + count);
            RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.gmAozCoin.getId(), count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getGmAozCoin())));
            CommonResponse.getUpdate(uInfo.getId()).aozCoin = uInfo.getAOZCoinAndFreeAOZCoin();
            AccountService.instance.update(uInfo);
        }
    }
    
    private void deltaFreeAOZCoin(int count, UserInfo uInfo, boolean isInActivity) {
        if (count < 0) {
            deltaAOZCoin(count, uInfo, isInActivity);
        } else {
            uInfo.setFreeAozCoin(uInfo.getFreeAozCoin() + count);
            RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.freeAozCoin.getId(), count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getFreeAozCoin())));
            CommonResponse.getUpdate(uInfo.getId()).aozCoin = uInfo.getAOZCoinAndFreeAOZCoin();
            AccountService.instance.update(uInfo);
        }
    }

    private void deltaAOZCoin(int count, UserInfo uInfo, boolean isInActivity) {
        if (uInfo.getAOZCoinAndFreeAOZCoin() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNotEnoughAOZCoin);
        }

        if (count > 0) {
            uInfo.setAozCoin(uInfo.getAozCoin() + count);
            RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.aozCoin.getId(), count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getAozCoin())));
        } else {
         // 首先扣除gm_flame, 再扣除free_flame, 然后扣除flame
            int gmAOZCoin = uInfo.getGmAozCoin();
            if (gmAOZCoin + count > 0) {
                uInfo.setGmAozCoin(gmAOZCoin + count);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.gmAozCoin.getId(), count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getGmAozCoin())));
            } else {
                int deltaCount1 = uInfo.getGmAozCoin() + count;
                uInfo.setGmAozCoin(0);
                if (uInfo.getGmAozCoin() > 0) {
                    RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.gmAozCoin.getId(), count - deltaCount1, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getGmAozCoin())));
                }

                int freeAozCoin = uInfo.getFreeAozCoin();
                if (freeAozCoin + deltaCount1 >= 0) {
                    uInfo.setFreeAozCoin(freeAozCoin + deltaCount1);
                    RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.freeAozCoin.getId(), deltaCount1, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getFreeAozCoin())));
                } else {
                    if (uInfo.getFreeAozCoin() <= 0) {
                        uInfo.setAozCoin(uInfo.getAozCoin() + deltaCount1);
                        RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.aozCoin.getId(), deltaCount1, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getAozCoin())));
                    } else {
                        int deltaCount2 = uInfo.getFreeAozCoin() + deltaCount1;
                        uInfo.setFreeAozCoin(0);
                        uInfo.setAozCoin(uInfo.getAozCoin() + deltaCount2);
                        RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.freeAozCoin.getId(), deltaCount1 - deltaCount2, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getFreeAozCoin())));
                        RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.aozCoin.getId(), deltaCount2, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getAozCoin())));
                    }
                }
            }
        }
        AccountService.instance.update(uInfo);
        CommonResponse.get(uInfo.getId()).getMessage().getUpdate().aozCoin = uInfo.getAOZCoinAndFreeAOZCoin();
    }

    private void deltaHero(UserInfo uInfo, int gid, int count) {
        Assertion.isTrue(count > 0, "hero reward count must > 0!user=%d, gid=%d, count=%d", uInfo.getId(), gid, count);
        HeroInfo hero = HeroService.instance.getUserHero(uInfo.getId(), gid);
        if (hero == null) {
            HeroService.instance.addHero(uInfo.getId(), gid);
            count--;
        }
        if (count > 0) {
            this.giveReward(uInfo, HeroConfManager.instance.getReturnPiece(gid, count));
        }
    }
    
    private void deltaHeroSkill(UserInfo uInfo, int gid, int count) {
//        Assertion.isTrue(count > 0, "heroSkill reward count must > 0!user=%d, gid=%d, count=%d", uInfo.getId(), gid, count);
        HeroSkillInfo heroSkill = HeroService.instance.getHeroSkillInBag(uInfo, gid);
        if (heroSkill == null) {
            Assertion.isTrue(count > 0, RPCErrorType.ErrorNoMoreSource, "");
            HeroService.instance.addHeroSkill(uInfo.getId(), gid,count);
        }else {
            heroSkill.setCount(heroSkill.getCount() + count);
            Assertion.isTrue(heroSkill.getCount() >= 0, "user [%d] heroSkill[%d] num not enough", uInfo.getId(), gid);
            if(heroSkill.getCount() == 0){
                HeroService.instance.delete(heroSkill);
            }else {
                HeroService.instance.update(heroSkill);
            }
        }
    }

    private void deltaMaterial(UserInfo uInfo, int gid, int count, int level) {
        MaterialInfo material = MaterialService.instance.findMaterial(uInfo.getId(), gid, level);
        if (material == null) {
            Assertion.isTrue(count > 0, "");
            material = new MaterialInfo();
            material.setUserId(uInfo.getId());
            material.setGid(gid);
            material.setLevel(level);
            material.setCount(count);
            MaterialService.instance.create(material);
        } else {
            material.setCount(material.getCount() + count);
            Assertion.isTrue(material.getCount() >= 0, "user [%d] EquipGid[%d] Level[%d] num not enough", uInfo.getId(), gid, level);

            if (material.getCount() == 0) {
                MaterialService.instance.delete(material);
            } else {
                MaterialService.instance.update(material);
            }
        }
    }
    
    private void deltaDiamond(UserInfo uInfo, int gid, int count, int level) {
        DiamondInfo diamond = EquipService.instance.findDiamond(uInfo.getId(), gid, level);
        if (diamond == null) {
            Assertion.isTrue(count > 0, "");
            diamond = new DiamondInfo();
            diamond.setUserId(uInfo.getId());
            diamond.setGid(gid);
            diamond.setLevel(level);
            diamond.setCount(count);
            EquipService.instance.createDiamond(diamond);
        } else {
            diamond.setCount(diamond.getCount() + count);
            Assertion.isTrue(diamond.getCount() >= 0, "user [%d] diamondGid[%d] Level[%d] num not enough", uInfo.getId(), gid, level);

            if (diamond.getCount() == 0) {
                EquipService.instance.deleteDiamond(diamond);
            } else {
                EquipService.instance.updateDiamond(diamond);
            }
        }
    }

    private void deltaEquip(UserInfo uInfo, int gid, int count, int level) {
        if (count < 0) {
            throw RPCExceptions.unknow("delete equip error : " + gid + " , level: " + level + " count" + count);
        } else {
            for (int idx = 0; idx < count; idx++) {
                EquipInfo equip = new EquipInfo();
                equip.setUserId(uInfo.getId());
                equip.setGid(gid);
                equip.setLevel(level);
                equip.setCount(1);
                EquipService.instance.create(equip);
            }
        }
    }

    private void deltaItem(UserInfo uInfo, int gid, int count, int level) {
        if(GlobalType.isThunderGodSuit(gid)) {
        	CityBuffService.instance.addTitleSkinBuff(uInfo, GlobalType.itemTitleSuitEffect1);
        	LoggerService.debug("get titleBuff userId : {} gid : {}",uInfo.getId(),gid);
        	return;
        }
        if(GlobalType.isSunGodSuit(gid)) {
        	CityBuffService.instance.addTitleSkinBuff(uInfo, GlobalType.itemTitleSuitEffect2);
        	LoggerService.debug("get titleBuff userId : {} gid : {}",uInfo.getId(),gid);
        	return;
        }
        if(GlobalType.isThunderKnightSuit(gid)) {
        	CityBuffService.instance.addTitleSkinBuff(uInfo, GlobalType.itemTitleSuitEffect3);
        	LoggerService.debug("get titleBuff userId : {} gid : {}",uInfo.getId(),gid);
        	return;
        }
        
        if(GlobalType.isItemTitleSuitEffect5(gid)) {
        	CityBuffService.instance.addTitleSkinBuff(uInfo, GlobalType.itemTitleSuitEffect5);
        	LoggerService.debug("get titleBuff userId : {} gid : {}",uInfo.getId(),gid);
        	return;
        }

        if (GlobalType.isCatchFishTitle(gid)) {
            CityBuffService.instance.addTitleSkinBuff(uInfo, GlobalType.itemTitleCatchFish);
            LoggerService.debug("get titleBuff userId : {} gid : {}",uInfo.getId(),gid);
            return;
        }

        if (GlobalType.isInCityWarTitle(gid)) {
            CityBuffService.instance.addTitleSkinBuff(uInfo, GlobalType.itemTitleInCityWar);
            LoggerService.debug("get titleBuff userId : {} gid : {}",uInfo.getId(),gid);
            return;
        }

        if (GlobalType.isIconBoxSkinAutoUse(gid)) {
            AbsIconBoxSkinProcessor processor = (AbsIconBoxSkinProcessor) ItemService.instance.getUsableItemProcessor(GlobalType.get(gid));
            processor.use(uInfo.getId(), gid, level, count);
            LoggerService.debug("auto use icon. userId : {} gid : {}, level : {}, count : {}", uInfo.getId(), gid, level, count);
            return;
        }
        if (GlobalType.isChatSkinAutoUse(gid)) {
            AbsSkinProcessor processor = (AbsSkinProcessor) ItemService.instance.getUsableItemProcessor(GlobalType.get(gid));
            processor.use(uInfo.getId(), gid, level, count);
            LoggerService.debug("auto use chat skin. userId : {} gid : {}, level : {}, count : {}", uInfo.getId(), gid, level, count);
            return;
        }

        if (GlobalType.isCityDecorationAutoUse(gid)) {
            AbsCityDecorationProcessor processor = (AbsCityDecorationProcessor) ItemService.instance.getUsableItemProcessor(GlobalType.get(gid));
            processor.use(uInfo.getId(), gid, level, count);
            LoggerService.debug("auto use city decoration. userId : {} gid : {}, level : {}, count : {}", uInfo.getId(), gid, level, count);
            return;
        }

        if (GlobalType.isTitleAutoUse(gid)) {
            AbsTitleSkinProcessor processor = (AbsTitleSkinProcessor) ItemService.instance.getUsableItemProcessor(GlobalType.get(gid));
            processor.use(uInfo.getId(), gid, level, count);
            LoggerService.debug("auto use title. userId : {} gid : {}, level : {}, count : {}", uInfo.getId(), gid, level, count);
            return;
        }

        if (ConfigManager.getInstance().getRoyalWarItemConfs().containsKey(gid)) {
            deltaRWItem(uInfo, gid, count);
            return;
        }

        if (ConfigManager.getInstance().getSurvivalWarItemConfMap().containsKey(gid)) {
            deltaSWItem(uInfo, gid, count);
            return;
        }
        
        if (ConfigManager.getInstance().getExpeditionItemConfMap().containsKey(gid)) {
            deltaEWItem(uInfo, gid, count);
            return;
        }

        if (ConfigManager.getInstance().getTrailItemConfMap().containsKey(gid)) {
            deltaTrailItem(uInfo, gid, level, count);
            return;
        }

        if (gid == GlobalType.itemHeroLotteryCoin.id()) {
            deltaHeroLotteryCoin(uInfo, gid, level, count);
            return;
        }

        if ((gid == GlobalType.itemWarHorn.id() || gid == GlobalType.itemTowerParts.id()) && level != ItemInfo.DefaultLevel) {
            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
            int i = GameUtility.convertStringToList(conf.getEffectValue2(), Integer.class).get(1) * count;
            this.deltaItem(uInfo, gid, i, ItemInfo.DefaultLevel);
            RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, ItemInfo.DefaultLevel, i, RewardLogRequestType.DeltaReward)); // 记录为实际获得的数量
        } else {
            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
            ItemInfo itemInfo = ItemService.instance.getItem(uInfo.getId(), gid, level);
            if (itemInfo == null) {
                Assertion.isTrue(count > 0, RPCErrorType.ErrorNoMoreSource, "");
                itemInfo = new ItemInfo();
                itemInfo.setUserId(uInfo.getId());
                itemInfo.setGid(gid);
                itemInfo.setLevel(level);
                itemInfo.setCount(count);
                if (conf != null && conf.getExpireTime() > 0) {
                    itemInfo.setExpireTime(conf.getExpireTime() * 3600 + Time.nowInt());
                }
                ItemService.instance.create(itemInfo);
            } else {
                itemInfo.setCount(itemInfo.getCount() + count);
                
                Assertion.isTrue(itemInfo.getCount() >= 0, RPCErrorType.ErrorNoMoreSource,"");
                
                if (count < 0 && gid == GlobalType.itemHeroXpCard.id()) { // 消耗了副官经验
                    ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
                    int addXp = levelConf.getEffectValue1() * (-count);
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useOfficerXP.id(), addXp);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useOfficerXP, addXp);
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_OFFICER_XP.id(), addXp);
                    //新手活动合集
                    AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_OFFICER_XP.id(), addXp);
                    UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseHeroXp, addXp);
                    BuildActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.USE_OFFICER_XP, addXp);
                    ExpeditionWarPrepareService.instance.recordPrepareTask(uInfo.getId(), TaskTypeEnum.USE_OFFICER_XP, addXp);
                } else if (count < 0 && gid == GlobalType.itemHeroSkillXpCard.id()) { // 消耗了副官技能经验
                    ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
                    int addXp = levelConf.getEffectValue1() * (-count);
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useOfficerSkillXPBook.id(), addXp);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useOfficerSkillXPBook, addXp);
                    //连线记录副官经验任务
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_OFFICER_SKILL_XP_BOOK.id(), addXp);
                    //新手活动合集
                    AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_OFFICER_SKILL_XP_BOOK.id(), addXp);
                    ExpeditionWarPrepareService.instance.recordPrepareTask(uInfo.getId(), TaskTypeEnum.USE_OFFICER_SKILL_XP_BOOK, addXp);
                    UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseHeroSkillXp, addXp);
                } else if (count < 0 && GlobalType.isBlueHeroPiece(gid)) { // 消耗了蓝色副官碎片
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useBlueOfficerFragment.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useBlueOfficerFragment, -count);
                } else if (count < 0 && GlobalType.isPurpleHeroPiece(gid)) { // 消耗了紫色副官碎片
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.usePurpleOfficerFragment.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.usePurpleOfficerFragment, -count);
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_PURPLE_OFFICER_FRAGMENT.id(), -count);
                    //新手活动合集
                    AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_PURPLE_OFFICER_FRAGMENT.id(), -count);
                    UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UsePurpleHeroFragment, -count);
                    BuildActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.USE_PURPLE_OFFICER_FRAGMENT, -count);
                    ExpeditionWarPrepareService.instance.recordPrepareTask(uInfo.getId(), TaskTypeEnum.USE_PURPLE_OFFICER_FRAGMENT, -count);
                } else if (count < 0 && gid == GlobalType.titanEvolveItem.id()) {
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useTitanEvolveMaterial.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useTitanEvolveMaterial, -count);
                    UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseTitanEvolveMaterial, -count);
                } else if (count < 0 && gid == GlobalType.titanLiquid.id()) {
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useTitanSkillXP.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useTitanSkillXP, -count);
                    UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseTitanSkillXP, -count);
                } else if (count < 0 && GlobalType.isZombiePetIntimancyGift(gid)) {
                    ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
                    int addXp = levelConf.getEffectValue1() * (-count);
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.uesBabyIntimacyItem.id(), addXp);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.uesBabyIntimacyItem, addXp);
                    UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseZombiePetIntimacyItem, addXp);
                }else if(count < 0 && gid == GlobalType.titanEquipmentMetal.id()){
                    //记录连线和联盟赏金任务类型的泰坦装备合金消耗数
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useTitanEquipMaterial.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useTitanEquipMaterial, -count);
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_TITAN_EQUIP_MATERIAL.id(), -count);
                    BuildActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.USE_TITAN_EQUIP_MATERIAL, -count);
                    ExpeditionWarPrepareService.instance.recordPrepareTask(uInfo.getId(), TaskTypeEnum.USE_TITAN_EQUIP_MATERIAL, -count);
                    UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseTitanEquipMaterial, -count);
                    //新手活动合集
                    AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_TITAN_EQUIP_MATERIAL.id(), -count);
                }else if(count < 0 && gid == GlobalType.titanEquipmentChip.id()){
                    //记录连线和联盟赏金任务类型的泰坦装备碎片消耗数
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useTitanEquipChip.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useTitanEquipChip, -count);
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_TITAN_EQUIP_CHIP.id(), -count);
                    //新手活动合集
                    AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_TITAN_EQUIP_CHIP.id(), -count);
                    ExpeditionWarPrepareService.instance.recordPrepareTask(uInfo.getId(), TaskTypeEnum.USE_TITAN_EQUIP_CHIP, -count);
                    UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseTitanEquipChip, -count);
                }else if(count < 0 && gid == GlobalType.fighterXp.id()) {
                    //记录连线和联盟赏金任务类型的战机经验消耗数
                    ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
                    int addXp = count * levelConf.getEffectValue1();
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useWarplaneEnergySource.id(), -addXp);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useWarplaneEnergySource, -addXp);
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.UseWarplaneEnergySource.id(), -addXp);
                }else if(count < 0 && gid == GlobalType.fighterAlloy.id()) {
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useWarplaneAlloy.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useWarplaneAlloy, -count);
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.UseWarplaneAlloy.id(), -count);
                }else if(count < 0 && gid == GlobalType.fighterBluePrint.id()) {
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useWarplaneBlueprint.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useWarplaneBlueprint, -count);
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.UseWarplaneBlueprint.id(), -count);
                }else if(count < 0 && gid == GlobalType.fighterComponent.id()) {
                    AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useWarplaneComponent.id(), -count);
                    EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useWarplaneComponent, -count);
                    ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.UseWarplaneComponent.id(), -count);
                }
                if (itemInfo.getCount() == 0) {
                    ItemService.instance.delete(itemInfo);
                } else {
                    if (conf != null && conf.getExpireTime() > 0) {
                        itemInfo.setExpireTime(conf.getExpireTime() * 3600 + Time.nowInt());
                    }
                    ItemService.instance.update(itemInfo);
                }
            }
            if (count > 0) {
                if (GlobalType.isIconBoxSkin(gid)) { // 下发了头像框，需要更新红点提示
                    UserIconService.instance.addIconBoxTip(uInfo.getId(), gid);
                }
                if (GlobalType.isChatSkin(gid)) {
                    UserIconService.instance.addChatSkinTip(uInfo.getId(), gid);
                }
                if (gid == GlobalType.decorateDockCost.id()) {
                    CommonResponse.getUpdate(uInfo.getId()).bDecoCanUpgrade = DecorateService.instance.checkUpgrade(uInfo.getId());
                }
                if (DecorateConfManager.isDecoratePatch(gid)) {
                    CommonResponse.getUpdate(uInfo.getId()).bDecoPatchCompose = DecorateService.instance.checkPatchCompose(uInfo.getId());
                }
            }
        }
    }

    private void deltaAllianceScore(int count, UserInfo uInfo) {
        UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(uInfo.getId());
        int beforeScore = donateInfo.getScore();
        int afterScore = beforeScore + count;
        if (afterScore < 0) {
            AllianceService.instance.update(donateInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        donateInfo.setScore(afterScore);
        AllianceService.instance.update(donateInfo);
        RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.allianceScore.id(), 0, count, RewardLogRequestType.DeltaReward, String.valueOf(donateInfo.getScore())));
    }

    public void deltaFoods(long count, UserInfo uInfo) {
        long afterFood = uInfo.getTotalRes(GlobalType.food) + count;
        if (afterFood < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }

        uInfo.setRes(GlobalType.food, afterFood);
        AccountService.instance.update(uInfo);
        CommonResponse.getUpdate(uInfo.getId()).food =  uInfo.getTotalRes(GlobalType.food);
    }

    private void deltaOil(long count, UserInfo uInfo) {
        long afterOil = uInfo.getTotalRes(GlobalType.oil) + count;
        if (afterOil < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }

        uInfo.setRes(GlobalType.oil, afterOil);
        AccountService.instance.update(uInfo);
        CommonResponse.getUpdate(uInfo.getId()).oil = uInfo.getTotalRes(GlobalType.oil);
    }

    private void deltaRareEarth(long count, UserInfo uInfo) {
        long afterRareEarth = uInfo.getTotalRes(GlobalType.rareEarth) + count;
        if (afterRareEarth < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setRes(GlobalType.rareEarth, afterRareEarth);
        AccountService.instance.update(uInfo);
        CommonResponse.getUpdate(uInfo.getId()).rareEarth = uInfo.getTotalRes(GlobalType.rareEarth);
    }
    
    
    private void deltaMagicCrystal(int count, UserInfo uInfo) {
        long afterMagicCrystal = (long) uInfo.getMagicCrystal() + count;
        if (afterMagicCrystal < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setMagicCrystal((int) Math.min(2000000000, afterMagicCrystal));
        CommonResponse.getUpdate(uInfo.getId()).magicCrystal = uInfo.getMagicCrystal();
        AccountService.instance.update(uInfo);
    }

    private void deltaIron(long count, UserInfo uInfo) {
        long afterIron = uInfo.getTotalRes(GlobalType.iron) + count;
        if (afterIron < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setRes(GlobalType.iron, afterIron);
        AccountService.instance.update(uInfo);
        CommonResponse.getUpdate(uInfo.getId()).iron = uInfo.getTotalRes(GlobalType.iron);
    }

    private void deltaHighEnergeOre(int count, UserInfo uInfo) {
        long afterOre = (long) uInfo.getHighEnergeOre() + count;
        if (afterOre < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setHighEnergeOre((int) Math.min(2000000000, afterOre));
        CommonResponse.getUpdate(uInfo.getId()).highEnergeOre = uInfo.getHighEnergeOre();
        if (count < 0) {
            AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.usePowerOre.id(), -count);
            EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.usePowerOre, -count);
            UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UsePowerOre, -count);
        }
        AccountService.instance.update(uInfo);
    }
    
    private void deltaBeck(int count, UserInfo uInfo) {
        if (uInfo.getBeck() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setBeck(uInfo.getBeck() + count);
        CommonResponse.getUpdate(uInfo.getId()).beck = uInfo.getBeck();
        AccountService.instance.update(uInfo);
    }
    
    private void deltaZcoin(int count, UserInfo uInfo) {
        if (uInfo.getZcoin() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setZcoin(uInfo.getZcoin() + count);
        CommonResponse.getUpdate(uInfo.getId()).zcoin = uInfo.getZcoin();
        AccountService.instance.update(uInfo);
    }
    
    private void deltaPcoin(int count, UserInfo uInfo) {
        if (uInfo.getPcoin() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setPcoin(uInfo.getPcoin() + count);
        CommonResponse.getUpdate(uInfo.getId()).pcoin = uInfo.getPcoin();
        AccountService.instance.update(uInfo);
        if (count < 0) {
            AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.useExtensionComponents.id(), -count);
            EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.useExtensionComponents, -count);
            UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseExtensionComponents, -count);
        }
    }

    private void deltaEndlessCoin(int count, UserInfo uInfo) {
        if (uInfo.getEndlessCoin() + count < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setEndlessCoin(uInfo.getEndlessCoin() + count);
        CommonResponse.getUpdate(uInfo.getId()).endlessCoin = uInfo.getEndlessCoin();
        AccountService.instance.update(uInfo);
    }

    private void deltaXp(int count, UserInfo uInfo) {
        if (uInfo.getXp() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }

        AccountService.instance.increaseXp(uInfo, count);
    }

    private void deltaMilitaryXp(int count, UserInfo uInfo) {
        if (uInfo.getMilitaryXp() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        AccountService.instance.increaseMilitaryXp(uInfo, count);
    }

    private void deltaStamina(int count, UserInfo uInfo) {
        deltaStamina(count, uInfo, false);
    }

    private void deltaStamina(int count, UserInfo uInfo, boolean refreshStamina) {
        if (uInfo.getStamina() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreStamina);
        }
        uInfo.setStamina(uInfo.getStamina() + count);
        if (count > 0) {
            if (refreshStamina) {
                float addSpeed = CityService.instance.getUserEffectValue(uInfo, TechEffectType.staminaAddSpeed) / ConstantConfig.base_percent_value;
                int recoverCD = (int) (GlobalConf.instance.getStaminaRecoverCD() / (1 + addSpeed));
                uInfo.setLastUpdateStaminaTime(uInfo.getLastUpdateStaminaTime() + recoverCD * count);
            } else {
                if (uInfo.getStamina() >= GlobalConf.instance.getInitStamina()) {
                    uInfo.setLastUpdateStaminaTime(Time.nowInt());
                }
            }
        } else {
            ActivityService.instance.recordAnniCakeTask(uInfo.getId(), TaskTypeEnum.USE_STAMINA, -count);
            if (count < 0) {
                AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.USE_STAMINA.id(), -count);
            }
        }
        CommonResponse.getUpdate(uInfo.getId()).stamina = uInfo.getStamina();
        AccountService.instance.update(uInfo);
        OfflineMsgODManager.tryPushUserStaminaMsg(uInfo.getId());
    }

    private void deltaGuardianXp(int count, UserInfo uInfo) {
        if (uInfo.getGuardianXp() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setGuardianXp(uInfo.getGuardianXp() + count);
        AccountService.instance.update(uInfo);

        CommonResponse.getUpdate(uInfo.getId()).guardianXp = uInfo.getGuardianXp();
    }

    private void deltaFreeMojo(int count, UserInfo uInfo, boolean isInActivity) {
        if (count < 0) {
            deltaMojo(count, uInfo, isInActivity);
        } else {
            uInfo.setFreeMojo(uInfo.getFreeMojo() + count);
            RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.freeMojo.getId(), count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getFreeMojo())));
            CommonResponse.getUpdate(uInfo.getId()).mojo = uInfo.getMojoAndFreeMojo();
            AccountService.instance.update(uInfo);
        }
    }

    public void payHotSale(UserInfo user, int amount) {
        Assertion.isTrue(amount > 0, RPCErrorType.ErrorDataError, "Invalid sale amount");
        org.springframework.jdbc.core.JdbcTemplate db =
                com.camelgames.doomsdayserver.gameplay13885.OpeningEventLedger.transaction(user.getId());
        Map balance = db.queryForMap("SELECT mojo,free_mojo FROM user_info WHERE id=? FOR UPDATE",new Object[]{user.getId()});
        int paid = ((Number)balance.get("mojo")).intValue();
        int free = ((Number)balance.get("free_mojo")).intValue();
        Object[] old = user.getOldColumnValue();
        List<String> columns = java.util.Arrays.asList(user.getEntryColunms());
        int m=columns.indexOf("mojo"), f=columns.indexOf("free_mojo");
        if (old != null) {
            paid=Math.addExact(paid,user.getMojo()-((Number)old[m]).intValue());
            free=Math.addExact(free,user.getFreeMojo()-((Number)old[f]).intValue());
        }
        Assertion.isTrue(paid>=0 && free>=0 && (long)paid+free>=amount, RPCErrorType.ErrorNoMoreSource, "Insufficient balance");
        int freeUsed=Math.min(free,amount);
        int paidUsed=amount-freeUsed;
        int rows=db.update("UPDATE user_info SET mojo=?,free_mojo=? WHERE id=? AND mojo=? AND free_mojo=?",
                new Object[]{paid-paidUsed,free-freeUsed,user.getId(),balance.get("mojo"),balance.get("free_mojo")});
        Assertion.isTrue(rows==1, RPCErrorType.ErrorNoMoreSource, "Balance changed");
        user.setMojo(paid-paidUsed);
        user.setFreeMojo(free-freeUsed);
        if (old!=null) {
            old[m]=user.getMojo();
            old[f]=user.getFreeMojo();
        }
        if (paidUsed>0) RequestContext.addRewardLog(user.getId(),new RewardLog(GlobalType.mojo.id(),-paidUsed,RewardLogRequestType.DeltaReward,String.valueOf(user.getMojo())));
        if (freeUsed>0) RequestContext.addRewardLog(user.getId(),new RewardLog(GlobalType.freeMojo.id(),-freeUsed,RewardLogRequestType.DeltaReward,String.valueOf(user.getFreeMojo())));
        recordMojoSpend(-amount,user,true);
        CommonResponse.getUpdate(user.getId()).mojo=user.getMojoAndFreeMojo();
    }

    private void deltaMojo(int count, UserInfo uInfo, boolean isInActivity) {
        if (uInfo.getMojoAndFreeMojo() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        if (count > 0) {
            uInfo.setMojo(uInfo.getMojo() + count);
            RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.mojo.getId(), count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getMojo())));
        } else {
            // 首先扣除free_mojo,然后扣除mojo
            int freeMojo = uInfo.getFreeMojo();
            if (freeMojo + count >= 0) {
                uInfo.setFreeMojo(freeMojo + count);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.freeMojo.getId(), count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getFreeMojo())));
            } else {
                if (uInfo.getFreeMojo() <= 0) {
                    uInfo.setMojo(uInfo.getMojo() + count);
                    RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.mojo.getId(), count, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getMojo())));
                } else {
                    int deltaCount = uInfo.getFreeMojo() + count;
                    uInfo.setFreeMojo(0);
                    uInfo.setMojo(uInfo.getMojo() + deltaCount);
                    RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.freeMojo.getId(), count - deltaCount, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getFreeMojo())));
                    RequestContext.addRewardLog(uInfo.getId(), new RewardLog(GlobalType.mojo.getId(), deltaCount, RewardLogRequestType.DeltaReward, String.valueOf(uInfo.getMojo())));
                }
            }
            recordMojoSpend(count,uInfo,isInActivity);
        }
        AccountService.instance.update(uInfo);
        CommonResponse.get(uInfo.getId()).getMessage().getUpdate().mojo = uInfo.getMojoAndFreeMojo();
    }

    protected void recordMojoSpend(int count, UserInfo uInfo, boolean isInActivity) {
        if (isInActivity) {
            UserPromoteTaskActivityManager.instance.addUserPromoteTaskActivityScore(uInfo, UserPromoteActiveTaskType.payMojo, -count);
            AccumulateConsumeActivityManager.instance.consumeMojo(uInfo.getId(), -count);
            LoopMojoActivityService.instance.recordLoopMojo(uInfo.getId(), -count, ActivityType.LoopConsume);
            UserRealmTaskService.instance.recordLog(uInfo.getId(), RealmTaskType.UseMojo, -count);
            UserRealmExciteService.instance.recordUseMojo(uInfo.getId(), -count);
        }
        AllianceBountyActivityManager.instance.recordBounty(uInfo.getId(), GameEnums.allianceBountyTaskType.spendGold.id(), -count);
        EmergencyTrainingActivityService.instance.recordTask(uInfo.getId(), GameEnums.EmergencyTrainingTaskType.spendGold, -count);

        //黑五黄金消耗
        ConnectLineActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.MOJO_PAY.id(), -count);
        BigHitActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.MOJO_PAY.id(), -count);

        //新手活动合集
        AcClActivityService.instance.recordTaskProgress(uInfo.getId(), TaskTypeEnum.MOJO_PAY.id(), -count);
        BuildActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.MOJO_PAY, -count);
        ActivityService.instance.recordAnniCakeTask(uInfo.getId(), TaskTypeEnum.MOJO_PAY, -count);
        MonopolyService.instance.recordTask(uInfo.getId(), TaskTypeEnum.MOJO_PAY, -count);
        UraniumWishCardActivityService.instance.recordTask(uInfo.getId(), TaskTypeEnum.MOJO_PAY, -count);
        SurpriseBoxService.getInstance().recordTaskProgress(uInfo.getId(), TaskTypeEnum.MOJO_PAY, -count);
        ExpeditionWarPrepareService.instance.recordPrepareTask(uInfo.getId(), TaskTypeEnum.MOJO_PAY, -count);
    }

    private void deltaLuckCoin(int count, UserInfo uInfo) {
        if (uInfo.getLuckCoin() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setLuckCoin(uInfo.getLuckCoin() + count);
        AccountService.instance.update(uInfo);

        CommonResponse.getUpdate(uInfo.getId()).luckCoin = uInfo.getLuckCoin();
    }

    private void deltaCrystalCoin(int count, UserInfo uInfo) {
        if (uInfo.getCrystalCoin() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setCrystalCoin(uInfo.getCrystalCoin() + count);
        AccountService.instance.update(uInfo);

        CommonResponse.getUpdate(uInfo.getId()).crystalCoin = uInfo.getCrystalCoin();
    }

    public List<Reward> getReturnRewardByOff(List<Reward> rewards, float off) {
        List<Reward> result = new ArrayList<Reward>();
        for (Reward r : rewards) {
            int newCount = (int) (r.getCount() * off);
            result.add(new Reward(r.getId(), newCount));
        }
        return result;
    }

    public void giveRewardByOff(UserInfo user, List<Reward> rewards, float off) {
        List<Reward> pay = getReturnRewardByOff(rewards, off);
        giveRewards(user, pay);
    }

    private void deltaPrayerCard(int count, UserInfo uInfo) {
        if (uInfo.getPrayerCard() + count < 0) {
            AccountService.instance.update(uInfo);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        uInfo.setPrayerCard(uInfo.getPrayerCard() + count);
        AccountService.instance.update(uInfo);

        CommonResponse.getUpdate(uInfo.getId()).prayerCard = uInfo.getPrayerCard();
    }

    private void deltaPetSkill(UserInfo uInfo, int gid, int count, int level) {
        Assertion
                .isTrue(PetConfManager.getInstance().getPetSkillType(gid) == PetSkillType.passive, RPCErrorType.ErrorDataError, "user %d delta pet skill type=%d is active skill ", uInfo.getId(), gid);
        List<PetSkill> list = PetService.instance.getPassivePetSkills(uInfo.getId());
        if (count < 0) {
            List<PetSkill> delList = new ArrayList<PetSkill>();
            for (PetSkill skill : list) {
                if (skill.getLevel() == level) {
                    delList.add(skill);
                }
            }
            int tCount = 0 - count;
            Assertion.isTrue(delList.size() > tCount, "user [%d] del skill[%d] Level[%d] num not enough", uInfo.getId(), gid, level);
            for (int i = 0; i < tCount; i++) {
                PetService.instance.deletePetSkill(delList.get(i));
            }
        } else {
            for (int i = 0; i < count; i++) {
                PetService.instance.createPassivePetSkill(uInfo, gid, level);
            }
        }

    }

    private void deltaPetStamina(int count, UserInfo uInfo) {
        Pet pet = PetService.instance.getPet(uInfo.getId());
        if (pet == null) {
            return;
        }
        if (pet.getStamina() + count < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        pet.setStamina(pet.getStamina() + count);
        if (count > 0) {
            pet.setLastUpdateStaminaTime(Time.nowInt());
        }
        PetService.instance.updatePet(pet);
    }

    private void deltaPetXp(int count, UserInfo uInfo) {
        Pet pet = PetService.instance.getPet(uInfo.getId());
        if (pet == null) {
            return;
        }
        if (pet.getXp() + count < 0) {
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        PetService.instance.increasePetXp(uInfo, count);
    }

    private void deltaBadge(UserInfo uInfo, int gid, int count) {
        BadgeConf conf = BadgeConfManager.getBadgeLevelConf(gid, 0);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d add badge %d %d error", uInfo.getId(), gid, 0);
        UserBadgeItem badge = UserBadgeItemService.instance.getUserBadgeItem(uInfo.getId(), gid, 0);
        if (badge == null) {
            Assertion.isTrue(count > 0, "");
            badge = new UserBadgeItem();
            badge.setUserId(uInfo.getId());
            badge.setGid(gid);
            badge.setLevel(0);
            badge.setCount(count);
            UserBadgeItemService.instance.create(badge);
        } else {
            badge.setCount(badge.getCount() + count);
            Assertion.isTrue(badge.getCount() >= 0, "user [%d] badge[%d] [%d] num not enough", uInfo.getId(), gid, 0);
            if (badge.getCount() == 0) {
                UserBadgeItemService.instance.delete(badge);
            } else {
                UserBadgeItemService.instance.update(badge);
            }
        }
        if (count > 0) {
            UserBadgeBuffService.instance.checkUserBadgeBuffInit(uInfo.getId(), gid);
        }
    }
    
    /**
     * 生化医院营养液
     * @param count
     * @param uInfo
     */
    private void deltaZombieHospitalFluid(int count, UserInfo uInfo) {
        ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(uInfo.getId());
        if (hospital == null || hospital.getFluid() + count < 0) {
            ZombiePetService.instance.updateZombiePetHospital(hospital);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }
        hospital.setFluid(hospital.getFluid() + count);
        if (count > 0) {
            hospital.setLastUpdateFluidTime(Time.nowInt());
        }
        CommonResponse.getUpdate(uInfo.getId()).zombieHospitalFluid = hospital.getFluid();
        ZombiePetService.instance.updateZombiePetHospital(hospital);
    }

    
    private void deltaUserPopularity(UserInfo user,int count) {
    	UserPopularityNew popularity = PopularityService.instance.getCurrYearUserPopularityNew(user.getId());
        if (popularity == null) {
            popularity = PopularityService.instance.createUserPopularity(user.getId());
        }
        popularity.addPopularity(count);
    	PopularityService.instance.update(popularity);
    	if(user.hasAlliance()) {
            WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
            PopularityService.instance.refreshAlliancePopularity(user.getAllianceId());
            PopularityService.instance.sendAllianceReward(user.getAllianceId());
    	}
    	
    	CommonResponse.getUpdate(user.getId()).userInfo = ViewService.instance.createSimpleUserInfoView(user.getId());;
    }
    
    public void removeOrClearReward(UserInfo uInfo, int gid, int count, int level) {
        try {
            if (count == 0) {
                return;
            }
            int tCount = 0;
            if (gid == GlobalType.luckCoin.id()) {
                tCount = uInfo.getLuckCoin() - count < 0 ? uInfo.getLuckCoin() : count;
                deltaLuckCoin(-tCount, uInfo);
            } else if (gid == GlobalType.crystalCoin.id()) {
                tCount = uInfo.getCrystalCoin() - count < 0 ? uInfo.getCrystalCoin() : count;
                deltaCrystalCoin(-tCount, uInfo);
            } else if (gid == GlobalType.prayerCard.id()) {
                tCount = uInfo.getPrayerCard() - count < 0 ? uInfo.getPrayerCard() : count;
                deltaPrayerCard(-tCount, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -tCount, String.valueOf(uInfo.getPrayerCard())));
            } else if (gid == GlobalType.alliancePoint.id()) {
                if (uInfo.hasAlliance()) {
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(uInfo.getAllianceId());
                    tCount = alliance.getScore() - count < 0 ? alliance.getScore() : count;
                    int newScore = AllianceService.instance.changeAlliancePoint(uInfo.getAllianceId(), -tCount);
                    RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count, String.valueOf(newScore), "aid_" + uInfo.getAllianceId()));
                } else {
                    AllianceService.instance.addWasterAlliPointLog(uInfo.getId(), -count);
                }
            } else if (gid == GlobalType.food.id()) {
            	long removeCnt = uInfo.getTotalRes(GlobalType.food) - count < 0 ? uInfo.getTotalRes(GlobalType.food) : count;
                deltaFoods(-removeCnt, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -(int) removeCnt, String.valueOf(uInfo.getTotalRes(GlobalType.food)), String.valueOf(-removeCnt)));
            } else if (gid == GlobalType.oil.id()) {
            	long removeCnt = uInfo.getTotalRes(GlobalType.oil) - count < 0 ? uInfo.getTotalRes(GlobalType.oil) : count;
                deltaOil(-removeCnt, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -(int) removeCnt, String.valueOf(uInfo.getTotalRes(GlobalType.oil)), String.valueOf(-removeCnt)));
            } else if (gid == GlobalType.rareEarth.id()) {
            	long removeCnt = uInfo.getTotalRes(GlobalType.rareEarth) - count < 0 ? uInfo.getTotalRes(GlobalType.rareEarth) : count;
                deltaRareEarth(-removeCnt, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -(int) removeCnt, String.valueOf(uInfo.getTotalRes(GlobalType.rareEarth)), String.valueOf(-removeCnt)));
            }else if (gid == GlobalType.itemMagicCrystal.id()) {
            	 int removeCount = uInfo.getMagicCrystal() - count < 0 ? uInfo.getMagicCrystal() : count;
            	 deltaMagicCrystal(-removeCount, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -removeCount, String.valueOf(uInfo.getMagicCrystal())));
            }  else if (gid == GlobalType.iron.id()) {
            	long removeCnt = uInfo.getTotalRes(GlobalType.iron) - count < 0 ? uInfo.getTotalRes(GlobalType.iron) : count;
                deltaIron(-removeCnt, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -(int) removeCnt, String.valueOf(uInfo.getTotalRes(GlobalType.iron)), String.valueOf(-removeCnt)));
            } else if (gid == GlobalType.highEnergeOre.id()) {
            	int removeCount = uInfo.getHighEnergeOre() - count < 0 ? uInfo.getHighEnergeOre() : count;
                deltaHighEnergeOre(-removeCount, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -removeCount, String.valueOf(uInfo.getHighEnergeOre())));
            } else if (gid == GlobalType.beck.id()) {
            	int removeCount = uInfo.getBeck() - count < 0 ? uInfo.getBeck() : count;
                deltaBeck(-removeCount, uInfo);
            } else if(gid == GlobalType.zcoin.id()){
            	int removeCount = uInfo.getZcoin() - count < 0 ? uInfo.getZcoin() : count;
                deltaZcoin(-removeCount,uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -removeCount, String.valueOf(uInfo.getZcoin())));
            } else if(gid == GlobalType.pcoin.id()){
           	 int removeCount = uInfo.getPcoin() - count < 0 ? uInfo.getPcoin() : count;
                deltaPcoin(-removeCount,uInfo);
            } else if (gid == GlobalType.endlessCoin.id()) {
            	int removeCount = uInfo.getEndlessCoin() - count < 0 ? uInfo.getEndlessCoin() : count;
                deltaEndlessCoin(-removeCount, uInfo);
            } else if (gid == GlobalType.mojo.id()) {
            	 int oldMojo = uInfo.getMojoAndFreeMojo();
                 tCount = oldMojo - count < 0 ? oldMojo : count;
                 deltaMojo(-tCount, uInfo, false);
            } else if (gid == GlobalType.freeMojo.id()) {
            	int oldMojo = uInfo.getMojoAndFreeMojo();
                tCount = oldMojo - count < 0 ? oldMojo : count;
                deltaFreeMojo(-tCount, uInfo, false);
            } else if (gid == GlobalType.xp.id()) {
            	 tCount = uInfo.getXp() - count < 0 ? uInfo.getXp() : count;
                 deltaXp(-tCount, uInfo);
            } else if (gid == GlobalType.stamina.id()) {
            	  tCount = uInfo.getStamina() - count < 0 ? uInfo.getStamina() : count;
                  deltaStamina(-tCount, uInfo);
            } else if (gid == GlobalType.allianceScore.id()) {
            	UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(uInfo.getId());
                tCount = donateInfo.getScore() - count < 0 ? donateInfo.getScore() : count;
                deltaAllianceScore(-tCount, uInfo);
            } else if (gid == GlobalType.militaryXp.id()) {
            	tCount = uInfo.getMilitaryXp() - count < 0 ? uInfo.getMilitaryXp() : count;
                deltaMilitaryXp(-tCount, uInfo);
            } else if (gid == GlobalType.guardianXp.id()) {
            	tCount = uInfo.getGuardianXp() - count < 0 ? uInfo.getGuardianXp() : count;
                deltaGuardianXp(-tCount, uInfo);
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, -tCount, String.valueOf(uInfo.getGuardianXp())));
            } else if (gid == GlobalType.refugee.id()) {
                RefugeeService.instance.deltaRefugee(-count, uInfo);
            } else if (ConfigManager.getInstance().getItemConfMap().containsKey(gid)) {
            	 if (gid == GlobalType.itemWarHorn.id() && level != ItemInfo.DefaultLevel) {
                     ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(gid, level);
                     int i = GameUtility.convertStringToList(conf.getEffectValue2(), Integer.class).get(1) * count;
                     ItemInfo itemInfo = ItemService.instance.getItem(uInfo.getId(), gid, ItemInfo.DefaultLevel);
                     tCount = itemInfo.getCount() - i < 0 ? itemInfo.getCount() : i;
                     this.deltaItem(uInfo, gid, -tCount, ItemInfo.DefaultLevel);
                 } else {
                     ItemInfo itemInfo = ItemService.instance.getItem(uInfo.getId(), gid, level);
                     tCount = itemInfo.getCount() - count < 0 ? itemInfo.getCount() : count;
                     deltaItem(uInfo, gid, -tCount, level);
                 }
            } else if (ConfigManager.getInstance().getEquipConfMap().containsKey(gid)) {
            //    deltaEquip(uInfo, gid, count, level);
            } else if (ConfigManager.getInstance().getMaterialConfMap().containsKey(gid)) {
            	 MaterialInfo material = MaterialService.instance.findMaterial(uInfo.getId(), gid, level);
                 if (material != null) {
                     tCount = material.getCount() - count < 0 ? material.getCount() : count;
                 }
                 deltaMaterial(uInfo, gid, -tCount, level);
            } else if (GlobalType.isActivityItem(gid)) {
            	ItemInfo itemInfo = ItemService.instance.getItem(uInfo.getId(), gid, level);
            	if(itemInfo != null) {
                    tCount = itemInfo.getCount() - count < 0 ? itemInfo.getCount() : count;
            	}
                deltaItem(uInfo, gid, -tCount, level);
            } else if (PetConfManager.getInstance().isPetSkill(gid)) {
            	 List<PetSkill> list = PetService.instance.getPassivePetSkills(uInfo.getId());
                 List<PetSkill> delList = new ArrayList<PetSkill>();
                 for (PetSkill skill : list) {
                     if (skill.getLevel() == level) {
                         delList.add(skill);
                     }
                 }
                 tCount = delList.size() - count < 0 ? delList.size() : count;
                 deltaPetSkill(uInfo, gid, -tCount, level);
            } else if (gid == GlobalType.petStamina.id()) {
            	 Pet pet = PetService.instance.getPet(uInfo.getId());
                 if (pet == null) {
                     return;
                 }
                 tCount = pet.getStamina() - count < 0 ? pet.getStamina() : count;
                 deltaPetStamina(-tCount, uInfo);
            } else if (gid == GlobalType.petXp.id()) {
            	Pet pet = PetService.instance.getPet(uInfo.getId());
                if (pet == null) {
                    return;
                }
                tCount = pet.getXp() - count < 0 ? pet.getXp() : count;
                deltaPetXp(-tCount, uInfo);
            } else if (BadgeConfManager.isBadgeItem(gid)) {
            	UserBadgeItem badge = UserBadgeItemService.instance.getUserBadgeItem(uInfo.getId(), gid, 0);
                if (badge == null) {
                    return;
                }
                tCount = badge.getCount() - count < 0 ? badge.getCount() : count;
                deltaBadge(uInfo, gid, -tCount);
            } else if (ConfigManager.getInstance().getHeroConfMap().containsKey(gid)) {
//                deltaHero(uInfo, gid, count);
            }else if(ConfigManager.getInstance().getHeroSkillConfMap().containsKey(gid)){ 
            	 HeroSkillInfo heroSkill = HeroService.instance.getHeroSkillInBag(uInfo, gid);
            	 if (heroSkill == null) {
                  	return;
                  }
            	 tCount = heroSkill.getCount() - count < 0 ? heroSkill.getCount() : count;
                deltaHeroSkill(uInfo, gid, -tCount);
            }else if (ConfigManager.getInstance().getDiamondConfMap().containsKey(gid)) {
            	 DiamondInfo diamond = EquipService.instance.findDiamond(uInfo.getId(), gid, level);
            	 if (diamond == null) {
                 	return;
                 }
            	 tCount = diamond.getCount() - count < 0 ? diamond.getCount() : count;
                deltaDiamond(uInfo, gid, -tCount, level);
            } else if (gid == GlobalType.zombieHospitalFluid.id()) {
            	ZombiePetHospital hospital = ZombiePetService.instance.getZombiePetHospital(uInfo.getId());
                if (hospital == null) {
                	return;
                }
            	tCount = hospital.getFluid() - count < 0 ? hospital.getFluid() : count;
                deltaZombieHospitalFluid(-tCount, uInfo);
            } else if (gid == GlobalType.aozCoin.id()) {
                int oldAOZCoin = uInfo.getAOZCoinAndFreeAOZCoin();
                tCount = oldAOZCoin - count < 0 ? oldAOZCoin : count;
                deltaAOZCoin(-tCount, uInfo, false);
                // RequestContext.addOperateMojoLog(uInfo,
                // uInfo.getFlameAndFreeFlame() - oldFlame);
            } else if (gid == GlobalType.freeAozCoin.id()) {
                int oldAOZCoin = uInfo.getAOZCoinAndFreeAOZCoin();
                tCount = oldAOZCoin - count < 0 ? oldAOZCoin : count;
                deltaFreeAOZCoin(-tCount, uInfo, false);
                // RequestContext.addOperateMojoLog(uInfo,
                // uInfo.getFlameAndFreeFlame() - oldFlame);
            } else if (gid == GlobalType.gmAozCoin.id()) {
                int oldAOZCoin = uInfo.getAOZCoinAndFreeAOZCoin();
                tCount = oldAOZCoin - count < 0 ? oldAOZCoin : count;
                deltaGmAOZCoin(-tCount, uInfo, false);
                // RequestContext.addOperateMojoLog(uInfo,
                // uInfo.getFlameAndFreeFlame() - oldFlame);
            } else if (ConfigManager.getInstance().getDecoConfMap().containsKey(gid)) {
                DecorateItem dItem = DecorateService.instance.getDecorateItem(uInfo.getId(), gid, level);
                if (dItem != null) {
                    tCount = dItem.getCount() - count < 0 ? dItem.getCount() : count;
                    deltaDecorateItem(uInfo, gid, level, -tCount, true);
                }
            } else if (gid == GlobalType.UnrivaledTalent.id()) {
                UserUnrivaledChallenge challenge = UserNewMiniGameService.instance.getOrCreateUnrivaledChallenge(uInfo.getId());
                tCount = Math.min(challenge.getTalentPoint(), count);
                deltaUnrivaledTalent(uInfo, -tCount);
            } else {
                throw RPCExceptions.unknow("reward error : " + gid + " , level: " + level + " count" + count);
            }
            if (gid != GlobalType.mojo.id() && gid != GlobalType.freeMojo.id() && gid != GlobalType.food.id() && gid != GlobalType.oil.id() && gid != GlobalType.rareEarth.id()
                    && gid != GlobalType.iron.id() && gid != GlobalType.militaryXp.id() && gid != GlobalType.guardianXp.id() && gid != GlobalType.allianceScore.id()
                    && gid != GlobalType.alliancePoint.id() && gid != GlobalType.zcoin.id() && gid != GlobalType.highEnergeOre.id() && gid != GlobalType.itemMagicCrystal.id()
                    && gid != GlobalType.aozCoin.id() && gid != GlobalType.freeAozCoin.id() && gid != GlobalType.gmAozCoin.id()) {
                RequestContext.addRewardLog(uInfo.getId(), new RewardLog(gid, level, count));
            }

            OperateLogService.instance.logRes(uInfo.getId(), gid);
        } catch (RPCError e) {
            e.setDetails("reward error : " + "type:" + gid + ",count:" + count + ",level:" + level);
            throw e;
        }

    }

    public static Reward multiRewardCount(Reward reward, int multi) {
        return new Reward(reward.getId(), reward.getLevel(), reward.getCount() * multi);
    }
    
   

}
