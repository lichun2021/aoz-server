package com.camelgames.doomsdayserver.service.activity;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.UserPromoteActiveTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.ActivityMonsterState;
import com.camelgames.doomsdayserver.bean.ActivityNoticState;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPromoteTaskActivity;
import com.camelgames.doomsdayserver.bean.UserPromoteTaskScore;
import com.camelgames.doomsdayserver.bean.Welfare;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityState;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceRechargeActivity;
import com.camelgames.doomsdayserver.bean.activity.common.AccumulatePaymentItemConf;
import com.camelgames.doomsdayserver.bean.activity.common.ActivityMonsterConf;
import com.camelgames.doomsdayserver.bean.activity.common.AnniversaryCakeActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.AnniversaryCakeActivityConf.AnniversaryCakeTask;
import com.camelgames.doomsdayserver.bean.activity.common.ChristmasGiftActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.VisitNpcActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WaterMonsterActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.WorldBossActivityConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.CycleGroupActKillRecord;
import com.camelgames.doomsdayserver.bean.activity.user.UserAccumulatePaymentItemActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityBasic;
import com.camelgames.doomsdayserver.bean.activity.user.UserActivityMonster;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceRechargeActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserAnniCakeActInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserChristmasGiftActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserCommunityActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserVisitNpcActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWaterMonsterActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWorldBossActivity;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FourthAnniversaryBpActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.activity.common.AccumulatePaymentItemActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.AnniversaryCakeActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.ChristmasGiftActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.LoginRewardActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.VisitNpcActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WaterMonsterActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.WorldBossNewActivityManager;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;

/**
 * 活动开启时，主动下推给在线玩家
 */
public class ActivityService {

    public static ActivityService instance;

    private GameStorageManager storageManager;

    public ActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> void create(T t) {
        storageManager.create(t);
    }

    public <T extends EntryObject> void update(T t) {
        storageManager.update(t);
    }

    public <T extends EntryObject> void delete(T t) {
        storageManager.delete(t);
    }

    public ActivityState findById(Class<ActivityState> clazz, long id) {
        return this.storageManager.get(clazz, id);
    }

    public <T extends EntryObject> List<T> findByOwnerId(Class<T> clazz, long ownerId) {
        return this.storageManager.query(clazz, ownerId);
    }

    public ActivityState getActivityStatus(long activityId) {
        ActivityState state = this.findById(ActivityState.class, activityId);
        return state;
    }

    public ActivityState getOrCreateActivityState(long activityId, ActivityBaseConf baseConf) {
        ActivityState status = getActivityStatus(activityId);
        if (status == null) {
            status = new ActivityState();
            status.setActivityId(activityId);
            status.setStartTime(baseConf.getBeginTime());
            ActivityService.instance.create(status);
        }
        return status;
    }

    public AllianceRechargeActivity getAllianceRechargeActivity(long allianceId, long activityId) {
        List<AllianceRechargeActivity> list = storageManager.query(AllianceRechargeActivity.class, allianceId);
        for (AllianceRechargeActivity activity : list) {
            if (activity.getActivityId() == activityId) {
                return activity;
            }
        }
        return null;

    }
    
    public <T extends UserActivityBasic> T getUserActivityByActivityId(Class<T> clazz, long userId, long activityId) {
        List<UserActivityBasic> list = storageManager.query(clazz, userId);
        for (UserActivityBasic basic : list) {
            if (basic.getActivityId() == activityId) {
                return (T) basic;
            }
        }
        return null;

    }

    public <T extends UserActivityBasic> void createUserActivity(T activity) {
        storageManager.create(activity);
    }

    public boolean sendWelfareReward(UserInfo user) {
        try {
            List<Welfare> list = ActivityConfManager.instance.getWelfares();
            for (Welfare welfare : list) {
                if (welfare.getUserIds().contains(user.getId())) {
                    LoggerService.debug("send welfare rewards  wid=" + welfare.getId() + " user=" + user.getId());
                    RewardService.getInstance().giveRewards(user, welfare.getRewards());
                }
            }
            return true;
        } catch (Exception e) {
            LoggerService.error("send welfare rewards error user=" + user.getId(), e);
            return false;
        }
    }

