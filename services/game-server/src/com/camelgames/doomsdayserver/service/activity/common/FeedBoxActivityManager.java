package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityItemState;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.FeedBoxActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.FeedBoxActivityConf.FeedLevelConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserFeedBoxActivity;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.FeedBoxActLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.schedule.FinishFeedBoxActivityEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class FeedBoxActivityManager extends ActivityManager implements ActivityItemInterface {

    public static FeedBoxActivityManager instance;

    public FeedBoxActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<FeedBoxActivityConf> activityList = new CopyOnWriteArrayList<FeedBoxActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.FeedBox;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        FeedBoxActivityConf conf = new FeedBoxActivityConf(newConf);
        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getId() == newConf.getId()) {
                activityList.set(i, conf);
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
        }
        sendActivity(conf);
        
        long delay = 3 * Time.Minute + Math.max(0L, conf.getBase().getEndTime() * 1000L - Time.nowLong());
        ScheduleEventManager.instance.submit(new FinishFeedBoxActivityEvent(conf.getId(), delay, conf));
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        FeedBoxActivityConf removeConf = null;
        for (FeedBoxActivityConf conf : activityList) {
            if (conf.getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
                removeActivity(removeConf);
                break;
            }
        }
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        return addActivityConf(newConf);
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        FeedBoxActivityConf curAct = getCurrentActivity();
        if (curAct == null) {
            LoggerService.debug("FeedBoxActivityConf is null,userId:{},actId:{}", userId, activityId);
            return GameEnums.ActivityLeftProcessValue.ActNoOpenOrNoExist.id();
        }

        UserFeedBoxActivity userFeedBoxActivity = ActivityService.instance.getUserActivityByActivityId(UserFeedBoxActivity.class, userId, activityId);
        if (userFeedBoxActivity == null) {
            LoggerService.debug("userFeedBoxActivity is null,userId:{},actId:{}", userId, activityId);
            return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
        }

        int levelConfSize = curAct.getAllLevelViewConf().size();
        if (levelConfSize - userFeedBoxActivity.getLevel() > 0 || levelConfSize > userFeedBoxActivity.getLevelRewardMap().size() || levelConfSize > userFeedBoxActivity.getUnLocklevelRewardMap().size()) {
            return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
        } else {
            for (FeedBoxActLevelConf levelConf : curAct.getAllLevelViewConf()) {
                Long rewardTime = userFeedBoxActivity.getLevelRewardMap().get(levelConf.level);
                if (rewardTime == null || rewardTime == 0) {
                    return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
                }
                rewardTime = userFeedBoxActivity.getUnLocklevelRewardMap().get(levelConf.level);
                if (rewardTime == null || rewardTime == 0) {
                    return GameEnums.ActivityLeftProcessValue.HaveLeft.id();
                }
            }
        }


        return GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (FeedBoxActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null)
                list.add(item);
        }
        return list;
    }

    protected void sendActivity(FeedBoxActivityConf activity) {

    }

    protected void removeActivity(FeedBoxActivityConf activity) {

    }

    public FeedBoxActivityConf getCurrentActivity() {
        for (FeedBoxActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                return conf;
        }
        return null;
    }

    public ActivityItemState getGidState(int itemGid) {
        ActivityItemState state = ActivityItemState.None;
        for (FeedBoxActivityConf conf : activityList) {
            if (conf.isFoodGid(itemGid)) {
                if (!conf.isFinished()) {
                    return ActivityItemState.Active;
                } else {
                    state = ActivityItemState.ExpiredTime;
                }
            }

        }
        return state;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (!GlobalType.isActivityItem(gid)) {
            return ViewItemExtra.of(GameEnums.ItemViewType.None);
        }
        for (FeedBoxActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished() && conf.isFoodGid(gid)) {
                return ViewItemExtra.of(ItemViewType.feedBox, conf.getId(), conf.getBase().getEndTime());
            }
        }
        return ViewItemExtra.of(ItemViewType.unknownItem);
    }

    public List<Long> getItemInActivity(int gid) {
        List<Long> actIds = new ArrayList<Long>();
        for (FeedBoxActivityConf conf : activityList) {
            if (conf.isFoodGid(gid)) {
                actIds.add(conf.getId());
            }
        }
        return actIds;
    }

	@Override
	public boolean isExpiredTime(int itemGid) {
        boolean expired = false;
        for (FeedBoxActivityConf conf : activityList) {
            if (conf.isFoodGid(itemGid)) {
                if (!conf.isFinished()) {
                    return false;
                } else {
                    expired = true;
                }
            }

        }
        return expired;
	}
	
	
	public void finishActivity(long activityId, long userId,FeedBoxActivityConf conf) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            LoggerService.error("finish feedbox activity, not local user! activityid={}, userid={}", activityId, userId);
            return;
        }
        if (conf == null) {
            LoggerService.error("finish feedbox activity, can not find conf! activityid={}, userid={}", activityId, userId);
            return;
        }
        UserFeedBoxActivity userFeedBoxActivity = ActivityService.instance.getUserActivityByActivityId(UserFeedBoxActivity.class, userId, activityId);
        if (userFeedBoxActivity == null) {
            LoggerService.error("finish feedbox activity, can not find userFeedBoxActivity! activityid={}, userid={}", activityId, userId);
            return;
        }
        
        UserInfo user = AccountService.instance.getUserInfo(userId);
        List<Reward> rewards = new ArrayList<Reward>();
