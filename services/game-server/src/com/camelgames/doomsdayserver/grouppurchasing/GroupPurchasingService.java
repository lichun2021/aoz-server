package com.camelgames.doomsdayserver.grouppurchasing;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingMailType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf.MileStone;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf.PersonalRewardConf;
import com.camelgames.doomsdayserver.bean.activity.common.GroupPurchasingActivityConf.RankRewardConf;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAchieve;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLottery;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLotteryResult;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingScoreOperate;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingAllianceLike;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingServerLike;
import com.camelgames.doomsdayserver.grouppurchasing.bean.gamedb.GroupPurchasingUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.schedules.GroupPurchasingUpdateUserScoreEvent;
import com.camelgames.doomsdayserver.grouppurchasing.schedules.LoadGroupPurchasingInitDataEvent;
import com.camelgames.doomsdayserver.grouppurchasing.schedules.UpdateGroupPuchasingActServerEvent;
import com.camelgames.doomsdayserver.grouppurchasing.schedules.UpdateGroupPurchasingScoreEvent;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingAllianceInfo;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingAllianceRank;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingPersonalInfo;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingPersonalRank;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingPersonalTask;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingScoreRank;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingServerInfo;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingServerRank;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingServerScoreInfo;
import com.camelgames.doomsdayserver.legendwar.LegendWarService;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.grouppurchasing.RPCGroupPurchasingUpdateAlliUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.GroupPurchasingActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class GroupPurchasingService {
    public static GroupPurchasingService instance = new GroupPurchasingService();

    private Map<Long, List<ViewUserSimple>> lotteryResults = Maps.newConcurrentMap();
    private Map<Long, Long> lotteryResultRefTimes = Maps.newConcurrentMap();

    protected GameStorageManager storageManager;

    public GroupPurchasingService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(GroupPurchasingUserScore score) {
        this.storageManager.create(score);
    }

    public void update(GroupPurchasingUserScore score) {
        this.storageManager.update(score);
    }

    public void create(GroupPurchasingAllianceScore score) {
        this.storageManager.create(score);
    }

    public void update(GroupPurchasingAllianceScore score) {
        this.storageManager.update(score);
    }

    public void onBootstrap() {
        GroupPurchasingDataManager.instance.loadInitData();
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadGroupPurchasingInitDataEvent(), Time.Minute,
                Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateGroupPurchasingScoreEvent(), Time.Minute,
                Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateGroupPuchasingActServerEvent(), Time.Minute,
                Time.Minute);
    }

    public GroupPurchasingUserScore findUserScore(long actId, long userId) {
        List<GroupPurchasingUserScore> scores = this.storageManager.query(GroupPurchasingUserScore.class, userId);
        for (GroupPurchasingUserScore score : scores) {
            if (score.getActId() == actId) {
                return score;
            }
        }
        return null;
    }

    public boolean isValid() {
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        if (act == null) {
            return false;
        }
        return act.isActValid();
    }

    public GroupPurchasingUserScore getOrCreateUserScore(long actId, long userId) {
        GroupPurchasingUserScore score = this.findUserScore(actId, userId);
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getActById(actId);
        if (act == null) {
            return null;
        }
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getActById(actId);
        if (conf == null) {
            return null;
        }
        if (score == null) {
            score = new GroupPurchasingUserScore();
            score.setActId(actId);
            score.setUserId(userId);
            score.setAllianceId(wu.getAllianceId());
            List<PersonalRewardConf> rewards = conf.getPersonalRewards();
            List<Integer> status = Lists.newArrayList();
            for (int i = 0; i < rewards.size(); i++) {
                status.add(0);
            }
            score.setStatus(status);
            this.create(score);
        } else {
            if (score.getAllianceId() == 0 && wu.hasAlliance()) {
                score.setAllianceId(wu.getAllianceId());
                this.update(score);
            }
        }
        return score;
    }

    public GroupPurchasingAllianceScore findAllianceScore(long actId, long allianceId) {
        List<GroupPurchasingAllianceScore> scores = this.storageManager.query(GroupPurchasingAllianceScore.class,
                allianceId);
        for (GroupPurchasingAllianceScore score : scores) {
            if (score.getActId() == actId) {
                return score;
            }
        }
        return null;
    }

    public GroupPurchasingAllianceScore getOrCreateAllianceScore(long actId, long allianceId) {
        GroupPurchasingAllianceScore score = this.findAllianceScore(actId, allianceId);
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getActById(actId);
        if (act == null) {
            return null;
        }
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getActById(actId);
        if (conf == null) {
            return null;
        }
        if (score == null) {
            score = new GroupPurchasingAllianceScore();
            score.setActId(actId);
            score.setAllianceId(allianceId);
            this.create(score);
        }
        return score;
    }

    public void updateAlliUserData(UserInfo user) {
        RPCGroupPurchasingUpdateAlliUserData.Request r = new RPCGroupPurchasingUpdateAlliUserData.Request();
        r.viewUser = LegendWarService.instance.createLegendUserInfo(user.getId());
        if (user.hasAlliance()) {
            r.viewAlli = LegendWarService.instance.createLegendAlliInfo(user.getAllianceId());
        }
        GroupPurchasingUpdateUserScoreEvent ent = new GroupPurchasingUpdateUserScoreEvent(10 * Time.Second,
                user.getId(), r);
        if (ScheduleEventManager.instance.hasFuture(ent.getId())) {
            return;
        }
        ScheduleEventManager.instance.submit(ent);
    }

    public void bindAlliance(long userId) {
        GroupPurchasingAct act = GroupPurchasingDataManager.instance.getCurAct();
        if (act == null)
            return;
        GroupPurchasingService.instance.getOrCreateUserScore(act.getActId(), userId);
    }

    public void recordScore(long actId, long userId, int score) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        GroupPurchasingService.instance.updateAlliUserData(user);
        GroupPurchasingUserScore userScore = GroupPurchasingService.instance.getOrCreateUserScore(actId, userId);
        if (userScore == null) {
            return;
        }
        userScore.addScore(score);
        userScore.setRefreshTime(Time.nowLong());
        update(userScore);
        if (userScore.getAllianceId() > 0) {
            WorldAllianceLockManager.getInstance().lockAlliance(userScore.getAllianceId());
            GroupPurchasingAllianceScore alliScore = GroupPurchasingService.instance.getOrCreateAllianceScore(actId,
                    userScore.getAllianceId());
            if (alliScore != null) {
                alliScore.addScore(score);
                GroupPurchasingService.instance.update(alliScore);
            }
        }
        GroupPurchasingScoreOperate op = new GroupPurchasingScoreOperate();
        op.setActId(actId);
        op.setUserId(userId);
        op.setAllianceId(userScore.getAllianceId());
        op.setServerId(user.getFromServerId());
        op.setScore(score);
        GroupPurchasingDbToolManager.instance.create(op);
    }

    public ViewGroupPurchasingPersonalInfo getPersonalView(GroupPurchasingUserScore userScore,
            GroupPurchasingActivityConf conf, GroupPurchasingAct act) {
        if (userScore == null) {
            Assertion.notNull(userScore, RPCErrorType.ErrorDataError, "GroupPurchasingUserScore is null");
        }
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userScore.getUserId());
        if (wu.hasAlliance()) {
            if (userScore.getAllianceId() == 0) {
                userScore.setAllianceId(wu.getAllianceId());
                update(userScore);
            }
        }

        Set<Integer> newTipsSet = conf.getNewTipsSet();
        Set<Integer> finishNewTips = userScore.getFinishNewTips();
        ViewGroupPurchasingPersonalInfo view = new ViewGroupPurchasingPersonalInfo();
        view.score = userScore.getScore();
        List<PersonalRewardConf> taskConfs = conf.getPersonalRewards();
        for (int i = 0; i < taskConfs.size(); i++) {
            PersonalRewardConf taskConf = taskConfs.get(i);
            int status = userScore.getStatus().get(i);
            ViewGroupPurchasingPersonalTask taskView = new ViewGroupPurchasingPersonalTask();
            taskView.target = taskConf.getMojo();
            taskView.rewards = Collections.unmodifiableList(taskConf.getRewards());
            taskView.ticket = taskConf.getTicket();
            if (conf.isShowNewTip() && newTipsSet.contains(taskConf.getMojo())) {
                taskView.isNew = !finishNewTips.contains(taskConf.getMojo());
            } else {
                taskView.isNew = false;
            }
            if (status == 1) {
                taskView.status = RewardStatus.received.id();
            } else {
                taskView.status = userScore.getScore() >= taskConf.getMojo() ? RewardStatus.notReceived.id()
                        : RewardStatus.locked.id();
            }
            view.tasks.add(taskView);
        }
        GroupPurchasingLottery gpLottery = GroupPurchasingDataManager.instance.getGroupPurchasingLottery(
                userScore.getActId(), conf.getServerGroupMap().get(ConstantConfig.server_id));
        if (gpLottery != null) {
            view.lotteryResult.addAll(Lists.newArrayList(gpLottery.getFirstPrize(), gpLottery.getSecondPrize(),
                    gpLottery.getThirdPrize()));
        }
        Map<Integer, List<Reward>> rewardConfs = conf.getLotteryRewards();
        for (int i = 1; i <= 3; i++) {
            view.rewards.add(rewardConfs.get(i));
        }
        if (act.isLotterySettle()) {
            if (userScore.getLottery() != null && userScore.getLottery().equals(gpLottery.getFirstPrize())
                    && userScore.getLotteryReward() == 0) {
                userScore.setLotteryReward(1);
                this.update(userScore);
            }
        }
        view.lottery = userScore.getLottery();
        view.alliancePay = userScore.isAlliancePay();
        view.serverPay = userScore.isServerPay();
        view.lotteryReward = act.isInPurchasing() && act.isLotterySettle() ? userScore.getLotteryReward() : -1;
        if (userScore.getAllianceId() > 0) {
            WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(userScore.getAllianceId());
            view.alli = ViewService.instance.createAllianceSimplestViewWithoutDB(wa);
        }
        return view;
    }

    public ViewGroupPurchasingAllianceInfo getAllianceView(long actId, GroupPurchasingUserScore userScore,
            GroupPurchasingActivityConf conf) {
        ViewGroupPurchasingAllianceInfo view = new ViewGroupPurchasingAllianceInfo();
        if (userScore.getAllianceId() == 0) {
            view.score = 0;
        } else {
            GroupPurchasingAllianceScore alliScore = this.findAllianceScore(actId, userScore.getAllianceId());
            view.score = alliScore != null ? alliScore.getScore() : 0;
            WorldAlliance alli = WorldAllianceManager.getInstance().getAllianceRead(userScore.getAllianceId());
            if (alli != null) {
                view.bindAlli = ViewService.instance.createAllianceSimplestViewWithoutDB(alli);
            }
        }
        List<MileStone> alliancMileStone = conf.getAllianceMileStone();
        for (MileStone m : alliancMileStone) {
            view.info.add(m.toView());
        }
        view.buffGid = conf.getAllianceEffectGid();
        view.firstBuffGid = conf.getFirstAllianceEffectGid();
        view.newItemTips = Lists.newArrayList(GameUtility.computeSetSubtraction(conf.getNewAllianceItem(), userScore.getAllianceNewTips()));
        return view;
    }

    public List<GroupPurchasingUserScore> getUserScores(long actId) {
        List<GroupPurchasingUserScore> scores = this.storageManager.getDbTool().getList(
                "select * from " + GroupPurchasingUserScore.EntryTableName + " where act_id = ?;",
                new Object[] { actId }, GroupPurchasingUserScore.class);
        return scores;
    }

    public ViewGroupPurchasingServerInfo getServerView(long actId, GroupPurchasingUserScore userScore, GroupPurchasingActivityConf conf) {
        List<GroupPurchasingUserScore> scores = this.getUserScores(actId);
        ViewGroupPurchasingServerInfo view = new ViewGroupPurchasingServerInfo();
        if (scores != null) {
            view.score = scores.stream().mapToInt(GroupPurchasingUserScore::getScore).sum();
        } else {
            view.score = 0;
        }
        List<MileStone> serverMileStone = conf.getServerMileStone();
        for (MileStone m : serverMileStone) {
            view.info.add(m.toView());
        }
        view.buffGid = conf.getServerEffectGid();
        view.firstBuffGid = conf.getFirstServerEffectGid();
        view.newItemTips = Lists.newArrayList(GameUtility.computeSetSubtraction(conf.getNewServerItem(), userScore.getServerNewTips()));
        return view;
    }

    public ViewGroupPurchasingPersonalRank queryPersonalRank(long actId, long userId,
            GroupPurchasingActivityConf conf) {
        ViewGroupPurchasingPersonalRank view = new ViewGroupPurchasingPersonalRank();
        int rankMax = conf.getPersonalRankMax();
        int myselfRankMax = 100;
        List<ViewUserSimple> userRanks = GroupPurchasingDbToolManager.instance.queryUserRank(actId,
                conf.getServerGroupMap().get(ConstantConfig.server_id), Math.max(rankMax, myselfRankMax));
        List<ViewUserSimple> ranks = Lists.newArrayList();
        for (int i = 0; i < userRanks.size(); i++) {
            ViewUserSimple userView = userRanks.get(i);
            if (i < rankMax) {
                ranks.add(userView);
            }
            if (userView.id == userId) {
                view.myRank = userView.commonRankIndex;
            }
        }
        view.ranks = ranks;
        GroupPurchasingCrossUserScore score = GroupPurchasingDataManager.instance.getCrossUserScore(actId, userId);
        if (score != null) {
            ViewUserSimple userView = new ViewUserSimple();
            userView.id = userId;
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            userView.name = wu.getName();
            userView.icon = wu.getSystemIcon();
            userView.customIcon = wu.getCustomIcon();
            userView.iconBox = wu.getIconBox();
            userView.commnRankScore = (long) score.getScore();
            userView.serverId = ConstantConfig.server_id;
            if (wu.hasAlliance()) {
                userView.allianceId = wu.getAllianceId();
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                userView.allianceFullName = wa.getName();
                userView.allianceShortName = wa.getShortName();
            }
            view.selfRank = userView;
        }
        for (RankRewardConf rankConf : conf.getPersonalRankRewards()) {
            view.rewards.add(rankConf.toMessage());
        }
        GroupPurchasingAchieve achieve = GroupPurchasingDataManager.instance.getGroupPurchasingAchieve(actId,
                conf.getServerGroupMap().get(ConstantConfig.server_id));
        if (achieve != null && achieve.getUserId() != GroupPurchasingAchieve.NONE) {
            UserInfo info = AccountService.instance.getUserInfo(achieve.getUserId());
            if (info != null) {
                int serverId = info.getFromServerId();
                String name = info.getName();
                if (info.hasAlliance()) {
                    AllianceInfo alli = AllianceService.instance.getAllianceInfo(info.getAllianceId());
                    view.firstUser = "#" + serverId + " (" + alli.getShortName() + ") " + name;
                } else {
                    view.firstUser = "#" + serverId + " " + name;
                }
            }
        }
        return view;
    }

    public ViewGroupPurchasingAllianceRank queryAllianceRank(long actId, long userId,
            GroupPurchasingActivityConf conf) {
        ViewGroupPurchasingAllianceRank view = new ViewGroupPurchasingAllianceRank();
        int rankMax = conf.getAllianceRankMax();
        int myselfRankMax = 30;
        List<ViewAlliance> alliRanks = GroupPurchasingDbToolManager.instance.queryAllianceRank(actId,
                conf.getServerGroupMap().get(ConstantConfig.server_id), Math.max(rankMax, myselfRankMax));
        GroupPurchasingUserScore userScore = this.findUserScore(actId, userId);
        List<ViewAlliance> ranks = Lists.newArrayList();
        for (int i = 0; i < alliRanks.size(); i++) {
            ViewAlliance alliView = alliRanks.get(i);
            if (i < rankMax) {
                ranks.add(alliView);
            }
            if (userScore != null && userScore.getAllianceId() == alliView.id) {
                view.myRank = alliView.commonRankIndex;
            }
        }
        view.ranks = ranks;
        if (userScore != null && userScore.getAllianceId() > 0) {
            GroupPurchasingCrossAllianceScore score = GroupPurchasingDataManager.instance.getCrossAllianceScore(actId,
                    userScore.getAllianceId());
            if (score != null) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(userScore.getAllianceId());
                ViewAlliance alliView = ViewService.instance.createAllianceSimplestViewWithoutDB(wa);
                alliView.commnRankScore = (long) score.getScore();
                view.selfRank = alliView;
            }
        }
        for (RankRewardConf rankConf : conf.getAllianceRankRewards()) {
            view.rewards.add(rankConf.toMessage());
        }

        GroupPurchasingAchieve achieve = GroupPurchasingDataManager.instance.getGroupPurchasingAchieve(actId,
                conf.getServerGroupMap().get(ConstantConfig.server_id));
        if (achieve != null && achieve.getAllianceId() != GroupPurchasingAchieve.NONE) {
            AllianceInfo info = AllianceService.instance.getAllianceInfo(achieve.getAllianceId());
            if (info != null) {
                view.firstAlliance = info.alliStr();
            }
        }

        return view;
    }

    public ViewGroupPurchasingServerRank queryServerRank(long actId, GroupPurchasingActivityConf conf) {
        ViewGroupPurchasingServerRank view = new ViewGroupPurchasingServerRank();
        int rankMax = conf.getServerRankMax();
        int myselfRankMax = conf.getGroupMap().get(conf.getServerGroupMap().get(ConstantConfig.server_id)).size();
        List<ViewGroupPurchasingServerScoreInfo> serverRanks = GroupPurchasingDbToolManager.instance.queryServerRank(
                actId, conf.getServerGroupMap().get(ConstantConfig.server_id), Math.max(rankMax, myselfRankMax));
        List<ViewGroupPurchasingServerScoreInfo> ranks = Lists.newArrayList();
        for (int i = 0; i < serverRanks.size(); i++) {
            ViewGroupPurchasingServerScoreInfo serverView = serverRanks.get(i);
            if (i < rankMax) {
                ranks.add(serverView);
            }
            if (serverView.id == ConstantConfig.server_id) {
                view.myRank = serverView.commonRankIndex;
            }
        }
        view.ranks = ranks;
        GroupPurchasingCrossServerScore score = GroupPurchasingDataManager.instance.getCrossServerScore(actId);
        if (score != null) {
            ViewGroupPurchasingServerScoreInfo serverView = new ViewGroupPurchasingServerScoreInfo();
            serverView.id = ConstantConfig.server_id;
            serverView.commnRankScore = (long) score.getScore();
            view.selfRank = serverView;
        }
        for (RankRewardConf rankConf : conf.getServerRankRewards()) {
            view.rewards.add(rankConf.toMessage());
        }
        GroupPurchasingAchieve achieve = GroupPurchasingDataManager.instance.getGroupPurchasingAchieve(actId,
                conf.getServerGroupMap().get(ConstantConfig.server_id));
        if (achieve != null && achieve.getServerId() != GroupPurchasingAchieve.NONE) {
            view.firstServer = achieve.getServerId();
        }
        return view;
    }

    private List<Reward> excludeIconBox(List<Reward> rewards) {
        List<Reward> rewardsExcludeInconBox = Lists.newArrayList();
        for (Reward reward : rewards) {
            if (!GlobalType.isIconBoxSkin(reward.getId())) {
                rewardsExcludeInconBox.add(reward);
            }
        }
        return rewardsExcludeInconBox;
    }

    private void sendBoxIcon(long userId, List<Reward> rewards) {
        for (Reward reward : rewards) {
            if (GlobalType.isIconBoxSkin(reward.getId())) {
                directUseIconBox(userId, reward);
                break;
            }
        }
    }

    private void directUseIconBox(long userId, Reward reward) {
        AbsIconBoxSkinProcessor processor = (AbsIconBoxSkinProcessor) ItemService.instance
                .getUsableItemProcessor(GlobalType.get(reward.getId()));
        processor.directUse(userId, reward.getLevel());
        RewardLog rewardLog = new RewardLog(processor.type().getId(), reward.getLevel(), 1);
        RequestContext.addRewardLog(userId, rewardLog);
    }

    public void sendLotteryRewardMail(GroupPurchasingActivityConf conf) {
        List<GroupPurchasingLotteryResult> list = GroupPurchasingDbToolManager.instance
                .queryLotteryResults(conf.getBase().getId());
        Map<Integer, List<Reward>> lotteryRewards = conf.getLotteryRewards();
        for (GroupPurchasingLotteryResult l : list) {
            if (lotteryRewards.containsKey(l.getLotteryType().id())) {
                GroupPurchasingUserScore score = this.findUserScore(conf.getBase().getId(), l.getUserId());
                if (score.getLotteryReward() == 1) {
                    List<Reward> rewards = lotteryRewards.get(l.getLotteryType().id());
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(l.getUserId());
                    if (wu != null && wu.isLocalUser()) {
                        String title = conf.getBase().getContent3("10", wu.getLanguage());
                        String content = conf.getBase().getl10nTextNull("11", wu.getLanguage(),
                                l.getLotteryType().id());
                        Mails.sendGroupPurchasingMail(GroupPurchasingMailType.LotteryReward, l.getUserId(),
                                conf.getBase().getId(), rewards, l.getLotteryType().id(), 0, title, content);
                    }
                    score.setLotteryReward(2);
                    this.update(score);
                }
            }
        }
    }

    public void sendPersonalRankMail(GroupPurchasingActivityConf conf) {
        List<ViewUserSimple> userRanks = GroupPurchasingDbToolManager.instance.queryUserRank(conf.getBase().getId(),
                conf.getServerGroupMap().get(ConstantConfig.server_id), conf.getPersonalRankMax());
        List<RankRewardConf> rankConfs = conf.getPersonalRankRewards();
        for (int i = 0; i < userRanks.size(); i++) {
            ViewUserSimple user = userRanks.get(i);
            if (WorldUserManager.getInstance().isLocalUser(user.id)) {
                for (RankRewardConf rankConf : rankConfs) {
                    if (rankConf.isCurrentReward(user.commonRankIndex)) {
                        List<Reward> rewards = rankConf.getRewards();
                        WorldUser wu = WorldUserManager.getInstance().getUserRead(user.id);
                        if (wu != null && wu.isLocalUser()) {
                            sendBoxIcon(user.id, rewards);
                            String title = conf.getBase().getContent3("4", wu.getLanguage());
                            String content = conf.getBase().getl10nTextNull("5", wu.getLanguage(),
                                    user.commonRankIndex + 1);
                            Mails.sendGroupPurchasingMail(GroupPurchasingMailType.PersonalRank, user.id,
                                    conf.getBase().getId(), excludeIconBox(rewards), user.commonRankIndex, 0, title,
                                    content);
                        }

                    }
                }
            }
        }
    }

    public int getPersonalRewardCount(GroupPurchasingActivityConf conf, long userId) {
        GroupPurchasingUserScore score = this.findUserScore(conf.getBase().getId(), userId);
        if (score == null) {
            return 0;
        }
        List<PersonalRewardConf> rewardConfs = conf.getPersonalRewards();
        List<Integer> status = score.getStatus();
        int count = 0;
        for (int i = 0; i < rewardConfs.size(); i++) {
            PersonalRewardConf rewardConf = rewardConfs.get(i);
            if (score.getScore() >= rewardConf.getMojo() && status.get(i) == 0) {
                count++;
            }
        }
        return count;
    }

    public void sendUnrecievePersonalReward(GroupPurchasingActivityConf conf) {
        List<GroupPurchasingUserScore> scores = this.storageManager.getDbTool().getList(
                "select * from " + GroupPurchasingUserScore.EntryTableName + " where act_id = ?;",
                new Object[] { conf.getBase().getId() }, GroupPurchasingUserScore.class);
        if (scores == null || scores.size() == 0) {
            return;
        }
        List<PersonalRewardConf> rewardConfs = conf.getPersonalRewards();
        for (GroupPurchasingUserScore score : scores) {
            List<Reward> rewards = Lists.newArrayList();
            List<Integer> status = score.getStatus();
            for (int i = 0; i < rewardConfs.size(); i++) {
                PersonalRewardConf rewardConf = rewardConfs.get(i);
                if (score.getScore() >= rewardConf.getMojo() && status.get(i) == 0) {
                    status.set(i, 1);
                    rewards = RewardUtil.combine(rewards, rewardConf.getRewards());
                }
            }
            if (rewards.size() > 0) {
                this.update(score);
                WorldUser wu = WorldUserManager.getInstance().getUserRead(score.getUserId());
                if (wu != null && wu.isLocalUser()) {
                    String title = conf.getBase().getContent3("1", wu.getLanguage());
                    String content = conf.getBase().getContent3("3", wu.getLanguage());
                    Mails.sendGroupPurchasingMail(GroupPurchasingMailType.PersonalScore, score.getUserId(),
                            score.getActId(), rewards, 0, score.getScore(), title, content);
                }
            }
        }
    }

    public void sendAllianceRankMail(GroupPurchasingActivityConf conf) {
        List<ViewAlliance> alliRanks = GroupPurchasingDbToolManager.instance.queryAllianceRank(conf.getBase().getId(),
                conf.getServerGroupMap().get(ConstantConfig.server_id), conf.getAllianceRankMax());
        List<RankRewardConf> rankConfs = conf.getAllianceRankRewards();
        for (int i = 0; i < alliRanks.size(); i++) {
            ViewAlliance alli = alliRanks.get(i);
            if (alli.serverId == ConstantConfig.server_id) {
                for (RankRewardConf rankConf : rankConfs) {
                    if (rankConf.isCurrentReward(alli.commonRankIndex)) {
                        List<Reward> rewards = rankConf.getRewards();
                        for (long userId : AllianceService.instance.getAllianceMemberIdList(alli.id)) {
                            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                            if (wu != null && wu.isLocalUser()) {
                                String title = conf.getBase().getContent3("6", wu.getLanguage());
                                String content = conf.getBase().getl10nTextNull("7", wu.getLanguage(),
                                        alli.commonRankIndex + 1);
                                Mails.sendGroupPurchasingMail(GroupPurchasingMailType.AllianceRank, userId,
                                        conf.getBase().getId(), rewards, alli.commonRankIndex, 0, title, content);
                            }
                        }
                    }
                }
            }
        }
    }
    
    public void sendAllianceBuffMail(GroupPurchasingActivityConf conf, int buffGid, long allianceId) {
        ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(buffGid, 0);
        if (levelConf == null) {
            LoggerService.error("group purchasing alliance buff gid error {}", buffGid);
            return;
        }
        int day = levelConf.getDuration() / Time.DailyTime;
        WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        for (long userId : AllianceService.instance.getAllianceMemberIdList(allianceId)) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu != null && wu.isLocalUser()) {
                String title = conf.getBase().getContent3("12", wu.getLanguage());
                String content = "";
                String alliName = "(" + wa.getShortName() + ")" + wa.getName();
                if (buffGid == conf.getFirstAllianceEffectGid()) {
                    content = conf.getBase().getl10nTextNull("13", wu.getLanguage(), alliName, day);
                } else {
                    content = conf.getBase().getl10nTextNull("16", wu.getLanguage(), alliName, day);
                }
                Mails.sendGroupPurchasingMail(GroupPurchasingMailType.AllianceBuff, userId, conf.getBase().getId(), buffGid, title, content);
            }
        }
    }
    
    public void createServerBuffBroadcastMail(GroupPurchasingActivityConf conf, int buffGid) {
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setTitleId(-1L);
        broadcast.setContentId(-1L);
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Time.nowInt());
        broadcast.setEnd(conf.getBase().getEndTime());
        broadcast.setMailType(MailType.GroupPurchasingBuffBroadcast);
        Map<String, String> extData = new HashMap<>();
        extData.put("aid", String.valueOf(conf.getBase().getId()));
        extData.put("buff", String.valueOf(buffGid));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }
    
    public void sendServerBuffMail(UserInfo user, Map<String, String> extData) {
        long activityId = Long.valueOf(extData.get("aid"));
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getActById(activityId);
        if (conf == null) {
            LoggerService.error("group purchasing activity is end aid {}", activityId);
            return;
        }
        int buff = Integer.valueOf(extData.get("buff"));
        ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(buff, 0);
        if (levelConf == null) {
            LoggerService.error("group purchasing server buff gid error {}", buff);
            return;
        }
        int day = levelConf.getDuration() / Time.DailyTime;
        String title = conf.getBase().getContent3("14", user.getLanguage());
        String content = "";
        if (buff == conf.getFirstServerEffectGid()) {
            content = conf.getBase().getl10nTextNull("15", user.getLanguage(), "#" + ConstantConfig.server_id, day);
        } else {
            content = conf.getBase().getl10nTextNull("17", user.getLanguage(), "#" + ConstantConfig.server_id, day);
        }
        Mails.sendGroupPurchasingMail(GroupPurchasingMailType.ServerBuff, user.getId(), conf.getBase().getId(), buff, title, content);
    }

    public void createServerRankBroadcastMail(GroupPurchasingActivityConf conf) {
        List<ViewGroupPurchasingServerScoreInfo> serverRanks = GroupPurchasingDbToolManager.instance.queryServerRank(
                conf.getBase().getId(), conf.getServerGroupMap().get(ConstantConfig.server_id),
                conf.getServerRankMax());
        List<RankRewardConf> rankConfs = conf.getServerRankRewards();
        for (int i = 0; i < serverRanks.size(); i++) {
            ViewGroupPurchasingServerScoreInfo rank = serverRanks.get(i);
            if (rank.id == ConstantConfig.server_id) {
                for (RankRewardConf rankConf : rankConfs) {
                    if (rankConf.isCurrentReward(rank.commonRankIndex)) {
                        List<Reward> rewards = rankConf.getRewards();
                        BroadcastMail broadcast = new BroadcastMail();
                        broadcast.setTitleId(-1L);
                        broadcast.setContentId(-1L);
                        broadcast.setSendTime(Time.nowInt());
                        broadcast.setStart(Time.nowInt());
                        broadcast.setEnd(conf.getBase().getEndTime() + Time.DailyTime);
                        broadcast.setMailType(MailType.GroupPurchasingBroadcast);
                        Map<String, String> extData = new HashMap<>();
                        extData.put("aid", String.valueOf(conf.getBase().getId()));
                        extData.put("rewards", RewardUtil.to(rewards));
                        extData.put("rank", String.valueOf(rank.commonRankIndex));
                        broadcast.setExtData(extData);
                        MailService.instance.create(broadcast);
                    }
                }
            }
        }
    }

    public void sendServerRankMail(UserInfo user, Map<String, String> extData) {
        long activityId = Long.valueOf(extData.get("aid"));
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getActById(activityId);
        if (conf == null) {
            return;
        }
        List<Reward> rewards = RewardUtil.from(extData.get("rewards"));
        int rank = Integer.valueOf(extData.get("rank"));
        String title = conf.getBase().getContent3("8", user.getLanguage());
        String content = conf.getBase().getl10nTextNull("9", user.getLanguage(), rank + 1);
        Mails.sendGroupPurchasingMail(GroupPurchasingMailType.ServerRank, user.getId(), activityId, rewards, rank, 0,
                title, content);
    }

    public void getUserScoreReward(GroupPurchasingActivityConf conf, UserInfo user, int index) {
        GroupPurchasingUserScore score = this.findUserScore(conf.getBase().getId(), user.getId());
        Assertion.notNull(score, RPCErrorType.ErrorDataError, "user %d score is null", user.getId());
        PersonalRewardConf taskConf = conf.getPersonalRewards().get(index);
        int status = score.getStatus().get(index);
        Assertion.isTrue(status == 0 && score.getScore() >= taskConf.getMojo(), RPCErrorType.ErrorDataError,
                "user %d task %d not finish", user.getId(), index);
        score.getStatus().set(index, 1);
        this.update(score);
        List<Reward> rewards = Lists.newArrayList();
        rewards = RewardUtil.combine(rewards, taskConf.getRewards());
        if (taskConf.getTicket() != null) {
            rewards.add(taskConf.getTicket());
        }
        RewardService.getInstance().giveRewards(user, rewards);
    }

    public void getLotteryReward(GroupPurchasingActivityConf conf, GroupPurchasingAct act, UserInfo user) {
        GroupPurchasingUserScore score = this.findUserScore(conf.getBase().getId(), user.getId());
        Assertion.isTrue(score != null && score.getLotteryReward() == 1,
                RPCErrorType.ErrorGroupPurchasingCantRewardLottery, "user %d can't get lottery reward", user.getId());
        Map<Integer, List<Reward>> lotteryRewards = conf.getLotteryRewards();
        GroupPurchasingLotteryResult lotteryResult = GroupPurchasingDbToolManager.instance
                .queryLotteryResults(act.getActId(), user.getId());
        Assertion.notNull(lotteryResult, RPCErrorType.ErrorGroupPurchasingCantRewardLottery,
                "user %d can't get lottery reward", user.getId());
        List<Reward> rewards = lotteryRewards.get(lotteryResult.getLotteryType().id());
        RewardService.getInstance().giveRewards(user, rewards);
        score.setLotteryReward(2);
        this.update(score);
    }

    public Map<Integer, List<ViewUserSimple>> getLotteryResult(GroupPurchasingActivityConf conf) {
        List<ViewUserSimple> list = null;
        long now = Time.nowLong();
        long lastRefreshTime = this.lotteryResultRefTimes.getOrDefault(conf.getBase().getId(), 0L);
        if (now - lastRefreshTime < Time.Minute) {
            list = this.lotteryResults.get(conf.getBase().getId());
        }
        if (list == null) {
            list = GroupPurchasingDbToolManager.instance.queryLotteryResults(conf.getBase().getId(),
                    conf.getServerGroupMap().get(ConstantConfig.server_id));
            this.lotteryResults.put(conf.getBase().getId(), list);
            this.lotteryResultRefTimes.put(conf.getBase().getId(), now);
        }
        Map<Integer, List<ViewUserSimple>> map = Maps.newHashMap();
        for (ViewUserSimple view : list) {
            if (map.containsKey(view.commonRankIndex)) {
                List<ViewUserSimple> l = map.get(view.commonRankIndex);
                l.add(view);
            } else {
                List<ViewUserSimple> l = Lists.newArrayList();
                l.add(view);
                map.put(view.commonRankIndex, l);
            }
        }
        return map;
    }

    public void sendFirstUserTicker(GroupPurchasingAchieve achieve) {
        UserInfo info = AccountService.instance.getUserInfo(achieve.getUserId());
        if (info != null) {
            String firstUser = "";
            int serverId = info.getFromServerId();
            String name = info.getName();
            if (info.hasAlliance()) {
                AllianceInfo alli = AllianceService.instance.getAllianceInfo(info.getAllianceId());
                firstUser = "#" + serverId + " (" + alli.getShortName() + ") " + name;
            } else {
                firstUser = "#" + serverId + " " + name;
            }
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.GroupPurchasingUser.id();
            List<Long> activeUserIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : activeUserIds) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user == null) {
                    continue;
                }
                ticker.value1 = firstUser;
                CommonResponse.addUpdateView(userId, ticker);
            }
        }
    }

    public void sendFirstAllianceTicker(GroupPurchasingAchieve achieve) {
        AllianceInfo info = AllianceService.instance.getAllianceInfo(achieve.getAllianceId());
        if (info != null) {
            String firstAlliance = info.alliStr();
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.GroupPurchasingAlliance.id();
            List<Long> activeUserIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : activeUserIds) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                if (user == null) {
                    continue;
                }
                ticker.value1 = firstAlliance;
                CommonResponse.addUpdateView(userId, ticker);
            }
        }
    }

    public void sendFirstServerTicker(GroupPurchasingAchieve achieve) {
        ViewTicker ticker = new ViewTicker();
        ticker.type = TickerNoticeType.GroupPurchasingServer.id();
        List<Long> activeUserIds = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : activeUserIds) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            if (user == null) {
                continue;
            }
            ticker.value1 = String.valueOf(achieve.getServerId());
            CommonResponse.addUpdateView(userId, ticker);
        }
    }
    
    public List<GroupPurchasingServerLike> getServerLikes(long userId) {
        return this.storageManager.query(GroupPurchasingServerLike.class, userId);
    }
    
    public GroupPurchasingServerLike getServerLike(long userId, long svrUserId) {
        List<GroupPurchasingServerLike> likes = this.getServerLikes(userId);
        for (GroupPurchasingServerLike like : likes) {
            if (like.getSvrUserId() == svrUserId) {
                return like;
            }
        }
        return null;
    }
    
    public GroupPurchasingServerLike getOrCreateServerLike(long userId, long svrUserId) {
        GroupPurchasingServerLike like = this.getServerLike(userId, svrUserId);
        if (like == null) {
            like = new GroupPurchasingServerLike();
            like.setUserId(userId);
            like.setSvrUserId(svrUserId);
            this.create(like);
        }
        return like;
    }
    
    public void create(GroupPurchasingServerLike like) {
        this.storageManager.create(like);
    }
    
    public void update(GroupPurchasingServerLike like) {
        this.storageManager.update(like);
    }
    
    public List<GroupPurchasingAllianceLike> getAllianceLikes(long userId) {
        return this.storageManager.query(GroupPurchasingAllianceLike.class, userId);
    }
    
    public GroupPurchasingAllianceLike getAllianceLike(long userId, long memberId) {
        List<GroupPurchasingAllianceLike> likes = this.getAllianceLikes(userId);
        for (GroupPurchasingAllianceLike like : likes) {
            if (like.getAlliUserId() == memberId) {
                return like;
            }
        }
        return null;
    }
    
    public GroupPurchasingAllianceLike getOrCreateAllianceLike(long userId, long memberId) {
        GroupPurchasingAllianceLike like = this.getAllianceLike(userId, memberId);
        if (like == null) {
            like = new GroupPurchasingAllianceLike();
            like.setUserId(userId);
            like.setAlliUserId(memberId);
            this.create(like);
        }
        return like;
    }
    
    public void create(GroupPurchasingAllianceLike like) {
        this.storageManager.create(like);
    }
    
    public void update(GroupPurchasingAllianceLike like) {
        this.storageManager.update(like);
    }
    
    public List<ViewGroupPurchasingScoreRank> getScoreServerRank(long actId, long userId) {
        List<GroupPurchasingUserScore> scores = this.storageManager.getDbTool().getList(
                "select * from " + GroupPurchasingUserScore.EntryTableName
                        + " where act_id = ? and score > 0 order by score desc, refresh_time asc;",
                        new Object[] { actId }, GroupPurchasingUserScore.class);
        List<GroupPurchasingServerLike> likes = this.getServerLikes(userId);
        List<ViewGroupPurchasingScoreRank> ranks = Lists.newArrayList();
        int index = 0;
        for (GroupPurchasingUserScore score : scores) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(score.getUserId());
            ViewUserSimple view = new ViewUserSimple();
            view.id = score.getUserId();
            view.name = wu.getName();
            view.commnRankScore = (long) score.getScore();
            view.commonRankIndex = index;
            if (wu.hasAlliance()) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                view.allianceShortName = wa.getShortName();
            }
            index++;
            ViewGroupPurchasingScoreRank rank = new ViewGroupPurchasingScoreRank();
            rank.user = view;
            rank.like = score.getSvrLike();
            rank.bLike = false;
            for (GroupPurchasingServerLike like : likes) {
                if (like.getSvrUserId() == score.getUserId()) {
                    rank.bLike = Time.isSameDay(Time.nowLong(), like.getLikeTime());
                    break;
                }
            }
            ranks.add(rank);
        }
        return ranks;
    }

    public List<ViewGroupPurchasingScoreRank> getScoreAlliRank(long actId, long allianceId, long userId) {
        List<GroupPurchasingUserScore> scores = this.storageManager.getDbTool().getList(
                "select * from " + GroupPurchasingUserScore.EntryTableName
                        + " where act_id = ? and alliance_id = ? and score > 0 order by score desc, refresh_time asc;",
                new Object[] { actId, allianceId }, GroupPurchasingUserScore.class);
        List<GroupPurchasingAllianceLike> likes = this.getAllianceLikes(userId);
        List<ViewGroupPurchasingScoreRank> ranks = Lists.newArrayList();
        int index = 0;
        for (GroupPurchasingUserScore score : scores) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(score.getUserId());
            ViewUserSimple view = new ViewUserSimple();
            view.id = score.getUserId();
            view.name = wu.getName();
            view.commnRankScore = (long) score.getScore();
            view.commonRankIndex = index;
            if (wu.hasAlliance()) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                view.allianceShortName = wa.getShortName();
            }
            index++;
            ViewGroupPurchasingScoreRank rank = new ViewGroupPurchasingScoreRank();
            rank.user = view;
            rank.like = score.getAlliLike();
            rank.bLike = false;
            for (GroupPurchasingAllianceLike like : likes) {
                if (like.getAlliUserId() == score.getUserId()) {
                    rank.bLike = Time.isSameDay(Time.nowLong(), like.getLikeTime());
                    break;
                }
            }
            ranks.add(rank);
        }
        return ranks;
    }
    
    public void svrLike(long actId, long userId, long svrUserId) {
        GroupPurchasingUserScore svrUserScore = this.findUserScore(actId, svrUserId);
        Assertion.notNull(svrUserScore, RPCErrorType.ErrorDataError, "group purchasing act %d svrUser %d score is null", actId, svrUserId);
        GroupPurchasingServerLike like = this.getOrCreateServerLike(userId, svrUserId);
        Assertion.isFalse(Time.isSameDay(Time.nowLong(), like.getLikeTime()), RPCErrorType.ErrorGroupPurchasingLikeToday, 
                "group purchasing act %d user %d member %d like today", actId, userId, svrUserId);
        svrUserScore.svrLike();
        this.update(svrUserScore);
        like.setLikeTime(Time.nowLong());
        this.update(like);
    }
    
    public void alliLike(long actId, long userId, long memberId) {
        GroupPurchasingUserScore memberScore = this.findUserScore(actId, memberId);
        Assertion.notNull(memberScore, RPCErrorType.ErrorDataError, "group purchasing act %d member %d score is null", actId, memberId);
        GroupPurchasingUserScore userScore = this.findUserScore(actId, userId);
        Assertion.notNull(userScore, RPCErrorType.ErrorDataError, "group purchasing act %d user %d score is null", actId, userId);
        Assertion.isTrue(userScore.getAllianceId() > 0 && userScore.getAllianceId() == memberScore.getAllianceId(), RPCErrorType.ErrorDataError, 
                "group purchasing act %d user %d member %d bind alliance id error", actId, userId, memberId);
        GroupPurchasingAllianceLike like = this.getOrCreateAllianceLike(userId, memberId);
        Assertion.isFalse(Time.isSameDay(Time.nowLong(), like.getLikeTime()), RPCErrorType.ErrorGroupPurchasingLikeToday, 
                "group purchasing act %d user %d member %d like today", actId, userId, memberId);
        memberScore.alliLike();
        this.update(memberScore);
        like.setLikeTime(Time.nowLong());
        this.update(like);
    }

    public void removeNewTips(long userId, List<Integer> removeIds, int type) {
        GroupPurchasingActivityConf conf = GroupPurchasingActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            return;
        }
        if (type == 0 && conf.isShowNewTip()) {
            GroupPurchasingUserScore userScore = getOrCreateUserScore(conf.id(), userId);
            Set<Integer> newTipsSet = conf.getNewTipsSet();
            Set<Integer> finishNewTips = userScore.getFinishNewTips();
            for (Integer removeId : removeIds) {
                if (newTipsSet.contains(removeId)) {
                    finishNewTips.add(removeId);
                }
            }
            update(userScore);
        } else if (type == 1) {
            GroupPurchasingUserScore userScore = getOrCreateUserScore(conf.id(), userId);
            boolean ch = false;
            LoggerService.debug("removeNewTips confId:{}, confItems:{},removeIds:{}",conf.id(),conf.getNewAllianceItem(),removeIds);
            if(conf.getNewAllianceItem() != null) {
            	for (Integer removeId : removeIds) {
                    if (conf.getNewAllianceItem().contains(removeId)) {
                        userScore.getAllianceNewTips().add(removeId);
                        ch = true;
                    }
                }
            }
            if (ch) {
                update(userScore);
            }
        } else if (type == 2) {
            GroupPurchasingUserScore userScore = getOrCreateUserScore(conf.id(), userId);
            boolean ch = false;
            for (Integer removeId : removeIds) {
                if (conf.getNewServerItem().contains(removeId)) {
                    userScore.getServerNewTips().add(removeId);
                    ch = true;
                }
            }
            if (ch) {
                update(userScore);
            }
        }
    }
}
