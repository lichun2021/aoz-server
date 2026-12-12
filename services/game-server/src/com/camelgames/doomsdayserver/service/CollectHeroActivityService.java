package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.CollectHeroTask;
import com.camelgames.doomsdayserver.GameEnums.HeroType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.CmpItem;
import com.camelgames.doomsdayserver.bean.HeroInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserCollectHeroAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserCollectHeroActTask;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf.HeroGroupConf;
import com.camelgames.doomsdayserver.configs.CollectHeroActivityConf.TaskConf;
import com.camelgames.doomsdayserver.configs.HeroConf;
import com.camelgames.doomsdayserver.configs.HeroConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectHeroAction;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectHeroQuery;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectHeroRecord;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCollectHeroReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroAction;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroActionReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCollectHeroRecord;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.CollectHeroActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import org.apache.commons.collections.CollectionUtils;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class CollectHeroActivityService {

    public static CollectHeroActivityService instance;
    private GameStorageManager storageManager;

    public CollectHeroActivityService() {
        instance = this;
    }

    public void processLogin(UserInfo user) {
        long now = Time.nowLong();
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConfSafely(now);
        if (actConf != null && user.getCreateTime() > actConf.getBase().getBeginTime()) {
            // 保证活动期间创建的符合条件的号能正常开启活动
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
            if (worldUser != null) {
                openActivity(user, worldUser.getCityLevel(), now);
            }
        }
        checkReward(user);
    }

    private void checkReward(UserInfo user) {

        List<UserCollectHeroAct> userActList = getNotTakeRewardUserAct(user.getId());
        if (userActList.isEmpty()) {
            return;
        }
        List<Reward> rewards = Lists.newArrayList();
        Map<Integer, HeroInfo> userAllHero = userAllHero(user.getId());
        for (UserCollectHeroAct userAct : userActList) {
            if (!userAct.isEnd(Time.nowLong()) || userAct.isMail()) {
                continue;
            }
            CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getActConfById(userAct.getActivityId());
            if (actConf == null) {
                // 新服跳到老服的玩家, 玩家的ActivityId为0, 则用当前的活动配置去发奖
                actConf = CollectHeroActivityManager.instance.getCurrentActConf();
            }
            if (actConf == null) {
                userAct.setMail(true);
                update(userAct);
                LoggerService.error("user {} activity id {} CollectHeroActivityConf is null, may jumped server.", user.getId(), userAct.getActivityId());
                continue;
            }
            for (HeroGroupConf conf : actConf.getHeroGroupMap().values()) {
                if (userAct.haveGroupReward(conf.getId())) {
                    continue;
                }
                if (userAct.isComplete(conf.getId())) {
                    rewards = RewardUtil.combine(rewards, conf.getRewards());
                }
            }
            Map<Integer, UserCollectHeroActTask> userTaskActList = getUserCollectHeroActTasks(user.getId());
            for (UserCollectHeroActTask userTaskAct : userTaskActList.values()) {
                TaskConf taskConf = actConf.getTaskConf(userTaskAct.getTaskId());
                if (taskConf == null) {
                    continue;
                }
                Set<Integer> countId = completeActionTask(userAllHero, taskConf);
                countId.removeAll(userTaskAct.getReward());
                for (Integer c : countId) {
                    rewards = RewardUtil.combine(rewards, taskConf.getReward(c));
                }
            }
            if (!userAct.getRewardList().contains(CollectHeroTask.RECORD.id())) {
                int state = bigRewardState(CollectHeroTask.RECORD, userAct, actConf);
                if (state == RewardStatus.notReceived.id()) {
                    userAct.getRewardList().add(CollectHeroTask.RECORD.id());
                    rewards = RewardUtil.combine(rewards, actConf.getCollectReward());
                }
            }
            if (!userAct.getRewardList().contains(CollectHeroTask.ACTION.id())) {
                int state = bigRewardState(CollectHeroTask.ACTION, userAct, actConf);
                if (state == RewardStatus.notReceived.id()) {
                    userAct.getRewardList().add(CollectHeroTask.ACTION.id());
                    rewards = RewardUtil.combine(rewards, actConf.getTaskReward());
                }
            }
            userAct.setMail(true);
            update(userAct);
            if (rewards.isEmpty()) {
                return;
            }
            Mails.sendCollectHeroActMail(MailType.CollectHeroReward, user, actConf, rewards);
        }
    }

    public void onBootstrap() {

    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserCollectHeroAct userCollectHeroAct) {
        this.storageManager.create(userCollectHeroAct);
    }

    public void create(UserCollectHeroActTask userCollectHeroActTask) {
        this.storageManager.create(userCollectHeroActTask);
    }

    public void delete(UserCollectHeroAct userCollectHeroAct) {
        this.storageManager.delete(userCollectHeroAct);
    }

    public void delete(UserCollectHeroActTask userCollectHeroActTask) {
        this.storageManager.delete(userCollectHeroActTask);
    }

    public List<UserCollectHeroAct> getUserCollectHeroActList(long userId) {
        return this.storageManager.query(UserCollectHeroAct.class, userId);
    }

    // public UserCollectHeroAct getUserCollectHeroAct(long userId, long aid) {
    //     List<UserCollectHeroAct> userActList = getUserCollectHeroActList(userId);
    //     for (UserCollectHeroAct userAct : userActList) {
    //         if (userAct.getActivityId() == aid) {
    //             return userAct;
    //         }
    //     }
    //     return null;
    // }

    public UserCollectHeroAct getUserCollectHeroAct(long userId) {
        return getUserCollectHeroActList(userId).stream()
                .sorted(Comparator.comparing(UserCollectHeroAct::getActivityId).reversed())
                .findFirst().orElse(null);
    }

    private UserCollectHeroAct getOrCreateUserCollectHeroAct(long userId) {
        UserCollectHeroAct userAct = getUserCollectHeroAct(userId);
        if (userAct == null) {
            userAct = new UserCollectHeroAct();
            userAct.setUserId(userId);
            userAct.setEnterTime(Time.nowLong());
            create(userAct);
        }
        return userAct;
    }

    public void openActivity(UserInfo user, int cityLevel, long now) {
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConfSafely(now);
        if (actConf == null) {
            return;
        }
        long serverActEndDay = ActivityConfManager.instance.getServerLoopOpenTime() * Time.Second + actConf.getServerDay() * Time.Day;
        // 创号以后就开始记录活动数据, 所以这里去掉了主城等级限制
        if (Time.nowInt() >= (int) (serverActEndDay / Time.Second)) {
            return;
        }
        UserCollectHeroAct userAct = getOrCreateUserCollectHeroAct(user.getId());
        if (userAct.getEndTime() > 0 && userAct.isEnd(now)) {
            return;
        }
        if (userAct.getEndTime() > 0) {
            actConf.updateActivityView(user, userAct.getEndTime());
            return;
        }
        long userActEndDay = now + actConf.getDurationDay() * Time.Day;
        userAct.setEndTime((int) (userActEndDay / Time.Second));
        update(userAct);
        LoggerService.debug("user {} activity id {} create UserCollectHeroAct, end time: {}.", user.getId(), actConf.id(), userAct.getEndTime());
    }

    public UserCollectHeroAct getCurrentUserAct(long userId, int now) {
        List<UserCollectHeroAct> userActList = getUserCollectHeroActList(userId);
        for (UserCollectHeroAct userAct : userActList) {
            if (now < userAct.getEndTime()) {
                return userAct;
            }
        }
        return null;
    }

    public List<UserCollectHeroAct> getNotTakeRewardUserAct(long userId) {
        List<UserCollectHeroAct> userActList = getUserCollectHeroActList(userId);
        List<UserCollectHeroAct> retList = Lists.newArrayList();
        for (UserCollectHeroAct userAct : userActList) {
            if (!userAct.isMail()) {
                retList.add(userAct);
            }
        }
        return retList;
    }

    public List<UserCollectHeroActTask> getUserCollectHeroActTaskList(long userId) {
        return this.storageManager.query(UserCollectHeroActTask.class, userId);
    }

    public Map<Integer, UserCollectHeroActTask> getUserCollectHeroActTasks(long userId) {
        List<UserCollectHeroActTask> userTaskList = getUserCollectHeroActTaskList(userId);
        // 改版前的玩家有活动ID, 取最大活动ID的数据
        long maxActivityId = 0;
        for (UserCollectHeroActTask task : userTaskList) {
            maxActivityId = Math.max(maxActivityId, task.getActivityId());
        }
        Map<Integer, UserCollectHeroActTask> tasks = Maps.newHashMap();
        // 这里的优化上限两周以后就不需要判断maxActivityId
        for (UserCollectHeroActTask task : userTaskList) {
            boolean oldTask = maxActivityId > 0 && task.getActivityId() > 0 && maxActivityId == task.getActivityId();
            boolean newTask = task.getActivityId() == 0;
            if (oldTask || newTask) {
                tasks.put(task.getTaskId(), task);
            }
        }
        return tasks;
    }

    public void update(UserCollectHeroAct userCollectHeroAct) {
        this.storageManager.update(userCollectHeroAct);
    }

    public void update(UserCollectHeroActTask userCollectHeroActTask) {
        this.storageManager.update(userCollectHeroActTask);
    }

    public void recruitHero(long userId, HeroInfo hero) {
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return;
        }
        Optional<HeroGroupConf> heroGroupConf = actConf.getHeroGroupMap().values().stream().filter(group -> group.getGidList().contains(hero.getGid())).findFirst();
        if (!heroGroupConf.isPresent()) {
            return;
        }
        UserCollectHeroAct userAct = getUserCollectHeroAct(userId);
        if (userAct == null || userAct.isEnd(Time.nowLong()) || userAct.isComplete(heroGroupConf.get().getId())) {
            return;
        }
        if (isCompleteRecordGroup(heroGroupConf.get(), userAllHeroGid(userId))) {
            userAct.getComplete().add(heroGroupConf.get().getId());
            update(userAct);
            CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
        }
        log("collect_hero_act", userId, heroGroupConf.get().getId(), hero.getGid());
    }

    private void log(String logName, long userId, int groupId, int heroGid, String...params) {
        try {
            RewardLog log = null;
            if (params == null || params.length == 0) {
                log = new RewardLog(groupId, heroGid);
            } else {
                log = new RewardLog(groupId, heroGid, String.join("_", params));
            }
            log.setLogName(logName);
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add {} log error. user {} groupId {} heroGid {}.", logName, userId, groupId, heroGid);
        }
    }

    /**
     * 记录副官升级\升星
     *
     * 养成任意内政副官至2星
     * 养成任意战略或者特训副官至2星
     * 养成任意战斗副官至2星
     *    HeroType    governor(1), strategy(2), fight(3), training(4);
     *
     * @param heroGid
     * @param type 1:3-star. 2:2-star. 3:level
     */
    public void heroStarUp(UserInfo user, HeroInfo hero) {
        heroStarUp(user, hero, false);
    }

    public void heroStarUp(UserInfo user, HeroInfo hero, boolean test) {
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return;
        }
        UserCollectHeroAct userAct = CollectHeroActivityService.instance.getUserCollectHeroAct(user.getId());
        if (userAct == null || userAct.isEnd(Time.nowLong())) {
            return;
        }
        TaskConf taskConf = actConf.getTaskConfByHeroGid(hero.getGid());
        if (taskConf == null) {
            return;
        }
        if (hero.getStar() < taskConf.getStar()) {
            CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            return;
        }
        HeroConf conf = HeroConfManager.instance.getHeroConf(hero.getGid());
        UserCollectHeroActTask task = getOrCreateUserCollectHeroActTask(user.getId(), conf.getType(), test);
        if (task == null || task.haveHero(hero.getGid())) {
            return;
        }
        task.getGidList().add(hero.getGid());
        update(task);
        log("collect_hero_star_up", user.getId(), taskConf.getId(), hero.getGid());
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
    }

    private UserCollectHeroActTask getOrCreateUserCollectHeroActTask(long userId, int heroType, boolean test) {
        UserCollectHeroAct currentUserAct = getCurrentUserAct(userId, Time.nowInt());
        if (!test && currentUserAct == null) {
            return null;
        }
        Map<Integer, UserCollectHeroActTask> tasks = getUserCollectHeroActTasks(userId);
        int taskId = 0;
        if (heroType == HeroType.governor.id()) {
            taskId = CollectHeroTask.STAR_2_2001.id();
        } else if (heroType == HeroType.training.id() || heroType == HeroType.strategy.id()) {
            taskId = CollectHeroTask.STAR_2_2002.id();
        } else if (heroType == HeroType.fight.id()) {
            taskId = CollectHeroTask.STAR_2_2003.id();
        }
        if (taskId < 0) {
            return null;
        }
        UserCollectHeroActTask task = tasks.get(taskId);
        if (task == null) {
            task = new UserCollectHeroActTask();
            task.setUserId(userId);
            task.setTaskId(taskId);
            create(task);
        }
        return task;
    }

    public List<Long> getTips(UserInfo user) {
        List<Long> tips = Lists.newArrayList();
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return tips;
        }
        WorldUser u = WorldUserManager.getInstance().getUserRead(user.getId());
        if (!actConf.isValidLevel(u.getCityLevel())) {
            return tips;
        }
        UserCollectHeroAct userAct = getUserCollectHeroAct(user.getId());
        if (userAct == null || userAct.isEnd(Time.nowLong()) || userAct.isMail()) {
            return tips;
        }
        if (!tip(userAct, actConf).isEmpty()) {
            tips.add(actConf.id());
            tips.add(1L);
        }
        tips.addAll(heroPieceTip(user, actConf));
        return tips;
    }

    private List<Long> heroPieceTip(UserInfo user, CollectHeroActivityConf actConf) {
        List<Long> tips = Lists.newArrayList();
        Map<Integer, HeroInfo> userAllHero = userAllHero(user.getId());
        // 是否可合成
        for (HeroGroupConf heroGroupConf : actConf.getHeroGroupMap().values()) {
            for (Integer heroGidConf : heroGroupConf.getGidList()) {
                HeroInfo heroInfo = userAllHero.get(heroGidConf);
                if (heroInfo != null) {
                    continue;
                }
                if (heroPieceEnough(user, heroGidConf, 1)) {
                    tips.add(actConf.id());
                    tips.add(2L);
                    return tips;
                }
            }
        }
        // 是否可升星
        for (TaskConf taskConf : actConf.getTaskMap().values()) {
            for (Integer heroGidConf : taskConf.getGidList()) {
                HeroInfo heroInfo = userAllHero.get(heroGidConf);
                if (heroInfo == null) {
                    continue;
                }
                if (heroInfo.getStar() >= taskConf.getStar()) {
                    continue;
                }
                if (heroPieceEnough(user, heroGidConf, heroInfo.getStar() + 1)) {
                    tips.add(actConf.id());
                    tips.add(3L);
                    return tips;
                }
            }
        }
        return tips;
    }

    private boolean heroPieceEnough(UserInfo user, int heroGid, int star) {
        HeroConf heroConf = HeroConfManager.instance.getHeroConf(heroGid);
        int needPieceCount = heroConf.getStarConf(star).getPieceCount();
        int universalPieceCount = 0;
        if (star > 1 && heroConf.getUniversalPieceId() > 0) {
            universalPieceCount = ItemService.instance.getItemCount(user.getId(), heroConf.getUniversalPieceId(), 0);
        }
        int pieceCount = heroPieceCount(user, heroGid);
        return pieceCount + universalPieceCount >= needPieceCount;
    }

    public Integer[] tips(long userId) {
        CollectHeroActivityConf actConf = CollectHeroActivityManager.instance.getCurrentActConf();
        if (actConf == null) {
            return new Integer[] {0 ,0};
        }
        UserCollectHeroAct userAct = getUserCollectHeroAct(userId);
        if (userAct == null) {
            return new Integer[] {0 ,0};
        }
        List<Integer> tips = tip(userAct, actConf);
        Integer[] ret = new Integer[] {0 ,0};
        Optional<Integer> recordTip = tips.stream().filter(id -> id.toString().startsWith(CollectHeroTask.RECORD.id() + "")).findAny();
        ret[CollectHeroTask.RECORD.id() - 1] = recordTip.isPresent() ? 1 : 0;
        Optional<Integer> actionTip = tips.stream().filter(id -> id.toString().startsWith(CollectHeroTask.ACTION.id() + "")).findAny();
        ret[CollectHeroTask.ACTION.id() - 1] = actionTip.isPresent() ? 1 : 0;
        return ret;
    }

    public List<Integer> tip(UserCollectHeroAct userCollectHeroAct, CollectHeroActivityConf actConf) {
        List<Integer> tips = Lists.newArrayList();
        List<HeroInfo> userHeroList = HeroService.instance.getUserHeros(userCollectHeroAct.getUserId());
        Set<Integer> userHeroGidSet = userHeroList.stream().map(HeroInfo::getGid).collect(Collectors.toSet());
        for (HeroGroupConf conf : actConf.getHeroGroupMap().values()) {
            List<Integer> gidList = conf.getGidList();
            Collection gidCollection = CollectionUtils.intersection(userHeroGidSet, gidList);
            if (gidCollection.containsAll(gidList) && !userCollectHeroAct.haveGroupReward(conf.getId())) {
                tips.add(conf.getId());
            }
        }
        Map<Integer, UserCollectHeroActTask> tasks = getUserCollectHeroActTasks(userCollectHeroAct.getUserId());
        for (TaskConf conf : actConf.getTaskMap().values()) {
            UserCollectHeroActTask task = tasks.get(conf.getId());
            if (task == null) {
                continue;
            }
            for (int n = 1 ; n <= task.getGidList().size(); n++) {
                List<Reward> reward = conf.getReward(n);
                if (reward != null && !task.getReward().contains(n)) {
                    tips.add(conf.getId());
                }
            }
        }
        if (RewardStatus.notReceived.id() == bigRewardState(CollectHeroTask.RECORD, userCollectHeroAct, actConf)) {
            tips.add(CollectHeroTask.RECORD.id());
        }
        if (RewardStatus.notReceived.id() == bigRewardState(CollectHeroTask.ACTION, userCollectHeroAct, actConf)) {
            tips.add(CollectHeroTask.ACTION.id());
        }
        return tips;
    }

    /**
     * 副官档案收集进度
     */
    private int recordProgress(UserInfo user, CollectHeroActivityConf actConf) {
        Set<Integer> userHeroGid = userAllHeroGid(user.getId());
        Collection<HeroGroupConf> groupHeroConf = actConf.getHeroGroupMap().values();
        int count = 0;
        for (HeroGroupConf conf : groupHeroConf) {
            count += CollectionUtils.intersection(conf.getGidList(), userHeroGid).size();
        }
        return count;
    }

    private int actionProgress(long userId, CollectHeroActivityConf actConf) {
        int progress = 0;
        Collection<UserCollectHeroActTask> tasks = getUserCollectHeroActTasks(userId).values();
        for (UserCollectHeroActTask task : tasks) {
            progress += Math.min(task.getGidList().size(), Collections.max(actConf.getTaskConf(task.getTaskId()).allCount()));
        }
        return progress;
    }

    private Set<Integer> userAllHeroGid(long userId) {
        return userAllHero(userId).keySet();
    }

    private Map<Integer, HeroInfo> userAllHero(long userId) {
        return HeroService.instance.getUserHeros(userId).stream().collect(Collectors.toMap(HeroInfo::getGid, heroInfo -> heroInfo));
    }

    /**
     * 是否集齐当前分组的副官
     *
     * @param heroGroupConf 当前分组的配置
     * @param userAllHeroGid user所以的副官Gid
     * @return
     */
    private boolean isCompleteRecordGroup(HeroGroupConf heroGroupConf, Set<Integer> userAllHeroGid) {
        return CollectionUtils.intersection(heroGroupConf.getGidList(), userAllHeroGid).size() == heroGroupConf.getGidList().size();
    }

    /**
     * 是否能领大奖
     */
    private boolean isAllCompleteActionTask(CollectHeroActivityConf actConf, Map<Integer, HeroInfo> userAllHero) {
        for (TaskConf taskConf : actConf.getTaskMap().values()) {
            if (CollectionUtils.intersection(completeActionTask(userAllHero, taskConf), taskConf.allCount()).size() != taskConf.allCount().size()) {
                return false;
            }
        }
        return true;
    }

    private Set<Integer> completeActionTask(Map<Integer, HeroInfo> userAllHero, TaskConf taskConf) {
        Set<Integer> completeCounts = Sets.newHashSet();
        int count = 0;
        for (Integer gid : taskConf.getGidList()) {
            HeroInfo heroInfo = userAllHero.get(gid);
            if (isCompleteActionTaskCond(taskConf, heroInfo)) {
                if (taskConf.achieveCount(++count)) {
                    completeCounts.add(count);
                }
            }
        }
        return completeCounts;
    }

    private boolean isCompleteActionTaskCond(TaskConf taskConf, HeroInfo heroInfo) {
        return heroInfo != null && heroInfo.getStar() >= taskConf.getStar();
    }

    private int bigRewardState(CollectHeroTask type, UserCollectHeroAct userAct, CollectHeroActivityConf actConf) {
        if (userAct == null) {
            return RewardStatus.locked.id();
        }
        int state = userAct.bigRewardState(type);
        if (state == RewardStatus.locked.id()) {
            if (type.equals(CollectHeroTask.RECORD)) {
                state = findNotCompleteGroup(actConf, userAllHeroGid(userAct.getUserId())).isPresent() ? RewardStatus.locked.id() : RewardStatus.notReceived.id();
            } else if (type.equals(CollectHeroTask.ACTION)) {
                state = isAllCompleteActionTask(actConf, userAllHero(userAct.getUserId())) ? RewardStatus.notReceived.id() : RewardStatus.locked.id();
            }
        }
        return state;
    }

    private Optional<HeroGroupConf> findNotCompleteGroup(CollectHeroActivityConf actConf, Set<Integer> userAllHeroGid) {
        return actConf.getHeroGroupMap().values().stream().filter(groupConf -> {
            return !isCompleteRecordGroup(groupConf, userAllHeroGid);
        }).findAny();
    }

    /**
     * 1.达成目标的副官按完成时间先后顺序排
     * 2.未完成目标的副官按升星进度从大到小排
     * 3.同升星进度的副官按拥有碎片数量从大到小排
     * 4.副官Gid从小到大排
     * @param user
     * @param userAllHero
     * @param view
     */
    private void sortHero(UserInfo user, Map<Integer, HeroInfo> userAllHero, ViewCollectHeroAction view) {
        List<CmpItem> cmpItems = Lists.newArrayList();
        for (Integer gid : view.heroGidConf) {
            int index = view.heroGidList.indexOf(gid);
            if (index < 0) {
                index = Integer.MAX_VALUE;
            }
            HeroInfo hero = userAllHero.get(gid);
            if (hero == null) {
                cmpItems.add(new CmpItem(index, 0, 0, heroPieceCount(user, gid), gid));
                continue;
            }
            cmpItems.add(new CmpItem(index, hero.getStar(), hero.getStarStage(), heroPieceCount(user, gid), gid));
        }
        view.heroGidConf = cmpItems.stream().sorted(
                Comparator.comparing(CmpItem::getV0)
                        .thenComparing(CmpItem::getV1, Comparator.reverseOrder())
                        .thenComparing(CmpItem::getV2, Comparator.reverseOrder())
                        .thenComparing(CmpItem::getV3, Comparator.reverseOrder())
                        .thenComparing(CmpItem::getV4)
        ).mapToInt(item -> (int) item.getV4()).boxed().collect(Collectors.toList());
    }

    private int heroPieceCount(UserInfo user, Integer gid) {
        return ItemService.instance.getItemCount(user.getId(), HeroConfManager.instance.getHeroConf(gid).getPieceId(), 0);
    }

    public RPCCollectHeroQuery.Response query(UserInfo user, CollectHeroActivityConf actConf) {
        UserCollectHeroAct userAct = getUserCollectHeroAct(user.getId());
        RPCCollectHeroQuery.Response response = new RPCCollectHeroQuery.Response();
        if (userAct != null) {
            response.recordProgress = Math.min(recordProgress(user, actConf), actConf.recordMax());
            response.actionProgress = Math.min(actionProgress(user.getId(), actConf), actConf.actionMax());
        }
        response.recordMax = actConf.recordMax();
        response.actionMax = actConf.actionMax();
        response.tips = tips(user.getId());
        return response;
    }

    public RPCCollectHeroRecord.Response record(UserInfo user, CollectHeroActivityConf actConf) {
        UserCollectHeroAct userAct = getUserCollectHeroAct(user.getId());
        List<ViewCollectHeroRecord> viewList = Lists.newArrayList();
        Set<Integer> userAllHeroGid = userAllHeroGid(user.getId());
        for (HeroGroupConf conf : actConf.getHeroGroupMap().values()) {
            ViewCollectHeroRecord view = conf.toView(user, actConf);
            view.heroGid = Lists.newArrayList(CollectionUtils.intersection(conf.getGidList(), userAllHeroGid));
            if (userAct != null) {
                if (userAct.haveGroupReward(conf.getId())) {
                    view.state = RewardStatus.received.id();
                } else {
                    view.state = userAct.isComplete(conf.getId()) ? RewardStatus.notReceived.id() : RewardStatus.locked.id();
                }
            }
            viewList.add(view);
        }
        RPCCollectHeroRecord.Response response = new RPCCollectHeroRecord.Response();
        response.viewCollectHeroRecordList = viewList;
        response.recordMax = actConf.recordMax();
        response.rewards = actConf.getCollectReward();
        response.rewardDesc = actConf.rewardDesc(user, "g1_t");
        response.recordProgress = Math.min(recordProgress(user, actConf), response.recordMax);
        response.state = bigRewardState(CollectHeroTask.RECORD, userAct, actConf);
        return response;
    }

    public RPCCollectHeroAction.Response action(UserInfo user, CollectHeroActivityConf actConf) {
        UserCollectHeroAct userAct = getUserCollectHeroAct(user.getId());
        Map<Integer, UserCollectHeroActTask> userTasks = getUserCollectHeroActTasks(user.getId());
        List<ViewCollectHeroAction> viewList = Lists.newArrayList();
        Map<Integer, HeroInfo> userAllHero = userAllHero(user.getId());
        for (TaskConf conf : actConf.getTaskMap().values()) {
            ViewCollectHeroAction view = conf.toView(user, actConf);
            viewList.add(view);
            UserCollectHeroActTask task = userTasks.get(conf.getId());
            Set<Integer> counts = Sets.newHashSet();
            if (task != null) {
                view.heroGidList = task.getGidList();
                counts = task.getReward();
            } else {
                view.heroGidList = Lists.newArrayList();
            }
            for (ViewCollectHeroActionReward r : view.rewards) {
                if (counts.contains(r.count)) {
                    r.state = RewardStatus.received.id();
                } else {
                    r.state = task != null && task.getGidList().size() >= r.count ? RewardStatus.notReceived.id() : RewardStatus.locked.id();
                    if (r.state == RewardStatus.notReceived.id()) {
                        view.state = r.state;
                    }
                }
            }
            sortHero(user, userAllHero, view);
        }
        RPCCollectHeroAction.Response response = new RPCCollectHeroAction.Response();
        response.viewCollectHeroActionList = viewList;
        response.actionMax = actConf.actionMax();
        response.rewards = actConf.getTaskReward();
        response.rewardDesc = actConf.rewardDesc(user, "g2_t");
        response.actionProgress = Math.min(actionProgress(user.getId(), actConf), response.actionMax);
        response.state = bigRewardState(CollectHeroTask.ACTION, userAct, actConf);
        return response;
    }

    public RPCCollectHeroReward.Response reward(UserInfo user, CollectHeroActivityConf actConf, RPCCollectHeroReward.Request request) {
        UserCollectHeroAct userAct = getUserCollectHeroAct(user.getId());
        Assertion.notNull(userAct, RPCErrorType.ErrorActivityGotReward, "UserCollectHeroAct is null, user %d activity id %d.", user.getId(), actConf.id());
        List<Reward> rewards = null;
        if (actConf.getHeroGroupMap().containsKey(request.id)) {
            HeroGroupConf conf = actConf.getHeroGroupConf(request.id);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "HeroGroupConf is null, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            Assertion.isTrue(!userAct.haveGroupReward(request.id), RPCErrorType.ErrorDataError, "Already take reward, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            Assertion.isTrue(userAct.isComplete(request.id), RPCErrorType.ErrorActivityGotReward, "Group not completed, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            userAct.getGroupRewardList().add(request.id);
            update(userAct);
            rewards = conf.getRewards();
            log("collect_hero_reward_group", user.getId(), request.id, 0);
        } else if (actConf.getTaskMap().containsKey(request.id)) {
            TaskConf conf = actConf.getTaskConf(request.id);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "TaskConf is null, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            Map<Integer, UserCollectHeroActTask> tasks = getUserCollectHeroActTasks(user.getId());
            UserCollectHeroActTask task = tasks.get(request.id);
            Assertion.isTrue(conf.achieveCount(request.count) && task != null && task.getGidList().size() >= request.count, RPCErrorType.ErrorActivityGotReward, "Task not completed, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            Assertion.isFalse(task.getReward().contains(request.count), RPCErrorType.ErrorDataError, "Already take reward, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            task.getReward().add(request.count);
            rewards = conf.getReward(request.count);
            update(task);
            log("collect_hero_reward_task", user.getId(), request.id, request.count);
        } else if (CollectHeroTask.RECORD.id() == request.id) {
            Assertion.isTrue(!userAct.getRewardList().contains(request.id), RPCErrorType.ErrorDataError, "Already take reward, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            Set<Integer> userAllHeroGid = userAllHeroGid(user.getId());
            Assertion.isTrue(!findNotCompleteGroup(actConf, userAllHeroGid).isPresent(), RPCErrorType.ErrorActivityGotReward, "Task not completed, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            userAct.getRewardList().add(request.id);
            update(userAct);
            rewards = actConf.getCollectReward();
            log("collect_hero_big_reward", user.getId(), request.id, 0);
        } else if (CollectHeroTask.ACTION.id() == request.id) {
            Assertion.isTrue(!userAct.getRewardList().contains(request.id), RPCErrorType.ErrorDataError, "Already take reward, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            Assertion.isTrue(isAllCompleteActionTask(actConf, userAllHero(user.getId())), RPCErrorType.ErrorActivityGotReward, "Task not completed, user %d activity id %d group id %d.", user.getId(), actConf.id(), request.id);
            userAct.getRewardList().add(request.id);
            update(userAct);
            rewards = actConf.getTaskReward();
            log("collect_hero_big_reward", user.getId(), request.id, 0);
        }
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        RPCCollectHeroReward.Response response = new RPCCollectHeroReward.Response();
        if (rewards != null && !rewards.isEmpty()) {
            RewardService.getInstance().giveRewards(user, rewards);
            response.rewards = rewards;
            response.state = RewardStatus.received.id();
        }
        return response;
    }

    public void testOpenActivity(UserInfo user, CollectHeroActivityConf actConf, RPCTestAny.Response response) {
        UserCollectHeroAct userAct = getUserCollectHeroAct(user.getId());
        if (userAct != null) {
            userAct.getComplete().clear();
            userAct.getGroupRewardList().clear();
            userAct.getRewardList().clear();
            userAct.setMail(false);
            userAct.setEndTime(Time.nowInt() + (int) (actConf.getDurationDay() * Time.DailyTime));
            update(userAct);
            Map<Integer, UserCollectHeroActTask> userTasks = getUserCollectHeroActTasks(user.getId());
            for (UserCollectHeroActTask userTask : userTasks.values()) {
                userTask.getReward().clear();
                userTask.getGidList().clear();
                update(userTask);
            }
            LoggerService.debug("user {} activity id {} test reset UserCollectHeroAct, end time: {}.", user.getId(), actConf.id(), userAct.getEndTime());
            response.result = "活动已重置";
            actConf.updateActivityView(user, userAct.getEndTime());
        } else {
            userAct = getOrCreateUserCollectHeroAct(user.getId());
            userAct.setEndTime(Time.nowInt() + (int) (actConf.getDurationDay() * Time.DailyTime));
            update(userAct);
            LoggerService.debug("user {} activity id {} test create UserCollectHeroAct, end time: {}.", user.getId(), actConf.id(), userAct.getEndTime());
            response.result = "活动数据创建完毕";
            actConf.updateActivityView(user, userAct.getEndTime());
        }
        Map<Integer, HeroInfo> allHero = userAllHero(user.getId());
        for (HeroGroupConf heroGroupConf : actConf.getHeroGroupMap().values()) {
            if (isCompleteRecordGroup(heroGroupConf, allHero.keySet())) {
                userAct.getComplete().add(heroGroupConf.getId());
            }
        }
        for (TaskConf taskConf : actConf.getTaskMap().values()) {
            Set<Integer> completeHeroGid = Sets.newHashSet();
            for (Integer gid : taskConf.getGidList()) {
                HeroInfo heroInfo = allHero.get(gid);
                if (isCompleteActionTaskCond(taskConf, heroInfo)) {
                    completeHeroGid.add(gid);
                }
            }
            if (completeHeroGid.isEmpty()) {
                continue;
            }
            for (Integer gid : completeHeroGid) {
                heroStarUp(user, allHero.get(gid), true);
            }
        }
    }
}
