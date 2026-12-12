package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.NewLotteryRankType;
import com.camelgames.doomsdayserver.GameEnums.RewardStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.ActivityNewLotteryState;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.NewLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserNewLotteryActivity;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityBoxConf;
import com.camelgames.doomsdayserver.configs.NewLotteryActivityPoolConf;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCNewLotteryPlay;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewNewLotteryRank;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.CheckNewLotteryActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.NewLotteryActivityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.AbsIconBoxSkinProcessor;
import com.camelgames.doomsdayserver.service.items.processor.citybuff.effects.IconBoxEffect16Processor;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class NewLotteryActivityManager extends CommonActivityManager {
    public static NewLotteryActivityManager instance;
    
    
    public NewLotteryActivityManager() {
        instance = this;
    }
    
    @Override
    public ActivityType getType() {
        return ActivityType.NewLottery;
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        return GameEnums.ActivityLeftProcessValue.Unsupport.id();
    }
    
    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new NewLotteryActivityConf();
    }
    
    @Override
    public void checkStatus() {
        super.checkStatus();
    }
    
    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        NewLotteryActivityConf newConf = (NewLotteryActivityConf) conf;
        long finishDelay = conf.getBase().getEndTime() * Time.Second - Time.nowLong();
        finishDelay = Math.max(0, finishDelay + 2*Time.Minute + newConf.getGroupId()*Time.Minute);
        ScheduleEventManager.instance.submit(new CheckNewLotteryActivityEvent(conf.getBase().getId(), newConf.getGroupId(), finishDelay));
    }
    
    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }
    
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = new ArrayList<>();
        NewLotteryActivityConf conf = getCurrentConf();
        if (conf != null) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }
    
    public NewLotteryActivityConf getActivityConf(long activityId) {
        if (!activityConfMap.containsKey(activityId)) {
            return null;
        }
        return (NewLotteryActivityConf) activityConfMap.get(activityId);
    }
    
    public NewLotteryActivityConf getCurrentConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (NewLotteryActivityConf) conf;
            }
        }
        return null;
    }
    // 客户端处理完订单再调用createPaymentOrder接口时，可能活动已结束
    // 因此找处于活动期间或结束时间不超过1天的活动，把礼包的代币发给玩家
    // 新转盘代币没有时间限制，不影响下次活动使用
    public NewLotteryActivityConf getRecentConf() {
        CommonActivityConf lastConf = null;
        long lastActivityId = 0;
        for (CommonActivityConf conf : activityList) {
            if (!conf.isFinished() && conf.getBase().getId() > lastActivityId) { // isFinished方法会判断结束时间1天之内的活动
                lastConf = conf;
                lastActivityId = conf.getBase().getId();
            }
        }
        return (NewLotteryActivityConf) lastConf;
    }
    
    public int getActivityLeftTime() {
        NewLotteryActivityConf currentConf = getCurrentConf();
        int beginTime = currentConf.getBase().getBeginTime();
        int endTime = currentConf.getBase().getEndTime();
        int nowInt = Time.nowInt();
        // 未开始时leftTime<0, 展示预告界面
        return nowInt < beginTime ? nowInt - beginTime : Math.max(0, endTime - nowInt);
    }
    
    public void updateBoxStatus(UserNewLotteryActivity entry, NewLotteryActivityConf conf) {
        List<NewLotteryActivityBoxConf> boxConf = conf.getBoxConfs();
        boolean unbox = false;
        for (int i = 0; i < boxConf.size(); i++) {
            int times = boxConf.get(i).getTimes();
            if (entry.getTotalTimes() >= times && entry.getBoxStatus(i) != RewardStatus.received.id()) {
                entry.setBoxStatus(i, RewardStatus.notReceived.id());
                unbox = true;
            }
        }
        entry.setUnbox(unbox);
    }
    
    public void playLottery(UserInfo userInfo, UserNewLotteryActivity entry, int times, RPCNewLotteryPlay.Response response) {
        NewLotteryActivityConf conf = getCurrentConf();
        List<NewLotteryActivityPoolConf> result = new ArrayList<>();
        boolean freePlay = false;
        boolean bigReward = false;
        long now = Time.nowLong();
        if (times == 1) { // 抽1次时，判断是否使用免费次数
            long last = entry.getLastFreePlay();
            if (!Time.isSameDay(last, now) && conf.getDailyFree() > 0) {
                entry.setDailyFreeTimes(conf.getDailyFree() - 1);
                entry.setLastFreePlay(now);
                freePlay = true;
            }
            else if (entry.getDailyFreeTimes() > 0) {
                entry.setDailyFreeTimes(entry.getDailyFreeTimes() - 1);
                entry.setLastFreePlay(now);
                freePlay = true;
            }
        }
        if (!freePlay) {
            ItemInfo itemInfo = ItemService.instance.getItem(userInfo.getId(), conf.getCostGid(), 0);
            int itemCount = itemInfo == null ? 0 : itemInfo.getCount();
            Assertion.isTrue(itemCount >= times, RPCErrorType.ErrorDataError, "not enough items="+conf.getCostGid()+", count="+itemCount+", required="+times);
        }
        for (int t = 0; t < times; t++) {
            // 更新总次数和幸运值 
            entry.setTotalTimes(entry.getTotalTimes() + 1);
            entry.setLuckCount(Math.min(entry.getLuckCount() + 1, conf.getLuckMax()));
            // 根据总次数和幸运值，抽奖
            if (entry.getTotalTimes() == conf.getFirstTime()) { // 初期保底，给予初期奖励
                result.add(conf.getFirstTimeReward());
            }
            else if (entry.getLuckCount() >= conf.getLuckMax()) { // 达到了最高幸运值，必出大奖,幸运值清零
                bigReward = true;
                NewLotteryActivityPoolConf bigRewardConf = conf.getBigReward();
                result.add(entry.getBigReward(bigRewardConf, conf));
                entry.appendBigRewardLuck(entry.getLuckCount());
                entry.setLuckCount(0);
            }
            else if (entry.getLuckCount() <= conf.getLuckMin()) { // 低于最低幸运值，必不出大奖
                if (entry.getTotalTimes() < conf.getWeight1Times()) {
                    result.add(conf.getPoolRewardWithoutBigOne());
                }
                else {
                    result.add(conf.getWeight1RewardWithoutBigOne());
                }
            }
            else { // 全部奖励都可能出，出了大奖幸运值归零    
                NewLotteryActivityPoolConf c = entry.getTotalTimes() < conf.getWeight1Times() ? conf.getPoolReward() : conf.getWeight1Reward();
                if (conf.isBigReward(c.getGid())) {
                    bigReward = true;
                    entry.appendBigRewardLuck(entry.getLuckCount());
                    entry.setLuckCount(0);
                    result.add(entry.getBigReward(c, conf));
                } else {
                    result.add(c);
                }
            }
            if (!freePlay) {
                RewardService.getInstance().pay(userInfo, conf.getCostGid(), 1, 0);
            }
            RewardService.getInstance().giveReward(userInfo, result.get(result.size()-1).getReward());
        }
        if(entry.getTotalTimes() >= conf.getLocalBoardMin()) {
            entry.setLastUpdateRankTime(now);
        }
        if (bigReward || entry.getTotalTimes() >= conf.getCrossBoardMin()) { // 最近中大奖的记录和跨服榜用的同一张表，逻辑上中大奖的人的抽奖次数可能不足以上榜，所以这里都要判断一下
            long bigRewardTime = bigReward ? now : 0;
            NewLotteryActivityService.instance.processCrossNewLotteryRank(entry, conf.getGroupId(), bigRewardTime, now);
        }
        updateBoxStatus(entry, conf);
        NewLotteryActivityService.instance.getStorageManager().update(entry);
        CommonResponse.getUpdate(entry.getUserId()).actTips = ActivityTipService.getTips(entry.getUserId());
        
        response.rewards = result;
        response.luck = entry.getLuckCount();
        response.totalTimes = entry.getTotalTimes();
        response.freeTimes = entry.getDailyFreeTimes();
        response.boxRewardStatus = NewLotteryActivityService.instance.getBoxRewardStatus(entry);
        response.bigRewardRecord = NewLotteryActivityService.instance.getLatestBigRewardRecords(entry.getActivityId(), conf.getGroupId());
        if (bigReward) {
            updateLatestBigRewardRecords(entry, response.bigRewardRecord);
        }
    }
    
    public void updateLatestBigRewardRecords(UserNewLotteryActivity userEntry, List<MessageBase> records) {
        if (records == null) {
            return;
        }
        ViewNewLotteryRank first = records.isEmpty() ? null : (ViewNewLotteryRank) records.get(0);
        if (first == null || first.userId != userEntry.getUserId()) { // 添加本玩家的最新大奖记录
            ViewNewLotteryRank myView = new ViewNewLotteryRank();
            WorldUser user = WorldUserManager.getInstance().getUserRead(userEntry.getUserId());
            Assertion.isTrue(user != null, RPCErrorType.ErrorDataError, "no such user, userId=" + userEntry.getUserId());
            WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
            myView.userId = userEntry.getUserId();
            myView.serverId = ConstantConfig.server_id;
            int cnServerId = GameUtility.transferServerIdByDataServerId(ConstantConfig.server_id);
            myView.cnServerId = cnServerId > 0 ? cnServerId : null;
            myView.name = user.getName();
            myView.allianceShortName = alliance == null ? "" : alliance.getShortName();
            myView.commnRankScore = (long) userEntry.getTotalTimes();
            myView.commonRankIndex = 0;
            records.add(0, myView);
            for (int i = 1; i < records.size(); i++) {
                ViewNewLotteryRank view = (ViewNewLotteryRank) records.get(i);
                view.commonRankIndex = i;
            }
        }
    }
    
    public int unboxReward(UserInfo userInfo, UserNewLotteryActivity entry, NewLotteryActivityConf conf, int boxIndex) {
        List<Reward> rewards = conf.getBoxConfs().get(boxIndex).getRewards();
        for (Reward reward : rewards) {
            RewardService.getInstance().giveReward(userInfo, reward);
        }
        entry.setBoxStatus(boxIndex, RewardStatus.received.id());
        updateBoxStatus(entry, conf);
        NewLotteryActivityService.instance.getStorageManager().update(entry);
        CommonResponse.getUpdate(entry.getUserId()).actTips = ActivityTipService.getTips(entry.getUserId());
        return RewardStatus.received.id();
    }
    
    // 活动结束后对未领取的宝箱奖励，发邮件
    public void giveBoxReward(long userId, NewLotteryActivityConf conf, long rewardTime, List<Integer> boxes) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserNewLotteryActivity userEntry = NewLotteryActivityService.instance.findUserNewLotteryActivity(userId, conf.getBase().getId());
        
        String boxTitle = conf.getBoxMailTitle(user.getLanguage());
        String boxContent = conf.getBoxMailContent(user.getLanguage());
        for (int pos : boxes) {
            List<Reward> rewards = conf.getBoxConfs().get(pos).getRewards();
            Mails.sendNewLotteryBoxRewardMail(userId, conf.getBase().getId(), boxTitle, boxContent, rewardTime, pos, rewards);
            LoggerService.debug("NewLotteryActivityManager giveBoxReward activityId="+conf.getBase().getId()+" userId="+userId+" boxIndex="+pos+" mail sent");
            userEntry.setBoxStatus(pos, RewardStatus.received.id()); 
        }
        updateBoxStatus(userEntry, conf);
        NewLotteryActivityService.instance.getStorageManager().update(userEntry);
    }
    
    public void directUseIconBox(long userId, Reward reward) {
        AbsIconBoxSkinProcessor processor = new IconBoxEffect16Processor();
        processor.directUse(userId, reward.getLevel());
        RewardLog rewardLog = new RewardLog(processor.type().getId(), reward.getLevel(), 1);
        rewardLog.setLogName("newLotteryIconBox");
        RequestContext.addRewardLog(userId, rewardLog);
    }
    
    // 活动结束后根据排名发邮件
    public void giveRankReward(long userId, NewLotteryActivityConf conf, long rewardTime, int category, int rank) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        UserNewLotteryActivity userEntry = NewLotteryActivityService.instance.findUserNewLotteryActivity(userId, conf.getBase().getId());
        List<Reward> rewards = null;
        if (category == NewLotteryRankType.local.id()) {
            if (userEntry.getLocalMailSent()) {
                LoggerService.debug("NewLotteryActivityManager giveRankReward oldLocalBoard activityId="+conf.getBase().getId()+" userId="+userId+" local mail already sent");
                return;
            }
            String title = conf.getLocalBoardMailTitle(user.getLanguage());
            String content = conf.getLocalBoardMailContent(user.getLanguage());
            rewards = conf.getLocalRankReward(rank);
            if (rewards == null) {
                LoggerService.debug("NewLotteryActivityManager giveRankReward localBoard activityId="+conf.getBase().getId()+" userId="+userId+" rank="+rank+" rewards == null");
                return;
            }
            for (Reward reward : rewards) {
                if (reward.getId() == GlobalType.itemIconBoxEffect16.id()) {
                    directUseIconBox(userId, reward);
                    LoggerService.debug("NewLotteryActivityManager giveRankReward localBoard activityId="+conf.getBase().getId()+" userId="+userId+" iconBox sent");
                    break;
                }
            }
            Mails.sendNewLotteryRankRewardMail(userId, conf.getBase().getId(), title, content, rewardTime, category, rank, rewards);
            userEntry.setLocalMailSent(true);
            NewLotteryActivityService.instance.getStorageManager().update(userEntry);
            LoggerService.debug("NewLotteryActivityManager giveRankReward localBoard activityId="+conf.getBase().getId()+" userId="+userId+" rank="+rank+" mail sent");
        }
        else if (category == NewLotteryRankType.cross.id()) {
            if (userEntry.getCrossMailSent()) {
                LoggerService.debug("NewLotteryActivityManager giveRankReward oldCrossBoard activityId="+conf.getBase().getId()+" userId="+userId+" cross mail already sent");
                return;
            }
            String title = conf.getCrossBoardMailTitle(user.getLanguage());
            String content = conf.getCrossBoardMailContent(user.getLanguage());
            rewards = conf.getCrossRankReward(rank);
            if (rewards == null) {
                LoggerService.debug("NewLotteryActivityManager giveRankReward crossBoard activityId="+conf.getBase().getId()+" userId="+userId+" rank="+rank+" rewards == null");
                return;
            }
            List<Reward> rewardsExcludeInconBox = Lists.newArrayList();
            for (Reward reward : rewards) {
                if (reward.getId() == GlobalType.itemIconBoxEffect16.id()) {
                    directUseIconBox(userId, reward);
                    LoggerService.debug("NewLotteryActivityManager giveRankReward crossBoard activityId="+conf.getBase().getId()+" userId="+userId+" iconBox sent");
                } else {
                    rewardsExcludeInconBox.add(reward);
                }
            }
            Mails.sendNewLotteryRankRewardMail(userId, conf.getBase().getId(), title, content, rewardTime, category, rank, rewardsExcludeInconBox);
            userEntry.setCrossMailSent(true);
            NewLotteryActivityService.instance.getStorageManager().update(userEntry);
            LoggerService.debug("NewLotteryActivityManager giveRankReward crossBoard activityId="+conf.getBase().getId()+" userId="+userId+" rank="+rank+" mail sent");
        }
    }
    
    public void setBoxRewardStateSent(long activityId) {
        ActivityNewLotteryState state = NewLotteryActivityService.instance.findOrCreateNewLotteryState(activityId);
        state.setBoxRewardSent(true);
        NewLotteryActivityService.instance.getStorageManager().update(state);
    }
    
    public void setLocalRankRewardStateSent(long activityId) {
        ActivityNewLotteryState state = NewLotteryActivityService.instance.findOrCreateNewLotteryState(activityId);
        state.setLocalRankSent(true);
        NewLotteryActivityService.instance.getStorageManager().update(state);
    }
    
    public void setCrossRankRewardStateSent(long activityId) {
        ActivityNewLotteryState state = NewLotteryActivityService.instance.findOrCreateNewLotteryState(activityId);
        state.setCrossRankSent(true);
        NewLotteryActivityService.instance.getStorageManager().update(state);
    }
    
    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        NewLotteryActivityConf conf = getCurrentConf();
        if (conf == null) {
            return result;
        }
        long activityId = conf.getBase().getId();
        UserNewLotteryActivity entry = NewLotteryActivityService.instance.findOrCreateUserNewLotteryActivity(userId, conf);
        if (entry == null) {
            return result;
        }

        long now = Time.nowLong();
        long last = entry.getLastFreePlay();
        // 有免费次数或有代币
        if ((!Time.isSameDay(last, now) && conf.getDailyFree() > 0) || entry.getDailyFreeTimes() > 0) {
            result.add(activityId);
            result.add(1L);
            return result;
        }

        ItemInfo itemInfo = ItemService.instance.getItem(userId, conf.getCostGid(), 0);
        if (itemInfo != null && itemInfo.getCount() > 0) {
            result.add(activityId);
            result.add(1L);
            return result;
        }

        for (Integer status : entry.getStatusList()) {
            if (status.intValue() == 1) {
                result.add(activityId);
                result.add(1L);
                return result;
            }
        }

        return result;
    }
    
    public String testSetPlayTimes(long userId, int times, int luck) {
        NewLotteryActivityConf conf = getCurrentConf();
        if (conf == null) return "没有正在进行中的新转盘活动";
        
        long activityId = conf.getBase().getId();
        UserNewLotteryActivity userEntry = NewLotteryActivityService.instance.findUserNewLotteryActivity(userId, activityId);
        userEntry.setTotalTimes(times);
        userEntry.setLuckCount(luck);
        if (userEntry.getTotalTimes() >= conf.getCrossBoardMin()) {
            NewLotteryActivityService.instance.processCrossNewLotteryRank(userEntry, conf.getGroupId(), 0, Time.nowLong());
        }
        updateBoxStatus(userEntry, conf);
        NewLotteryActivityService.instance.getStorageManager().update(userEntry);
        return "设置成功";
    }
    
    public String testMail(long userId) {
        NewLotteryActivityConf conf = getCurrentConf();
        if (conf == null) return "没有正在进行中的新转盘活动";
        
        String[] rankNames = new String[10];
        NewLotteryActivityService.instance.top10BroadcastMail(conf, rankNames);
        return "top10公告邮件已发送";
    }

    public List<Long> getNewTips(long userId) {
        List<Long> ret = Lists.newArrayList();
        NewLotteryActivityConf conf = getCurrentConf();
        if (conf != null && conf.isShowNewTip()) {
            UserNewLotteryActivity userAct = NewLotteryActivityService.instance.findOrCreateUserNewLotteryActivity(userId, conf);
            Set<Integer> subSet = GameUtility.computeSetSubtraction(conf.getNewTipsSet(), userAct.getFinishNewTips());
            if (!subSet.isEmpty()) {
                ret.add(conf.id());
                ret.add((long)subSet.size());
            }
        }
        return ret;
    }
}
