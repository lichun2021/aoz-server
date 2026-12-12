package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.OpenServerActType;
import com.camelgames.doomsdayserver.GameEnums.OpenServerStarType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserRefugee;
import com.camelgames.doomsdayserver.bean.activity.common.OpenServerActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenServerActivityConf.OpenServerActivityRuleConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityFlag;
import com.camelgames.doomsdayserver.bean.activity.user.UserOpenServerActivityStar;
import com.camelgames.doomsdayserver.bean.mail.OpenServerActivityMail;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ProsperConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.common.OpenServerActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class OpenServerActivityService {

    public static OpenServerActivityService instance;

    protected GameStorageManager storageManager;

    public OpenServerActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createStar(UserOpenServerActivityStar star) {
        this.storageManager.create(star);
    }

    public void updateStar(UserOpenServerActivityStar star) {
        this.storageManager.update(star);
    }

    public void createFlag(UserOpenServerActivityFlag flag) {
        this.storageManager.create(flag);
    }

    public void updateFlag(UserOpenServerActivityFlag flag) {
        this.storageManager.update(flag);
    }

    public List<UserOpenServerActivityStar> findAllStars(long userId) {
        return this.storageManager.query(UserOpenServerActivityStar.class, userId);
    }

    public List<UserOpenServerActivityFlag> findAllFlags(long userId) {
        return this.storageManager.query(UserOpenServerActivityFlag.class, userId);
    }

    public List<UserOpenServerActivityStar> findStars(long userId, long activityId) {
        List<UserOpenServerActivityStar> ret = Lists.newArrayList();
        List<UserOpenServerActivityStar> list = this.storageManager.query(UserOpenServerActivityStar.class, userId);
        for (UserOpenServerActivityStar l : list) {
            if (l.getActivityId() == activityId) {
                ret.add(l);
            }
        }
        return ret;
    }

    public UserOpenServerActivityStar findStar(long userId, long activityId, OpenServerActivityRuleConf rule) {
        if (rule != null) {
            List<UserOpenServerActivityStar> list = this.storageManager.query(UserOpenServerActivityStar.class, userId);
            for (UserOpenServerActivityStar l : list) {
                if (l.getActivityId() == activityId && l.getGid() == rule.getGid() && l.getLevel() == rule.getLevel()) {
                    return l;
                }
            }
        }
        return null;
    }

    public UserOpenServerActivityFlag findFlag(long userId, long activityId) {
        List<UserOpenServerActivityFlag> list = this.storageManager.query(UserOpenServerActivityFlag.class, userId);
        for (UserOpenServerActivityFlag l : list) {
            if (l.getActivityId() == activityId)
                return l;
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        OpenServerActivityConf currentAct = OpenServerActivityManager.instance.getActByCreateTime(user.getCreateTime());
        if (currentAct != null) {
            long now = Time.nowLong();
            for (OpenServerActivityRuleConf rule : currentAct.getRulesList()) {
                UserOpenServerActivityStar star = this.findStar(user.getId(), currentAct.getId(), rule);
                if (star == null) {
                    star = new UserOpenServerActivityStar();
                    star.setUserId(user.getId());
                    star.setActivityId(currentAct.getId());
                    star.setGid(rule.getGid());
                    star.setLevel(rule.getLevel());
                    star.setEnterTime(now);
                    this.createStar(star);
                } else {
                    if (!star.isFinish() && star.getTarget() >= rule.getCount() && rule.getGid() == OpenServerActType.DefeatMonstersandRuins.id() && rule.getLevel() == OpenServerStarType.Two.id()) {
                        star.setRewardTime(Time.nowInt());
                        finishSingleStar(user.getId(), star, rule);
                        this.updateStar(star);
                    }
                }
            }

            UserOpenServerActivityFlag flag = this.findFlag(user.getId(), currentAct.getId());
            if (flag == null) {
                flag = new UserOpenServerActivityFlag();
                flag.setUserId(user.getId());
                flag.setActivityId(currentAct.getId());
                flag.setEnterTime(now);
                this.createFlag(flag);
            }

            this.recordCityLevel(user.getId());
            this.recordGatherResourceStarTroopQueue(user.getId());
            this.recordTopUpAndGiftpacksStar1(user.getId());
            this.recordTopUpAndGiftpacksStar2(user.getId());
            this.recordTopUpAndGiftpacksStar3(user.getId());
            this.recordActivateVIPAndMonthlyCardStar2(user.getId());
            this.recordActivateVIPAndMonthlyCardStar3(user.getId());
            this.recordHeroStar1And3(user.getId(), OpenServerStarType.One);
            this.recordHeroStar1And3(user.getId(), OpenServerStarType.Three);
            this.recordHeroStar2(user.getId());

            finishAllStar(user.getId());
        }
    }

    public OpenServerActivityConf getCurrentValidAct(long userId) {
        List<UserOpenServerActivityFlag> list = this.storageManager.query(UserOpenServerActivityFlag.class, userId);
        if (list.size() > 0) {
            Collections.sort(list, new Comparator<UserOpenServerActivityFlag>() {
                @Override
                public int compare(UserOpenServerActivityFlag o1, UserOpenServerActivityFlag o2) {
                    return Long.compare(o2.getActivityId(), o1.getActivityId());
                }
            });
            UserOpenServerActivityFlag flag = list.get(0);
            OpenServerActivityConf currentAct = OpenServerActivityManager.instance.getActById(flag.getActivityId());
            if (currentAct != null && flag.getEnterTime() + currentAct.getFinishHour() * Time.Hour >= Time.nowLong() && !flag.finish()) {
                return currentAct;
            }
        }
        return null;
    }

    /**
     * 主城等级（City Level）
     * 
     * 第1颗星：主城等级达到$0级
     * 
     * 第2颗星：主城等级达到$1级
     * 
     * 第3颗星：主城等级达到$2级
     */
    public void recordCityLevel(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        int levelAddOne = CityService.instance.getCityLevel(userId);
        for (OpenServerStarType starIdx : OpenServerStarType.values()) {
            OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.CityLevel, starIdx);
            UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
            if (star != null && !star.isFinish()) {
                star.setTarget(Math.min(levelAddOne, rule.getCount()));
                if (star.getTarget() >= rule.getCount()) {
                    star.setRewardTime(Time.nowInt());
                    finishSingleStar(userId, star, rule);
                }
                this.updateStar(star);
            }
        }
        finishAllStar(userId);
    }

    /**
     * 怪物和遗迹（Defeat Monsters and Ruins）
     * 
     * 第1颗星：成功击败$0级怪物
     * 
     * 第2颗星：和盟友一起探险，成功通过远古遗迹第$1层
     * 
     * 第3颗星：累积击败$2次任意等级的怪物
     */
    public void recordDefeatMonstersandRuins1(long userId, int level) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.DefeatMonstersandRuins, OpenServerStarType.One);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            int newTarget = Math.min(rule.getCount(), Math.max(star.getTarget(), level + 1));
            star.setTarget(newTarget);
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
            }
            this.updateStar(star);
        }
        recordDefeatMonstersandRuins3(userId);
    }

    public void recordDefeatMonstersandRuins2(long userId, int reachLevel) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.DefeatMonstersandRuins, OpenServerStarType.Two);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            int newTarget = Math.min(rule.getCount(), Math.max(star.getTarget(), reachLevel + 1));
            star.setTarget(newTarget);
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
            }
            this.updateStar(star);
        }
        finishAllStar(userId);
    }

    private void recordDefeatMonstersandRuins3(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.DefeatMonstersandRuins, OpenServerStarType.Three);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            star.setTarget(Math.min(rule.getCount(), star.getTarget() + 1));
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
            }
            this.updateStar(star);
        }
        finishAllStar(userId);
    }

    /**
     * 资源采集（Gather Resource）
     * 
     * 第1颗星：在大地图的粮田中累积采集$0粮食
     * 
     * 第2颗星：在大地图的木场中累积采集$1木材
     * 
     * 第3颗星：将可同时出征的队列提升到2队或更多，便于更快的采集资源
     */
    public void recordGatherResourceWoodOrFood(long userId, int farmGid, int farmRes) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = null;
        if (farmGid == GlobalType.food.id()) {
            rule = currentAct.getRule(OpenServerActType.GatherResource, OpenServerStarType.One);
        } else if (farmGid == GlobalType.oil.id()) {
            rule = currentAct.getRule(OpenServerActType.GatherResource, OpenServerStarType.Two);
        }
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            star.setTarget(Math.min(rule.getCount(), star.getTarget() + farmRes));
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
            }
            this.updateStar(star);
        }
        finishAllStar(userId);
    }

    public void recordGatherResourceStarTroopQueue(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        int max = TroopService.instance.getTroopQueueMaxNum(userId);
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.GatherResource, OpenServerStarType.Three);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            star.setTarget(Math.min(rule.getCount(), Math.max(star.getTarget(), max)));
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
            }
            this.updateStar(star);
        }
        finishAllStar(userId);
    }

    /**
     * 充值和礼包（Top-Up and Giftpacks）
     * 
     * 第1颗星：成功充值任意金额
     * 
     * 第2颗星：成功购买新领主超值礼包和新领主豪华礼包
     * 
     * 第3颗星：累积充值达到$0数量宝石（月卡及充值额外赠送宝石不算在内）
     * 
     * 注意：这里的第2颗星可能需要服务器额外记录字段，记录下该角色是否购买了指定的这两个长期礼包
     */
    public void recordTopUpAndGiftpacksStar1(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.TopUpAndGiftpacks, OpenServerStarType.One);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            if (PaymentService.instance.isPaid(userId)) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
                this.updateStar(star);
            }
        }
        finishAllStar(userId);
    }

    public void recordTopUpAndGiftpacksStar2(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.TopUpAndGiftpacks, OpenServerStarType.Two);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            List<Integer> needGids = Lists.newArrayList(1342177701, 1342177702);
            List<Integer> packageGids = this.storageManager.getDbTool().getJdbcTemplate().queryForList("select distinct gid from payment_record where user_id=" + userId, Integer.class);
            if (packageGids.containsAll(needGids)) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
                this.updateStar(star);
            }
        }
        finishAllStar(userId);
    }

    public void recordTopUpAndGiftpacksStar3(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.TopUpAndGiftpacks, OpenServerStarType.Three);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            int totalMojo = this.storageManager.getDbTool().getJdbcTemplate().queryForInt("select sum(mojo) from payment_record where user_id=" + userId);
            int newTarget = Math.min(rule.getCount(), Math.max(totalMojo, star.getTarget()));
            star.setTarget(newTarget);
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
                this.updateStar(star);
            }
        }
        finishAllStar(userId);
    }

    /**
     * VIP和月卡特权（Activate VIP and Monthly Card）
     * 
     * 第1颗星：使用一次VIP卡，激活VIP特权
     * 
     * 第2颗星：使用VIP点数道具，将VIP等级提高至$0级
     * 
     * 第3颗星：玩家繁荣度达到$1级
     * 
     * 注意：这里第1颗星只要激活一次就算完成，可以领取奖励，后续活动倒计时内哪怕vip到期了，这颗星也不会消失
     */
    public void recordActivateVIPAndMonthlyCardStar1(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.ActivateVIPAndMonthlyCard, OpenServerStarType.One);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            star.setTarget(star.getTarget() + 1);
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
            }
            this.updateStar(star);
        }
        finishAllStar(userId);
    }

    public void recordActivateVIPAndMonthlyCardStar2(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.ActivateVIPAndMonthlyCard, OpenServerStarType.Two);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            int vipLevel = UserVipService.instance.getVipLevel(userId) + 1;
            star.setTarget(Math.min(rule.getCount(), Math.max(star.getTarget(), vipLevel)));
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
            }
            this.updateStar(star);
        }
        finishAllStar(userId);
    }

    public void recordActivateVIPAndMonthlyCardStar3(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.ActivateVIPAndMonthlyCard, OpenServerStarType.Three);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            UserRefugee refugee = RefugeeService.instance.findRefugee(userId);
            int prosperLevel = ProsperConfManager.instance.getProsperLevel(refugee.getCount());
            if (prosperLevel < rule.getCount()) {
                return;
            }
            star.setRewardTime(Time.nowInt());
            finishSingleStar(userId, star, rule);
            this.updateStar(star);
            finishAllStar(userId);
        }
    }

    /**
     * 第一颗星 拥有1个x级英雄：只要玩家至少拥有1个≥x级的英雄即可完成任务
     * 
     * 第二颗星 拥有1个x星英雄：只要玩家至少拥有1个≥x星的英雄即可完成任务
     * 
     * 第三颗星 拥有1个x级英雄：只要玩家至少拥有1个≥x级的英雄即可完成任务（因为临时需求，所以改成了和star1一样)
     * 
     * 
     * @param userId
     */
    public void recordHeroStar1And3(long userId, OpenServerStarType starType) {
        Assertion.isTrue(starType == OpenServerStarType.One || starType == OpenServerStarType.Three, "open server star type error!must 1 and 3!");
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.Hero, starType);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            List<HeroInfo> heros = HeroService.instance.getUserHeros(userId);
            for (HeroInfo hero : heros) {
                if (hero.getLevel() >= ConfUtil.getDataLevel(rule.getCount())) {
                    star.setRewardTime(Time.nowInt());
                    finishSingleStar(userId, star, rule);
                    this.updateStar(star);
                    finishAllStar(userId);
                    break;
                }
            }
        }
    }

    public void recordHeroStar1And3(long userId, int heroLevel, OpenServerStarType starType) {
        Assertion.isTrue(starType == OpenServerStarType.One || starType == OpenServerStarType.Three, "open server star type error!must 1 and 3!");
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.Hero, starType);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            if (heroLevel >= ConfUtil.getDataLevel(rule.getCount())) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
                this.updateStar(star);
                finishAllStar(userId);
            }
        }
    }

    public void recordHeroStar2(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.Hero, OpenServerStarType.Two);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            List<HeroInfo> heros = HeroService.instance.getUserHeros(userId);
            for (HeroInfo hero : heros) {
                if (hero.getStar() >= rule.getCount()) {
                    star.setRewardTime(Time.nowInt());
                    finishSingleStar(userId, star, rule);
                    this.updateStar(star);
                    finishAllStar(userId);
                    break;
                }
            }
        }
    }

    public void recordHeroStar2(long userId, int starLevel) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.Hero, OpenServerStarType.Two);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            if (starLevel >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
                this.updateStar(star);
                finishAllStar(userId);
            }
        }

    }

    //    public void recordHeroStar3(long userId, int count) {
    //        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
    //        if (currentAct == null)
    //            return;
    //        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.Hero, OpenServerStarType.Three);
    //        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
    //        if (star != null && !star.isFinish()) {
    //            star.setTarget(star.getTarget() + count);
    //            if (star.getTarget() >= rule.getCount()) {
    //                star.setRewardTime(Time.nowInt());
    //                finishSingleStar(userId, star, rule);
    //                this.updateStar(star);
    //                finishAllStar(userId);
    //            } else {
    //                this.updateStar(star);
    //            }
    //        }
    //    }

    /**
     * 联盟帮助和捐献（Alliance Help and Donation）
     * 
     * 第1颗星：加入联盟后，得到盟友为你点击帮助加速累计$0次（当前$1/$0）
     * 
     * 第2颗星：加入联盟后，点击帮助其他盟友加速累计$2次（当前$2/$3）
     * 
     * 第3颗星：捐献联盟科技累计达到$4次（当前累计$5/$4次）
     * 
     * 注意：这里的帮助和捐献次数，可以是当前联盟的累计，也可以是以前在所有呆过的联盟的捐献次数总累计，看怎么实现方便怎么来，我们通过规则文本写清楚，让玩家明白即可
     */
    public void recordAllianceHelpAndDonationStar(long userId, OpenServerStarType starInx) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        OpenServerActivityRuleConf rule = currentAct.getRule(OpenServerActType.AllianceHelpAndDonation, starInx);
        UserOpenServerActivityStar star = this.findStar(userId, currentAct.getId(), rule);
        if (star != null && !star.isFinish()) {
            star.setTarget(Math.min(rule.getCount(), star.getTarget() + 1));
            if (star.getTarget() >= rule.getCount()) {
                star.setRewardTime(Time.nowInt());
                finishSingleStar(userId, star, rule);
            }
            this.updateStar(star);
        }
        finishAllStar(userId);
    }

    public void finishSingleStar(long userId, UserOpenServerActivityStar star, OpenServerActivityRuleConf rule) {
        OpenServerActivityMail mail = new OpenServerActivityMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.OpenServer);
        mail.setReward(RewardUtil.toList(rule.getReward()));
        mail.setAllFinish(false);
        mail.setGid(star.getGid());
        mail.setLevel(star.getLevel());
        mail.setTargetNum(rule.getCount());
        mail.setProgress(star.getTarget());
        MailService.instance.createRewardMail(mail);
        addRewardLog(userId, "OpenServerSingle", star.getGid(), star.getLevel(), rule.getReward());
    }

    public void finishAllStar(long userId) {
        OpenServerActivityConf currentAct = getCurrentValidAct(userId);
        if (currentAct == null)
            return;
        UserOpenServerActivityFlag flag = this.findFlag(userId, currentAct.getId());
        if (flag == null || flag.finish())
            return;
        List<UserOpenServerActivityStar> stars = this.findStars(userId, currentAct.getId());
        for (UserOpenServerActivityStar star : stars) {
            if (!star.isFinish())
                return;
        }
        flag.setRewardTime(Time.nowInt());
        this.updateFlag(flag);

        OpenServerActivityMail mail = new OpenServerActivityMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.OpenServer);
        mail.setReward(RewardUtil.toList(currentAct.getTotalRewards()));
        mail.setAllFinish(true);
        MailService.instance.createRewardMail(mail);

        CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, currentAct.getId());
        addRewardLog(userId, "OpenServerAll", 0, 0, currentAct.getTotalRewards());
    }

    public void addRewardLog(long userId, String logName, int group, int star, List<Reward> rewards) {
        try {
            for (Reward reward : rewards) {
                RewardLog log = new RewardLog(reward.getId(), reward.getLevel(), reward.getCount(), String.valueOf(group), String.valueOf(star));
                log.setLogName(logName);
                RequestContext.addRewardLog(userId, log);
            }
        } catch (Exception e) {
            LoggerService.error("add reward open server act log error");
        }
    }

}