    public ActivityMonsterState getNewetActivityMonsterState() {
        String sql = "select * from " + ActivityMonsterState.entryTableName + " order by id desc limit 1";
        List<ActivityMonsterState> list = storageManager.getMysqlStorageProvider().getDbTool().queryList(sql, ActivityMonsterState.class, new Object[0]);
        if (!list.isEmpty()) {
            return list.get(0);
        } else {
            return null;
        }
    }

    public ActivityMonsterState createNewestState(ActivityMonsterState state) {
        String sql = "select max(id)+1 from " + ActivityMonsterState.entryTableName;
        long newId = storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForLong(sql);
        LoggerService.debug("activityMonster end stateId:{} ", newId);
        ActivityMonsterState newState = new ActivityMonsterState();
        newState.setId(newId);
        newState.copyState(state);
        create(newState);
        return newState;
    }

    public ActivityMonsterState createCurrentState(ActivityMonsterConf currentConf) {
        ActivityMonsterState currentState = new ActivityMonsterState();
        currentState.setId(0);
        currentState.initByConf(currentConf);
        currentState.markActive();
        createActivityMonsterState(currentState);
        return currentState;
    }

    private void createActivityMonsterState(ActivityMonsterState currentState) {
        create(currentState);
    }

    public ActivityMonsterState resetStateByConf(ActivityMonsterState state, ActivityMonsterConf currentConf) {
        state.initByConf(currentConf);
        state.markActive();
        updateActivityMonsterState(state);
        return state;
    }

    private void updateActivityMonsterState(ActivityMonsterState state) {
        update(state);
    }

    public ActivityMonsterState getCurrentActivityBossState() {
        return storageManager.get(ActivityMonsterState.class, 0);
    }

    public void processLogin(UserInfo user) {
        checkAndSendActivityStartNotice(user);
        refreshUserActivityMonsterActivity(user.getId());
        refreshWaterMonsterActivity(user.getId());
        refreshVisitNpcActivity(user.getId());
        refreshUserWorldBossActivity(user.getId());
        refreshUserWorldBossNewActivity(user.getId());
        checkAccumulatePaymentItemActivity(user.getId());
    }

    private void checkAccumulatePaymentItemActivity(long userId) {
        List<UserAccumulatePaymentItemActivity> userItems = this.findByOwnerId(UserAccumulatePaymentItemActivity.class, userId);
        for (UserAccumulatePaymentItemActivity userItem : userItems) {
            if (userItem.needRewardMail()) {
                AccumulatePaymentItemConf conf = AccumulatePaymentItemActivityManager.instance.getActivity(userItem.getActivityId());
                int timeNow = Time.nowInt();
                if (conf != null && conf.getActivityEndViewTime() < timeNow) {
                    List<Reward> rewards = Lists.newArrayList();
                    for (int index = 0; index < conf.getRewardSize(); index++) {
                        int rewardItemCount = conf.getCanTakeRewardItemCount(index, userItem.getTotalReward(), userItem.getTotalTakeReward(),
                                userItem.getTakeReward(index));
                        int rewardCount = 0;
                        if (rewardItemCount > 0) {
                            Reward baseReward = conf.getBaseReward(index);
                            rewardCount = (rewardItemCount - 1) / baseReward.getCount() + 1; //有余数 + 1
                            userItem.setTakeReward(index, userItem.getTakeReward(index) + rewardCount);
                            rewards.add(new Reward(baseReward.getId(), baseReward.getLevel(), rewardItemCount));
                        }
                    }

                    userItem.setSendRewardMail(true);
                    if (rewards.size() > 0) {
                        userItem.setSendMailTime(timeNow);
                        Mails.sendAccumulatePaymentItemRewardMail(userId, conf.getId(), rewards);
                        LoggerService.debug("send accumulate payment item activity reward mail!user={} activity={}, reward={}", userId, conf.getId(),
                                JsonUtils.toString(rewards));
                    } else {
                        LoggerService.debug("not send accumulate payment item activity reward mail, max count reached!user={} activity={}", userId,
                                conf.getId());
                    }
                    this.update(userItem);
                }
            }
        }

    }

