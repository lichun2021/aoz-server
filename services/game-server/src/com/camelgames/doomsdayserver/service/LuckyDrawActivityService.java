package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityLuckyDrawSelectStat;
import com.camelgames.doomsdayserver.bean.activity.ActivityLuckyDrawState;
import com.camelgames.doomsdayserver.bean.activity.common.LuckyDrawActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.LuckyDrawActivityConf.RoundConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.ActivityRankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserLuckyDrawActivity;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDrawItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLuckyDrawReward;
import com.camelgames.doomsdayserver.schedule.FinishLuckyDrawActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.LuckyDrawActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class LuckyDrawActivityService {

    public static LuckyDrawActivityService instance;

    protected GameStorageManager storageManager;
    private int lastNoticeTime = 0;
    private int lastNoticeCount = 0;

    public static int broadcast_valid_time = 3600 * 24;
    /**
     * key: 活动id
     */
    private ConcurrentHashMap<Long, Ranking> rankMap = new ConcurrentHashMap<Long, Ranking>();

    public LuckyDrawActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserLuckyDrawActivity userLuckyDraw) {
        this.storageManager.create(userLuckyDraw);
    }

    public void update(UserLuckyDrawActivity userDrawInfo) {
        this.storageManager.update(userDrawInfo);
    }

    public void create(ActivityLuckyDrawState state) {
        this.storageManager.create(state);
    }

    public void update(ActivityLuckyDrawState state) {
        this.storageManager.update(state);
    }

    public ActivityLuckyDrawState getLuckyDrawState(long id) {
        return this.storageManager.get(ActivityLuckyDrawState.class, id);
    }

    public void update(ActivityLuckyDrawSelectStat stat) {
        this.storageManager.update(stat);
    }

    public ActivityLuckyDrawSelectStat findSelectStat(long activityId, int pos, int gid, int poolId) {
        List<ActivityLuckyDrawSelectStat> list = storageManager.query(ActivityLuckyDrawSelectStat.class, activityId);
        for (ActivityLuckyDrawSelectStat stat : list) {
            if (stat.getSelectPos() == pos && stat.getPoolId() == poolId) {
                return stat;
            }
        }
        return createSelectStat(activityId, pos, gid, poolId);
    }

    public ActivityLuckyDrawSelectStat createSelectStat(long activityId, int pos, int gid, int poolId) {
        ActivityLuckyDrawSelectStat stat = new ActivityLuckyDrawSelectStat();
        stat.setActivityId(activityId);
        stat.setSelectPos(pos);
        stat.setGid(gid);
        stat.setPoolId(poolId);
        storageManager.create(stat);
        return stat;
    }


    public UserLuckyDrawActivity findUserDrawInfo(long userId, long activityId) {
        List<UserLuckyDrawActivity> list = this.storageManager.query(UserLuckyDrawActivity.class, userId);
        for (UserLuckyDrawActivity l : list) {
            if (l.getActivityId() == activityId)
                return l;
        }
        return null;
    }

    public List<ViewDrawItem> getDrawItemsView(UserLuckyDrawActivity userLuckyDraw) {
        List<ViewDrawItem> views = Lists.newArrayList();
        for (int i = 0; i < userLuckyDraw.getItemCount(); ++i) {
            ViewDrawItem itemView = createViewDrawItem(userLuckyDraw, i);
            views.add(itemView);
        }
        return views;
    }

    private ViewDrawItem createViewDrawItem(UserLuckyDrawActivity userLuckyDraw, int i) {
        ViewDrawItem itemView = new ViewDrawItem();
        Reward r = userLuckyDraw.getItem(i);
        int itemType = userLuckyDraw.getItemType(i);
        switch (itemType) {
        case UserLuckyDrawActivity.NORMAL:
            itemView.gid = r.getId();
            itemView.level = r.getLevel();
            itemView.count = r.getCount();
            break;
        case UserLuckyDrawActivity.MULTIPLE:
            itemView.critRate = r.getId();
            break;
        case UserLuckyDrawActivity.SPECIAL:
            itemView.gid = r.getId();
            itemView.level = r.getLevel();
            itemView.count = r.getCount();
            itemView.special = true;
            break;
        }
        itemView.pos = i;
        itemView.take = userLuckyDraw.hasTaken(i) ? 1 : 0;
        return itemView;
    }

    public List<ViewDrawItem> takeLuckyDrawAuto(UserInfo user, LuckyDrawActivityConf conf, UserLuckyDrawActivity userLuckyDraw) {
        List<ViewDrawItem> views = Lists.newArrayList();
        do {
            Reward cost = conf.getCost(userLuckyDraw.getCurrentStep());
            ItemInfo item = ItemService.instance.getItem(user.getId(), cost.getId(), cost.getLevel());
            if (item == null || item.getCount() < cost.getCount()) {
                break;
            }

            RewardService.getInstance().pay(user, cost);
            userLuckyDraw.setTotalItemCount(userLuckyDraw.getTotalItemCount() + cost.getCount());
            ViewDrawItem view = LuckyDrawActivityService.instance.takeLuckyDraw(user, conf, userLuckyDraw);
            view.itemCost = cost;
            views.add(view);
        } while (userLuckyDraw.getCurrentStep() > 0);
        return views;
    }

    public ViewDrawItem takeLuckyDraw(UserInfo user, LuckyDrawActivityConf conf, UserLuckyDrawActivity userLuckyDraw) {
        int currentStep = userLuckyDraw.getCurrentStep();
        RoundConf roundConf = conf.getRoundConf(currentStep);
        RandomElementFactory<Integer> factory = new RandomElementFactory<Integer>();
        Reward specialIndexProb = null;
        for (int i = 0; i < userLuckyDraw.getItemCount(); ++i) {
            if (!userLuckyDraw.hasTaken(i)) {
                int prob = 0;
                switch (userLuckyDraw.getItemType(i)) {
                case UserLuckyDrawActivity.NORMAL:
                {
                    int gid = userLuckyDraw.getItemConfGid(i);
                    prob = roundConf.getNormalProb(gid);
                }
                    break;
                case UserLuckyDrawActivity.SPECIAL: {
                    prob = roundConf.getSpecialProb();
                    if (prob > 0) {
                        specialIndexProb = new Reward(i, prob);
                    }
                    break;
                }
                case UserLuckyDrawActivity.MULTIPLE:
                {
                    int gid = userLuckyDraw.getItemConfGid(i);
                    prob = roundConf.getMultiplyProb(gid);
                }
                    break;
                }
                if (specialIndexProb != null) {
                    continue;
                }
                if (prob > 0) {
                    factory.add(i, prob);
                }
            }
        }
        RandomElementFactory<Integer> factorySpecial = null;
        if (specialIndexProb != null) {
            factorySpecial = new RandomElementFactory<>();
            factorySpecial.add(specialIndexProb.getId(), specialIndexProb.getCount());
            if (!factory.isEmpty()) {
                // 普通奖池还有没抽的奖励,则不用让大奖必中
                int none = -1;
                int noneProb = conf.getSpecialTotalProb() - specialIndexProb.getCount();
                factorySpecial.add(none, noneProb);
            }
        }
        int pos = 0;
        // (控制大奖产出) 若大奖加入到奖池, 则分两次抽奖, 先抽大奖, 大奖不中则抽普通奖励
        if (factorySpecial == null) {
            pos = factory.get();
        } else {
            pos = factorySpecial.get();
            if (pos != specialIndexProb.getId()) {
                pos = factory.get();
            }
        }
        userLuckyDraw.addTaken(pos);
        ViewDrawItem view = this.createViewDrawItem(userLuckyDraw, pos);

        if (userLuckyDraw.getEnterTime() == 0) {
            userLuckyDraw.setEnterTime(Time.nowLong());
            updateRanking(conf.getId(), user.getId(), 0, userLuckyDraw.getEnterTime());
        }
        
        userLuckyDraw.setTotalTakeCount(userLuckyDraw.getTotalTakeCount() + 1);
        switch (userLuckyDraw.getItemType(pos)) {
        case UserLuckyDrawActivity.NORMAL: {
            Reward r = userLuckyDraw.getItem(pos);
            RewardService.getInstance().giveReward(user, r);
            userLuckyDraw.setTotalNormalCount(userLuckyDraw.getTotalNormalCount() + 1);
        }
            break;
        case UserLuckyDrawActivity.MULTIPLE:
            break;
        case UserLuckyDrawActivity.SPECIAL: {
            Reward r = userLuckyDraw.getItem(pos);
            int multiple = userLuckyDraw.getCurrentMultiple();
            Reward special = new Reward(r.getId(), r.getLevel(), r.getCount() * multiple);
            RewardService.getInstance().giveReward(user, special);
            view.count = special.getCount();
            if (multiple >= conf.getNoticeMinMultiple() && currentStep + 1 <= conf.getNoticeMaxRound()) {
                this.sendNotice(conf, user, currentStep + 1, multiple);
            }
            userLuckyDraw.setTotalRound(userLuckyDraw.getTotalRound() + 1);
            userLuckyDraw.setTotalMultiple(userLuckyDraw.getTotalMultiple() + multiple);
            userLuckyDraw.addSpecialTakenCount(special.getId(), 1);
            addSpecialRewardLog(conf.getId(), user.getId(), currentStep + 1, special.getId(), multiple, userLuckyDraw.getSpecialPoolId());
            resetLuckyDraw(conf, userLuckyDraw);
            view.critRate = multiple;
        }
            break;
        }
        this.update(userLuckyDraw);
        updateRanking(conf.getId(), user.getId(), userLuckyDraw.getTotalItemCount(), userLuckyDraw.getEnterTime());

        LoggerService.debug("take lucky draw log! user={} activity={} step={} gid={} level={} count={} crit/multiple={} special={}", user.getId(), conf.getId(),
                currentStep + 1, view.gid, view.level, view.count, view.critRate, view.special != null && view.special.booleanValue());
        return view;
    }

    private void addSpecialRewardLog(long activityId, long userId, int step, int gid, int multiple, int poolId) {
        String sql = "INSERT INTO user_lucky_draw_special_log(`user_id`,`activity_id`,`create_time`,`step`,`gid`,`multiple`,`pool_id`) values (?, ?, ?, ? ,? ,? ,?)";
        this.storageManager.getDbTool().getJdbcTemplate().update(sql, new Object[] { userId, activityId, Time.nowLong(), step, gid, multiple, poolId });
    }

    private void updateRanking(long activityId, long userId, int totalItemCount, long enterTime) {
        Ranking rank = this.loadAndGetRankData(activityId, true);
        rank.recordRanking(userId, totalItemCount, Long.MAX_VALUE - enterTime);
    }

    private void sendNotice(LuckyDrawActivityConf conf, UserInfo user, int step, int multiple) {
        LoggerService.debug("lucky draw activity notice!user {}, step {}, multiple {}", user.getId(), step, multiple);
        int baseNoticeTime = Time.nowInt() / 1800 * 1800; //归一化到半小时的区间
        if (baseNoticeTime != this.lastNoticeTime) {
            this.lastNoticeTime = baseNoticeTime;
            this.lastNoticeCount = 1;
        } else if (this.lastNoticeCount < conf.getNoticeCountLimit()) {
            this.lastNoticeCount++;
        } else {
            return;
        }
        TickerNoticeService.instance.addLuckyDrawNotice(user.getId(), step, multiple);

    }

    public void resetLuckyDraw(LuckyDrawActivityConf conf, UserLuckyDrawActivity userLuckyDraw) {
        List<Reward> items = Lists.newArrayList();
        List<Integer> itemTypes = Lists.newArrayList();
        conf.initDrawItem(itemTypes, items);
        userLuckyDraw.reset(items, itemTypes, new ArrayList<Integer>());
    }

    public UserLuckyDrawActivity createAndInit(long userId, LuckyDrawActivityConf conf) {
        UserLuckyDrawActivity userLuckyDraw = new UserLuckyDrawActivity();
        userLuckyDraw.setUserId(userId);
        userLuckyDraw.setActivityId(conf.getId());
        userLuckyDraw.setEnterTime(0);
        LuckyDrawActivityService.instance.resetLuckyDraw(conf, userLuckyDraw);
        LuckyDrawActivityService.instance.create(userLuckyDraw);
        return userLuckyDraw;
    }

    public void onBootstrap() {
        this.rankMap.clear();
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        if (conf != null) {
            loadAndGetRankData(conf.getId(), false);
        }
    }

    public synchronized Ranking loadAndGetRankData(long activityId, boolean useCache) {
        if (useCache && this.rankMap.containsKey(activityId)) {
            return rankMap.get(activityId);
        }

        Ranking ranking = new Ranking(RankInfoType.LuckyDrawActivityRank);
        List<Map> resultMap = this.storageManager.getDbTool().getList(
                "select user_id, enter_time, total_item_count from  " + UserLuckyDrawActivity.EntryTableName + " where activity_id=? and enter_time > 0",
                new Object[] { activityId });
        for (Map row : resultMap) {
            long userId = ((Number) row.get("user_id")).longValue();
            long enterTime = ((Number) row.get("enter_time")).longValue();
            int totalItemCount = ((Number) row.get("total_item_count")).intValue();
            ranking.recordRanking(userId, totalItemCount, Long.MAX_VALUE - enterTime);
        }
        rankMap.put(activityId, ranking);
        return ranking;
    }

    public void checkActivityConf(LuckyDrawActivityConf conf) {
        ActivityLuckyDrawState state = this.getLuckyDrawState(conf.getId());
        if (state == null) {
            state = new ActivityLuckyDrawState();
            state.setActivityId(conf.getId());
            this.create(state);
            for (LuckyDrawActivityConf.PrizePoolItem prizePoolItem : conf.getSpecialItemList()) {
                int specialItemCount = prizePoolItem.getRewardList().size();
                for (int i = 0; i < specialItemCount; ++i) {
                    this.createSelectStat(conf.getId(), i, prizePoolItem.getRewardList().get(i).getId(), prizePoolItem.getGid());
                }
            }
        }
        if (!state.isSendMail()) {
            state.setStartTime(conf.getBase().getBeginTime());
            state.setFinishTime(conf.getBase().getEndTime());
            this.update(state);
            if (conf.getBase().isEnable() && Time.nowLong() - conf.getBase().getEndTime() * 1000L < 7L * 3600 * 24 * 1000) {//保险系统，已经结束7天以上的活动就不考虑相关邮件发送了
                long delay = Math.max(0, conf.getBase().getEndTime() * 1000L - Time.nowLong() + 5 * 60 * 1000L);
                ScheduleEventManager.instance.submit(new FinishLuckyDrawActivityEvent(conf.getId(), delay));
            }

        }
    }

    public void finishActivity(ActivityLuckyDrawState state) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getActivity(state.getActivityId());
        if (conf == null) {
            LoggerService.error("luckyDrawActivity send reward mail error! can not find conf!id=", state.getActivityId());
        } else {
            Ranking rank = this.loadAndGetRankData(state.getActivityId(), false);
            sendRankReward(state.getActivityId(), conf, rank);
            broadcastRankMail(rank, conf);
            state.setSendMail(true);
            state.setSendMailTime(Time.nowInt());
            this.update(state);
            LoggerService.debug("finish luckyDrawActivity !id=", state.getActivityId());
        }
    }

    private void broadcastRankMail(Ranking ranking, LuckyDrawActivityConf conf) {
        int rankEnd = 10;
        if (ranking.size() == 0) {
            LoggerService.error("broadcase luckyDrawActivity rank size is 0!id={}", conf.getId());
        }

        // 大循环循环次数
        List<RankUnit> ranks = ranking.topN(rankEnd);
        String[] rankNames = new String[rankEnd];
        for (int i = 0; i < ranks.size(); i++) {
            RankUnit rankUnit = ranks.get(i);
            UserInfo user = AccountService.instance.getUserInfo(rankUnit.getId());
            if (user == null) {
                LoggerService.error(String.format("lucky draw activity user %d is invalid ", rankUnit.getId()));
                rankNames[i] = "";
            } else {
                rankNames[i] = user.getName();
                if (user.getAllianceId() > 0) {
                    AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
                    if (alliance != null) {
                        rankNames[i] = "(" + alliance.getShortName() + ")" + user.getName();
                    }
                }
            }
        }

        for (int i = ranks.size(); i < rankNames.length; ++i) {
            rankNames[i] = "";
        }

        if (conf.getBase().getl10nTextNull(LuckyDrawActivityConf.broadcast_title, GameLanguage.en_US) == null
                || conf.getBase().getl10nTextNull(LuckyDrawActivityConf.broadcast_content, GameLanguage.en_US) == null) {
            LoggerService.error("broadcast lucky draw rank error, title or content is null ");
            return;
        }

        MailText titleText = new MailText();
        titleText.setType(MailTextType.Title);
        titleText.setDefaultLan(GameLanguage.en_US);

        MailText contentText = new MailText();
        contentText.setDefaultLan(GameLanguage.en_US);
        contentText.setType(MailTextType.Content);
        TextService.instance.create(titleText);
        TextService.instance.create(contentText);
        for (GameLanguage lan : GameLanguage.values()) {
            String mailTitle = conf.getBase().getTitle(lan);
            String title = conf.getBase().getl10nTextNull(LuckyDrawActivityConf.broadcast_title, lan);
            String content = conf.getBase().getl10nTextNull(LuckyDrawActivityConf.broadcast_content, lan, mailTitle, rankNames[0], rankNames[0],
                    rankNames[1], rankNames[2], rankNames[3], rankNames[4], rankNames[5], rankNames[6], rankNames[7], rankNames[8], rankNames[9]);
            if (content != null) {
                TextService.instance.addMailLanguageText(contentText, lan, content);
            }
            if (title != null) {
                TextService.instance.addMailLanguageText(titleText, lan, title);
            }
        }
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, titleText);
        TextService.instance.loadMailLanguageTextList(UserInfo.ADMIN_USER, contentText);
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setTitleId(titleText.getId());
        broadcast.setContentId(contentText.getId());
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(Time.nowInt() + broadcast_valid_time);
        broadcast.setMailType(MailType.SysAnno);
        MailService.instance.create(broadcast);

    }

    private void sendRankReward(long activityId, LuckyDrawActivityConf conf, Ranking rank) {
        List<ActivityRankRewardConf> confs = conf.getRankConfList();
        List<Long> userList = rank.greatThan(0);
        LoggerService.debug("send lucky draw activity rank reward!activity id={}, usercount={}, confcount={}", activityId, userList.size(), confs.size());
        for (int index = 0, confIndex = 0; index < userList.size() && confIndex < confs.size(); index++) {
            long userId = userList.get(index);
            int rankNumber = index;
            while (confIndex < confs.size() && !confs.get(confIndex).isCurrentReward(rankNumber + 1)) {
                confIndex++;
            }
            if (confIndex < confs.size()) {
                List<Reward> rewards = confs.get(confIndex).getRewards();
                Mails.sendLuckyDrawActivityRankMail(AccountService.instance.getUserInfo(userId), conf, rankNumber + 1, rewards);
                LoggerService.debug("send lucky draw activity rank reward!user = {}, activity id={}, rankNumber={}, rewards={}", userId, activityId, rankNumber,
                        JsonUtils.toString(rewards));
            }
        }
    }

    public int getLastNoticeTime() {
        return lastNoticeTime;
    }

    public int getLastNoticeCount() {
        return lastNoticeCount;
    }

    public void setLastNoticeCount(int lastNoticeCount) {
        this.lastNoticeCount = lastNoticeCount;
    }

    public void processLogin(UserInfo user) {
        LuckyDrawActivityConf conf = LuckyDrawActivityManager.instance.getCurrentActivity();
        if (conf != null) {
            int timeNow = Time.nowInt();
            if (conf.getBase().getEndTime() - timeNow > 30 * 60 && conf.getBase().getEndTime() - timeNow < 24 * 3600) {
                Reward costReward = conf.getCost(0);
                UserLuckyDrawActivity userLuckyDraw = this.findUserDrawInfo(user.getId(), conf.getId());
                if (userLuckyDraw == null || !userLuckyDraw.isRemindMail()) {
                    ItemInfo item = ItemService.instance.getItem(user.getId(), costReward.getId(), costReward.getLevel());
                    if (item != null && item.getCount() > 0) {
                        Mails.sendLuckyDrawActivityRemindMail(user, conf, item.getCount());
                        LoggerService.debug("lucky draw activity, send remind mail! user={}", user.getId());
                        if (userLuckyDraw == null) { //相当于有道具，但是从来没有抽奖过
                            userLuckyDraw = this.createAndInit(user.getId(), conf);
                        }
                    } else {
                        LoggerService.debug("lucky draw activity, no item, not send remind mail! user={}", user.getId());
                    }
                    if (userLuckyDraw != null) {
                        userLuckyDraw.setRemindMail(true);
                        this.update(userLuckyDraw);
                    }
                }
            }
        }
    }

    public int getSpecialItemLimit(UserLuckyDrawActivity userLuckyDraw, LuckyDrawActivityConf conf, int gid, int poolId) {
        Map<Integer, Integer> limitMap = conf.getSpecialLimitMap(poolId);
        Integer totalLimit = limitMap.get(gid);
        if (totalLimit == null || totalLimit.intValue() == 0) {
            return -1;
        } else {
            int remainCount = totalLimit - userLuckyDraw.getSpecialTakenCount(gid, poolId);
            return Math.max(remainCount, 0);
        }
    }

    public List<ViewLuckyDrawReward> getSpecialRewards(UserLuckyDrawActivity userLuckyDraw, LuckyDrawActivityConf activityConf) {
        List<ViewLuckyDrawReward> specialRewards = Lists.newArrayList();
        if (!userLuckyDraw.hasSpecialItem()) {
            for (LuckyDrawActivityConf.PrizePoolItem poolItem : activityConf.getSpecialItemList()) {
                ViewLuckyDrawReward view = new ViewLuckyDrawReward();
                view.rewards = poolItem.getRewardList();
                List<Integer> limits = Lists.newArrayList();
                for (Reward r : poolItem.getRewardList()) {
                    limits.add(getSpecialItemLimit(userLuckyDraw, activityConf, r.getId(), poolItem.getGid()));
                }
                view.limits = limits;
                view.type = poolItem.getGid();
                specialRewards.add(view);
            }
        }
        return specialRewards;
    }

    public int getSpecialNeedCount(UserLuckyDrawActivity userLuckyDraw, LuckyDrawActivityConf activityConf) {
        int needSpecialCount = 0;
        for (LuckyDrawActivityConf.PrizePoolItem poolItem : activityConf.getSpecialItemList()) {
            for (Reward r : poolItem.getRewardList()) {
                needSpecialCount += userLuckyDraw.getSpecialTakenCount(r.getId(), UserLuckyDrawActivity.SPECIAL_POOL_1);
            }
        }
        return Math.max(0, activityConf.getSpecial2NeedCount() - needSpecialCount);
    }
}
