package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ExpeditionWarItemConf;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarRouter;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarService;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGame;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameAlliance;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarPrepareGameUser;
import com.camelgames.doomsdayserver.expeditionwar.schedules.ExpeditionWarSyncPrepareAllianceEvent;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWUsePrepareSkill;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepare;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareAllianceScore;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPrepareUserTask;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewExpeditionWarPreparePayment;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewExpeditionWarPrepareRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityConf;
import com.camelgames.doomsdayserver.service.activity.common.ExpeditionWarActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ExpeditionWarPrepareService {

    public static ExpeditionWarPrepareService instance;

    private GameStorageManager storageManager;

    public ExpeditionWarPrepareService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ExpeditionWarPrepareGameUser createPrepareUser(long userId, ExpeditionWar curWar, ExpeditionWarActivityConf conf) {
        ExpeditionWarPrepareGameUser user = new ExpeditionWarPrepareGameUser();
        user.setUserId(userId);
        user.setActivityId(curWar.getActivityId());
        user.setWarId(curWar.getId());
        user.setSeasonIdx(curWar.getSeasonIdx());
        user.setLoopIdx(curWar.getLoopIdx());
        user.setWarType(curWar.getWarType());
        user.setFinish(false);

        for (ExpeditionWarActivityConf.PrepareTaskConf prepareTaskConf : conf.getPrepareTaskConfs()) {
            if (prepareTaskConf.getTargetType() == TaskTypeEnum.LOGIN) {
                if (prepareTaskConf.getTargetCount() == 1) {
                    user.getStatus().put(prepareTaskConf.getId(), GameEnums.ActivityTaskStatus.finished.id());
                }
                user.getCount().put(prepareTaskConf.getId(), 1);
            } else if (prepareTaskConf.getTargetType() == TaskTypeEnum.USE_TITAN_EQUIP_MATERIAL) {
                if (TitanService.instance.titanEquipPartMax(userId)) {
                    user.getStatus().put(prepareTaskConf.getId(), GameEnums.ActivityTaskStatus.finished.id());
                    user.getCount().put(prepareTaskConf.getId(), prepareTaskConf.getTargetCount());
                }
            } else if (prepareTaskConf.getTargetType() == TaskTypeEnum.USE_TITAN_XP) {
                if (TitanService.instance.titanLevelMax(userId)) {
                    user.getStatus().put(prepareTaskConf.getId(), GameEnums.ActivityTaskStatus.finished.id());
                    user.getCount().put(prepareTaskConf.getId(), prepareTaskConf.getTargetCount());
                }
            } else if (prepareTaskConf.getTargetType() == TaskTypeEnum.USE_TITAN_EQUIP_CHIP) {
                if (TitanService.instance.titanEquipSkillMax(userId)) {
                    user.getStatus().put(prepareTaskConf.getId(), GameEnums.ActivityTaskStatus.finished.id());
                    user.getCount().put(prepareTaskConf.getId(), prepareTaskConf.getTargetCount());
                }
            }
        }
        getStorageManager().create(user);
        return user;
    }

    public ExpeditionWarPrepareGameAlliance createPrepareAlliance(long allianceId, ExpeditionWar curWar) {
        ExpeditionWarPrepareGameAlliance alliance = new ExpeditionWarPrepareGameAlliance();
        alliance.setAllianceId(allianceId);
        alliance.setActivityId(curWar.getActivityId());
        alliance.setWarId(curWar.getId());
        alliance.setSeasonIdx(curWar.getSeasonIdx());
        alliance.setLoopIdx(curWar.getLoopIdx());
        alliance.setWarType(curWar.getWarType());
        alliance.setScore(0);
        alliance.setDonateUser(Maps.newHashMap());
        alliance.setPayUser(Sets.newHashSet());
        alliance.setSkillUseTimeFight1(0);
        alliance.setSkillUseTimeFight2(0);
        alliance.setSkillUseTimeFight3(0);
        getStorageManager().create(alliance);
        return alliance;
    }

    public ExpeditionWarPrepareGame createExpeditionWarPrepareGame(ExpeditionWar war) {
        ExpeditionWarPrepareGame prepareGame = new ExpeditionWarPrepareGame();
        prepareGame.setActivityId(war.getActivityId());
        prepareGame.setWarId(war.getId());
        prepareGame.setSeasonIdx(war.getSeasonIdx());
        prepareGame.setLoopIdx(war.getLoopIdx());
        prepareGame.setWarType(war.getWarType());
        prepareGame.setPrepareRewardFinish(false);
        getStorageManager().create(prepareGame);
        return prepareGame;
    }

    public void updateEntryObject(EntryObject entryObject) {
        getStorageManager().update(entryObject);
    }

    public ExpeditionWarPrepareGameUser getExpeditionWarUser(long userId, long warId) {
        List<ExpeditionWarPrepareGameUser> prepareGameUsers = getStorageManager().query(ExpeditionWarPrepareGameUser.class, userId);
        for (ExpeditionWarPrepareGameUser prepareGameUser : prepareGameUsers) {
            if (prepareGameUser.getWarId() == warId) {
                return prepareGameUser;
            }
        }
        return null;
    }

    public ExpeditionWarPrepareGameAlliance getExpeditionWarAlliance(long allianceId, long warId) {
        List<ExpeditionWarPrepareGameAlliance> prepareGameAlliances = getStorageManager().query(ExpeditionWarPrepareGameAlliance.class, allianceId);
        for (ExpeditionWarPrepareGameAlliance prepareGameUser : prepareGameAlliances) {
            if (prepareGameUser.getWarId() == warId) {
                return prepareGameUser;
            }
        }
        return null;
    }

    public ExpeditionWarPrepareGame getExpeditionWarGame(long activityId, long warId) {
        List<ExpeditionWarPrepareGame> prepareGames = getStorageManager().query(ExpeditionWarPrepareGame.class, activityId);
        for (ExpeditionWarPrepareGame prepareGame : prepareGames) {
            if (prepareGame.getWarId() == warId) {
                return prepareGame;
            }
        }
        return null;
    }

    public Ranking getAllianceRankData(ExpeditionWarPrepareGameAlliance alliance) {
        Ranking ranking = new Ranking(GameEnums.RankInfoType.ExpeditionWarPrepare);
        if (Objects.nonNull(alliance)) {
            Map<Long, Long> thumbUser = alliance.getThumbUser();
            for (Map.Entry<Long, Long> entry : alliance.getDonateUser().entrySet()) {
                long userId = entry.getKey();
                if (alliance.getPayUser().contains(userId)) {
                    long score = entry.getValue();
                    long thumbNumber = thumbUser.getOrDefault(userId, 0L);
                    ranking.recordRanking(userId, score, thumbNumber);
                }
            }
        }
        return ranking;
    }

    public List<Boolean> getUserPrepareThumbStatus(long userId, long warId, Ranking ranking) {
        List<Boolean> ret = Lists.newArrayList();
        ExpeditionWarPrepareGameUser gameUser = getExpeditionWarUser(userId, warId);
        for (RankUnit ru : ranking.topN(100)) {
            if (Objects.isNull(gameUser)) {
                ret.add(false);
            } else {
                ret.add(gameUser.getThumbUser().contains(ru.getId()) ? true : false);
            }
        }
        return ret;
    }

    public void initExpeditionWarPrepare(ExpeditionWar war) {
        LoggerService.debug("start init expedition war prepare.");
        ExpeditionWarPrepareGame prepareGame = getExpeditionWarGame(war.getActivityId(), war.getId());
        if (Objects.isNull(prepareGame)) {
            prepareGame = createExpeditionWarPrepareGame(war);
        }
        prepareGame.setPrepareRewardFinish(false);
        updateEntryObject(prepareGame);
    }

    public void endExpeditionWarPrepare(ExpeditionWar war) {
        LoggerService.debug("start end expedition war prepare.");
        ExpeditionWarPrepareGame prepareGame = getExpeditionWarGame(war.getActivityId(), war.getId());
        ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
        if (Objects.nonNull(conf)) {
            LoggerService.debug("no end expedition war activity conf.");
            return;
        }
        if (Objects.isNull(prepareGame)) {
            LoggerService.debug("no end expedition war prepare data.");
        } else {
            if (!prepareGame.isPrepareRewardFinish()) {
                List<Long> userIds = getStorageManager().getDbTool().getJdbcTemplate().queryForList(
                        "select user_id from " + ExpeditionWarPrepareGameUser.EntryTableName + " where war_id =? and finish = 0",
                        new Object[] { war.getId() }, Long.class);
                int size = 0;
                for (Long userId : userIds) {
                    WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
                    if (Objects.nonNull(wu)) {
                        String title = conf.getPreparel10nText(ExpeditionWarActivityConf.prepareTitleTextId, wu.getLanguage());
                        String content = conf.getPreparel10nText(ExpeditionWarActivityConf.prepareMailContentId, wu.getLanguage());
                        ExpeditionWarPrepareGameUser gameUser = getExpeditionWarUser(userId, war.getId());
                        List<Reward> rewards = Lists.newArrayList();
                        for (Map.Entry<Integer, Integer> entry : gameUser.getStatus().entrySet()) {
                            if (entry.getValue() == GameEnums.ActivityTaskStatus.finished.id()) {
                                List<Reward> taskReward = conf.getPrepareTaskReward(entry.getKey(), true);
                                rewards.addAll(taskReward);
                            }
                        }
                        rewards = RewardUtil.combine(rewards);
                        Mails.sendExpeditionWarPrepareMail(wu, rewards, GameEnums.MailType.ExpeditionWarPrepare, title, content);
                        gameUser.setFinish(true);
                        ExpeditionWarPrepareService.instance.updateEntryObject(gameUser);
                        size++;
                    }
                }
                prepareGame.setPrepareRewardFinish(true);
                ExpeditionWarPrepareService.instance.updateEntryObject(prepareGame);
                LoggerService.debug("send expedition war prepare mail success. size: {}", size);
            }
        }
    }

    public List<ViewExpeditionWarPrepareRank> queryUserPrepareRank(long userId, long warId, Ranking ranking, ExpeditionWarPrepareGameAlliance alliance) {
        List<ViewExpeditionWarPrepareRank> views = Lists.newArrayList();
        List<Boolean> prepareThumbStatus = getUserPrepareThumbStatus(userId, warId, ranking);
        int index = 0;
        for (RankUnit rankUnit : ranking.topN(100)) {
            ViewExpeditionWarPrepareRank view = new ViewExpeditionWarPrepareRank();
            WorldUser user = WorldUserManager.getInstance().getUserRead(rankUnit.getId());
            view.userId = rankUnit.getId();
            view.name = user.getName();
            view.commonRankIndex = index;
            view.commnRankScore = rankUnit.getScore();
            view.thumbStatus = prepareThumbStatus.get(index);
            if (Objects.nonNull(alliance)) {
                view.thumbs = alliance.getThumbUser().getOrDefault(rankUnit.getId(), 0L);
            } else {
                view.thumbs = 0L;
            }
            views.add(view);
            index++;
        }
        return views;
    }

    public void processLogin(UserInfo userInfo) {
        recordPrepareTask(userInfo.getId(), TaskTypeEnum.LOGIN, 1);
    }

    public int processThumb(long thumbUserId, long allianceId, ExpeditionWarPrepareGameUser user, ExpeditionWar curWar) {
        user.addThumbUser(thumbUserId);
        WorldAllianceLockManager.getInstance().lockAlliance(allianceId);
        ExpeditionWarPrepareGameAlliance alliance = getExpeditionWarAlliance(allianceId, curWar.getId());
        if (Objects.isNull(alliance)) {
            alliance = createPrepareAlliance(allianceId, curWar);
        }
        long oldThumbNumber = alliance.getThumbUser().getOrDefault(thumbUserId, 0L);
        alliance.getThumbUser().put(thumbUserId, oldThumbNumber + 1);
        updateEntryObject(user);
        updateEntryObject(alliance);
        return (int) oldThumbNumber + 1;
    }

    public void processPay(long userId, int payGid, ExpeditionWar war, ExpeditionWarActivityConf conf) {
        ExpeditionWarPrepareGameUser gameUser = getExpeditionWarUser(userId, war.getId());
        if (Objects.isNull(gameUser)) {
            gameUser = createPrepareUser(userId, war, conf);
        }
        gameUser.addPaymentGidCount(payGid);
        updateEntryObject(gameUser);
    }

    public List<Reward> recordPrepareTask(long userId, TaskTypeEnum typeEnum, int addCount) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (Objects.isNull(user) || !user.isLocalUser()) {
            return Lists.newArrayList();
        }
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (Objects.nonNull(war)) {
            ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
            int cityLevel = CityService.instance.getCityLevel(userId);
            if (Objects.nonNull(conf) && conf.isPrepareValid(war.getFight1()) && user.hasAlliance() && cityLevel >= conf.getTaskCityLevel()) {
                ExpeditionWarPrepareGameUser gameUser = getExpeditionWarUser(user.getId(), war.getId());
                if (Objects.isNull(gameUser)) {
                    gameUser = createPrepareUser(user.getId(), war, conf);
                }

                for (ExpeditionWarActivityConf.PrepareTaskConf prepareTaskConf : conf.getPrepareTaskConfs()) {
                    if (typeEnum == prepareTaskConf.getTargetType()) {
                        if (prepareTaskConf.getTargetType() == TaskTypeEnum.PayExpeditionPrepare) {
                            if (prepareTaskConf.getTargetCount() == addCount) {
                                // 手动领奖并且更新联盟数据
                                gameUser.finishTask(prepareTaskConf.getId(), user.getAllianceId(), 1);
                                boolean excludePrepareScore = excludeUserPrepareScoreReward(user.getId(), user.getAllianceId(), conf.getGroupOneJoinAllianceTime());
                                List<Reward> rewards = conf.getPrepareTaskReward(prepareTaskConf.getId(), excludePrepareScore);
                                RewardService.getInstance().giveRewards(user, rewards);
                                gameUser.getStatus().put(prepareTaskConf.getId(), GameEnums.ActivityTaskStatus.rewarded.id());
                                WorldAllianceLockManager.getInstance().lockAlliance(user.getAllianceId());
                                ExpeditionWarPrepareGameAlliance alliance = getExpeditionWarAlliance(user.getAllianceId(), war.getId());
                                if (Objects.isNull(alliance)) {
                                    alliance = createPrepareAlliance(user.getAllianceId(), war);
                                }
                                alliance.addPayUser(userId);
                                updateEntryObject(alliance);
                                int score = alliance.getScore();
                                int currentLevel = 0;
                                for (int i = 0; i < conf.alliancePrepareSize(); i++) {
                                    ExpeditionWarActivityConf.PrepareAllianceConf allianceConf = conf.getAlliancePrepareConf(i + 1);
                                    if (Objects.nonNull(allianceConf)) {
                                        if (score >= allianceConf.getPrepareScore()) {
                                            if (currentLevel < conf.alliancePrepareSize()) {
                                                currentLevel += 1;
                                            } else {
                                                break;
                                            }
                                        } else {
                                            break;
                                        }
                                    }
                                }
                                for (ViewEWPrepareAllianceScore viewEWPrepareAllianceScore : conf.toViewAllianceScore()) {
                                    if (currentLevel == viewEWPrepareAllianceScore.prepareLevel) {
                                        RPCEWUsePrepareSkill.Request skillRequest = new RPCEWUsePrepareSkill.Request();
                                        skillRequest.allianceId = user.getAllianceId();
                                        skillRequest.warId = war.getId();
                                        skillRequest.buffType = GameEnums.ExpeditionSyncBuffType.PrepareAllianceBuff.id();
                                        skillRequest.prepareLevel = currentLevel;
                                        skillRequest.prepareBuff = viewEWPrepareAllianceScore.prepareBuff;
                                        skillRequest.expireTime = conf.getPrepareBuffExpireTime(war.getFight1());
                                        skillRequest.userIds = ExpeditionWarPrepareService.instance.getOnlineAllianceMembers(user.getAllianceId());
                                        skillRequest.userId = user.getId();
                                        skillRequest.toServerId = war.getBattleServerId();
                                        skillRequest.fromServerId = ConstantConfig.server_id;
                                        ExpeditionWarSyncPrepareAllianceEvent event = new ExpeditionWarSyncPrepareAllianceEvent(3 * Time.Second, user.getId(), skillRequest);
                                        if (!ScheduleEventManager.instance.hasFuture(event.getId())) {
                                            ScheduleEventManager.instance.submit(event);
                                            LoggerService.debug("submit ew sync prepare event. userId: {}", user.getId());
                                        } else {
                                            LoggerService.debug("duplicate ew sync prepare event. userId: {}", user.getId());
                                        }
                                    }
                                }
                                return rewards;
                            }
                        } else {
                            int taskStatus = gameUser.getStatus().getOrDefault(prepareTaskConf.getId(), GameEnums.ActivityTaskStatus.unfinished.id());
                            if (taskStatus == GameEnums.ActivityTaskStatus.unfinished.id()) {
                                int oldCount = gameUser.getCount().getOrDefault(prepareTaskConf.getId(), 0);
                                int newCount = oldCount + addCount;
                                if (newCount >= prepareTaskConf.getTargetCount()) {
                                    gameUser.finishTask(prepareTaskConf.getId(), user.getAllianceId(), prepareTaskConf.getTargetCount());
                                    CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
                                } else {
                                    gameUser.addTaskCount(prepareTaskConf.getId(), newCount);
                                }
                            }
                        }
                        updateEntryObject(gameUser);
                    }
                }
            }
        }
        return Lists.newArrayList();
    }

    public ViewEWPrepare getUserViewPrepare(UserInfo user, ExpeditionWarActivityConf conf, ExpeditionWar curWar) {
        ViewEWPrepare view = new ViewEWPrepare();
        ExpeditionWarPrepareGameAlliance alliance = getExpeditionWarAlliance(user.getAllianceId(), curWar.getId());
        int score = Objects.nonNull(alliance) ? alliance.getScore() : 0;
        int currentLevel = 0;
        for (int i = 0; i < conf.alliancePrepareSize(); i++) {
            ExpeditionWarActivityConf.PrepareAllianceConf allianceConf = conf.getAlliancePrepareConf(i + 1);
            if (Objects.nonNull(allianceConf)) {
                if (score >= allianceConf.getPrepareScore()) {
                    if (currentLevel < conf.alliancePrepareSize()) {
                        currentLevel += 1;
                    } else {
                        break;
                    }
                } else {
                    break;
                }
            }
        }
        view.currentLevel = currentLevel;
        view.currentScore = score;
        view.userTasks = getUserPrepareTask(user, conf, curWar);
        view.allianceScores = conf.toViewAllianceScore();
        view.payUserNumber = Objects.nonNull(alliance) ? alliance.getPayUser().size() : 0;
        boolean jumpToWeb = SystemConfigService.instance.isEWPrepareAozJumpToWeb();
        if (jumpToWeb) {
            view.jumpType = GameEnums.ExpeditionWarPrepareJumpType.Web.id();
            view.jumpToWebLink = conf.getPreparel10nText(ExpeditionWarActivityConf.prepareJumpToWebLink, user.getLanguage());
        } else {
            view.jumpType = GameEnums.ExpeditionWarPrepareJumpType.InGame.id();
        }
        return view;
    }

    public ExpeditionWarActivityConf.PrepareAllianceConf getPrepareAllianceConf(int score, ExpeditionWarActivityConf conf) {
        int currentLevel = 0;
        for (int i = 0; i < conf.alliancePrepareSize(); i++) {
            ExpeditionWarActivityConf.PrepareAllianceConf allianceConf = conf.getAlliancePrepareConf(i + 1);
            if (Objects.nonNull(allianceConf)) {
                if (score >= allianceConf.getPrepareScore()) {
                    if (currentLevel < conf.alliancePrepareSize()) {
                        currentLevel += 1;
                    } else {
                        break;
                    }
                } else {
                    break;
                }
            }
        }
        return conf.getAlliancePrepareConf(currentLevel);
    }

    public List<ViewEWPrepareUserTask> getUserPrepareTask(UserInfo user, ExpeditionWarActivityConf conf,  ExpeditionWar curWar) {
        List<ViewEWPrepareUserTask> userTasks = Lists.newArrayList();
        ExpeditionWarPrepareGameUser gameUser = getExpeditionWarUser(user.getId(), curWar.getId());
        List<ViewExpeditionWarPreparePayment> viewPreparePayments = PaymentService.instance.createExpeditionWarPaymentView(user);
        for (ExpeditionWarActivityConf.PrepareTaskConf prepareTaskConf : conf.getPrepareTaskConfs()) {
            ViewEWPrepareUserTask view = new ViewEWPrepareUserTask();
            view.taskId = prepareTaskConf.getId();
            view.groupId = prepareTaskConf.getGroup();
            view.taskDesc = conf.getPreparel10nText(String.valueOf(prepareTaskConf.getTargetType().id()), user.getLanguage());
            view.taskType = prepareTaskConf.getTargetType().id();
            if (prepareTaskConf.getTargetType() != TaskTypeEnum.PayExpeditionPrepare) {
                view.requirement = prepareTaskConf.getTargetCount();
            } else {
                view.paymentLevel = prepareTaskConf.getTargetCount();
            }
            view.showReward = prepareTaskConf.getRewards();
            view.icon = prepareTaskConf.getIcon();
            if (prepareTaskConf.getJumpId() > 0) {
                view.jumpId = prepareTaskConf.getJumpId();
            }
            if (Objects.isNull(gameUser)) {
                view.status = GameEnums.ActivityTaskStatus.unfinished.id();
                view.count = 0;
                if (conf.isPaidTask(prepareTaskConf.getId())) {
                    for (ViewExpeditionWarPreparePayment viewPreparePayment : viewPreparePayments) {
                        if (viewPreparePayment.getTaskType() == prepareTaskConf.getTargetCount()) {
                            view.paymentGid = viewPreparePayment.getGid();
                        }
                    }
                }
            } else {
                view.status = gameUser.getStatus().getOrDefault(prepareTaskConf.getId(), GameEnums.ActivityTaskStatus.unfinished.id());
                view.count = gameUser.getCount().getOrDefault(prepareTaskConf.getId(), 0);
                if (conf.isPaidTask(prepareTaskConf.getId())) {
                    for (ViewExpeditionWarPreparePayment viewPreparePayment : viewPreparePayments) {
                        if (viewPreparePayment.getTaskType() == prepareTaskConf.getTargetCount()) {
                            view.paymentGid = viewPreparePayment.getGid();
                        }
                    }
                }
            }
            userTasks.add(view);
        }
        return userTasks;
    }

    public List<Long> getOnlineAllianceMembers(long allianceId) {
        List<Long> userIds = Lists.newArrayList();
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember mem : members) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(mem.getUserId());
            if (wu.isOnline() && wu.getExpeditionWarId() > 0) {
                userIds.add(mem.getUserId());
            }
        }
        return userIds;
    }

    public boolean excludeUserPrepareScoreReward(long userId, long allianceId, int groupOneJoinAllianceTime) {
        AllianceMember allianceMember = AllianceService.instance.getAllianceMember(allianceId, userId);
        if (Objects.nonNull(allianceMember)) {
            return Time.nowInt() < allianceMember.getJoinTime() + groupOneJoinAllianceTime * Time.Minute / Time.Second;
        }
        return true;
    }

    public boolean hasPrepareAllianceActivity() {
        JdbcDBTool dbTool = ExpeditionWarDbToolManager.instance.getReadDbTool();
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (Objects.nonNull(war)) {
            boolean win = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + war.getId() + " and no_use=false",
                    Integer.class).contains(ConstantConfig.server_id);
            return win;
        }
        return false;
    }

    public int getAllianceSkillTimes(long allianceId, long warId) {
        ExpeditionWar war = ExpeditionWarService.instance.getCurrentWar();
        if (Objects.nonNull(war)) {
            ExpeditionWarActivityConf conf = ExpeditionWarActivityManager.instance.getActById(war.getActivityId());
            if (Objects.nonNull(conf)) {
                ExpeditionWarPrepareGameAlliance gameAlliance = getExpeditionWarAlliance(allianceId, warId);
                if (Objects.nonNull(gameAlliance)) {
                    ExpeditionWarActivityConf.PrepareAllianceConf allianceConf = getPrepareAllianceConf(gameAlliance.getScore(), conf);
                    if (Objects.nonNull(allianceConf)) {
                        List<Integer> prepareSkill = allianceConf.getPrepareSkill();
                        if (Objects.nonNull(prepareSkill) && !prepareSkill.isEmpty()) {
                            int canUseTime = allianceConf.getPrepareSkill().get(1);
                            int useTime = gameAlliance.getSkillUseTime(war.getWarStatus());
                            return Math.max(canUseTime - useTime, 0);
                        }
                    }
                }
            }
        }
        return 0;
    }

    public void useExpeditionPrepareAllianceSkill(RPCEWUsePrepareSkill.Request request, long userId, String userName, long allianceId, long warId, int skillGid, ExpeditionEnums.ExpeditionWarStatus status, ExpeditionWarPrepareGameAlliance gameAlliance) {
        ExpeditionWarItemConf conf = ConfigManager.getInstance().getExpeditionItemConfMap().get(skillGid);
        if (Objects.nonNull(conf)) {
            List<Integer> effects = conf.getEffect();
            long expireTime = Time.nowLong() + conf.getMinutes() * Time.Minute;
            request.allianceId = allianceId;
            request.warId = warId;
            request.buffType = GameEnums.ExpeditionSyncBuffType.PrepareAllianceSkill.id();
            request.skillGid = skillGid;
            request.prepareBuff = effects;
            request.expireTime = expireTime;
            request.userIds = getOnlineAllianceMembers(allianceId);
            ExpeditionWarRouter.routePrepareAllianceBuff(userId, request);
            gameAlliance.addSkillUseTime(status);
            gameAlliance.setSkillNextExpireTime(request.expireTime);
            updateEntryObject(gameAlliance);
        } else {
            LoggerService.error("use expedition war alliance skill error. skillGid {}", skillGid);
        }
        AllianceChat chatMsg = ChatService.instance.addExpeditionWarPrepareMessage(allianceId, userName, skillGid);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        addExpeditionWarPrepareTicker(userName, skillGid);
    }

    private void addExpeditionWarPrepareTicker(String userName, int skillGid) {
        ViewTicker ticker = new ViewTicker();
        ticker.type = GameEnums.TickerNoticeType.EWPrepareUseSkill.id();
        ticker.value1 = userName;
        ticker.value2 = String.valueOf(skillGid);
        KingdomWarService.instance.addTicker(ticker);
    }
}
