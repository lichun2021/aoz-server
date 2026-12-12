package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.ReviewPopAction;
import com.camelgames.doomsdayserver.ServerEnums.ReviewPopType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.UserReviewPop;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ReviewPopConditionConf;
import com.camelgames.doomsdayserver.configs.ReviewPopConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class UserReviewPopService {

    public static UserReviewPopService instance;

    protected GameStorageManager storageManager;

    public UserReviewPopService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserReviewPop userReviewPop) {
        this.storageManager.create(userReviewPop);
    }

    public void delete(UserReviewPop userReviewPop) {
        this.storageManager.delete(userReviewPop);
    }

    public void update(UserReviewPop userReviewPop) {
        this.storageManager.update(userReviewPop);
    }

    public List<UserReviewPop> findByOwnerId(long userId) {
        return this.storageManager.query(UserReviewPop.class, userId);
    }

    public UserReviewPop findUserReviewPop(long userId, int gid) {
        List<UserReviewPop> pops = this.findByOwnerId(userId);
        for (UserReviewPop pop : pops) {
            if (pop.getGid() == gid) {
                if (pop.needClear()) {
                    pop.clear();
                    this.update(pop);
                }
                return pop;
            }
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        List<UserReviewPop> pops = this.findByOwnerId(user.getId());
        Map<Integer, UserReviewPop> popMap = Maps.newHashMap();
        for (UserReviewPop pop : pops) {
            popMap.put(pop.getGid(), pop);
        }

        for (ReviewPopConditionConf conf : ConfigManager.getInstance().getReviewPopConditionConfMap().values()) {
            if (conf.isOpen() && !popMap.containsKey(conf.getId())) {
                UserReviewPop pop = new UserReviewPop();
                pop.setUserId(user.getId());
                pop.setGid(conf.getId());
                this.create(pop);
            }
        }

        popUp(user);
    }

    public void popUp(UserInfo user) {
        if (LoginChannelService.instance.isTaiQiChannel(user.getId()))
            return;
        if (Time.isSameDay(Time.nowLong(), user.getCreateTime() * 1000)) {
            return;
        }

        List<UserReviewPop> pops = this.findByOwnerId(user.getId());

        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        if (userInfoExt == null || userInfoExt.getReviewPopType() == ReviewPopType.Vote) {
            return;
        }
        if (userInfoExt.getReviewPopType() == ReviewPopType.RejectTemp && Time.isSameDay(Time.nowLong(), userInfoExt.getReviewPopTime())) {
            return;
        }

        for (UserReviewPop pop : pops) {
            if (pop.isValid()) {
                ViewService.instance.sendGetReviewPopTypeResponse(pop);
                break;
            }
        }
    }

    private boolean isVote(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext != null) {
            ext.checkAndResetPop();
            AccountExtService.instance.update(ext);

            if (ext.getReviewPopType() != ReviewPopType.Vote) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                if (ext.getReviewPopTime() != 0 && !Time.isSameDay(ext.getReviewPopTime(), user.getCreateTime() * 1000)) {
                    return SSOService.instance.isReviewPop(userId);
                }
            }
        }
        return true;
    }

    /**
     * 1、 首次击杀指定等级或更高等级的怪物 帐号创建第二天开始，第一次达成满足首杀{para}指定等级或以上等级的怪物时
     * 比如：para字段为10，玩家第一天已经首杀过10级怪物
     * ，第二天开始首杀了11级怪物，则11级怪物也弹板。如果玩家第一天最高只杀到7级怪物，则第二天开始首杀了8级
     * 、9级怪物都不弹板，直至杀死10级怪物为止才弹板
     */
    public void recordFirstKillMonster(long userId, int level, List<Reward> normalReward, List<Reward> extraRewards, List<Reward> firstKillReward, List<Reward> activityReward) {
        try {
            UserReviewPop pop = this.findUserReviewPop(userId, ReviewPopAction.FirstKillMonster.id());
            if (pop == null)
                return;

            ReviewPopConditionConf condition = ConfigManager.getInstance().getReviewPopConditionConfMap().get(ReviewPopAction.FirstKillMonster.id());
            if (!condition.isOpen())
                return;

            int newLevel = level + 1;
            if (newLevel < condition.getParam())
                return;

            if (pop.getDailyCount() >= condition.getDailyCount() || pop.getTotalCount() >= condition.getTotalCount())
                return;

            if (isVote(userId))
                return;

            List<Reward> rewards = Lists.newArrayList();
            rewards = RewardUtil.combine(rewards, normalReward);
            rewards = RewardUtil.combine(rewards, extraRewards);
            rewards = RewardUtil.combine(rewards, firstKillReward);
            rewards = RewardUtil.combine(rewards, activityReward);

            pop.setValue1(String.valueOf(newLevel));
            pop.setValue2(RewardUtil.to(rewards));

            pop.addReviewPopCount();
            this.update(pop);

            ViewService.instance.sendGetReviewPopTypeResponse(pop);
        } catch (Exception e) {
            LoggerService.error("recordFirstKillMonster eror " + e.getMessage());
        }
    }

    /**
     * 2、城堡升到指定等级或更高等级 帐号创建第二天开始，第一次达成满足城堡升级到{para}等级或以上等级时
     */
    public void recordCityLevelUp(long userId, int level) {
        try {
            UserReviewPop pop = this.findUserReviewPop(userId, ReviewPopAction.CityLevelUp.id());
            if (pop == null)
                return;

            ReviewPopConditionConf condition = ConfigManager.getInstance().getReviewPopConditionConfMap().get(ReviewPopAction.CityLevelUp.id());
            if (!condition.isOpen())
                return;

            int newLevel = level + 1;
            if (newLevel < condition.getParam())
                return;

            if (pop.getDailyCount() >= condition.getDailyCount() || pop.getTotalCount() >= condition.getTotalCount() || newLevel >= 15)
                return;

            if (isVote(userId))
                return;

            pop.setValue1(String.valueOf(newLevel));

            pop.addReviewPopCount();
            this.update(pop);

            ViewService.instance.sendGetReviewPopTypeResponse(pop);
        } catch (Exception e) {
            LoggerService.error("recordCityLevelUp eror " + e.getMessage());
        }
    }

    /**
     * 3、成功进攻其他玩家城堡并掠夺到了指定分数{para}或更高的资源总量 帐号创建第二天开始， 第一次达成满足抢夺资源总分数达到{para}时
     * 注意：集结进攻也算，但是比如是自己分到的那一部分资源分数达到指定分数。
     */
    public void recordAttackVictory(long userId, Map<Long, PvpUser> attackerMap, Map<Long, PvpUser> defenderMap, Map<Integer, Integer> totalRobRes) {
        try {
            if (defenderMap.keySet().size() == 0)
                return;
            long firstDefenderId = Lists.newArrayList(defenderMap.keySet()).get(0);
            WorldUser firstDefender = WorldUserManager.getInstance().getUserRead(firstDefenderId);
            if (firstDefender == null)
                return;

            UserReviewPop pop = this.findUserReviewPop(userId, ReviewPopAction.AttackVictory.id());
            if (pop == null)
                return;

            ReviewPopConditionConf condition = ConfigManager.getInstance().getReviewPopConditionConfMap().get(ReviewPopAction.AttackVictory.id());
            if (!condition.isOpen())
                return;

            if (pop.getDailyCount() >= condition.getDailyCount() || pop.getTotalCount() >= condition.getTotalCount())
                return;

            List<Integer> selfResource = attackerMap.get(userId).getResource();
            int score = 0;
            for (int index = 0; index < selfResource.size(); index += 2) {
                int resGid = selfResource.get(index);
                int resNum = selfResource.get(index + 1);
                score += ReviewPopConfManager.instance.calcResourceScore(resGid, resNum);
            }
            if (score < condition.getParam())
                return;

            if (isVote(userId)){
                return;
            }

            pop.addReviewPopCount();
            pop.setValue1(firstDefender.getName());
            pop.setValue2(GameUtility.parseTypeCountMapToString(totalRobRes));
            pop.setValue3(GameUtility.convertListToString(selfResource));

            this.update(pop);

            ViewService.instance.sendGetReviewPopTypeResponse(pop);
        } catch (Exception e) {
            LoggerService.error("recordAttackVictory eror " + e.getMessage());
        }
    }

    /**
     * 4、成功防守其他玩家的进攻并击杀了指定分数{para}或更高的兵力分数总值
     * 帐号创建第二天开始，第一次达成满足防守时击败敌人兵力总分达到{para}指定数目时
     * 注意：盟友协防也算，只计算对方总损失兵力，不论是不是自己的部队杀的。
     */
    public void recordDefenceVictory(long userId, Map<Long, PvpUser> attackerMap, Map<Long, PvpUser> defenderMap) {
        try {
            if (attackerMap.keySet().size() == 0)
                return;
            long firstAttackerId = Lists.newArrayList(attackerMap.keySet()).get(0);
            WorldUser firstAttacker = WorldUserManager.getInstance().getUserRead(firstAttackerId);
            if (firstAttacker == null)
                return;

            UserReviewPop pop = this.findUserReviewPop(userId, ReviewPopAction.DefenceVictory.id());
            if (pop == null)
                return;

            ReviewPopConditionConf condition = ConfigManager.getInstance().getReviewPopConditionConfMap().get(ReviewPopAction.DefenceVictory.id());
            if (!condition.isOpen())
                return;

            if (pop.getDailyCount() >= condition.getDailyCount() || pop.getTotalCount() >= condition.getTotalCount())
                return;

            int score = 0;
            for (PvpUser pvpUser : defenderMap.values()) {
                for (Entry<Integer, Integer> ent : pvpUser.getKills().entrySet()) {
                    WarriorConf warriorConf = ConfigManager.getInstance().getWarriorConfMap().get(ent.getKey());
                    if (warriorConf != null) {
                        int soliderLevel = warriorConf.getLevel();
                        int soliderPopulation = WarriorConfManager.getInstance().getWarriorPopulation(ent.getKey()) * ent.getValue();
                        score += ReviewPopConfManager.instance.calcSoliderScore(soliderLevel, soliderPopulation);
                    }
                }
            }
            if (score < condition.getParam())
                return;

            if (isVote(userId))
                return;

            pop.addReviewPopCount();
            pop.setValue1(firstAttacker.getName());
            pop.setValue2(JSON.toJSONString(attackerMap));
            pop.setValue3(JSON.toJSONString(defenderMap));

            this.update(pop);

            ViewService.instance.sendGetReviewPopTypeResponse(pop);
        } catch (Exception e) {
            LoggerService.error("recordDefenceVictory eror " + e.getMessage());
        }
    }

}