    public ActivityNoticState getActivityNotice(long userId) {
        return storageManager.getCross(ActivityNoticState.class, userId);
    }

    public ActivityNoticState createActivitySendNotice(long userId) {
        ActivityNoticState state = new ActivityNoticState();
        state.setUserId(userId);
        this.create(state);
        return state;
    }

    public void checkAndSendActivityStartNotice(UserInfo user) {
        try {
            int sendLimitTime = 12 * 3600;
            List<ActivityBaseConf> confList = ActivityConfManager.instance.getAllActivityBaseConf();
            ActivityNoticState state = ActivityService.instance.getActivityNotice(user.getId());
            if (state == null) {
                state = this.createActivitySendNotice(user.getId());
            }
            boolean isUpdateState = false;
            for (ActivityBaseConf conf : confList) {
                if (conf.getType() == ActivityType.cycleGroup) {
                    continue;
                }
                if (!conf.isSendSysMail()) {
                    continue;
                }
                if (conf.isFinished()) {
                    if (state.isSendActivityNotice(conf.getId())) {
                        state.removeActivityId(conf.getId());
                        isUpdateState = true;
                    }
                    continue;
                }
                if (conf.getBeginTime() - Time.nowInt() > sendLimitTime) {
                    continue;
                }

                if (state.isSendActivityNotice(conf.getId())) {
                    continue;
                }

                String title = conf.getNoticeTitle(user.getLanguage());
                String content = conf.getNoticeContent(user.getLanguage());
                SysMail mail = new SysMail();
                mail.setMailType(MailType.SysAnno);
                mail.setSender(UserInfo.ADMIN_USER);
                mail.setReceiver(user.getId());
                mail.setUserId(user.getId());

                MailText titleText = TextService.instance.createMailText(MailTextType.Title, user.getLanguage(), title);
                mail.setTitle(titleText.getId());

                MailText contentText = TextService.instance.createMailText(MailTextType.Content, user.getLanguage(), content);
                mail.setContent(contentText.getId());

                mail.setStart(conf.getBeginTime());
                mail.setEnd(conf.getEndTime());
                mail.setActivityId(conf.getId());
                MailService.instance.createNewMail(mail);
                state.addActivityId(conf.getId());
                isUpdateState = true;
            }
            if (isUpdateState) {
                this.update(state);
            }
        } catch (Exception e) {
            LoggerService.error("check and send activity mail error.", e);
        }
    }

    public UserPromoteTaskActivity getUserPromoteTaskActivity(UserInfo user, long activityId) {
        List<UserPromoteTaskActivity> list = storageManager.query(UserPromoteTaskActivity.class, user.getId());
        UserPromoteTaskActivity current = null;
        for (UserPromoteTaskActivity act : list) {
            if (act.getActivityId() < activityId) {
                this.delete(act);
            } else if (act.getActivityId() == activityId) {
                current = act;
            }
        }
        return current;

    }

    public List<UserPromoteTaskScore> getUserPromoteTaskActivityScores(UserInfo user, long activityId) {
        List<UserPromoteTaskScore> list = storageManager.query(UserPromoteTaskScore.class, user.getId());
        List<UserPromoteTaskScore> rlist = Lists.newArrayList();
        for (UserPromoteTaskScore score : list) {
            if (score.getActivityId() < activityId) {
                this.delete(score);
            } else if (score.getActivityId() == activityId) {
                rlist.add(score);
            }
        }
        return rlist;

    }

