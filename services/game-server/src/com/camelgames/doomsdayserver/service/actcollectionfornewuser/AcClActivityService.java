package com.camelgames.doomsdayserver.service.actcollectionfornewuser;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashSet;
import java.util.Set;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.gameplay13885.OpeningEventLedger;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActCollectionType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPowerStatistic;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClLineData;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClTaskAct;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserActCollectionData;
import com.camelgames.doomsdayserver.bean.activity.common.actcollectionfoenewuser.ActCollectionActivityConf;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.actcollectionfornewuser.AcClAutoTakeRewardMail;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClActivityConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClLineConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClProcessConf;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClTaskConf;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewStarLvlRwd;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.AcClActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser.ActCollectionActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;


public class AcClActivityService {
    public static AcClActivityService instance;

    public AcClActivityService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void updateUserLineData(UserAcClLineData userLineData) {
        this.storageManager.update(userLineData);
    }

    public void processInitWhenCityLvChange(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null) {
            return;
        }

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        if (worldUser == null) {
            LoggerService.debug("AcClActivityConf no exist or out of date,or world user is null ");
            return;
        }
        AcClActivityConf acClActivityConf = AcClActivityManager.instance.getCurrentConf();
        if (acClActivityConf != null && worldUser.getCityLevel() == acClActivityConf.getMinCityLv() ) {
            LoggerService.debug(" acConnectLine init:{}, user city lv:{} ", acClActivityConf.getMinCityLv(), worldUser.getCityLevel());
            if (getOrCreateUserConnectLineAct(user.getId(), acClActivityConf) == null) return;
            AcClActivityService.instance.recordLogin(user.getId());
            AcClActivityManager.instance.syncAct(userId, worldUser.getLanguage());

            //新手活动合集,检查战力数据是不是够了
            UserPowerStatistic stat = this.storageManager.getCross(UserPowerStatistic.class, user.getId());
            if(stat!=null) {
                AcClActivityService.instance.recordTaskProgress(user.getId(), TaskTypeEnum.POWER_UP_TO_XXX.id(), stat.getPower());
            }

            /*ActCollectionActivityConf actCollectionActivityConf = ActCollectionActivityManager.instance.getCurrentConf();
            if(actCollectionActivityConf!=null){
                UserActCollectionData userActCollectionData = ActCollectionService.instance.queryUserAct(userId, actCollectionActivityConf.getBase().getId());
                int now = Time.nowInt();

                if(userActCollectionData!=null && userActCollectionData.getEndTime() > now){
                    userActCollectionData.getSubStartTimeMap().put(ActCollectionType.ConnectLineForNu.id(), now);
                    int endTime = now+actCollectionActivityConf.getSubActTypeConfMap().get(ActCollectionType.ConnectLineForNu.id()).getDurationSecs();
                    userActCollectionData.getSubEndTimeMap().put(ActCollectionType.ConnectLineForNu.id(), endTime);
                    ActCollectionService.instance.updateUserAct(userActCollectionData);
                }
            }*/
        }




    }
    public List<UserAcClTaskAct> getUserConnectTasks(long userId) {
        return storageManager.query(UserAcClTaskAct.class, userId);
    }

    public UserAcClTaskAct getUserConnectLineActByUid(long userId) {
        AcClActivityConf current = AcClActivityManager.instance.getCurrentConf();
        return current == null ? null : getUserConnectLineAct(userId, current);
    }

    public UserAcClTaskAct getUserConnectLineAct(long userId, AcClActivityConf actConf) {
        List<UserAcClTaskAct> userActs = storageManager.query(UserAcClTaskAct.class, userId);
        for (UserAcClTaskAct t : userActs) {
            if (t.getActId() == actConf.getBase().getId()) {
                return t;
            }
        }
        return null;
    }

    public UserAcClTaskAct getUserConnectLineAct(long userId, long activityId) {
        List<UserAcClTaskAct> userActs = storageManager.query(UserAcClTaskAct.class, userId);
        for (UserAcClTaskAct act : userActs) {
            if (act.getActId() == activityId) {
                return act;
            }
        }
        return null;
    }

    /**
     * 注意黄金队列数据结构变动时需要同步修改记录进度的代码
     * @param userId
     * @param actConf
     * @return
     */
    public UserAcClTaskAct getOrCreateUserConnectLineAct(long userId, AcClActivityConf actConf) {
        if (!open(actConf)) return null;
        UserAcClTaskAct userAct = getUserConnectLineAct(userId, actConf);
        if (userAct != null) {
            // A permanent queue is advanced by its purchase event, never retrospectively on login.
            return active(userAct, actConf) ? userAct : null;
        }
        if (!open(actConf)) return null;
        ActivityBaseConf base = actConf.getBase();
        JdbcTemplate db = OpeningEventLedger.transaction(userId);
        String xml = base.getXml().asXML();
        db.update("INSERT INTO opening_link_period(activity_id,begin_sec,end_sec,config_xml) VALUES(?,?,?,?)"
                + " ON DUPLICATE KEY UPDATE activity_id=activity_id",
                new Object[]{base.getId(),base.getBeginTime(),base.getEndTime(),xml});
        Assertion.isTrue(db.queryForInt("SELECT COUNT(*) FROM opening_link_period WHERE activity_id=? AND begin_sec=?"
                + " AND end_sec=? AND BINARY config_xml=BINARY ?",new Object[]{base.getId(),base.getBeginTime(),base.getEndTime(),xml})==1,
                RPCErrorType.ErrorDataError, "Connect period changed");
        if (!open(actConf)) return null;
        userAct = new UserAcClTaskAct();
        userAct.setUserId(userId);
        userAct.setCurStage(1);
        userAct.setLastLoginDay(LocalDateTime.now().getDayOfYear());
        List<Integer> taskDatas = Lists.newArrayList();
        for (AcClTaskConf taskConf : actConf.getTaskConfList()) {
            taskDatas.add(taskConf.getId());

            if (taskConf.getType() == TaskTypeEnum.LOGIN.id()) {
                if (taskConf.getRequirement() == 1) {
                    taskDatas.add(1);
                    taskDatas.add(1);
                    //增加日志记录内容
                    this.addConnectLineTaskComLog(userId, actConf, taskConf.getId());
                } else {
                    taskDatas.add(0);
                    taskDatas.add(1);
                }
            } else if(taskConf.getType() == TaskTypeEnum.ACTIVE_GOLDEN_QUEUE.id()){
                checkGoldQueenTaskState(userId, taskDatas);
            } else {
                taskDatas.add(0);
                taskDatas.add(0);
            }


        }


        int now = Time.nowInt();
        userAct.setTasks(taskDatas);
        userAct.setActId(actConf.getBase().getId());
        userAct.setStart(Time.nowInt() );
        userAct.setEnd(Math.min(userAct.getStart() + actConf.getDurationSecs(), actConf.getBase().getEndTime()));

        //检查合集先开始,连线后登录的模式,初始化连线的开始时间
        UserActCollectionData userActCollectionData = ActCollectionService.instance.queryUserActByUid(userId);
        if(userActCollectionData!=null&& userActCollectionData.getSubStartTimeMap().get(ActCollectionType.ConnectLineForNu.id()) == null){
            ActCollectionActivityConf actCollectionActivityConf = ActCollectionActivityManager.instance.getCurrentConf();
            if(actCollectionActivityConf!=null) {
                userActCollectionData.getSubStartTimeMap().put(ActCollectionType.ConnectLineForNu.id(), now);
                userActCollectionData.getSubEndTimeMap().put(ActCollectionType.ConnectLineForNu.id(), now + actCollectionActivityConf.getSubActTypeConfMap().get(ActCollectionType.ConnectLineForNu.id()).getDurationSecs());
                ActCollectionService.instance.updateUserAct(userActCollectionData);
            }else{
                LoggerService.error("act collection cong error,uid:{}", userAct.getUserId());
                throw new IllegalArgumentException("act collection cong error,uid:"+userAct.getUserId());
            }

        }

        requireActive(userAct, actConf);
        this.storageManager.create(userAct);

        //初始化一下line数据
        getOrCreateUserConnectLineLine(userId, actConf);

        return userAct;
    }

    private void checkGoldQueenTaskState(long userId, List<Integer> taskDatas) {

        AcClActivityConf actConf = AcClActivityManager.instance.getCurrentConf();
        if(actConf!=null) {
            boolean isBuyGoldQueen = false;
            isBuyGoldQueen = ActCollectionService.instance.checkBuildQueueBuied(userId);

            if (isBuyGoldQueen) {
                taskDatas.add(1);
                taskDatas.add(1);

                LoggerService.debug("YYYYYY uid: {} init accl task data check status is finished: {}, time : {}", userId, isBuyGoldQueen, LocalDateTime.now());
            } else {
                taskDatas.add(0);
                taskDatas.add(0);

                LoggerService.debug("YYYYYY uid: {} init accl task data check status is no finished: {}, time : {}", userId, isBuyGoldQueen, LocalDateTime.now());
            }
        }
    }

    public UserAcClLineData getUserConnectLineLine(long userId, AcClActivityConf actConf) {
        List<UserAcClLineData> userLines = storageManager.query(UserAcClLineData.class, userId);
        for (UserAcClLineData l : userLines) {
            if (l.getActId() == actConf.getBase().getId()) {
                return l;
            }
        }
        return null;
    }
    public List<UserAcClLineData> getUserConnectLines(long userId) {
        return storageManager.query(UserAcClLineData.class, userId);
    }

    public UserAcClLineData getUserConnectLineLineByUid(long userId) {
        AcClActivityConf current = AcClActivityManager.instance.getCurrentConf();
        return current == null ? null : getUserConnectLineLine(userId, current);
    }

    public UserAcClLineData getOrCreateUserConnectLineLine(long userId, AcClActivityConf actConf) {
        List<UserAcClLineData> userLines = storageManager.query(UserAcClLineData.class, userId);
        for (UserAcClLineData l : userLines) {
            if (l.getActId() == actConf.getBase().getId()) {
                return l;
            }
        }
        UserAcClLineData userLineData = new UserAcClLineData();
        userLineData.setUserId(userId);
        List<Integer> lineDatas = Lists.newArrayList();
        for (AcClLineConf line : actConf.getLineConfList()) {
            lineDatas.add(line.getId());
            lineDatas.add(0);
        }

        userLineData.setLineIds(lineDatas);
        userLineData.setActId(actConf.getBase().getId());
        requireActive(getUserConnectLineAct(userId, actConf), actConf);
        this.storageManager.create(userLineData);

        return userLineData;
    }

    public boolean checkCumuLogin(long userId) {
        AcClActivityConf actConf = AcClActivityManager.instance.getCurrentConf();
        if (actConf == null || !actConf.getBase().isValid()) {
            return false;
        }

        ActCollectionActivityConf actCollectActConf = ActCollectionActivityManager.instance.getCurrentConf();
        if(actCollectActConf ==null ||Time.nowInt() > actCollectActConf.getActDurationSecs()+ ActivityConfManager.instance.getServerLoopOpenTime()){
            LoggerService.debug("act collection conf no exist or out of date, ");
            return false;
        }
        UserActCollectionData userActCollectionData = ActCollectionService.instance.queryUserAct(userId, actCollectActConf.getBase().getId());
        if(!isNeedRecord(userActCollectionData)){
            LoggerService.debug("user act collection no exist or out of date, ");
            return false;
        }

        UserAcClTaskAct userTask = AcClActivityService.instance.getOrCreateUserConnectLineAct(userId, actConf);

        int dayOfYear = LocalDateTime.now().getDayOfYear();
        if (!active(userTask, actConf) || userTask.getLastLoginDay() == dayOfYear) {
            LoggerService.debug("act collection connect line user login same day ,uid:{}", userId);
            return false;
        } else {
            userTask.setLastLoginDay(dayOfYear);
            this.storageManager.update(userTask);
            return true;
        }
    }

    public void recordLogin(long userId) {
        //新手连线活动记录累积登录任务完成情况
        if (AcClActivityService.instance.checkCumuLogin(userId)) {
            //新手活动合集
            AcClActivityService.instance.recordTaskProgress(userId, TaskTypeEnum.LOGIN.id(), 1);
        }
    }

    private static boolean open(AcClActivityConf conf) {
        return conf != null && conf.getBase().isEnable() && conf.getBase().isVisible()
                && conf.getBase().getStatus() == GameEnums.ActivityStatus.Valid
                && conf.getBase().isValid() && Time.nowInt() < conf.getBase().getEndTime();
    }

    public static boolean active(UserAcClTaskAct task, AcClActivityConf conf) {
        int now = Time.nowInt();
        return task != null && open(conf) && task.getActId() == conf.getBase().getId()
                && task.getStart() <= now && now < task.getEnd();
    }

    private static void requireActive(UserAcClTaskAct task, AcClActivityConf conf) {
        Assertion.isTrue(active(task, conf), RPCErrorType.ErrorDataError, "Connect activity expired");
    }

    public UserAcClTaskAct processLogin(UserInfo user) {
        if (user == null || !user.isLocalUser()) return null;
        settleExpired(user.getId());
        AcClActivityConf conf = AcClActivityManager.instance.getCurrentConf();
        if (!open(conf)) return null;
        WorldUser world = WorldUserManager.getInstance().getUserRead(user.getId());
        if (world == null || world.getCityLevel() < conf.getMinCityLv()) return null;
        UserAcClTaskAct task = getUserConnectLineAct(user.getId(), conf);
        if (task == null || active(task, conf)) {
            UserPowerStatistic stat = storageManager.getCross(UserPowerStatistic.class, user.getId());
            if (stat != null) recordTaskProgress(user.getId(), TaskTypeEnum.POWER_UP_TO_XXX.id(), stat.getPower());
        }
        return task;
    }

    private AcClActivityConf originalPeriod(long period, int start) {
        JdbcTemplate db = storageManager.getDbTool().getJdbcTemplate();
        List<AcClActivityConf> rows = db.query("SELECT begin_sec,end_sec,config_xml FROM opening_link_period WHERE activity_id=?",
                new Object[]{period}, (RowMapper)(rs, i) -> new AcClActivityConf(ActivityBaseConf.snapshot(period,
                        GameEnums.ActivityType.ConnectLineForActCollections,rs.getInt(1),rs.getInt(2),rs.getString(3))));
        if (rows.size() == 1) return rows.get(0);
        // Legacy task: only the original period, with no later configuration revision, can be used.
        AcClActivityConf original = AcClActivityManager.instance.getActivity(period);
        if (original != null && original.getBase().getLastChangeTime() > 0
                && original.getBase().getLastChangeTime() <= start) return original;
        if (storageManager.getActivityDBTool() == null) return null;
        rows = storageManager.getActivityDBTool().getJdbcTemplate().query(
                "SELECT a.begin_time,a.end_time,d.xml_data FROM activity a JOIN activity_data d ON a.id=d.activity_id"
                + " JOIN activity_server s ON s.activity_id=a.id WHERE a.id=? AND a.type=3035 AND s.server_id=?"
                + " AND a.begin_time<=? AND a.end_time>? AND a.last_change_time BETWEEN 1 AND ?"
                + " AND d.last_change_time BETWEEN 1 AND ?",
                new Object[]{period,com.camelgames.doomsdayserver.configs.ConstantConfig.server_id,start*1000L,
                    start*1000L,start*1000L+999,start*1000L+999},
                (RowMapper)(rs, i) -> new AcClActivityConf(ActivityBaseConf.snapshot(period,
                    GameEnums.ActivityType.ConnectLineForActCollections,(int)(rs.getLong(1)/1000),
                    (int)(rs.getLong(2)/1000),new String(rs.getBytes(3),java.nio.charset.StandardCharsets.UTF_8))));
        return rows.size()==1 ? rows.get(0) : null;
    }

    public void settleExpired(long uid) {
        JdbcTemplate db = OpeningEventLedger.transaction(uid);
        List<UserAcClTaskAct> tasks = db.query("SELECT * FROM user_accl_task_act WHERE user_id=? ORDER BY act_id FOR UPDATE",
                new Object[]{uid}, (RowMapper)(rs, i) -> {
                    UserAcClTaskAct task = new UserAcClTaskAct();
                    task.processRow(rs);
                    return task;
                });
        for (UserAcClTaskAct task : tasks) {
            long period = task.getActId();
            AcClActivityConf conf = originalPeriod(period, task.getStart());
            if (conf == null || task.getStart() < conf.getBase().getBeginTime()
                    || task.getStart() >= conf.getBase().getEndTime()) {
                LoggerService.error("Unverified connect period {}", period);
                continue;
            }
            if (Time.nowInt() < Math.min(task.getEnd(), conf.getBase().getEndTime())) continue;
            UserAcClLineData line = lockedLine(db, uid, period);
            if (line == null) continue;
            List<Reward> rewards = Lists.newArrayList();
            for (ViewStarLvlRwd tier : checkStarRwds(line, conf)) {
                if (tier.status != 1) continue;
                OpeningEventLedger.reserve(uid, period, "star", tier.lvl);
                line.getLvlRwds().add(tier.lvl);
                rewards.addAll(conf.getProcessMap().get(tier.lvl).getRwds());
            }
            if (!rewards.isEmpty()) {
                sendAcClAutoTakeRwdsMail(MailType.AcClReward, uid, conf, "100", "101", Lists.newArrayList(), rewards);
                db.update("UPDATE user_accl_line_data SET lvl_rwds=? WHERE id=?",
                        new Object[]{GameUtility.convertListToString(line.getLvlRwds()), line.getId()});
            }
        }
    }

    public static void sendAcClAutoTakeRwdsMail(MailType mailType, long userId, AcClActivityConf conf, String titleId, String contentId, List<String> contentParams, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(user != null && user.isLocalUser(), RPCErrorType.ErrorDataError, "Missing local recipient");
        AcClAutoTakeRewardMail mail = new AcClAutoTakeRewardMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(mailType);
        mail.setActivityId(conf.getBase().getId());
        String title = conf.getBase().getContent3(titleId, user.getLanguage());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(ServerEnums.MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        String content = MessageFormat.format(conf.getBase().getContent3(contentId, user.getLanguage()), contentParams.toArray(new String[0]));
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(ServerEnums.MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        if (rewards != null && !rewards.isEmpty()) {
            mail.setReward(RewardUtil.toList(rewards));
        }
        MailService.instance.createRewardMail(mail);
    }

    public void recordTaskProgress(long userId, int type, int addValue) {

        LoggerService.debug("act collection connect line add task,uid:{}, type:{}, addV:{}", userId, type, addValue);
        AcClActivityConf actConf = AcClActivityManager.instance.getCurrentConf();
        if (actConf == null || !actConf.getBase().isValid()) {
            return;
        }

        if (type == TaskTypeEnum.ACTIVE_GOLDEN_QUEUE.id()) {
            LoggerService.debug("YYYYYY user : {} complete GoldQueen task, time : {}", userId, LocalDateTime.now());
        }


        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            LoggerService.debug("act collection connect line world user is null:{}", userId);
            return;
        }

        if (user.getCityLevel() < actConf.getMinCityLv()) {
            LoggerService.debug("act collection connect line world user main city lv is not enough:{}", userId);
            return;
        }


        UserAcClTaskAct userAct = this.getOrCreateUserConnectLineAct(userId, actConf);

        if (!active(userAct, actConf)) {
            LoggerService.debug("act collection connect line is finished, return ");
            return;
        }


        //取出来16给我任务进行对应的检查
        List<Integer> dealSubTasks = userAct.getTasks().subList((userAct.getCurStage() - 1) * 48, 48 * userAct.getCurStage());

        Map<Integer, List<Integer>> taskTypeTaskIdListMap = actConf.getTaskTypeTaskIdMap(userAct.getCurStage());
        if (taskTypeTaskIdListMap.size() == 0) {
            LoggerService.debug("Connect line data error, uid {} is not correct stage.{}", userId, userAct.getCurStage());
            return;
        }

        List<Integer> taskTypeTaskIdList = actConf.getTaskTypeTaskIdMap(userAct.getCurStage()).get(type);

        if (taskTypeTaskIdList == null || taskTypeTaskIdList.size() == 0) {
            LoggerService.debug("act collection connect type {} no task here, return", type);
            return;
        }
        for (Integer tid : taskTypeTaskIdList) {
            //任务索引乘以3,tid -10001 从0~15
            int userTaskIdIdx = (tid - (userAct.getCurStage() - 1) * 10000 - actConf.getMinTaskId()) * 3/* + (userAct.getCurStage() - 1) * 16 * 3*/;
            Integer dealTask = dealSubTasks.get(userTaskIdIdx);
            Integer dealTaskStatus = dealSubTasks.get(userTaskIdIdx + 1);
            if (dealTaskStatus.intValue() == GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id()) {
                int actTaskIndex = (tid - (userAct.getCurStage() - 1) * 10000 - actConf.getMinTaskId()) * 3 + (userAct.getCurStage() - 1) * 16 * 3;
                AcClTaskConf taskConf = actConf.getTaskMap().get(dealTask);
                if (taskConf.getType() == TaskTypeEnum.POWER_UP_TO_XXX.id()) {
                    userAct.getTasks().set(actTaskIndex + 2, addValue);
                } else {
                    userAct.getTasks().set(actTaskIndex + 2, userAct.getTasks().get(actTaskIndex + 2) + addValue);
                }

                if (userAct.getTasks().get(actTaskIndex + 2) >= taskConf.getRequirement()) {
                    userAct.getTasks().set(actTaskIndex + 1, GameEnums.BlackFridayTaskStateEnum.COMPLETE.id());
                    addConnectLineTaskComLog(userId, actConf, dealTask);
                    LoggerService.debug("act collection connect add task,uid:{}, type:{}, finalV:{}", userId, type, userAct.getTasks().get(actTaskIndex + 2));
                }

            }

            LoggerService.debug("act collection connect add task,uid:{}, type:{}, finish, tid:{}", userAct.getUserId(), type, tid);

        }
        requireActive(userAct, actConf);
        checkLineComplete(userId, actConf, dealSubTasks, userAct);
        requireActive(userAct, actConf);

        this.storageManager.update(userAct);

        LoggerService.debug("act collection connect add task,uid:{}, type:{}, finish, tasks:{}", userId, type, userAct.getTasks());

        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());
        LoggerService.debug("act collection connect add task,uid:{}, type:{}, finish", userId, type);

    }


    private void checkLineComplete(long userId, AcClActivityConf actConf, List<Integer> userTaskArr, UserAcClTaskAct userAct) {
        UserAcClLineData userLineData = this.getOrCreateUserConnectLineLine(userId, actConf);

        requireActive(userAct, actConf);
        //取出来十条对应的line检查line是不是完成了
        // 此处数据从0~9, 10~19分段检索line完成情况
        int curStage = userAct.getCurStage();
        for (int i = (curStage - 1) * 10; i < (curStage - 1) * 10 + 10; i++) {
            AcClLineConf lineConf = actConf.getLineConfList().get(i);
            if (userLineData.getLineIds().get(i * 2 + 1) > GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id()) {
                LoggerService.debug("act collection connect line completer, uid:{}, lineId:{}", userId, userLineData.getLineIds().get(i));
                continue;
            }

            boolean isNeedUpdateUserLine = true;
            List<Integer> taskIdListForLine = lineConf.getTaskIds();
            for (Integer tid : taskIdListForLine) {
                //任务索引乘以3,tid -10001 从0~15
                int actTaskIndex = (tid - (userAct.getCurStage() - 1) * 10000 - actConf.getMinTaskId() + (userAct.getCurStage() - 1) * 16) * 3;

                Integer changeTeakStatus = userAct.getTasks().get(actTaskIndex + 1);
                if (changeTeakStatus.intValue() == GameEnums.BlackFridayTaskStateEnum.UN_FINISH.id()) {
                    isNeedUpdateUserLine = false;
                    break;
                }
            }

            if (isNeedUpdateUserLine) {
                userLineData.getLineIds().set((lineConf.getId() - 1) * 2 + 1, GameEnums.BlackFridayTaskStateEnum.COMPLETE.id());
                userLineData.setStarNum(userLineData.getStarNum() + 1);
                if (userLineData.getStarNum() > 0 && userLineData.getStarNum() / 10 >= 1 && userLineData.getStarNum() % 10 == 0 && userAct.getCurStage() < actConf.getMaxStage()) {
                    userAct.setCurStage(userAct.getCurStage() + 1);
                    //新手活动合集,检查战力数据是不是够了
                    UserPowerStatistic stat = this.storageManager.getCross(UserPowerStatistic.class, userLineData.getUserId());
                    if(stat!=null) {
                        AcClActivityService.instance.recordTaskProgress(userLineData.getUserId(), TaskTypeEnum.POWER_UP_TO_XXX.id(), stat.getPower());
                    }

                }
                requireActive(userAct, actConf);
                this.storageManager.update(userLineData);
                addConnectLineLineComLog(userId, lineConf.getId());

                if(userLineData.getStarNum() == actConf.getAllStarNum()){
                    ActCollectionService.instance.recordProgress(userId, ActCollectionType.ConnectLineForNu.id());
                }
            }


        }
    }

    private boolean isNeedRecord(UserActCollectionData userAct) {
        if(userAct==null|| !userAct.getSubActData().keySet().contains(ActCollectionType.ConnectLineForNu.id())){
            LoggerService.debug("user act collection or sub connect .uid:,no exists");
            return false;
        }

        int startTimeSec = userAct.getSubStartTimeMap().get(ActCollectionType.ConnectLineForNu.id());
        int endTimeSec = userAct.getSubEndTimeMap().get(ActCollectionType.ConnectLineForNu.id());
        int now = Time.nowInt();
        if(startTimeSec <= now && now<=endTimeSec) {
            LoggerService.debug("user act collection in progress .uid:{}.", userAct.getUserId());
            return true;
        }
        LoggerService.debug("user act collection not open .uid:{}.startTimeSec:{}, now:{}, endTimeSec:{}", userAct.getUserId(),startTimeSec, now, endTimeSec );

        return false;
    }

    private int calStar(UserAcClLineData line, AcClActivityConf conf) {
        Set<Integer> completed = new HashSet<>();
        List<Integer> ids = line.getLineIds();
        for (int i = 0; i + 1 < ids.size(); i += 2) {
            if (conf.getLineMap().containsKey(ids.get(i)) && ids.get(i + 1) == 1) completed.add(ids.get(i));
        }
        return completed.size();
    }

    private UserAcClTaskAct lockTask(long uid, AcClActivityConf conf) {
        List<UserAcClTaskAct> rows = OpeningEventLedger.transaction(uid).query(
                "SELECT * FROM user_accl_task_act WHERE user_id=? AND act_id=? FOR UPDATE",
                new Object[]{uid, conf.getBase().getId()}, (RowMapper) (rs, index) -> {
                    UserAcClTaskAct task = new UserAcClTaskAct();
                    task.processRow(rs);
                    return task;
                });
        int now = Time.nowInt();
        Assertion.isTrue(rows.size() == 1 && conf.getBase().isValid() && now < conf.getBase().getEndTime()
                && rows.get(0).getStart() <= now && now < rows.get(0).getEnd(),
                RPCErrorType.ErrorDataError, "Connect activity unavailable");
        return rows.get(0);
    }

    public List<ViewStarLvlRwd> checkStarRwds(UserAcClLineData UserAcClLineData, AcClActivityConf actConf) {

        int starNum = this.calStar(UserAcClLineData, actConf);
        List claimed = storageManager.getDbTool().getJdbcTemplate().queryForList(
                "SELECT tier FROM opening_event_claim WHERE user_id=? AND activity_id=? AND reward_kind='star'",
                new Object[]{UserAcClLineData.getUserId(), actConf.getBase().getId()}, Integer.class);

        List<ViewStarLvlRwd> list = Lists.newArrayList();
        for (Map.Entry<Integer, AcClProcessConf> ent : actConf.getProcessMap().entrySet()) {
            ViewStarLvlRwd view = new ViewStarLvlRwd();
            view.lvl = ent.getValue().getNum();
            view.status = 0;
            if (starNum >= ent.getKey()) {
                view.status = 1;
            }
            if (UserAcClLineData.hasRewardLvl(ent.getValue().getNum()) || claimed.contains(ent.getKey())) {
                view.status = 2;
            }
            list.add(view);
        }

        return list;

    }

    public List<Reward> takeTaskReward(List<Integer> takeIds, UserInfo user, UserAcClTaskAct userTask, AcClActivityConf actConf) {
        userTask.setTasks(lockTask(user.getId(), actConf).getTasks());
        Assertion.isTrue(takeIds != null && !takeIds.isEmpty(), RPCErrorType.ErrorDataError, "Missing task");
        List<Integer> userTaskArrs = userTask.getTasks();

        int userTaskArrsSize = userTaskArrs.size();
        List<Reward> allRwds = Lists.newArrayList();
        for (Integer takeId : takeIds) {
            boolean found = false;
            for (int i = 0; i < userTaskArrsSize; i += 3) {
                Integer userTaskId = userTaskArrs.get(i);
                Integer userTaskState = userTaskArrs.get(i + 1);
                if (takeId.intValue() == userTaskId.intValue()) {
                    Assertion.isTrue(userTaskState == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id(), RPCErrorType.ErrorDataError, "user %d taskId %d state %d can not take",
                            userTask.getUserId(), takeId, userTaskState);
                    AcClTaskConf taskConf = actConf.getTaskMap().get(takeId);

                    Assertion.isTrue(taskConf != null, RPCErrorType.ErrorDataError, "user %d taskId %d no conf", userTask.getUserId(), takeId);
                    found = true;
                    OpeningEventLedger.reserve(user.getId(), actConf.getBase().getId(), "task", takeId);
                    allRwds = RewardUtil.combine(allRwds, taskConf.getRwds());

                    userTaskArrs.set(i + 1, GameEnums.BlackFridayTaskStateEnum.GET_REWARD.id());
                }
            }
            Assertion.isTrue(found, RPCErrorType.ErrorDataError, "Unknown task");
        }

        Assertion.isTrue(RewardService.getInstance().giveRewards(user, allRwds), RPCErrorType.ErrorDataError,
                "Task reward failed");
        this.storageManager.update(userTask);

        CommonResponse.getMessage(user.getId()).getUpdate().actTips = ActivityTipService.getTips(user.getId());

        return allRwds;
    }

    private UserAcClLineData lockedLine(JdbcTemplate db, long uid, long period) {
        List<UserAcClLineData> lines = db.query(
                "SELECT * FROM user_accl_line_data WHERE user_id=? AND act_id=? FOR UPDATE",
                new Object[]{uid, period}, (RowMapper) (rs, index) -> {
                    UserAcClLineData line = new UserAcClLineData();
                    line.processRow(rs);
                    return line;
                });
        return lines.size() == 1 ? lines.get(0) : null;
    }

    public List<Reward> takeStarReward(int starNum, UserInfo user, AcClActivityConf actConf) {
        long uid = user.getId();
        long period = actConf.getBase().getId();
        UserAcClTaskAct task = lockTask(uid, actConf);
        JdbcTemplate db = OpeningEventLedger.transaction(uid);
        UserAcClLineData line = lockedLine(db, uid, period);
        AcClProcessConf progress = actConf.getProcessMap().get(starNum);
        Assertion.isTrue(progress != null && starNum > 0 && line != null && active(task, actConf),
                RPCErrorType.ErrorDataError, "Invalid or expired star tier");
        Assertion.isTrue(!line.hasRewardLvl(starNum) && calStar(line, actConf) >= starNum,
                RPCErrorType.ErrorDataError, "Star reward unavailable");
        OpeningEventLedger.reserve(uid, period, "star", starNum);
        line.getLvlRwds().add(starNum);
        db.update("UPDATE user_accl_line_data SET lvl_rwds=? WHERE id=?",
                new Object[]{GameUtility.convertListToString(line.getLvlRwds()), line.getId()});
        Assertion.isTrue(RewardService.getInstance().giveRewards(user, progress.getRwds()),
                RPCErrorType.ErrorDataError, "Star reward failed");
        CommonResponse.getMessage(uid).getUpdate().actTips = ActivityTipService.getTips(uid);
        return progress.getRwds();
    }

    public void addConnectLineTaskComLog(long userId, AcClActivityConf actConf, int taskId) {
        try {
            AcClTaskConf taskConf = actConf.getTaskMap().get(taskId);
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(taskId), String.valueOf(taskConf.getType()));
            log.setLogName("act_collection_connect_line_com_task");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("connect_line_com_task log error!");
        }
    }

    public void addConnectLineLineComLog(long userId, int lineId) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(lineId));
            log.setLogName("act_collection_connect_line_com_line");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("connect_line_com_line log error!");
        }
    }

    /****************************************************************************************以下部分为测试方法**************************************************/
    public void testClearUserDataByUid(long userId) {
        UserAcClTaskAct userTask = this.getUserConnectLineActByUid(userId);
        this.storageManager.delete(userTask);

        UserAcClLineData userLine = this.getUserConnectLineLineByUid(userId);
        this.storageManager.delete(userLine);
    }

}
