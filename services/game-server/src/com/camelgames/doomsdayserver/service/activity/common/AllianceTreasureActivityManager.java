package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.PaymentOrder;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureActivity;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureEventStatus;
import com.camelgames.doomsdayserver.bean.activity.alliance.AllianceTreasureUserMojoLog;
import com.camelgames.doomsdayserver.bean.activity.common.AllianceTreasureActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserAllianceTreasureActivity;
import com.camelgames.doomsdayserver.configs.AllianceTreasureMilestoneRewardConf;
import com.camelgames.doomsdayserver.configs.AllianceTreasurePersonalRewardConf;
import com.camelgames.doomsdayserver.configs.AllianceTreasureQuestRewardConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAllianceTreasureMilestoneRewardMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityAllianceTreasurePersonalRewardMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.AllianceTreasureActivityRecordEvent;
import com.camelgames.doomsdayserver.schedule.CheckAllianceTreasureActivityEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceTreasureActivityRewardEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceTreasureDailyRewardEvent;
import com.camelgames.doomsdayserver.schedule.FinishAllianceTreasurePreviewEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.AllianceTreasureActivityService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.view.ViewPaymentResult;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;

public class AllianceTreasureActivityManager extends CommonActivityManager implements ActivityItemInterface {

    public static AllianceTreasureActivityManager instance;
    
    protected CopyOnWriteArrayList<AllianceTreasureActivityConf> confList = new CopyOnWriteArrayList<AllianceTreasureActivityConf>();
    