    public UserPromoteTaskScore getUserPromoteTaskActivityScore(UserInfo user, long activityId, UserPromoteActiveTaskType taskType) {
        List<UserPromoteTaskScore> list = getUserPromoteTaskActivityScores(user, activityId);
        for (UserPromoteTaskScore score : list) {
            if (score.getActivityId() == activityId && score.getTaskType() == taskType) {
                return score;
            }
        }
        return null;

    }

    public int getUserPromoteTaskActivityScore(UserInfo user, long activityId) {
        int score = 0;
        List<UserPromoteTaskScore> list = getUserPromoteTaskActivityScores(user, activityId);
        for (UserPromoteTaskScore scoreObj : list) {
            score = score + scoreObj.getScore();
        }
        return score;
    }

    public void updateUserWaterMonsterActivity(UserWaterMonsterActivity userWaterMonsterActivity) {
        this.storageManager.update(userWaterMonsterActivity);
        WaterMonsterActivityConf act = WaterMonsterActivityManager.instance.getCurrentActivity();
        if (act != null) {
            CommonResponse.getUpdate(userWaterMonsterActivity.getUserId()).waterMonsterTodayTimes = Math.max(0, act.getMaxTimes() - userWaterMonsterActivity.getTodayTimes());
        } else {
            CommonResponse.getUpdate(userWaterMonsterActivity.getUserId()).waterMonsterTodayTimes = 0;
        }
    }

    public UserWaterMonsterActivity getUserWaterMonsterActivity(long userId, long activityId) {
        List<UserWaterMonsterActivity> waterMonsterActList = this.storageManager.query(UserWaterMonsterActivity.class, userId);
        for (UserWaterMonsterActivity l : waterMonsterActList) {
            if (l.getActivityId() == activityId)
                return l;
        }
        return null;
    }

    private void refreshWaterMonsterActivity(long userId) {
        WaterMonsterActivityConf act = WaterMonsterActivityManager.instance.getCurrentActivity();
        if (act == null)
            return;
        UserWaterMonsterActivity info = this.getUserWaterMonsterActivity(userId, act.getId());
        if (info == null) {
            info = new UserWaterMonsterActivity();
            info.setUserId(userId);
            info.setActivityId(act.getId());
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            this.create(info);
        }
        if (!Time.isSameDay(Time.nowLong(), info.getLastAttackTime() * Time.Second)) {
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            this.updateUserWaterMonsterActivity(info);
        }
    }

