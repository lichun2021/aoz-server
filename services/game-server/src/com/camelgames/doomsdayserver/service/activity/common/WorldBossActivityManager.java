package com.camelgames.doomsdayserver.service.activity.common;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.service.RewardService;
import org.jboss.netty.util.internal.ConcurrentHashMap;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.common.WorldBossActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserWorldBossActivity;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WorldBossRankRewardConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCQueryWorldBossRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWorldBossRank;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.TickerNoticeService;
import com.camelgames.doomsdayserver.service.WorldBossService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.effects.IconBoxEffect1Processor;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldBossNode;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class WorldBossActivityManager extends ActivityManager {
    public static WorldBossActivityManager instance;
    protected WorldBossActivityConf currentActivity = null;
    protected Map<Integer, Ranking> rankMap = new ConcurrentHashMap<Integer, Ranking>();
    protected long nextTickerTime = 0; //下一次跑马灯的时间
    public static int broadcast_valid_time = 3600 * 24;

    private long lastTopOneChangeTime = 0; //上一次播放伤害排名第一的广播时间

    public WorldBossActivityManager() {

    }

    public void init() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.WorldBoss;
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        WorldBossActivityConf worldBossConfig = new WorldBossActivityConf(newConf);
        if (worldBossConfig.getBase().isValid()) {
            currentActivity = worldBossConfig;
        }
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        if (currentActivity != null && currentActivity.getId() == activityConfId) {
            //TODO:增加内容
            //            sendCycleGroupActRemove(activityConfId);
            currentActivity = null;
        }

        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        WorldBossActivityConf worldBossConf = new WorldBossActivityConf(newConf);
        if (worldBossConf.getBase().isValid()) {
            currentActivity = worldBossConf;
        }
        return true;
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        int num = getCurrentActivityNum();
        UserWorldBossActivity userWorldBoss = ActivityService.instance.getUserWorldBossActivity(userId, activityId, num);
        if (userWorldBoss == null) {
            LoggerService.debug("userWorldBoss is null ,uid:{}, actId:{}", userId, activityId);
            return GlobalConf.instance.getWorldBossAttackCount();
        }
        int remain = Math.max(0, GlobalConf.instance.getWorldBossAttackCount() - userWorldBoss.getTodayTimes());
        return remain > 0 ? remain : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public void checkStatus() {
        LoggerService.debug("worldBossActManager check status.");
        if (currentActivity == null) {
            return;
        }
        if (!Bootstrap.isStarted()) {
            LoggerService.debug("worldBossActManager.checkStatus, server not start!");
            return;
        }
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        if (!currentActivity.getBase().isEnable() || !currentActivity.getBase().isValid()) {
            clearBossPos(state);
            return;
        }

        if (state == null) {
            int serverOpenTime = ActivityConfManager.instance.getServerLoopOpenTime();
            if (serverOpenTime > 0 && Time.nowInt() > serverOpenTime + currentActivity.getProtectTime()) {
                state = new ActivityState();
                state.setActivityId(currentActivity.getId());
                state.setStartTime(getNextStartTime(System.currentTimeMillis()));
                int currentNum = WorldBossService.instance.getHistoryMaxNum(this.getType().id());
                state.setValue1(currentNum + 1);
                state.setValue2(WorldBossService.instance.computeWorldBossLevel());
                state.setExtendData("boss_pos", new Integer(-1));
                state.setExtendData("pos_index", new Integer(0));
                ActivityService.instance.create(state);
                LoggerService.debug("worldBossActManager check status create new record! id={}, startTime={}", state.getActivityId(), state.getStartTime());
            }
        }

        if (state != null) {
            int nowInt = Time.nowInt();
            if (nowInt >= state.getStartTime() && nowInt < state.getStartTime() + currentActivity.getLastHour() * 3600) {
                refreshBossPos(state);
                int num = state.getValue1();
                Ranking rank = rankMap.get(num);
                if (rank == null) {
                    rank = WorldBossService.instance.loadRank(state.getActivityId(), num, -1, this.getType().id());
                    rankMap.put(num, rank);
                }
                checkHistoryRank(state.getActivityId(), num - 1);
                checkTickerInfo(state.getStartTime() * 1000L, rank);
            } else if (nowInt > state.getStartTime() + currentActivity.getLastHour() * 3600) {
                sendRankReward(state);
                prepareNext(state);
                this.nextTickerTime = 0;
            } else {
                int num = state.getValue1() - 1;
                if (num > 0) {
                    if (!rankMap.containsKey(num)) { //当活动没有开始的时候，需要载入上一次的排名
                        rankMap.put(num, WorldBossService.instance.loadRank(state.getActivityId(), num, -1, this.getType().id()));
                    }
                    checkHistoryRank(state.getActivityId(), num - 1);
                }
                clearBossPos(state);
                this.nextTickerTime = 0;
            }
        }
    }

    private void checkTickerInfo(long activityStartTime, Ranking rank) {
        long tickerInterval = 3600 * 1000L;
        long now = System.currentTimeMillis();
        if (this.nextTickerTime == 0) {
            this.nextTickerTime = createNextTickerTime(now, activityStartTime, tickerInterval);
        } else if (now > this.nextTickerTime) {
            List<RankUnit> units = rank.topN(1);
            if (units.size() >= 1) {
                for (int i = 0; i < 2; ++i) { //要求发送2次
                    TickerNoticeService.instance.addWorldBossDamageRankNotice(units.get(0).getId(), units.get(0).getScore(), this.getType().id());
                }
            }
            this.nextTickerTime = createNextTickerTime(now, this.nextTickerTime, tickerInterval);
        }
    }

    private long createNextTickerTime(long now, long lastTickerTime, long tickerInterval) {
        return now - (now - lastTickerTime) % tickerInterval + tickerInterval;
    }

    protected int getWorldBossMapBuildingGid() {
        return GlobalType.mapWorldBoss.getId();
    }

    protected void clearBossPos(ActivityState state) {
        Integer bossPos = (Integer) state.getExtendData("boss_pos");
        if (bossPos == null || bossPos.intValue() == -1) {
            return;
        } else {
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(bossPos.longValue());
            if (node instanceof WorldBossNode && (node.getGid() == getWorldBossMapBuildingGid())) {
                node.needSync();
                node.delete();
            }
            LoggerService.debug("clear old boss pos! ({}, {}), worldboss node={}", node.x(), node.y(),
                    (node instanceof WorldBossNode) && (node.getGid() == getWorldBossMapBuildingGid()));
            state.setExtendData("boss_pos", -1);
            ActivityService.instance.update(state);
        }

    }

    /**
     * 从num 轮开始检查历史的排名数据，只保留前10的排名
     * 
     * @param activityId
     * @param num
     */
    private void checkHistoryRank(long activityId, int num) {
        for (int i = 0; i < 10; ++i) {
            int round = num - i;
            if (round <= 0) {
                break;
            }
            Ranking r = rankMap.get(round);
            if (r == null || r.size() > 10) {
                rankMap.put(round, WorldBossService.instance.loadRank(activityId, round, 10, this.getType().id()));
            }
        }
        for (int i = 10; i < 20; ++i) {
            int round = num - i;
            if (rankMap.containsKey(round)) {
                rankMap.remove(round);
            }
        }
    }

    public ActivityState getCurrentState() {
        if (currentActivity == null || !currentActivity.getBase().isEnable() || !currentActivity.getBase().isValid()) {
            return null;
        }
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        return state;
    }

    public boolean isActive() {
        ActivityState state = getCurrentState();
        if (state == null) {
            return false;
        } else {
            int nowInt = Time.nowInt();
            return nowInt >= state.getStartTime() && nowInt < state.getStartTime() + currentActivity.getLastHour() * 3600;
        }
    }

    public long getCurrentEndTime() {
        ActivityState state = getCurrentState();
        return state != null ? (state.getStartTime() + currentActivity.getLastHour() * 3600) * Time.Second : 0;
    }

    public int getCurrentActivityNum() {
        if (currentActivity == null) {
            return -1;
        }
        ActivityState state = ActivityService.instance.getActivityStatus(currentActivity.getId());
        return state != null ? state.getValue1() : -1;
    }

    private void refreshBossPos(ActivityState state) {
        Integer bossPos = (Integer) state.getExtendData("boss_pos");
        boolean needRefresh = false;
        if (bossPos == null || bossPos.intValue() == -1) {
            needRefresh = true;
        } else {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(bossPos.longValue());
            needRefresh = !node.isWorldBoss();
        }
        if (needRefresh) {
            int index = (Integer) state.getExtendData("pos_index");
            long baseNodeId = GlobalConf.instance.getWorldBossPos(index);
            WorldBossNode node = MapNodeManager.getInstance().createWorldBossNode(baseNodeId, this.getWorldBossMapBuildingGid(), state.getValue2());
            state.setExtendData("boss_pos", node.getId());
            ActivityService.instance.update(state);
            LoggerService.debug("refresh world boss at {},{}", node.x(), node.y());
            if (Bootstrap.isStarted()) {
                refreshOnlineUserWorldBossInfo();
            }
        }
    }

    private void refreshOnlineUserWorldBossInfo() {
        List<Long> userIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : userIds) {
            UserWorldBossActivity userData = ActivityService.instance.refreshUserWorldBossActivity(userId);
            if (userData != null) {
                ActivityService.instance.updateUserWorldBossActivity(userData);
            }
        }
    }

    private void sendRankReward(ActivityState state) {
        int num = state.getValue1();
        Ranking rank = rankMap.get(num);
        if (rank == null) {
            rank = WorldBossService.instance.loadRank(state.getActivityId(), num, -1, this.getType().id());
            rankMap.put(num, rank);
        }
        sendRankReward(state.getActivityId(), num, rank);
        broadcastRankMail(rank, this.currentActivity);
    }

    protected List<WorldBossRankRewardConf> getWorldBossRankRewardConfs() {
        return ConfigManager.getInstance().getWorldBossRankRewardConfs();
    }

    public void sendRankReward(long activityId, int num, Ranking rank) {
        List<WorldBossRankRewardConf> confs = getWorldBossRankRewardConfs();
        List<Long> userList = rank.greatThan(0);
        LoggerService.debug("send world boss rank reward!id={}, num={}, usercount={}, confcount={}", activityId, num, userList.size(), confs.size());
        for (int index = 0, confIndex = 0; index < userList.size() && confIndex < confs.size(); index++) {
            long userId = userList.get(index);
            int rankNumber = index;
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                LoggerService.error("send world boss rank reward error!not local user! id={}, num={}, userId={}, rankNumber={}", activityId, num, userId,
                        rankNumber);
                continue;
            }
            while (confIndex < confs.size() && !confs.get(confIndex).inRank(rankNumber + 1)) {
                confIndex++;
            }
            if (confIndex < confs.size()) {
                List<Reward> rewards = confs.get(confIndex).getRewards();
                Mails.sendWorldBossRankMail(userId, activityId, num, rankNumber, rewards, this.getType().id());
                List<Reward> iconBoxRewards = confs.get(confIndex).getIconBoxRewards();
                if (iconBoxRewards != null && !iconBoxRewards.isEmpty()) {
                    Reward r = iconBoxRewards.get(0);
                    if (r.getId() == GlobalType.itemIconBoxEffect1.getId()) {
                        AbsIconBoxSkinProcessor processor = new IconBoxEffect1Processor();
                        processor.useWithoutWear(userId, processor.type().getId(), r.getLevel(), 1);
                        RewardLog rewardLog = new RewardLog(processor.type().getId(), r.getLevel(), 1);
                        rewardLog.setLogName("world_boss_rank_buff");
                        RequestContext.addRewardLog(userId, rewardLog);
                        Mails.sendRankIconBoxMail(userId, ActivityType.WorldBoss.id(), rankNumber, r.getId());
                    }
                }
            }
        }
    }

    public void broadcastRankMail(Ranking ranking, WorldBossActivityConf conf) {
        int rankEnd = 10;
        LoggerService.debug("broadcast world boss finished. broadcast rank mail");
        if (ranking.size() == 0) {
            LoggerService.error(String.format("broadcast world boss Activity total rank size is 0 "));
            return;
        }

        // 大循环循环次数
        List<RankUnit> ranks = ranking.topN(rankEnd);
        String[] rankNames = new String[rankEnd];
        for (int i = 0; i < ranks.size(); i++) {
            RankUnit rankUnit = ranks.get(i);
            UserInfo user = AccountService.instance.getUserInfo(rankUnit.getId());
            if (user == null) {
                LoggerService.error(String.format("world boss rank user %d is invalid ", rankUnit.getId()));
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

        if (conf.getBase().getl10nTextNull(WorldBossActivityConf.broadcast_title, GameLanguage.en_US) == null
                || conf.getBase().getl10nTextNull(WorldBossActivityConf.broadcast_content, GameLanguage.en_US) == null) {
            /*
             * 2022.03.09 当前的活动配置没有配这两个字段，和运营确认说不需要，因为本身从活动界面可以看到历史排名
             */
            LoggerService.error("broadcast world boss error, title or content is null ");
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
            String title = conf.getBase().getl10nTextNull(WorldBossActivityConf.broadcast_title, lan);
            String content = conf.getBase().getl10nTextNull(WorldBossActivityConf.broadcast_content, lan, rankNames[0], rankNames[0], rankNames[1],
                    rankNames[2], rankNames[3], rankNames[4], rankNames[5], rankNames[6], rankNames[7], rankNames[8], rankNames[9]);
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

    private void prepareNext(ActivityState state) {
        state.setStartTime(getNextStartTime(System.currentTimeMillis()));
        int currentNum = Math.max(state.getValue1(), WorldBossService.instance.getHistoryMaxNum(this.getType().id()));
        state.setValue1(currentNum + 1);
        state.setValue2(WorldBossService.instance.computeWorldBossLevel());
        clearBossPos(state);
        int index = (Integer) state.getExtendData("pos_index");
        state.setExtendData("pos_index", GlobalConf.instance.getWorldBossPosNextIndex(index));
        ActivityService.instance.update(state);
    }

    private int getNextStartTime(long now) {
        long currentWeekStartTime = Time.startOfWeek(now) + this.currentActivity.getEventDay() * Time.Day;
        if (now >= currentWeekStartTime) {
            currentWeekStartTime += Time.Week;
        }
        return (int) (currentWeekStartTime / 1000);
    }

    public WorldBossActivityConf getCurrentActivity() {
        return currentActivity;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> items = Lists.newArrayList();
        ActivityState state = this.getCurrentState();
        if (state != null && currentActivity != null) {
            ActivityExhibitionItem item = currentActivity.getBase().toExhibitonItem(language);
            if (item != null) {
                item.startTime = state.getStartTime();
                item.endTime = state.getStartTime() + currentActivity.getLastHour() * 3600;
                items.add(item);
            }
        }
        return items;
    }

    private boolean canSendTopOneChangeNotice() {
        if (this.isActive()) {
            ActivityState state = getCurrentState();
            long now = System.currentTimeMillis();
            return now - state.getStartTime() * 1000L > 3 * 3600 * 1000L || now - this.lastTopOneChangeTime > 20 * 60 * 1000L;
        } else {
            return false;
        }
    }
    public void refreshUserRank(long userId, long damage) {
        if (damage > 0) {
            int num = this.getCurrentActivityNum();
            Ranking r = rankMap.get(num);
            if (r != null) {
                synchronized (r) {
                    boolean canSendNotice = canSendTopOneChangeNotice();
                    List<RankUnit> oldTop = null;
                    if (canSendNotice) {
                        oldTop = r.topN(1);
                    }
                    r.recordRanking(userId, damage);
                    if (canSendNotice && oldTop.size() > 0) {
                        RankUnit oldTopUnit = oldTop.get(0);
                        if (oldTopUnit.getId() != userId && oldTopUnit.getScore() < damage) {
                            TickerNoticeService.instance.addWorldBossTopOneChangeNotice(userId, oldTopUnit.getId(), this.getType().id());
                            this.lastTopOneChangeTime = System.currentTimeMillis();
                        }
                    }
                }
            }
        }
    }

    public RankUnit findUserRank(long userId, int num) {
        Ranking r = rankMap.get(num);
        if (r != null && r.hasRanking(userId)) {
            return r.findById(userId);
        } else {
            return null;
        }
    }

    public void queryWorldBossRank(RPCQueryWorldBossRank.Response response) {
        ActivityState state = this.getCurrentState();
        if (state != null) {
            response.hasCurrentRank = this.isActive();
            int num = state.getValue1();
            if (!response.hasCurrentRank) {
                num--;
            }
            for (int i = 0; i < 10; ++i) {
                int round = num - i;
                if (round > 0) {
                    int rankCount = response.hasCurrentRank && i == 0 ? 50 : 10;
                    response.historyRanks.add(createRankList(num - i, rankCount));
                } else {
                    break;
                }
            }
        }

    }

    private ViewWorldBossRank createRankList(int round, int count) {
        ViewWorldBossRank viewRank = new ViewWorldBossRank();
        viewRank.activityNum = round;
        Ranking ranking = rankMap.get(round);
        if (ranking != null) {
            List<RankUnit> unitList = ranking.topN(count);
            for (RankUnit u : unitList) {
                long userId = u.getId();
                long damage = u.getScore();
                ViewUserSimple viewUser = new ViewUserSimple();
                viewUser.id = userId;
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user != null) {
                    viewUser.name = user.getName();
                    if (user.getAllianceId() > 0) {
                        WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                        viewUser.allianceShortName = worldAlliance.getShortName();
                    }
                }
                viewRank.ranks.add(viewUser);
                viewRank.damages.add(damage);
            }
        }
        return viewRank;
    }

    public long getNextTickerTime() {
        return nextTickerTime;
    }

    public void setNextTickerTime(long nextTickerTime) {
        this.nextTickerTime = nextTickerTime;
    }

    public long getLastTopOneChangeTime() {
        return lastTopOneChangeTime;
    }
}
