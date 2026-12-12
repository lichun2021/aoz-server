package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.WarriorType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActInfo;
import com.camelgames.doomsdayserver.bean.UserPowerImproveActRank;
import com.camelgames.doomsdayserver.bean.UserPowerRecord;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveGroupConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveGroupTaskConf;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveScore;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf.OpenPowerImproveTask;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveRankConf;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.OpenPowerImproveMail;
import com.camelgames.doomsdayserver.bean.oplog.OperateOpenPowerImproveLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewOpenPowerImproveRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewOpenPowerImproveTask;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveRank;
import com.camelgames.doomsdayserver.service.activity.common.OpenPowerImproveRanking;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class OpenPowerImproveActivityService {
    public static OpenPowerImproveActivityService instance;
    private GameStorageManager storageManager;

    private static int broadcast_valid_time = 3600 * 24;

    public OpenPowerImproveActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public boolean update(EntryObject entry) {
        return storageManager.update(entry);
    }

    public boolean create(EntryObject entry) {
        return storageManager.create(entry);
    }

    public UserPowerImproveActInfo findActInfoByActId(long activityId) {
        List<UserPowerImproveActInfo> infos = this.storageManager.query(UserPowerImproveActInfo.class,
                UserPowerImproveActInfo.DefaultOwnerId);
        for (UserPowerImproveActInfo info : infos) {
            if (info.getActivityId() == activityId)
                return info;
        }
        return null;
    }

    public UserPowerImproveActRank findInfo(long userId, long activityId) {
        return ActivityService.instance.getUserActivityByActivityId(UserPowerImproveActRank.class, userId, activityId);
    }

    public void logTaskFinish(OpenPowerImproveConf conf, long userId, long oldScore, long newScore) {
        OpenPowerImproveGroupConf groupConf = conf.getGroupConf();
        for (OpenPowerImproveGroupTaskConf task : groupConf.getTasks()) {
            if (oldScore >= task.getScore()) {
                continue;
            }
            if (newScore >= task.getScore()) {
                OperateOpenPowerImproveLog log = new OperateOpenPowerImproveLog();
                log.setActivityId(conf.getBase().getId());
                log.setUserId(userId);
                log.setType(conf.getTaskType().id());
                log.setTarget(task.getScore());
                this.create(log);
            }
        }
    }

    public void processLogin(UserInfo user) {
        List<OpenPowerImproveConf> confs = OpenPowerImproveActivityManager.instance.getValidConfs();
        for (OpenPowerImproveConf conf : confs) {
            UserPowerImproveActRank info = findInfo(user.getId(), conf.getBase().getId());
            if (info == null) {
                createActRank(conf, user.getId());
            } else if (info.getActivityId() == conf.getBase().getId()) {
                OpenPowerImproveRanking ranking = null;
                if (OpenPowerImproveActivityManager.instance.getRanking(conf.getBase().getId()) == null) {
                    ranking = OpenPowerImproveActivityManager.instance.initRanking(conf.getBase().getId());
                }
                if (ranking != null && !ranking.isUserInRanking(user.getId())) {
                    ranking.recordRanking(user.getId(), info.getScore(), info.getRefreshTime());
                }
            }
        }
    }

    public UserPowerImproveActRank createActRank(OpenPowerImproveConf conf, long userId) {
        long now = Time.nowLong();
        UserPowerImproveActRank info = new UserPowerImproveActRank();
        info.setUserId(userId);
        info.setActivityId(conf.getBase().getId());
        info.setEnterTime(now);
        info.setScore(0l);
        info.setPower(0l);
        List<Long> taskScore = Lists.newArrayList();
        List<Long> taskTarget = Lists.newArrayList();
        List<OpenPowerImproveGroupTaskConf> taskConfs = conf.getGroupConf().getTasks();
        for (OpenPowerImproveGroupTaskConf taskConf : taskConfs) {
            taskScore.add(0l);
            taskTarget.add(taskConf.getScore());
        }
        List<Integer> taskStatus = conf.initGroupTaskStatus();
        info.setTaskScore(taskScore);
        info.setTaskTarget(taskTarget);
        info.setTaskStatus(taskStatus);
        info.setRefreshTime(now);
        UserPowerRecord upr = UserStatisticService.instance.getPowerRecordByUid(userId);
        List<Long> powerRecord = Lists.newArrayList();
        switch (conf.getTaskType()) {
        case building:
            powerRecord.add(Long.valueOf(upr.getBuilding()));
            break;
        case hero:
            powerRecord.add(Long.valueOf(upr.getHero()));
            break;
        case equip:
            powerRecord.add(Long.valueOf(upr.getEquip()));
            break;
        case titan:
            powerRecord.add(Long.valueOf(Math.max(upr.getPet(), TitanService.instance.getInitialTitanPower(WarriorType.Balrog)))); // 初始只计算源神的战力
            break;
        case pet:
            powerRecord.add(Long.valueOf(ZombiePetService.instance.getZombiePetTotalHealthExp(userId)));
            powerRecord.add(Long.valueOf(ZombiePetService.instance.getZombiePetTotalInitmacyExp(userId)));
            break;
        default:
            break;
        }
        info.setPowerRecord(powerRecord);
        OpenPowerImproveActivityService.instance.create(info);
        return info;
    }

    public void getReward(long activityId, UserInfo user, OpenPowerImproveTask type, long score) {
        UserPowerImproveActRank userRank = OpenPowerImproveActivityService.instance.findInfo(user.getId(), activityId);
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
//        building(1001), hero(1002), equip(1003), titan(1004), pet(1005);
        List<Long> tasks = userRank.getTaskScore();
        List<Integer> taskStatus = userRank.getTaskStatus();
        Assertion.isTrue(tasks != null && taskStatus != null, RPCErrorType.ErrorDataError,
                "OpenPowerImproveActivityService getReward  type error %d", type.id());
        List<OpenPowerImproveGroupTaskConf> groupTaskConfs = conf.getGroupConf().getTasks();
        int index = 0;
        OpenPowerImproveGroupTaskConf taskConf = null;
        for (index = 0; index < groupTaskConfs.size(); index++) {
            OpenPowerImproveGroupTaskConf groupTaskConf = groupTaskConfs.get(index);
            if (groupTaskConf.getScore() == score) {
                taskConf = groupTaskConf;
                break;
            }
        }
        Assertion.isTrue(taskConf != null, RPCErrorType.ErrorDataError,
                "OpenPowerImproveActivityService getReward config score error %d", score);
        Assertion.isTrue(tasks.get(index) >= score, RPCErrorType.ErrorDataError,
                "OpenPowerImproveActivityService getReward user %d type %d score %d target %d", user.getId(), type.id(),
                tasks.get(index), score);
        Assertion.isTrue(taskStatus.get(index) == 0, RPCErrorType.ErrorDataError,
                "OpenPowerImproveActivityService getReward user %d type %d status %d", user.getId(), type.id(),
                taskStatus.get(index));
        taskStatus.set(index, 1);
        RewardService.getInstance().giveRewards(user, taskConf.getRewards());
        userRank.setTaskStatus(taskStatus);
        this.update(userRank);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
    }

    public List<ViewOpenPowerImproveTask> toView(OpenPowerImproveConf conf, UserPowerImproveActRank rank) {
        List<OpenPowerImproveGroupTaskConf> groupTaskConfs = conf.getGroupConf().getTasks();
        List<ViewOpenPowerImproveTask> views = Lists.newArrayList();
        List<Long> tasks = rank.getTaskScore();
        List<Integer> status = rank.getTaskStatus();
        for (int i = 0; i < tasks.size(); i++) {
            OpenPowerImproveGroupTaskConf groupTaskConf = groupTaskConfs.get(i);
            long score = tasks.get(i);
            int taskStatus = status.get(i);
            ViewOpenPowerImproveTask view = new ViewOpenPowerImproveTask();
            view.target = groupTaskConf.getScore();
            view.rewards = groupTaskConf.getRewards();
            view.score = score;
            if (taskStatus == 1) {
                view.state = 2; // 已领奖
            } else {
                view.state = score >= groupTaskConf.getScore() ? 1 : 0;
            }
            views.add(view);
        }
        return views;
    }

    /**
     * 获取活动结束后未领取的个人奖励
     * 
     * @param activityId
     * @return <userId, rewards>
     */
    public Map<Long, List<Reward>> getUnreceivePersonalReward(long activityId) {
        List<UserPowerImproveActRank> ranks = this.storageManager.getDbTool().queryList(
                "select * from " + UserPowerImproveActRank.EntryTableName+" where activity_id=?", UserPowerImproveActRank.class,
                new Object[] {activityId});
        Map<Long, List<Reward>> ret = Maps.newHashMap();
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.error("OpenPowerImproveConf is null, activityId {}", activityId);
            return ret;
        }
        for (UserPowerImproveActRank rank : ranks) {
            List<Reward> rewards = Lists.newArrayList();
            for (OpenPowerImproveTask ty : OpenPowerImproveTask.values()) {
                rewards = RewardUtil.combine(rewards, getUnrecieveReward(rank, conf, ty));
            }
            if (rewards.size() > 0) {
                ret.put(rank.getUserId(), rewards);
            }
        }
        return ret;
    }

    private List<Reward> getUnrecieveReward(UserPowerImproveActRank rank, OpenPowerImproveConf conf,
            OpenPowerImproveTask type) {
        List<Reward> rewards = Lists.newArrayList();
        List<Long> tasks = rank.getTaskScore();
        List<Integer> taskStatus = rank.getTaskStatus();
        if (tasks == null || taskStatus == null) {
            return rewards;
        }
        List<OpenPowerImproveGroupTaskConf> groupTaskConfs = conf.getGroupConf().getTasks();
        for (int i = 0; i < groupTaskConfs.size(); i++) {
            OpenPowerImproveGroupTaskConf groupTaskConf = groupTaskConfs.get(i);
            if (taskStatus.get(i) == 0 && tasks.get(i) >= groupTaskConf.getScore()) {
                taskStatus.set(i, 1);
                rewards = RewardUtil.combine(rewards, groupTaskConf.getRewards());
            }
        }
        if (rewards.size() > 0) {
            rank.setTaskStatus(taskStatus);
            this.update(rank);
        }
        return rewards;
    }

    public void sendPersonalRewardMail(long userId, OpenPowerImproveConf conf, List<Reward> rewards) {
        long activityId = conf.getBase().getId();
        Mails.sendOpenPowerImproveMail(MailType.OpenPowerImprovePersonalReward, userId, activityId, conf.getTaskType().id(), 0, 0, rewards);
        LoggerService.debug("OpenPowerImproveActivityService sendPersonalRewardMail userId {} activity {} reward {}",
                userId, activityId, rewards);
    }

    public void sendRankRewardMail(long userId, OpenPowerImproveConf conf, List<Reward> rewards, int rank, long score) {
        long activityId = conf.getBase().getId();
        Mails.sendOpenPowerImproveMail(MailType.OpenPowerImproveRankReward, userId, activityId, conf.getTaskType().id(), rank + 1, score,
                rewards);
        LoggerService.debug(
                "OpenPowerImproveActivityService sendRankRewardMail userId {} activity {} rank {} score {} reward {}",
                userId, activityId, rank + 1, score, rewards);
    }

    public void setPersonalRewardSent(long activityId) {
        UserPowerImproveActInfo info = findActInfoByActId(activityId);
        if (info != null) {
            info.setPersonalRewardStatus(true);
            this.update(info);
        }
    }

    public void setRankRewardSent(long activityId) {
        UserPowerImproveActInfo info = findActInfoByActId(activityId);
        if (info != null) {
            info.setRankRewardStatus(true);
            this.update(info);
        }
    }

    public Map<Long, OpenPowerImproveRank> getRankUserReward(long activityId) {
        Map<Long, OpenPowerImproveRank> userReward = Maps.newLinkedHashMap();
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.debug("OpenPowerImproveActivityService getRankUserReward activity {} null", activityId);
            return userReward;
        }
        OpenPowerImproveRanking ranking = OpenPowerImproveActivityManager.instance.getRanking(activityId);
        if (ranking == null) {
            LoggerService.debug("OpenPowerImproveActivityService getRankUserReward activity {} ranking is null", activityId);
            return userReward;
        }
        List<RankUnit> units = ranking.topN(conf.getRankLimit());
        for (RankUnit unit : units) {
            OpenPowerImproveRankConf rankConf = conf.getRankConf(unit.getIndex() + 1);
            if (rankConf != null) {
                OpenPowerImproveRank rank = new OpenPowerImproveRank(unit.getId(), unit.getIndex(), unit.getScore(),
                        rankConf.getRewards());
                userReward.put(unit.getId(), rank);
            }
        }
        return userReward;
    }

    public void createTop10BroadcastMail(OpenPowerImproveConf conf) {
        String[] rankNames = new String[10];
        String[] scores = new String[10];
        OpenPowerImproveRanking ranking = OpenPowerImproveActivityManager.instance.getRanking(conf.getBase().getId());
        if (ranking == null) {
            LoggerService.error("OpenPowerImproveActivityService getRankUserReward activity {} ranking is null", conf.getBase().getId());
            return;
        }
        List<RankUnit> units = ranking.topN(10);
        for (int i = 0; i < 10; i++) {
            if (i < units.size()) {
                RankUnit unit = units.get(i);
                ViewOpenPowerImproveRank view = OpenPowerImproveActivityManager.instance.createRankView(unit);
                String allianceShortName = view.allianceShortName;
                if (allianceShortName == null || allianceShortName.length() == 0) {
                    rankNames[i] = view.name;
                } else {
                    rankNames[i] = String.format("(%s)%s", allianceShortName, view.name);
                }
                scores[i] = String.format("%d", view.commnRankScore);
            } else {
                rankNames[i] = "";
                scores[i] = "0";
            }
        }
        UserPowerImproveActInfo info = OpenPowerImproveActivityService.instance
                .findActInfoByActId(conf.getBase().getId());
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setSendTime(Time.nowInt());
        broadcast.setStart(Math.min(info.getEndTime(), Time.nowInt()));
        broadcast.setEnd(Math.min(info.getEndTime(), Time.nowInt()) + broadcast_valid_time - 300);
        broadcast.setMailType(MailType.OpenPowerImproveTop10Mail);
        Map<String, String> extData = new HashMap<>();
        extData.put("aid", String.valueOf(conf.getBase().getId()));
        extData.put("names", JsonUtils.toString(rankNames));
        extData.put("scores", JsonUtils.toString(scores));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
        LoggerService
                .debug("OpenPowerImproveActivityService createTop10BroadcastMail activityId=" + conf.getBase().getId() + ", mailType=" + MailType.OpenPowerImproveTop10Mail.id());
    }

    public void sendTop10Mail(UserInfo user, Map<String, String> extData) {
        Assertion.isTrue(extData.containsKey("aid"), RPCErrorType.ErrorDataError,
                "extData:" + extData.toString() + " does not contain key aid");
        long activityId = Long.parseLong(extData.get("aid"));
        OpenPowerImproveConf conf = OpenPowerImproveActivityManager.instance.getActivityConf(activityId);
        if (conf == null) {
            LoggerService.debug("OpenPowerImproveActivityService sendTop10Mail userId=" + user.getId() + " activityId="
                    + activityId + " conf == null");
            return;
        }
        OpenPowerImproveMail mail = new OpenPowerImproveMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.OpenPowerImproveTop10Mail);
        mail.setActivityId(activityId);
        mail.setTaskType(conf.getTaskType().id());
        mail.setRanks(extData);
        MailService.instance.createNewMail(mail);
    }

    public List<Long> convertTask(List<Long> targets, long score) {
        List<Long> tasks = Lists.newArrayList();
        for (int i = 0; i < targets.size(); i++) {
            long target = targets.get(i);
            tasks.add(Math.min(target, score));
        }
        return tasks;
    }

    public boolean updateScore(long power, UserPowerImproveActRank info, OpenPowerImproveConf conf) {
        boolean change = false;
        long record = info.getPowerRecord().get(0);
        if (power > record) {
            long score = conf.powerToScore(OpenPowerImproveScore.building, power - record);
            if (score > info.getScore()) {
                long old = info.getScore();
                info.setScore(score);
                info.setPower(power - record);
                info.setTaskScore(convertTask(info.getTaskTarget(), score));
                logTaskFinish(conf, info.getUserId(), old, score);
                change = true;
            }
        }
        return change;
    }
    
    // 在活动开始后未登录的玩家 战力或经验值改变前先创建数据
    public void initActRank(UserInfo user, OpenPowerImproveTask type) {
        List<OpenPowerImproveConf> confs = OpenPowerImproveActivityManager.instance.getValidConfs();
        for (OpenPowerImproveConf conf : confs) {
            if (type.id() != conf.getTaskType().id()) {
                continue;
            }
            UserPowerImproveActRank info = OpenPowerImproveActivityService.instance.findInfo(user.getId(),
                    conf.getBase().getId());
            if (info == null) {
                createActRank(conf, user.getId());
            }
        }
    }

    public void updateScore(UserInfo user, OpenPowerImproveTask type) {
        List<OpenPowerImproveConf> confs = OpenPowerImproveActivityManager.instance.getValidConfs();
        for (OpenPowerImproveConf conf : confs) {
            if (type.id() != conf.getTaskType().id()) {
                continue;
            }
            UserPowerImproveActRank info = OpenPowerImproveActivityService.instance.findInfo(user.getId(),
                    conf.getBase().getId());
            if (info == null) {
                info = createActRank(conf, user.getId());
            }
            boolean change = false;
            UserPowerStatistic ups = UserStatisticService.instance.getPowerStatByUid(user.getId());
            switch (type) {
            case building:
                change = updateScore(ups.getBuilding(), info, conf);
                break;
            case hero:
                change = updateScore(ups.getHero(), info, conf);
                break;
            case equip:
                change = updateScore(ups.getEquip(), info, conf);
                break;
            case titan:
                change = updateScore(ups.getPet(), info, conf);
                break;
            case pet: {
                long healthExp = ZombiePetService.instance.getZombiePetTotalHealthExp(user.getId());
                long initmacyExp = ZombiePetService.instance.getZombiePetTotalInitmacyExp(user.getId());
                long healthExpRecord = info.getPowerRecord().get(0);
                long initmacyExpRecord = info.getPowerRecord().get(1);
                long score = conf.powerToScore(OpenPowerImproveScore.petHealth, healthExp - healthExpRecord)
                        + conf.powerToScore(OpenPowerImproveScore.petIntimacy, initmacyExp - initmacyExpRecord);
                if (score > info.getScore()) {
                    long old = info.getScore();
                    info.setScore(score);
                    info.setTaskScore(convertTask(info.getTaskTarget(), score));
                    logTaskFinish(conf, info.getUserId(), old, score);
                    change = true;
                }
            }
                break;
            default:
                break;
            }
            if (change) {
                info.setRefreshTime(Time.nowLong());
                OpenPowerImproveActivityService.instance.update(info);
                CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
            }
            OpenPowerImproveRanking ranking = OpenPowerImproveActivityManager.instance.getRanking(conf.getBase().getId());
            if (ranking == null) {
                LoggerService.error("OpenPowerImproveActivityService updateScore activity {} ranking is null", conf.getBase().getId());
                return;
            }
            ranking.recordRanking(info.getUserId(), info.getScore(), info.getRefreshTime());
        }
    }
}