//        boolean unlock = userFeedBoxActivity.getUnlockMojoLevel() > 0 ? true : false; 
        if(userFeedBoxActivity.getLevel() > 0){
        	 for(int i = 0; i < userFeedBoxActivity.getLevel(); i ++){
        		 FeedLevelConf levelConf = conf.getLevelConf(i + 1);
        		 if(levelConf == null){
        			 LoggerService.error("finish feedbox activity, can not find FeedLevelConf! activityid={}, userid={} level = {}", activityId, userId, i);
        	            return;
        		 }
        		 if(userFeedBoxActivity.canLevelReward(i)){
        			 rewards = RewardUtil.combine(rewards,levelConf.getReward1());
        			 userFeedBoxActivity.markLevelReward(i, Time.nowLong());
        		 }
        		 if(userFeedBoxActivity.canUnlockLevelReward(i)){
        			 rewards = RewardUtil.combine(rewards,levelConf.getReward2());
        			 userFeedBoxActivity.markUnlockLevelReward(i, Time.nowLong());
        		 }
        		
        	 }
        	
        }
        if(rewards.size() > 0){
        	LoggerService.debug("send-feedbox-activity userId:" + userId + ",rewards:" + rewards.toString() + ",activityId:" + activityId);
   		 	Mails.sendFeedBoxRewardMail(user, conf.getTitle(user.getLanguage()), getMailText("5", user.getLanguage(),conf), activityId, rewards);
        }
        
  	  	  ActivityService.instance.update(userFeedBoxActivity);
    }
	
	
	public String getMailText(String textId, GameLanguage language, FeedBoxActivityConf conf) {
		String contTitle = conf.getBase().getl10nText("1010",language);
        if (StringUtils.isEmpty(textId)) {
            return null;
        } else {
            return conf.getBase().getl10nText(textId, language,contTitle);
        }
    }
	
	public List<Long> getActTips(long userId) {
        List<Long> list = Lists.newArrayList();
        
        FeedBoxActivityConf actConf = getCurrentActivity();
        if(actConf == null)
        	return list;
        UserFeedBoxActivity userFeedBoxActivity = ActivityService.instance.getUserActivityByActivityId(UserFeedBoxActivity.class, userId, actConf.getId());
        if(userFeedBoxActivity == null)
        	return list;
        
        long tips = 0;
        if(userFeedBoxActivity.getLevel() > 0){
       	 for(int i = 0; i <= userFeedBoxActivity.getLevel(); i ++){
       		 if(userFeedBoxActivity.canLevelReward(i)){
       			tips ++;
       		 }
       		 if(userFeedBoxActivity.canUnlockLevelReward(i)){
       			tips ++;
       		 }
       		
       	 }
       	
       }
        
        if(tips > 0){
        	list.add(actConf.getId());
        	list.add(tips);
        }
        return list;
    }

}
