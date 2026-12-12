package com.camelgames.doomsdayserver.service.activity.common.blackfriday;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserBigHitAct;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.blackfriday.BigHitAutoGetRewardMail;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.blackfriday.BigHitActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.blackfriday.BigHitUnTakeRewardEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.BigHitActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * @Title: BigHitActivityManager
 * @ClassName: com.camelgames.doomsdayserver.service.activity.common.blackfriday.BigHitActivityManager.java
 * @Description: 黑五暴击管理器
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 21-10-18
 */
public class BigHitActivityManager extends ActivityManager {


    public static BigHitActivityManager instance;

    public BigHitActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<BigHitActivityConf> activityList = new CopyOnWriteArrayList<>();

    @Override
    public ActivityType getType() {
        return ActivityType.BlackFridayMojiHit;
    }

    @Override
    public void checkStatus() {

    }


    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        BigHitActivityConf conf = new BigHitActivityConf(newConf);
        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            BigHitActivityConf tmpConf = activityList.get(i);
            if (tmpConf.getBase().getId().longValue() == newConf.getId().longValue()) {
                activityList.set(i, conf);
                isExist = true;
                //更新时也在次添加任务
                addOutOfDateRwdsAutoGet(newConf);
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
            addOutOfDateRwdsAutoGet(newConf);
        }
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        BigHitActivityConf removeConf = null;
        for (BigHitActivityConf conf : activityList) {
            if (conf.getBase().getId() == activityConfId) {
                removeConf = conf;
                activityList.remove(removeConf);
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
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }

    public ActivityExhibitionItem getValidActivityExhibitionItem(GameLanguage language, Long userId) {
        ActivityExhibitionItem activityExhibitionItem = null;

        BigHitActivityConf currentActivity = getCurrentActivity();
        if (currentActivity != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return activityExhibitionItem;
            } else if (worldUser.getCityLevel() > GlobalConf.instance.getTransferServerLevelLimit()) {
                ActivityExhibitionItem item = currentActivity.getBase().toExhibitonItem(language);
                if (item != null) {
                    item.actTheme = currentActivity.getTheme();
                    return item;
                }
            }
        }

        return activityExhibitionItem;
    }

    public BigHitActivityConf getCurrentActivity() {
        for (BigHitActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return conf;
            }
        }
        return null;
    }

    private void addOutOfDateRwdsAutoGet(ActivityBaseConf newConf) {
        long now = Time.nowLong();
        long delay = Math.max(0, newConf.getEndTime() * Time.Second - now);
        if (delay > 0L) {
            LoggerService.debug("black friday big hit add time to run collect out of date mojo reward:now:{}, delay:{}", LocalDateTime.now(), delay);
            ScheduleEventManager.instance.submit(new BigHitUnTakeRewardEvent(newConf.getId(), delay + Time.Second * 5L));
        }
    }

    public BigHitActivityConf getActivity(long activityId) {
        for (BigHitActivityConf conf : activityList) {
            if (conf.getBase().getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public List<Long> getActTips(long userId) {

        List<Long> result = new ArrayList<>();
        BigHitActivityConf actConf = getCurrentActivity();
        if (actConf == null || !actConf.getBase().isValid()) {
            return result;
        }

        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null || worldUser.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
            LoggerService.debug("black friday big hit get tips cannot init user act data.uid:{},cityLvl:{}, datetime:{}", userId, worldUser != null ? worldUser.getCityLevel() : 0, LocalDateTime.now());
            return result;
        }
        UserBigHitAct userAct = BigHitActivityService.instance.getUserAct(userId, actConf);
        if (userAct == null) {
            return result;
        }

        if (userAct.getTakeRewardStatus() == GameEnums.BigHitTakeState.taked.id()) {
            return result;
        }

        List<Integer> userTasks = userAct.getTasks();
        int size = userTasks.size();
        boolean isAllTaskDone = true;
        for (int i = 0; i < size; i += 3) {
            /* if (userAct.getHitNum() < 2) {*/
            if (userTasks.get(i + 1) == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id()) {
                result.add(actConf.getBase().getId());
                result.add(2L);
                return result;
            }

            if (userTasks.get(i + 1) != GameEnums.BlackFridayTaskStateEnum.GET_REWARD.id()) {
                isAllTaskDone = false;
            }
            /*} else if (*//*userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id() &&*//* userTasks.get(i + 1) == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id()) {
                result.add(actConf.getBase().getId());
                result.add(1L);
                return result;
            }*/
        }
        if (isAllTaskDone && userAct.getTakeRewardStatus() == GameEnums.BigHitTakeState.notTake.id()) {
            result.add(actConf.getBase().getId());
            result.add(1L);
            return result;
        }


        /*if (userAct.getBuyStatus() == GameEnums.BlackFridayBuyState.alreadyBuy.id() && userAct.getTakeRewardStatus() == GameEnums.BigHitTakeState.notTake.id()) {
            result.add(actConf.getBase().getId());
            result.add(1L);
            return result;
        }*/

        return result;
    }


    public static void sendBigHitAutoTakeRwdsMail(long userId, BigHitActivityConf conf, String titleId, String contentId, List<String> contentParams, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        BigHitAutoGetRewardMail mail = new BigHitAutoGetRewardMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(GameEnums.MailType.BigHitAutoGetReward);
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
}