    public AllianceTreasureActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.AllianceTreasure;
    }
    
    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        // LoggerService.error("AllianceTreasureActivityManager createConf activityId="+newConf.getId());
        return new AllianceTreasureActivityConf();
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        LoggerService.debug("AllianceTreasureActivityManager onAddOrUpdateConf activityId="+conf.getBase().getId());
        long beginTime = conf.getBase().getBeginTime() * Time.Second;
        long preview = conf.getBase().getPreviewTime() * Time.Second; // activity表的preview_time是时间差，不是时间戳
        long previewTime = beginTime - preview;
        long delay = Math.max(0, previewTime - Time.nowLong());
        ScheduleEventManager.instance.submit(new CheckAllianceTreasureActivityEvent(conf.getBase().getId(), delay));
    }
    
    @Override
    public void checkStatus() {
        super.checkStatus();
    }
    
    public AllianceTreasureActivityConf getCurrentActivityConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isViewValid()) {
                // LoggerService.error("AllianceTreasureActivityConf getCurrentActivityConf, valid activityId:"+ conf.getBase().getId());
                return (AllianceTreasureActivityConf) conf;
            }
            // LoggerService.error("AllianceTreasureActivityConf getCurrentActivityConf, invalid activityId:"+ conf.getBase().getId());
        }
        return null;
    }
    
    private AllianceTreasureEventStatus getEventStatusEntry(long activityId) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        if (conf == null) {
            return null;
        }   

        int beginTime = conf.getBase().getBeginTime();
        int endTime = conf.getBase().getEndTime();
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        AllianceTreasureEventStatus statusEntry = service.findOrCreateAllianceTreasureEventStatus(activityId, beginTime, endTime);
        return statusEntry;
    }
    
   public boolean isPreviewMailSent(long activityId) {
        AllianceTreasureEventStatus statusEntry = getEventStatusEntry(activityId);
        if (statusEntry == null) return true; // 视为已发送过
        return statusEntry.getPreviewMailStatus();
    }
    
    public void setPreviewMailSent(long activityId) {
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        AllianceTreasureEventStatus statusEntry = service.findAllianceTreasureEventStatus(activityId);
        if (statusEntry == null) return;
        statusEntry.setPreviewMailStatus(true);
        service.getStorageManager().update(statusEntry);
    }
    
    public boolean isDailyRewardSent(long activityId, int day) {
        AllianceTreasureEventStatus statusEntry = getEventStatusEntry(activityId);
        if (statusEntry == null) return true; // 视为已发送过
        if (day == 1)
            return statusEntry.getDayOneRewardStatus();
        if (day == 2)
            return statusEntry.getDayTwoRewardStatus();
        return true;
    }
    
    public void setDailyRewardSent(long activityId, int day) {
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        AllianceTreasureEventStatus statusEntry = service.findAllianceTreasureEventStatus(activityId);
        if (statusEntry == null) return;
        if (day == 1) {
            statusEntry.setDayOneRewardStatus(true);
            service.getStorageManager().update(statusEntry);
        }
        if (day == 2) {
            statusEntry.setDayTwoRewardStatus(true);
            service.getStorageManager().update(statusEntry);
        }
    }
    
    public boolean isFinalRewardSent(long activityId) {
        AllianceTreasureEventStatus statusEntry = getEventStatusEntry(activityId);
        if (statusEntry == null) return true; // 视为已发送过
        return statusEntry.getFinalRewardStatus();
    }
    
    public void setFinalRewardSent(long activityId) {
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        AllianceTreasureEventStatus statusEntry = service.findAllianceTreasureEventStatus(activityId);
        if (statusEntry == null) return;
        statusEntry.setFinalRewardStatus(true);
        service.getStorageManager().update(statusEntry);
    }
    
    public int getPaidPlayerRewardLevel(long activityId) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        if (conf == null) return -1;
        List<AllianceTreasureMilestoneRewardConf> milestoneRewardConfs = conf.getAllMilstoneRewards();
        int level = 1;
        for (AllianceTreasureMilestoneRewardConf c : milestoneRewardConfs) {
            int milestoneType = c.getMilestoneType();
            if (milestoneType != 0) {
                // LoggerService.debug("getPaidPlayerRewardLevel level:"+level);
                return level;
            }
            level++;
        }
        return 0;
    }
    
    @Override
    public boolean isExpiredTime(int itemGid) {
        if (itemGid != GlobalType.itemAllianceTreasureMap.getId()) {
            return false;
        }
        return getCurrentActivityConf() == null;
    }
    
    @Override
    public ViewItemExtra getActivityItemType(int itemGid) {
        if (itemGid != GlobalType.itemAllianceTreasureMap.getId()) {
            return ViewItemExtra.of(ItemViewType.unknownItem);
        }
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        if (currentConf == null) {
            return ViewItemExtra.of(ItemViewType.AllianceTreasure);
        }
        return ViewItemExtra.of(ItemViewType.AllianceTreasure, currentConf.getBase().getId(), currentConf.getBase().getEndTime());
    }

    public AllianceTreasureActivityConf getActivityConf(long activityId) {
        return (AllianceTreasureActivityConf) activityConfMap.get(activityId);
    }
    
    public boolean hasValidAct() {
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        return currentConf != null && currentConf.getBase().isViewValid();
    }
    
    public boolean isActivityValid() { // 包含了预告的时间
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        return currentConf != null && currentConf.getBase().isViewValid() && !currentConf.getBase().isFinished();
    }
    
    public boolean isDuringActivity() { // 仅包含活动正式开始后的时间
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        return currentConf != null && currentConf.getBase().isValid();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        if (hasValidAct()) {
            ActivityExhibitionItem item = currentConf.getBase().toExhibitonItem(language);
            if (item != null) {
                retList.add(item);
            }
        }
        return retList;
    }
    
    public int getActivityLeftTime() {
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        int beginTime = currentConf.getBase().getBeginTime();
        int endTime = currentConf.getBase().getEndTime();
        int nowInt = Time.nowInt();
        // 未开始时leftTime<0, 展示预告界面
        return nowInt < beginTime ? nowInt - beginTime : Math.max(0, endTime - nowInt);
    }
    
    public int getActivityDay() { // 活动一共两天，1：第一天 2：第二天
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        if (currentConf == null) return 0; // 活动已过期
        long nowLong = Time.nowLong();
        long startTime = currentConf.getBase().getBeginTime() * Time.Second;
        long dayOneEnd = Time.startOfDay(startTime) + Time.Day;
        return nowLong < dayOneEnd ? 1 : 2;
    }
    
    public int getDailyQuestLeftTime() {
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        int day = getActivityDay();
        if (day == 0) return 0;
        int nowInt = Time.nowInt();
        long startTime = currentConf.getBase().getBeginTime() * Time.Second;
        int startSecond = (int) (Time.startOfDay(startTime) / 1000); // 毫秒到秒
        return startSecond + Time.DailyTime * day - nowInt;
    }
    
    public boolean isSameQuestDay(int day) {
        return day == getActivityDay();
    }
    
    public boolean isContributePlayer(long userId, long activityId) {
        UserAllianceTreasureActivity entry = ActivityService.instance.getUserActivityByActivityId(UserAllianceTreasureActivity.class, userId, activityId);
        return entry == null ? false : entry.getQuestScore() > 0 || entry.getMojoTotal() > 0;
    }
    
    public boolean isPaidMojoPlayer(long userId, long activityId) {
        UserAllianceTreasureActivity entry = ActivityService.instance.getUserActivityByActivityId(UserAllianceTreasureActivity.class, userId, activityId);
        return entry == null ? false : entry.getPersonalRewardLevel() >= 1; // 藏宝图在个人奖励的第一级，满足第一级奖励的即为付费玩家
    }
    
    public int mojoToScoreExchange(int mojo) {
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        int proportion = currentConf.getGoldScoreExchangeRate();
        return mojo / proportion;
    }
    
    public String getDailyQuestDesc(GameLanguage language, int day) {
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        String textId = "desc_quest_type_"+String.valueOf(day);
        return currentConf.getBase().getl10nText(textId, language);
    }
    
    public String getMailTitle(GameLanguage language, long activityId, int mailType) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        String text = "";
        if (conf == null) return text;
        if (mailType == MailType.AllianceTreasurePreview.id()) {
            String textId = "mail_preview_title";
            text = conf.getBase().getl10nText(textId, language);
        }
        if (mailType == MailType.AllianceTreasureQuestReward.id()) {
            String textId = "1";
            text = conf.getBase().getl10nText(textId, language);
        }
        if (mailType == MailType.AllianceTreasurePersonalReward.id()) {
            String textId = "1";
            text = conf.getBase().getl10nText(textId, language);
        }
        if (mailType == MailType.AllianceTreasureAllianceReward.id()) {
            String textId = "1";
            text = conf.getBase().getl10nText(textId, language);
        }
        if (mailType == MailType.AllianceTreasureTopReward.id()) {
            String textId = "mail_top_reward_title";
            text = conf.getBase().getl10nText(textId, language);
        }
        return text;
    }
    
    public String getMailContent(GameLanguage language, long activityId, int mailType) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        String text = "";
        if (conf == null) return text;
        if (mailType == MailType.AllianceTreasurePreview.id()) {
            String textId = "mail_preview_content";
            text = conf.getBase().getl10nText(textId, language);
        }
        if (mailType == MailType.AllianceTreasureQuestReward.id()) {
            String textId = "mail_unclaimed_quest_content";
            text = conf.getBase().getl10nText(textId, language);
        }
        if (mailType == MailType.AllianceTreasurePersonalReward.id()) {
            String textId = "mail_personal_reward";
            text = conf.getBase().getl10nText(textId, language);
        }
        if (mailType == MailType.AllianceTreasureAllianceReward.id()) {
            String textId = "mail_unclaimed_milestone_content";
            text = conf.getBase().getl10nText(textId, language);
        }
        if (mailType == MailType.AllianceTreasureTopReward.id()) {
            String textId = "mail_top_reward_content";
            text = conf.getBase().getl10nText(textId, language);
        }
        return text;
    }
    
    public List<ActivityAllianceTreasurePersonalRewardMessage> putPersonalRewardConfToList(AllianceTreasureActivityConf conf, UserAllianceTreasureActivity entry, long userId) {
        List<AllianceTreasurePersonalRewardConf> confs = conf.getAllPersonalRewards();
        UserAllianceTreasureActivity activity = AllianceTreasureActivityService.instance.findOrCreateUserAllianceTreasureActivity(userId, conf.id());
        Set<Integer> newTipsSet = conf.getNewTipsSet();
        Set<Integer> finishNewTips = activity.getFinishNewTips();
        List<ActivityAllianceTreasurePersonalRewardMessage> rewards = new ArrayList<ActivityAllianceTreasurePersonalRewardMessage>();
        int level = 1;
        for (AllianceTreasurePersonalRewardConf rewardConf : confs) {
            ActivityAllianceTreasurePersonalRewardMessage rewardMessage = new ActivityAllianceTreasurePersonalRewardMessage();
            rewardMessage.mojo = rewardConf.getMojo();
            rewardMessage.rewards = rewardConf.getPersonalRewards();
            rewardMessage.status = entry.getAimPersonalRewardStatus(level);
            if (conf.isShowNewTip() && newTipsSet.contains((int)rewardConf.getMojo())) {
                rewardMessage.isNew = !finishNewTips.contains((int)rewardConf.getMojo());
            } else {
                rewardMessage.isNew = false;
            }
            rewards.add(rewardMessage);
            level++;
        }
        return rewards;
    }
    
    public List<ActivityAllianceTreasureMilestoneRewardMessage> putMilestoneRewardConfToList(List<AllianceTreasureMilestoneRewardConf> confs, UserAllianceTreasureActivity entry) {
        List<ActivityAllianceTreasureMilestoneRewardMessage> rewards = new ArrayList<ActivityAllianceTreasureMilestoneRewardMessage>();
        int level = 1;
        for (AllianceTreasureMilestoneRewardConf conf : confs) {
            ActivityAllianceTreasureMilestoneRewardMessage rewardMessage = new ActivityAllianceTreasureMilestoneRewardMessage();
            rewardMessage.mojo = conf.getMilestoneScore();
            rewardMessage.rewards = conf.getMilestoneRewards();
            rewardMessage.type = entry.getMilestoneRewardType(level);
            rewardMessage.status = entry.getAimMilestoneRewardStatus(level);
            rewards.add(rewardMessage);
            level++;
        }
        return rewards;
    }
    
    public List<Integer> putRewardStatusToList(String status) {
        List<Integer> result = new ArrayList<Integer>();
        for (int i = 0; i < status.length(); i++) {
            result.add(status.charAt(i) - '0');
        }
        return result;
    }
    
    //在活动期间，有联盟的玩家，登录即绑定本盟
    public void processLogin(UserInfo user) {
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        if (!isDuringActivity()) return;
        
        if (user.hasAlliance()) {
            AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
            UserAllianceTreasureActivity userEntry = service.findOrCreateUserAllianceTreasureActivity(user.getId(), currentConf.getBase().getId());
            addAllianceEntry(currentConf.getBase().getId(), userEntry.getBoundAllianceId());
        }
    }
    
    public void paySuccess(PaymentOrder order, ViewPaymentResult paymentResult) {
        try {
            AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
            if (!isDuringActivity()) return;
            
            long userId = paymentResult.userId;
            long activityId = currentConf.getBase().getId();
            UserAllianceTreasureActivity entry = AllianceTreasureActivityService.instance.findOrCreateUserAllianceTreasureActivity(userId, activityId);
            recordPayMojoLog(order, paymentResult, entry);
            if (paymentResult.mojo == 0) return; // 0黄金月卡或礼包的玩家不进行付费玩家加成，不走后面逻辑
            updateAllMojoRewardInfo(entry, paymentResult.mojo, paymentResult.currencyAmount); //积分累加至个人奖励以及联盟奖励，并更新表中的相应数据
        } catch (Exception e) {
            LoggerService.error("AllianceTreasureActivityManager error:"+e.toString());
        }
    }
    
    public void updateBoundStatusWhenQuitAlliance(long userId) {
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        if (!isDuringActivity()) return;
        UserAllianceTreasureActivity userEntry = ActivityService.instance.getUserActivityByActivityId(UserAllianceTreasureActivity.class, userId, currentConf.getBase().getId());
        if (userEntry != null && userEntry.getBoundAllianceId() != 0) { // 已参与了联盟寻宝并绑定联盟，在活动期间退盟
            userEntry.setBoundStatus(3); // 0：已正常绑定联盟 1：已有联盟但人数已满 2：未加入联盟且未绑定联盟 3：已绑定联盟，但身处非绑定的其他盟中,或退盟了没有联盟
            userEntry.setFirstAppear(true); // 告诉客户端，要弹窗提示
            ActivityService.instance.update(userEntry);
        }
    }
    
    // 每日任务，打怪成功n次
    public void updateAttackMonsterQuestInfo(long userId) {
        if (!isDuringActivity()) return;
        int day = getActivityDay();
        if (day != 1) return; // 第1天：打怪  第2天：联盟捐献
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        UserAllianceTreasureActivity userEntry = ActivityService.instance.getUserActivityByActivityId(UserAllianceTreasureActivity.class, userId, currentConf.getBase().getId());
        if (userEntry == null || userEntry.getBoundAllianceId() == 0) return; // 未绑定联盟不能进行每日任务
        updateQuestRewardInfo(userEntry, currentConf, day, 1);
    }
    
    // 每日任务，联盟捐献n次
    public void updateDonateQuestInfo(long userId, int count) {
        if (!isDuringActivity()) return;
        int day = getActivityDay();
        if (day != 2) return; // 第1天：打怪  第2天：联盟捐献
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        UserAllianceTreasureActivity userEntry = ActivityService.instance.getUserActivityByActivityId(UserAllianceTreasureActivity.class, userId, currentConf.getBase().getId());
        if (userEntry == null || userEntry.getBoundAllianceId() == 0) return; // 未绑定联盟不能进行每日任务
        updateQuestRewardInfo(userEntry, currentConf, day, count);
    }
    
    public void updateQuestRewardInfo(UserAllianceTreasureActivity userEntry, AllianceTreasureActivityConf currentConf, int day, int count) {
        List<AllianceTreasureQuestRewardConf> questRewards = currentConf.getAllQuestRewards();
        int nowInt = Time.nowInt();
        int point = questRewards.get(day-1).getQuestPoint();
        
        if (userEntry.getQuestProcess(day) == point) return; // 已达成过了目标次数
        int process = Math.min(point, userEntry.getQuestProcess(day) + count);
        userEntry.setQuestProcess(day, process);
        userEntry.setLatestQuestTime(nowInt);
        if (userEntry.getQuestProcess(day) == point) {
            // 只有领取任务奖励的时候才给联盟贡献积分，完成任务但还未领奖时，联盟积分不增加
            // addQuestScore(entry.getUserId(), entry.getActivityId(), day);
            if (day == 1) {
                addAllianceQuestOne(userEntry.getActivityId(), userEntry.getBoundAllianceId());
            }
            if (day == 2) {
                addAllianceQuestTwo(userEntry.getActivityId(), userEntry.getBoundAllianceId());
            }
            userEntry.setQuestRewardStatus(day, 1); // 0：未完成不可领 1:可以领取 2：已领取
            CommonResponse.getUpdate(userEntry.getUserId()).actTips = ActivityTipService.getTips(userEntry.getUserId());
        }
        ActivityService.instance.update(userEntry);
    }
    
    public void boundUserToAlliance(long userId, long allianceId) { // 在活动期间加入联盟的玩家，可能是退先前盟再加盟的玩家
        AllianceTreasureActivityConf currentConf = getCurrentActivityConf();
        if (!isDuringActivity()) return;
        LoggerService.debug("boundUserToAlliance "+userId+" to alliance "+allianceId);
        
        long activityId = currentConf.getBase().getId();
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        UserAllianceTreasureActivity userEntry = service.findUserAllianceTreasureActivity(userId, activityId); // 可能点击过主界面，已经有了userEntry，但未绑定联盟
        long oldBoundAllianceId = userEntry== null ? 0 : userEntry.getBoundAllianceId();
        if (userEntry == null) userEntry = service.createUserAllianceTreasureActivity(userId, activityId, allianceId);
        WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
        Assertion.notNull(alliance, RPCErrorType.ErrorDataError, "no such alliance, allianceId="+allianceId);
        int boundMembers = alliance.getMemberCount();
        int maxMembers = AllianceService.instance.getAllianceMemberMaxCount(allianceId);
        if (boundMembers == maxMembers) {
            // 检查活动的user表，存在相同userId则是退盟再加盟的
            boolean oldMember = false;
            Set<Long> users = AllianceTreasureActivityService.instance.getAllUsersBoundedToAlliance(allianceId, currentConf.getBase().getId());
            for (long id :users) {
                if (id == userId) {
                    oldMember = true;
                    break;
                }
            }
            if (oldMember) { // 正常绑定，回到了联盟
                userEntry.setBoundStatus(0);
                userEntry.setBoundAllianceId(allianceId);
            }
            else {
                if (oldBoundAllianceId == 0) {
                    userEntry.setBoundStatus(1); // 1：已加入现联盟，但该盟绑定人数已满，得绑定其他的盟
                    userEntry.setBoundAllianceId(0); // user表中绑定的联盟id=0，表示未绑定联盟
                    userEntry.setFirstAppear(true); // 告诉客户端，要弹窗提示
                }
            }
        }
        else {
            if (oldBoundAllianceId == 0) {
                userEntry.setBoundStatus(0); // 原来没有绑定联盟，则正常绑定联盟
                userEntry.setBoundAllianceId(allianceId);
                userEntry.setAllianceRewardLevel(service.getAllianceTreasureLevel(allianceId, activityId));
                userEntry.setAllianceRewardStatus(service.initAllianceTreasureStatus(allianceId, activityId)); // 初始化联盟奖励的可领取状态
                userEntry.setFirstAppear(true); // 第一次加盟，弹窗告知绑定的联盟
                addAllianceBoundTotalMember(activityId, allianceId);
            }
            else {
                if (oldBoundAllianceId == allianceId) {
                    userEntry.setBoundStatus(0); // 玩家回到了原来绑定的联盟
                    userEntry.setBoundAllianceId(allianceId);
                }
                else {
                    userEntry.setBoundStatus(3); // 3:已有绑定的联盟，但现在加入非绑定的当前盟中
                    userEntry.setFirstAppear(true); // 告诉客户端，要弹窗提示
                }
            }
            if (oldBoundAllianceId == 0 && userEntry.getPersonalRewardLevel() >= 1) { // 之前没绑定联盟且之前付费过，则新绑定的第一个联盟承认其为付费玩家，联盟付费玩家数+1
                userEntry.setBoundAllianceId(allianceId);
                addAllianceBoundMojoMember(activityId, allianceId);
            }
        }
        ActivityService.instance.update(userEntry);
    }
    
    public void addPreviewMailEvent(long activityId, long delay) {
        // 第一次进入递归的set rewardTime参数在event运行时得到
        Set<Long> userIdSet = null;
        long rewardime = 0;
        boolean firstRecursion = true;
        ScheduleEventManager.instance.submit(new FinishAllianceTreasurePreviewEvent(activityId, delay, userIdSet, rewardime, firstRecursion));
    }
    
    public void addDailyRewardEvent(long activityId, long delay, int day) {
        // 第一次进入递归的set rewardTime参数在event运行时得到
        Set<Long> userIdSet = null;
        long rewardTime = 0;
        boolean firstRecursion = true;
        LoggerService.debug("addDailyRewardEvent activityId="+activityId+", delay="+delay+", day="+day);
        ScheduleEventManager.instance.submit(new FinishAllianceTreasureDailyRewardEvent(activityId, delay, day, userIdSet, rewardTime, firstRecursion));
    }
    
    public void addFinishRewardEvent(long activityId, long delay) {
        // 第一次进入递归的map rewardTime参数在event运行时得到
        Map<Long, List<Integer>> personalReward = null;
        Map<Long, List<Integer>> milestoneReward = null;
        long rewardTime = 0;
        boolean firstRecursion = true;
        LoggerService.debug("addFinishRewardEvent activityId="+activityId);
        ScheduleEventManager.instance.submit(new FinishAllianceTreasureActivityRewardEvent(activityId, delay, personalReward, milestoneReward, rewardTime, firstRecursion));  
    }
    
    public double getAllianceScoreBonus(AllianceTreasureActivityConf conf, int members) {
        return conf.getScorePrecentageBonus() * members / 1000.0; // 配置表中，每个付费成员的加成量是千分制的  
    }
    
    public void addQuestScore(long userId, long activityId, int day) { // 不能getCurrentActivityConf，可能是过去的任务奖励
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        if (conf == null) return;
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        UserAllianceTreasureActivity userEntry = service.findUserAllianceTreasureActivity(userId, activityId);
        if (userEntry == null) return;
        AllianceTreasureActivity allianceEntry = service.findAllianceTreasureActivity(userEntry.getBoundAllianceId(), activityId);
        if (allianceEntry == null) return;
        int addScore = conf.getAllQuestRewards().get(day-1).getScoreReward();
        userEntry.setQuestScore(userEntry.getQuestScore() + addScore);
        ActivityService.instance.update(userEntry);
        updateAllianceScoreInfo(userEntry,addScore, 0, (float)0.0); // 加上联盟积分，更新联盟表的数据
    }
    
    // 购买黄金后，增加积分，更新相关的数据，1黄金兑换1积分
    public void updateAllMojoRewardInfo(UserAllianceTreasureActivity userEntry, int addMojo, float addAmount) {
        AllianceTreasureActivityConf conf = getActivityConf(userEntry.getActivityId());
        if (conf == null) return;
        List<AllianceTreasurePersonalRewardConf> personalRewards = conf.getAllPersonalRewards();
        AllianceTreasureActivity allianceEntry = AllianceTreasureActivityService.instance.findAllianceTreasureActivity(userEntry.getBoundAllianceId(), userEntry.getActivityId());
        // 更新个人奖励
        long oldScore = userEntry.getMojoTotal();
        long newScore = oldScore + mojoToScoreExchange(addMojo); // 目前是1黄金兑换1积分
        userEntry.setMojoTotal(newScore);
        userEntry.setAmount(userEntry.getAmount() + addAmount);
        for (int i = personalRewards.size()-1; i >= 0; i--) {
            boolean changed = false;
            AllianceTreasurePersonalRewardConf personal = personalRewards.get(i);
            int level = personal.getLevel();
            long score = personal.getMojo();
            if (newScore >= score && userEntry.getAimPersonalRewardStatus(level) == 0) { // 0：未完成不可领 1:可以领取 2：已领取
                changed = true;
                userEntry.setAimPersonalRewardStatusOne(level);
                userEntry.setPersonalRewardLevel(level);
                CommonResponse.getUpdate(userEntry.getUserId()).actTips = ActivityTipService.getTips(userEntry.getUserId());
            }
            if (changed) break;
        }
        // 更新联盟奖励
        if (userEntry.getBoundAllianceId() == 0 || allianceEntry == null) {
            ActivityService.instance.update(userEntry);
            return; // 尚未绑定联盟，只算个人奖励的积分
        }
        if (userEntry.getMojoAlliance() == 0 && oldScore == 0) { // 之前未付费且未贡献过联盟黄金，则为新加入的贡献成员，付费成员数加一，积分的加成量增加
            addAllianceBoundMojoMember(userEntry.getActivityId(), userEntry.getBoundAllianceId());
        }
        userEntry.setMojoAlliance(userEntry.getMojoAlliance() + addMojo); // 对联盟贡献的黄金增加
        ActivityService.instance.update(userEntry);
        updateAllianceScoreInfo(userEntry, 0, addMojo, addAmount); // 更新联盟表的数据
    }
    
    // 更新联盟表的数据，若达到了里程碑某一等级，则更新user表中绑定该联盟的玩家的数据
    public void updateAllianceScoreInfo(UserAllianceTreasureActivity userEntry, int addScore, int addMojo, float addAmount) {   
        AllianceTreasureActivityConf conf = getActivityConf(userEntry.getActivityId());
        if (conf == null) return;
        addAllianceScore(userEntry.getActivityId(), userEntry.getBoundAllianceId(), addScore, addMojo, addAmount);
    }
    
    public void recordPayMojoLog(PaymentOrder order, ViewPaymentResult result, UserAllianceTreasureActivity userEntry) {
        AllianceTreasureUserMojoLog logEntry = new AllianceTreasureUserMojoLog();
        logEntry.setUserId(userEntry.getUserId());
        logEntry.setActivityId(userEntry.getActivityId());
        logEntry.setAllianceId(userEntry.getBoundAllianceId());
        logEntry.setMojo(result.mojo);
        logEntry.setPaymentId(order.getId());
        logEntry.setPaymentTime(result.createTime);
        logEntry.setOrderId(order.getOrderId());
        AllianceTreasureActivityService.instance.getStorageManager().create(logEntry);
    }
    
    public Set<Long> getQualifiedUsers(long activityId) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        AllianceTreasureActivityService service = AllianceTreasureActivityService.instance;
        if (conf == null) return null;
        int minCityLevel = conf.getPreviewCityLevel();
        int actDays = conf.getPreviewActiveDays();
        int previewTime = conf.getBase().getBeginTime() - conf.getBase().getPreviewTime(); // activity表的preview_time是时间差，不是时间戳
        int minTimestamp = previewTime - Time.DailyTime*actDays;
        Set<Long> userIds = service.getQualifiedUsers(minCityLevel, minTimestamp);
        return userIds;
    }
    
    public void sendPreviewMail(long userId, long activityId, long rewardTime) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        if (conf == null) return;
        List<Reward> rewards = conf.getPreviewRewards();
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        String title = getMailTitle(userInfo.getLanguage(), activityId, MailType.AllianceTreasurePreview.id());
        String content = getMailContent(userInfo.getLanguage(), activityId, MailType.AllianceTreasurePreview.id());
        
        Mails.sendAllianceTreasureActivityPreviewMail(userId, activityId, rewards, rewardTime,
                title, content);
        LoggerService.debug("AllianceTreasuerActivity sendPreviewMail send "+userId+" activityId="+activityId+" preview mail.");
    }
    
    public void sendUnreceivedDailyRewardMail(long userId, long activityId, int day, long rewardTime) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        if (conf == null) return;
        List<Reward> rewards = conf.getAllQuestRewards().get(day-1).getQuestRewards();
        addQuestScore(userId, activityId, day); // 将每日任务的积分也加上去
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        String title = getMailTitle(userInfo.getLanguage(), activityId, MailType.AllianceTreasureQuestReward.id());
        String content = getMailContent(userInfo.getLanguage(), activityId, MailType.AllianceTreasureQuestReward.id());
        
        Mails.sendAllianceTreasureActivityQuestReward(userId, activityId, rewards, rewardTime,
                title, content);
        LoggerService.debug("AllianceTreasureActivity sendUnreceivedDailyRewardMail send "+ userId+" day "+day+" questReward");
    }
    
    public void sendUnreceivedPersonalRewardMail(long userId, long activityId, int rewardLevel, long rewardTime) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        if (conf == null) return;
        long rewardLevelGold = conf.getAllPersonalRewards().get(rewardLevel-1).getMojo();
        List<Reward> rewards = conf.getAllPersonalRewards().get(rewardLevel-1).getPersonalRewards();
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        String title = getMailTitle(userInfo.getLanguage(), activityId, MailType.AllianceTreasurePersonalReward.id());
        String content = getMailContent(userInfo.getLanguage(), activityId, MailType.AllianceTreasurePersonalReward.id());
        
        Mails.sendAllianceTreasureActivityPersonalReward(userId, activityId, rewardLevelGold, rewards, rewardTime,
                title, content);
        LoggerService.debug("AllianceTreasureActivity sendUnreceivedPersonalRewardMail send "+ userId+" level "+rewardLevel+" personalReward");
    }
    
    public void sendUnreceivedMilestoneRewardMail(long userId, long activityId, int rewardLevel, long rewardTime) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        if (conf == null) return;
        List<Reward> rewards = conf.getAllMilstoneRewards().get(rewardLevel-1).getMilestoneRewards();
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        String title = getMailTitle(userInfo.getLanguage(), activityId, MailType.AllianceTreasureAllianceReward.id());
        String content = getMailContent(userInfo.getLanguage(), activityId, MailType.AllianceTreasureAllianceReward.id());
        
        Mails.sendAllianceTreasureActivityAllianceReward(userId, activityId, rewardLevel, rewards, rewardTime,
                title, content);
        LoggerService.debug("AllianceTreasureActivity sendUnreceivedMilestoneRewardMail send "+ userId+" level "+rewardLevel+" milestoneReward");
    }
    
    public void sendTopRewardMailToAll(Map<Long, GameLanguage> userMap, long activityId, String allianceName, String allianceShortName) {
        AllianceTreasureActivityConf conf = getActivityConf(activityId);
        if (conf == null) return;
        for (Map.Entry<Long, GameLanguage> entry : userMap.entrySet()) {
            long userId = entry.getKey();
            GameLanguage language = entry.getValue();
            String title = getMailTitle(language, activityId, MailType.AllianceTreasureTopReward.id());
            String content = getMailContent(language, activityId, MailType.AllianceTreasureTopReward.id());
            
            long rewardTime = Time.nowLong();
            Mails.sendAllianceTreasureActivityTopReward(userId, activityId, rewardTime,
                    conf.getHallBoostGid(),
                    conf.getFlagBoostGid(),
                    title, content, allianceName, allianceShortName);
        }
    }
    
    public void updateRewardReceiveStatus(long userId, long activityId, int rewardType, int rewardLevel, int rewardStatus, int day) {
        UserAllianceTreasureActivity entry = AllianceTreasureActivityService.instance.findOrCreateUserAllianceTreasureActivity(userId, activityId);
        entry.setRewardStatus(rewardType, rewardLevel, rewardStatus, day);
        ActivityService.instance.update(entry);
    }
    
    public List<Long> getActTips(long userId) {
        List<Long> result = Lists.newArrayList();
        AllianceTreasureActivityConf conf = getCurrentActivityConf();
        if (conf == null) return result;
        UserAllianceTreasureActivity userEntry = AllianceTreasureActivityService.instance.findUserAllianceTreasureActivity(userId, conf.getBase().getId());
        if (userEntry == null) return result;
        int day = getActivityDay();
        if (userEntry.getQuestRewardStatus(day) == 1 ||
                hasUnreceivedReward(userEntry.getPersonalRewardStatus()) ||
                hasUnreceivedReward(userEntry.getAllianceRewardStatus()) ) {
            result.add(conf.getBase().getId());
            result.add(1L);
        }
        return result;
    }
    
    public void addAllianceEntry(long activityId, long allianceId) {
        AllianceTreasureActivityRecordEvent.addAllianceEntry(activityId, allianceId);
    }
    
    public void addAllianceBoundTotalMember(long activityId, long allianceId) {
        AllianceTreasureActivityRecordEvent.addBoundTotalMember(activityId, allianceId, 1);
    }
    
    public void addAllianceBoundMojoMember(long activityId, long allianceId) {
        AllianceTreasureActivityRecordEvent.addBoundMojoMember(activityId, allianceId, 1);
    }
    
    public void addAllianceQuestOne(long activityId, long allianceId) {
        AllianceTreasureActivityRecordEvent.addQuestOne(activityId, allianceId, 1);
    }
    
    public void addAllianceQuestTwo(long activityId, long allianceId) {
        AllianceTreasureActivityRecordEvent.addQuestTwo(activityId, allianceId, 1);
    }
    
    public void addAllianceScore(long activityId, long allianceId, long addScore, int addMojo, float addAmount) {
        long realAddScore = addMojo != 0 ? mojoToScoreExchange(addMojo) : addScore;
        AllianceTreasureActivityRecordEvent.addScore(activityId, allianceId, realAddScore, addAmount);
    }
    
    // 重置玩家和其绑定联盟（存在的话）的全部寻宝进度
    public String testUserAndAllianceReset(long userId) {
        AllianceTreasureActivityConf conf = getCurrentActivityConf();
        if (conf == null) return "conf == null, activity closed.";
        long activityId = conf.getBase().getId();
        UserAllianceTreasureActivity userEntry = AllianceTreasureActivityService.instance.findUserAllianceTreasureActivity(userId, activityId);
        if (userEntry == null) return "没有找到对应玩家，该玩家未参加联盟寻宝活动";
        
        long allianceId = userEntry.getBoundAllianceId();
        AllianceTreasureActivityService.instance.resetAll(userId, allianceId, activityId);
        return "succeed.";
    }
    
    public String testUserAddMojo(long userId, int addMojo) {
        AllianceTreasureActivityConf conf = getCurrentActivityConf();
        if (conf == null) return "目前没有在进行的联盟寻宝活动，conf == null";
        long activityId = conf.getBase().getId();
        
        PaymentOrder order = new PaymentOrder();
        ViewPaymentResult paymentResult = new ViewPaymentResult();
        order.setOrderId(String.valueOf(userId)+"_test_from_debug");
        paymentResult.mojo = addMojo;
        paymentResult.currencyAmount = (float)0.0;
        paymentResult.createTime = Time.nowLong();
        if (paymentResult.mojo == 0) return "添加的积分为0";
        UserAllianceTreasureActivity entry = AllianceTreasureActivityService.instance.findOrCreateUserAllianceTreasureActivity(userId, activityId);
        recordPayMojoLog(order, paymentResult, entry);
        updateAllMojoRewardInfo(entry, paymentResult.mojo, paymentResult.currencyAmount); //积分累加至个人奖励以及联盟奖励，并更新表中的相应数据
        return "succeed";
    }
    
    private boolean hasUnreceivedReward(String rewardString) {
        int pos = 0;
        while (pos < rewardString.length()) {
            if (rewardString.charAt(pos) == '1') return true; // 0：未完成不可领 1:可以领取 2：已领取
            pos++;
        }
        return false;
    }

    public List<Long> getNewTips(long userId) {
        List<Long> ret = Lists.newArrayList();
        AllianceTreasureActivityConf conf = getCurrentActivityConf();
        if (conf != null && conf.isShowNewTip()) {
            UserAllianceTreasureActivity userAct = AllianceTreasureActivityService.instance.findOrCreateUserAllianceTreasureActivity(userId, conf.id());
            Set<Integer> subSet = GameUtility.computeSetSubtraction(conf.getNewTipsSet(), userAct.getFinishNewTips());
            if (!subSet.isEmpty()) {
                ret.add(conf.id());
                ret.add((long)subSet.size());
            }
        }
        return ret;
    }
}

