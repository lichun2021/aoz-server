package com.camelgames.doomsdayserver.service.newminigame;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.UnrivaledMonthlyLogType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.chat.TopicInfo;
import com.camelgames.doomsdayserver.bean.items.AbsItem;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.newminigame.UnrivaledMonthlyActivityItem;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivityCrew;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyLog;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.newminigame.NewMiniGameConf;
import com.camelgames.doomsdayserver.configs.newminigame.UnrivaledMonthlyEnhanceLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityAccumulate;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCount;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCrew;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyData;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public class UnrivaledMonthlyActivityService {

    public static UnrivaledMonthlyActivityService instance;
    private GameStorageManager storageManager;

    public UnrivaledMonthlyActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }
    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(EntryObject entryObject) {
        getStorageManager().update(entryObject);
    }

    public UserUnrivaledMonthlyActivity createUnrivaledMonthlyActivity(long userId, long activityId) {
        UserUnrivaledMonthlyActivity activity = new UserUnrivaledMonthlyActivity();
        activity.setUserId(userId);
        activity.setActivityId(activityId);
        activity.setAccumulateScore(0);
        activity.setRankScore(0);
        activity.setLastScore(0);
        activity.setBattleCount(0);
        activity.setBuyCount(0);
        activity.setLastRefreshTime(Time.nowLong());
        activity.setInLevel(false);
        activity.setLevelId(0);
        activity.setFinish(false);
        getStorageManager().create(activity);
        return activity;
    }

    public UserUnrivaledMonthlyActivityCrew createUnrivaledMonthlyActivityCrew(long userId, long activityId) {
        UserUnrivaledMonthlyActivityCrew activity = new UserUnrivaledMonthlyActivityCrew();
        activity.setUserId(userId);
        activity.setActivityId(activityId);
        activity.setHero1Gid(0);
        activity.setHero2Gid(0);
        activity.setHero3Gid(0);
        activity.setHero4Gid(0);
        activity.setHero2Unlock(false);
        activity.setEnhanceLevel(0);
        getStorageManager().create(activity);
        return activity;
    }

    public void createUnrivaledMonthlyLog(long activityId, long userId, UnrivaledMonthlyLogType type, int params1, int params2, int params3, int params4) {
        UserUnrivaledMonthlyLog log = new UserUnrivaledMonthlyLog();
        log.setActivityId(activityId);
        log.setUserId(userId);
        log.setType(type);
        log.setEnterTime(Time.nowLong());
        switch (type) {
            case BuyActivityCoin:
            case BuyBattleCountUseGold:
            case BuyExtraPosition:
                log.setParams1(params1);
                break;
            case Rank:
            case BuyActivityItemUseGold:
                log.setParams1(params1);
                log.setParams2(params2);
                break;
            case BuyActivityItemUseCoin:
            case EnhanceUseCoin:
            case UseItem:
            case RecordScoreError:
                log.setParams1(params1);
                log.setParams2(params2);
                log.setParams3(params3);
                break;
            case Battle:
                log.setParams1(params1);
                log.setParams2(params2);
                log.setParams3(params3);
                log.setParams4(params4);
                break;
        }
        getStorageManager().create(log);
    }

    public void createUnrivaledMonthlyItem(UnrivaledMonthlyActivityItem item) {
        getStorageManager().create(item);
    }

    public void updateUnrivaledMonthlyItem(UnrivaledMonthlyActivityItem item) {
        getStorageManager().update(item);
    }

    public void deleteUnrivaledMonthlyItem(UnrivaledMonthlyActivityItem item) {
        getStorageManager().delete(item);
    }

    public List<UnrivaledMonthlyActivityItem> queryUserItems(long userId) {
        return getStorageManager().query(UnrivaledMonthlyActivityItem.class, userId);
    }

    public UnrivaledMonthlyActivityItem queryUserItem(long userId, int gid) {
        List<UnrivaledMonthlyActivityItem> itemList = queryUserItems(userId);
        for (UnrivaledMonthlyActivityItem item : itemList) {
            if (item.getGid() == gid) {
                return item;
            }
        }
        return null;
    }

    public void updateItem(long userId) {
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getCurAct();
        if (conf != null) {
            List<UnrivaledMonthlyActivityItem> itemList = queryUserItems(userId);
            List<ViewUnrivaledMonthlyActivityItem> viewList = Lists.newArrayList();
            itemList.forEach(e -> viewList.add(e.toView()));
            CommonResponse.getUpdate(userId).umItems = viewList;
        }
    }

    public void deleteItem(UnrivaledMonthlyActivityItem item) {
        storageManager.delete(item);
    }

    public UserUnrivaledMonthlyActivity queryUserUnrivaledMonthlyActivity(long userId, long activityId) {
        List<UserUnrivaledMonthlyActivity> userActivities = getStorageManager().query(UserUnrivaledMonthlyActivity.class, userId);
        for (UserUnrivaledMonthlyActivity userActivity : userActivities) {
            if (userActivity.getActivityId() == activityId) {
                if (!Time.isSameDay(Time.nowLong(), userActivity.getLastRefreshTime())) {
                    userActivity.setBattleCount(0);
                    userActivity.setBuyCount(0);
                    userActivity.setLastRefreshTime(Time.nowLong());
                    update(userActivity);
                }
                return userActivity;
            }
        }
        return null;
    }

    public UserUnrivaledMonthlyActivity queryOrCreateUserUnrivaledMonthlyActivity(long userId, long activityId) {
        UserUnrivaledMonthlyActivity activity = queryUserUnrivaledMonthlyActivity(userId, activityId);
        return activity != null ? activity : createUnrivaledMonthlyActivity(userId, activityId);
    }

    public UserUnrivaledMonthlyActivityCrew queryUserUnrivaledMonthlyActivityCrew(long userId, long activityId) {
        List<UserUnrivaledMonthlyActivityCrew> userActivities = getStorageManager().query(UserUnrivaledMonthlyActivityCrew.class, userId);
        for (UserUnrivaledMonthlyActivityCrew userActivity : userActivities) {
            if (userActivity.getActivityId() == activityId) {
                return userActivity;
            }
        }
        return null;
    }

    public UserUnrivaledMonthlyActivityCrew queryOrCreateUserUnrivaledMonthlyActivityCrew(long userId, long activityId) {
        UserUnrivaledMonthlyActivityCrew userCrew = queryUserUnrivaledMonthlyActivityCrew(userId, activityId);
        return userCrew != null ? userCrew : createUnrivaledMonthlyActivityCrew(userId, activityId);
    }

    public ViewUserSimple getUserUnrivaledMonthlyRankBoard(List<ViewUnrivaledMonthlyActivityRank> rankList, long userId, long activityId) {
        ViewUserSimple viewUser = ViewService.instance.createSimplestUserInfoViewForMail(userId);
        int rank = 0;
        for (ViewUnrivaledMonthlyActivityRank view : rankList) {
            if (view.user.id == userId) {
                rank = view.user.commonRankIndex;
                long score = view.user.commnRankScore;
                viewUser.commonRankIndex = rank;
                viewUser.commnRankScore = score;
                view.user = viewUser;
                break;
            }
        }
        if (rank == 0) {
            UserUnrivaledMonthlyActivity userActivity = queryUserUnrivaledMonthlyActivity(userId, activityId);
            viewUser.commonRankIndex = 0;
            viewUser.commnRankScore = userActivity != null ? (long)userActivity.getRankScore() : 0;
        }
        return viewUser;
    }

    public int getFirstUnrewardLevel(Set<Integer> rewardLevel, Set<Integer> totalLevel) {
        List<Integer> total = Lists.newArrayList(totalLevel);
        Collections.sort(total);
        for (Integer level : total) {
            if (!rewardLevel.contains(level)) {
                return level;
            }
        }
        return -1;
    }

    public void addBuyNum(long userId, long activityId, int buyNum, int payGid) {
        UserUnrivaledMonthlyActivity activity = queryOrCreateUserUnrivaledMonthlyActivity(userId, activityId);
        activity.setAccumulateScore(activity.getAccumulateScore() + buyNum);
        activity.addPayCount(payGid);
        getStorageManager().update(activity);
    }

    public ViewUnrivaledMonthlyActivityCrew createViewCrew(UserUnrivaledMonthlyActivityCrew crew) {
        ViewUnrivaledMonthlyActivityCrew viewCrew = new ViewUnrivaledMonthlyActivityCrew();
        List<HeroInfo> heroInfos = HeroService.instance.getUserHeros(crew.getUserId());
        viewCrew.hero1Gid = crew.getHero1Gid();
        viewCrew.hero1SkinGid = getHeroSkinGid(heroInfos, viewCrew.hero1Gid);
        viewCrew.hero2Unlock = crew.isHero2Unlock();
        if (crew.isHero2Unlock()) {
            viewCrew.hero2Gid = crew.getHero2Gid();
            viewCrew.hero2SkinGid = getHeroSkinGid(heroInfos, viewCrew.hero2Gid);
        } else {
            viewCrew.hero2Gid = 0;
            viewCrew.hero2SkinGid = 0;
        }
        viewCrew.hero3Gid = crew.getHero3Gid();
        viewCrew.hero3SkinGid = getHeroSkinGid(heroInfos, viewCrew.hero3Gid);
        viewCrew.hero4Gid = crew.getHero4Gid();
        viewCrew.hero4SkinGid = getHeroSkinGid(heroInfos, viewCrew.hero4Gid);
        return viewCrew;
    }

    public void shareToWorld(UserInfo user, int score) {
        RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), GlobalConf.instance.getShareHeroMojo());
        TopicInfo topic = ChatService.instance.addTopicUnrivaledMonthly(user, score);
        ChatService.instance.pushCreateTopicMessageToWorld(topic);
    }

    public void shareToAlliance(UserInfo user, int score) {
        AllianceChat chatMsg = ChatService.instance.addUnrivaledMonthlyMessage(user, score);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
    }

    public void finishTutorial(UserInfo user) {
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        userInfoExt.setUnrivaledMonthlyActivityGuide(1);
        AccountExtService.instance.update(userInfoExt);
    }

    private int getHeroSkinGid(List<HeroInfo> heroInfos, int heroGid) {
        if (heroGid != 0) {
            for (HeroInfo heroInfo : heroInfos) {
                if (heroInfo.getGid() == heroGid) {
                    return heroInfo.getSkinGid();
                }
            }
        }
        return 0;
    }

    public List<Integer> getTips(long userId, UnrivaledMonthlyActivityConf conf) {
        List<Integer> tips = Lists.newArrayList();
        tips.add(canReward(userId, conf));
        if ((Time.nowInt() + conf.getCloseEnterTime()) < conf.getBase().getEndTime()) {
            tips.add(canEnhance(userId, conf) ? 1 : 0);
        } else {
            tips.add(0);
        }
        return tips;
    }

    public boolean canEnhance(long userId, UnrivaledMonthlyActivityConf conf) {
        ItemInfo coin = ItemService.instance.getItem(userId, GlobalType.itemUnrialedMonthlyCoin.id(), 0);
        if (coin != null) {
            UserUnrivaledMonthlyActivityCrew userCrew = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivityCrew(userId, conf.getId());
            int nextLevel = userCrew != null ? userCrew.getEnhanceLevel() + 1 : 1;
            UnrivaledMonthlyEnhanceLevelConf levelConf = ConfigManager.getInstance().getUnrivaledMonthlyEnhanceLevelConfMap().get(nextLevel);
            if (levelConf != null) {
                return levelConf.getCost() <= coin.getCount();
            }
        }
        return false;
    }

    // 0表示没有红点, 1表示有红点，2表示有免费的
    public int canReward(long userId, UnrivaledMonthlyActivityConf conf) {
        int status = 0;
        List<Integer> rewardLevel = Lists.newArrayList();
        UserUnrivaledMonthlyActivity userActivity = queryUserUnrivaledMonthlyActivity(userId, conf.getId());
        if (userActivity != null) {
            Map<Integer, List<Reward>> taskConfs = conf.getPayRewardMap();
            for (Map.Entry<Integer, List<Reward>> entry : taskConfs.entrySet()) {
                if (userActivity.getAccumulateScore() >= entry.getKey()) {
                    if (!userActivity.isAccumulateRewarded(entry.getKey())) {
                        status = 1;
                        rewardLevel.add(entry.getKey());
                    }
                }
            }
        } else {
            if (conf.isFreeReward()) {
                status = 2;
            }
        }
        if (rewardLevel.contains(0)) {
            status = 2;
        }
        return status;
    }

    public List<ViewUnrivaledMonthlyActivityAccumulate> createViewAccumulate(int score, Set<Integer> accumulateReward, Map<Integer, List<Reward>> payRewardMap) {
        List<ViewUnrivaledMonthlyActivityAccumulate> views = Lists.newArrayList();
        payRewardMap.forEach((k, v) -> {
            ViewUnrivaledMonthlyActivityAccumulate view = new ViewUnrivaledMonthlyActivityAccumulate();
            view.count = k;
            view.rewards = v;
            if (accumulateReward.contains(k)) {
                view.status = GameEnums.UnrivaledMonthlyRewardStatus.Reward.id();
            } else if (score >= k) {
                view.status = GameEnums.UnrivaledMonthlyRewardStatus.Complete.id();
            } else {
                view.status = GameEnums.UnrivaledMonthlyRewardStatus.NotComplete.id();
            }
            views.add(view);
        });
        return views;
    }

    public ViewUnrivaledMonthlyActivityCount createViewCount(UserUnrivaledMonthlyActivity userActivity, UnrivaledMonthlyActivityConf conf) {
        ViewUnrivaledMonthlyActivityCount viewCount = new ViewUnrivaledMonthlyActivityCount();
        viewCount.buyCount = userActivity.getBuyCount();
        viewCount.buyTotalCount = conf.getBuyCount();
        viewCount.leftCount = userActivity.getBuyCount() + conf.getFreeCount() - userActivity.getBattleCount();
        viewCount.totalCount = userActivity.getBuyCount() + conf.getFreeCount();
        viewCount.buyCostGold = GameUtility.convertMapToIntList(conf.getBuyCountGold());
        viewCount.itemBuyCount = GameUtility.convertMapToIntList(userActivity.getBuyItemGoldCount());
        return viewCount;
    }

    public ViewUnrivaledMonthlyData fromString(String stageData) {
        Map m = JsonUtils.fromStringToMap(stageData);
        ViewUnrivaledMonthlyData data = new ViewUnrivaledMonthlyData();
        data.useItem = (List<Integer>)m.get("u_i");
        data.crewScore = Integer.parseInt(m.get("c_s").toString());
        return data;
    }

    public void backFromLevel(long userId, long activityId) {
        UserUnrivaledMonthlyActivity activity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(userId, activityId);
        if (activity != null) {
            activity.setInLevel(false);
            UnrivaledMonthlyActivityService.instance.update(activity);
        }
    }

    public void marshalUserUnrivaledMonthlyActivityCrew(UserUnrivaledMonthlyActivityCrew crew, Integer hero1Gid, Integer hero2Gid, Integer hero3Gid, Integer hero4Gid) {
        if (hero1Gid != null) {
            crew.setHero1Gid(hero1Gid);
        } else {
            crew.setHero1Gid(0);
        }
        if (hero2Gid != null && crew.isHero2Unlock()) {
            crew.setHero2Gid(hero2Gid);
        } else {
            crew.setHero2Gid(0);
        }
        if (hero3Gid != null) {
            crew.setHero3Gid(hero3Gid);
        } else {
            crew.setHero3Gid(0);
        }
        if (hero4Gid != null) {
            crew.setHero4Gid(hero4Gid);
        } else {
            crew.setHero4Gid(0);
        }
        update(crew);
    }

    public boolean checkItems(List<Integer> items, Set<Integer> totalItemList) {
        int limitCount = ConfigManager.getInstance().getUnrivaledGlobalConf().getItemIntoBattle();
        Set<Integer> subSet = Sets.newHashSet();
        for (Integer item : items) {
            if (!totalItemList.contains(item) || subSet.contains(item)) {
                return false;
            }
            subSet.add(item);
        }
        return subSet.size() <= limitCount;
    }

    public boolean checkItemCost(long userId, List<Integer> items) {
        boolean canCost = true;
        List<UnrivaledMonthlyActivityItem> itemList = queryUserItems(userId);
        for (Integer itemId : items) {
            boolean hasItem = false;
            for (UnrivaledMonthlyActivityItem item : itemList) {
                if (item.getGid() == itemId && item.getCount() > 0) {
                    hasItem = true;
                    break;
                }
            }
            if (!hasItem) {
                canCost = false;
                break;
            }
        }
        LoggerService.debug("user {} items {}, cost items {}", userId, itemList.stream().map(AbsItem::getGid).collect(Collectors.toList()), items);
        return canCost;
    }

    public boolean checkLevel(long userId, int levelId, int enhanceLevel) {
        List<NewMiniGameConf> miniGameConfs = ConfigManager.getInstance().getNewMiniGameMonthlyActivityLevel();
        WorldUser worldUser = WorldUserManager.getInstance().get(userId);
        boolean success = false;
        for (NewMiniGameConf miniGameConf : miniGameConfs) {
            if (miniGameConf.getLevelId() == levelId) {
                boolean fulfill = true;
                for (NewMiniGameConf.UnlockConf unlockConf : miniGameConf.getUnlock()) {
                    if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.cityReachLevel.id()) {
                        if (worldUser.getCityLevel() + 1 < unlockConf.getParam()) {
                            fulfill = false;
                            break;
                        }
                    } else if (unlockConf.getType() == GameEnums.NewMiniGameUnlockType.enhanceReachLevel.id()) {
                        if (enhanceLevel < unlockConf.getParam()) {
                            fulfill = false;
                            break;
                        }
                    }
                }
                success = fulfill;
            }
        }
        return success;
    }

    public boolean checkCrew(UserUnrivaledMonthlyActivityCrew crew) {
        return crew.getHero1Gid() > 0 && ((crew.isHero2Unlock() && crew.getHero2Gid() > 0) || !crew.isHero2Unlock()) && crew.getHero3Gid() > 0 && crew.getHero4Gid() > 0;
    }

    public boolean checkParams(Set<Integer> heros, boolean hero2lock, Integer hero1Gid, Integer hero2Gid, Integer hero3Gid, Integer hero4Gid) {
        Set<Integer> subset = Sets.newHashSet();
        if (hero1Gid != null) {
            if (heros.contains(hero1Gid) && !subset.contains(hero1Gid)) {
                subset.add(hero1Gid);
            } else {
                return false;
            }
        }
        if (hero2Gid != null && !hero2lock) {
            if (heros.contains(hero2Gid) && !subset.contains(hero2Gid)) {
                subset.add(hero2Gid);
            } else {
                return false;
            }
        }
        if (hero3Gid != null) {
            if (heros.contains(hero3Gid) && !subset.contains(hero3Gid)) {
                subset.add(hero3Gid);
            } else {
                return false;
            }
        }
        if (hero4Gid != null) {
            if (heros.contains(hero4Gid) && !subset.contains(hero4Gid)) {
                subset.add(hero4Gid);
            } else {
                return false;
            }
        }
        return true;
    }

}