    public boolean canAttackWaterMonsterMatch(long userId) {
        refreshWaterMonsterActivity(userId);
        WaterMonsterActivityConf act = WaterMonsterActivityManager.instance.getCurrentActivity();
        if (act == null)
            return false;
        UserWaterMonsterActivity actData = getUserWaterMonsterActivity(userId, act.getId());
        if(act.getMaxTimes() == 0){
            return true;
        }
        int leftCount = act.getMaxTimes() - actData.getTodayTimes();
        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
            if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.getMarchType() == MarchType.attackWaterMonster) {
                leftCount--;
            }
        }
        return leftCount > 0;

    }

    public void addUserWaterMonsterDayCount(long userId, long activityId) {
        this.refreshWaterMonsterActivity(userId);
        UserWaterMonsterActivity activityData = getUserWaterMonsterActivity(userId, activityId);
        if (activityData != null) {
            activityData.setTodayTimes(activityData.getTodayTimes() + 1);
            this.updateUserWaterMonsterActivity(activityData);
        }
    }

    public void updateUserActivityMonsterActivity(UserActivityMonster userActivityMonsterActivity) {
        this.storageManager.update(userActivityMonsterActivity);
        ActivityMonsterConf act = ActivityMonsterManager.instance.getCurrentActivity();
        if (act != null) {
            CommonResponse.getUpdate(userActivityMonsterActivity.getUserId()).actMonsterTodayTimes = Math.max(0, act.getMaxTimes() - userActivityMonsterActivity.getTodayTimes());
        } else {
            CommonResponse.getUpdate(userActivityMonsterActivity.getUserId()).actMonsterTodayTimes = 0;
        }
    }

    public void updateUserWorldBossActivity(UserWorldBossActivity userWorldBossActivity) {
        this.storageManager.update(userWorldBossActivity);
        boolean isNewWorldBoss = userWorldBossActivity.getActivityType() == ActivityType.WorldBossNew.id();
        if (isNewWorldBoss) {
            if (WorldBossNewActivityManager.instance.isActive()) {
                CommonResponse.getUpdate(userWorldBossActivity.getUserId()).worldBossNewTodayTimes = Math.max(0,
                        GlobalConf.instance.getWorldBossAttackCount() - userWorldBossActivity.getTodayTimes());
                CommonResponse.getUpdate(userWorldBossActivity.getUserId()).worldBossNewTodayMaxTimes = GlobalConf.instance.getWorldBossAttackCount();
            } else {
                CommonResponse.getUpdate(userWorldBossActivity.getUserId()).worldBossNewTodayTimes = 0;
            }
        } else {
            if (WorldBossActivityManager.instance.isActive()) {
                CommonResponse.getUpdate(userWorldBossActivity.getUserId()).worldBossTodayTimes = Math.max(0,
                        GlobalConf.instance.getWorldBossAttackCount() - userWorldBossActivity.getTodayTimes());
                CommonResponse.getUpdate(userWorldBossActivity.getUserId()).worldBossTodayMaxTimes = GlobalConf.instance.getWorldBossAttackCount();
            } else {
                CommonResponse.getUpdate(userWorldBossActivity.getUserId()).worldBossTodayTimes = 0;
            }
        }
    }

    public UserActivityMonster getUserActivityMonsterActivity(long userId, long activityId) {
        List<UserActivityMonster> list = this.storageManager.query(UserActivityMonster.class, userId);
        for (UserActivityMonster l : list) {
            if (l.getActivityId() == activityId)
                return l;
        }
        return null;
    }

    public UserWorldBossActivity getUserWorldBossActivity(long userId, long activityId, int num) {
        List<UserWorldBossActivity> list = this.storageManager.query(UserWorldBossActivity.class, userId);
        for (UserWorldBossActivity l : list) {
            if (l.getActivityId() == activityId && l.getNum() == num)
                return l;
        }
        return null;
    }

    public UserActivityMonster refreshUserActivityMonsterActivity(long userId) {
        ActivityMonsterConf act = ActivityMonsterManager.instance.getCurrentActivity();
        if (act == null)
            return null;
        UserActivityMonster info = this.getUserActivityMonsterActivity(userId, act.getBase().getId());
        if (info == null) {
            info = new UserActivityMonster();
            info.setUserId(userId);
            info.setActivityId(act.getBase().getId());
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            this.create(info);
        }
        if (!Time.isSameDay(Time.nowLong(), info.getLastAttackTime() * Time.Second)) {
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            this.updateUserActivityMonsterActivity(info);
        }
        return info;
    }

    public boolean canAttacActivityMonsterMatch(long userId) {
        refreshUserActivityMonsterActivity(userId);
        ActivityMonsterConf act = ActivityMonsterManager.instance.getCurrentActivity();
        if (act == null)
            return false;
        UserActivityMonster actData = this.getUserActivityMonsterActivity(userId, act.getBase().getId());
        if(act.getMaxTimes() == 0){
            return true;
        }
        int leftCount = act.getMaxTimes() - actData.getTodayTimes();
        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
            if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.getMarchType() == MarchType.attackActMonster) {
                leftCount--;
            }
        }
        return leftCount > 0;
    }
    
    public UserWorldBossActivity refreshUserWorldBossActivity(long userId) {
        if (!WorldBossActivityManager.instance.isActive()) {
            return null;
        }
        WorldBossActivityConf act = WorldBossActivityManager.instance.getCurrentActivity();
        if (act == null)
            return null;
        int num = WorldBossActivityManager.instance.getCurrentActivityNum();
        if (num < 0) {
            return null;
        }
        return refreshUserWorldBossCommonActivity(userId, act, num, ActivityType.WorldBoss.id());
    }

    private UserWorldBossActivity refreshUserWorldBossCommonActivity(long userId, WorldBossActivityConf act, int num, int activityType) {
        UserWorldBossActivity info = this.getUserWorldBossActivity(userId, act.getId(), num);
        if (info == null) {
            info = new UserWorldBossActivity();
            info.setUserId(userId);
            info.setActivityId(act.getBase().getId());
            info.setNum(num);
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            info.setDamage(0);
            info.setActivityType(activityType);
            this.create(info);
        }
        if (!Time.isSameDay(Time.nowLong(), info.getLastAttackTime() * Time.Second)) {
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            info.setDamage(0);
            this.updateUserWorldBossActivity(info);
        }
        return info;
    }

    public UserWorldBossActivity refreshUserWorldBossNewActivity(long userId) {
        if (!WorldBossNewActivityManager.instance.isActive()) {
            return null;
        }
        WorldBossActivityConf act = WorldBossNewActivityManager.instance.getCurrentActivity();
        if (act == null)
            return null;
        int num = WorldBossNewActivityManager.instance.getCurrentActivityNum();
        if (num < 0) {
            return null;
        }
        return refreshUserWorldBossCommonActivity(userId, act, num, ActivityType.WorldBossNew.id());
    }

    public boolean canAttacWorldBossMarch(long userId, int gid) {
        UserWorldBossActivity actData = null;
        if (gid == GlobalType.mapWorldBoss.id()) {
            actData = refreshUserWorldBossActivity(userId);
        } else if (gid == GlobalType.mapWorldBossNew.id()) {
            actData = refreshUserWorldBossNewActivity(userId);
        }
        if (actData == null) {
            return false;
        }
        int leftCount = GlobalConf.instance.getWorldBossAttackCount() - actData.getTodayTimes();
        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
            if (!TroopService.instance.isWithdraw(troopInfo)
                    && (troopInfo.getMarchType() == MarchType.attackWorldBoss || troopInfo.getMarchType() == MarchType.attackWorldBossNew)) {
                leftCount--;
            }
        }
        return leftCount > 0;
    }
    
    public void addUserActivityMonsterDayCount(long userId) {
        ActivityMonsterConf act = ActivityMonsterManager.instance.getCurrentActivity();
        if (act == null)
            return;
        refreshUserActivityMonsterActivity(userId);
        UserActivityMonster activityData = this.getUserActivityMonsterActivity(userId, act.getBase().getId());
        if (activityData != null) {
            activityData.setTodayTimes(activityData.getTodayTimes() + 1);
            this.updateUserActivityMonsterActivity(activityData);
        }
    }

    public UserWorldBossActivity addUserWorldBossDayCount(long userId, long damage) {
        UserWorldBossActivity activityData = refreshUserWorldBossActivity(userId);
        if (activityData != null) {
            activityData.setTodayTimes(activityData.getTodayTimes() + 1);
            activityData.setDamage(activityData.getDamage() + damage);
            this.updateUserWorldBossActivity(activityData);
        }
        return activityData;
    }

    public UserWorldBossActivity addUserWorldBossNewDayCount(long userId, long damage) {
        UserWorldBossActivity activityData = refreshUserWorldBossNewActivity(userId);
        if (activityData != null) {
            activityData.setTodayTimes(activityData.getTodayTimes() + 1);
            activityData.setDamage(activityData.getDamage() + damage);
            this.updateUserWorldBossActivity(activityData);
        }
        return activityData;
    }

    public CycleGroupActKillRecord getCycleGroupActKillRecord(long userId) {
        return this.storageManager.getCross(CycleGroupActKillRecord.class, userId);
    }

    public void updateCycleGroupActKillRecord(CycleGroupActKillRecord record) {
        this.storageManager.update(record);
    }

    public void createCycleGroupActKillRecord(CycleGroupActKillRecord record) {
        this.storageManager.create(record);
    }

    public int getMonsterPoolIndex(long startTime) {
        int day = (int) ((startTime - ActivityConfManager.instance.getServerLoopOpenTime() * 1000L) / (24 * 3600 * 1000L));
        if (day < 0) {
            day = 0;
        }
        return GlobalConf.instance.getActivityNpcIndex(day);
    }

    public UserVisitNpcActivity getUserVisitNpcActivity(long userId, long activityId) {
        List<UserVisitNpcActivity> list = this.storageManager.query(UserVisitNpcActivity.class, userId);
        for (UserVisitNpcActivity l : list) {
            if (l.getActivityId() == activityId)
                return l;
        }
        return null;
    }

    public void updateUserVisitNpcActivity(UserVisitNpcActivity userVisitNpcActivity) {
        this.storageManager.update(userVisitNpcActivity);
        VisitNpcActivityConf act = VisitNpcActivityManager.instance.getCurrentActivity();
        CommonResponse.getUpdate(userVisitNpcActivity.getUserId()).visitNpcTodayTimes = act == null ? 0
                : Math.max(0, act.getMaxTimes() - userVisitNpcActivity.getTodayTimes());
    }

    private void refreshVisitNpcActivity(long userId) {
        VisitNpcActivityConf act = VisitNpcActivityManager.instance.getCurrentActivity();
        if (act == null)
            return;
        UserVisitNpcActivity info = this.getUserVisitNpcActivity(userId, act.getId());
        if (info == null) {
            info = new UserVisitNpcActivity();
            info.setUserId(userId);
            info.setActivityId(act.getId());
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            this.create(info);
        }
        if (Time.isSameDay(Time.nowLong(), info.getLastAttackTime() * Time.Second))
            return;
        info.setTodayTimes(0);
        info.setLastAttackTime(Time.nowInt());
        this.updateUserVisitNpcActivity(info);
    }

    public boolean canVisitNpcMarch(long userId) {
        refreshVisitNpcActivity(userId);
        VisitNpcActivityConf act = VisitNpcActivityManager.instance.getCurrentActivity();
        if (act == null)
            return false;
        UserVisitNpcActivity info = this.getUserVisitNpcActivity(userId, act.getId());
        int leftCount = act.getMaxTimes() - info.getTodayTimes();
        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
            if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.getMarchType() == MarchType.visitNpc) {
                leftCount--;
            }
        }
        return leftCount > 0;
    }

    public void addVisitNpcSuccess(long userId, long activityId) {
        this.refreshVisitNpcActivity(userId);
        UserVisitNpcActivity info = this.getUserVisitNpcActivity(userId, activityId);
        if (info != null) {
            info.attackWin();
            this.updateUserVisitNpcActivity(info);
        }
    }

    public UserChristmasGiftActivity findOrCreateUserChristmasGiftActivity(long userId, long activityId) {
        UserChristmasGiftActivity userChristmasGift = this.getUserActivityByActivityId(UserChristmasGiftActivity.class, userId, activityId);
        if (userChristmasGift == null) {
            userChristmasGift = new UserChristmasGiftActivity();
            userChristmasGift.setUserId(userId);
            userChristmasGift.setActivityId(activityId);
            userChristmasGift.setEnterTime(Time.nowLong());
            this.create(userChristmasGift);
        }
        return userChristmasGift;
    }
    
    public UserAllianceRechargeActivity findOrCreateUserAllianceRechargeActivity(long userId, long activityId) {
        UserAllianceRechargeActivity allianceRechargeActivity = this.getUserActivityByActivityId(UserAllianceRechargeActivity.class, userId, activityId);
        if (allianceRechargeActivity == null) {
            allianceRechargeActivity = new UserAllianceRechargeActivity();
            allianceRechargeActivity.setUserId(userId);
            allianceRechargeActivity.setActivityId(activityId);
            allianceRechargeActivity.setEnterTime(Time.nowLong());
            this.create(allianceRechargeActivity);
        }
        return allianceRechargeActivity;
    }
    
    public int getNextChristmasGiftLeftTime(long userId) {
        ChristmasGiftActivityConf conf = ChristmasGiftActivityManager.instance.getCurrentActivity();
        if (conf == null) {
            return -1;
        }
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return -1;
        }
        UserChristmasGiftActivity userChristmasGift = this.findOrCreateUserChristmasGiftActivity(userId, conf.getId());
        long now = Time.nowLong();
        long currentGiftIntervalTime = conf.getGiftIntervalTime(now);
        if (currentGiftIntervalTime != userChristmasGift.getLastGiftIntervalTime()) {
            return 0;
        } else {
            return conf.getNextGiftLeftTime(now);
        }
    }

    public UserAnniCakeActInfo getOrCreateUserAnniCakeActInfo(long userId, long activityId) {
        UserAnniCakeActInfo info = this.getUserActivityByActivityId(UserAnniCakeActInfo.class, userId, activityId);
        if (info == null) {
            info = new UserAnniCakeActInfo();
            info.setUserId(userId);
            info.setActivityId(activityId);
            info.setEnterTime(Time.nowLong());
            this.create(info);
        }
        return info;
    }

    public void checkAnniCakeTask(UserAnniCakeActInfo info) {
        int cityLevel = CityService.instance.getCityLevel(info.getUserId());
        if (cityLevel <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return;
        }
        AnniversaryCakeActivityConf conf = AnniversaryCakeActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            return;
        }
        Map<Integer, Integer> tasks = info.getTasks();
        List<AnniversaryCakeTask> taskConfs = conf.getTasks();
        for (AnniversaryCakeTask taskConf : taskConfs) {
            if (taskConf.getType() == TaskTypeEnum.ForthAnniversaryBP_LEVEL.id()) {
                int level = FourthAnniversaryBpActivityService.instance.getUserNewBpLevel(info.getUserId());
                level = Math.max(tasks.getOrDefault(taskConf.getId(), 0), level);
                tasks.put(taskConf.getId(), Math.min(taskConf.getTarget(), level));
                break;
            }
        }
        this.update(info);
    }

    public void recordAnniCakeTask(long userId, TaskTypeEnum type, int count) {
        AnniversaryCakeActivityConf conf = AnniversaryCakeActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            return;
        }
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel <= GlobalConf.instance.getTransferServerLevelLimit()) {
            return;
        }
        UserAnniCakeActInfo info = this.getOrCreateUserAnniCakeActInfo(userId, conf.getBase().getId());
        Map<Integer, Integer> tasks = info.getTasks();
        List<AnniversaryCakeTask> taskConfs = conf.getTasks();
        for (AnniversaryCakeTask taskConf : taskConfs) {
            if (taskConf.getType() == type.id()) {
                if (taskConf.getType() == TaskTypeEnum.ForthAnniversaryBP_LEVEL.id()) {
                    int level = Math.max(tasks.getOrDefault(taskConf.getId(), 0), count);
                    tasks.put(taskConf.getId(), Math.min(taskConf.getTarget(), level));
                } else {
                    tasks.put(taskConf.getId(), Math.min(tasks.getOrDefault(taskConf.getId(), 0) + count, taskConf.getTarget()));
                }
            }
        }
        this.update(info);
        CommonResponse.getUpdate(userId).actTips = ActivityTipService.getTips(userId);
    }

    public UserCommunityActivity getOrCreateUserCommunityActivity(long userId, long activityId) {
        UserCommunityActivity entry = getUserActivityByActivityId(UserCommunityActivity.class, userId, activityId);
        long now = Time.nowLong();
        if (entry == null) {
            entry = new UserCommunityActivity();
            entry.setEnterTime(now);
            entry.setActivityId(activityId);
            entry.setUserId(userId);
            entry.setRewardTime(0);
            create(entry);
        }
        return entry;
    }
}
