package com.camelgames.doomsdayserver.service.activity.common.blackfriday;

import java.text.MessageFormat;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserConnectLineData;
import com.camelgames.doomsdayserver.bean.activity.blackfriday.UserConnectLineTaskAct;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.blackfriday.ConnectLineAutoGetRewardMail;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewStarLvlRwd;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.blackfriday.ConnectLineActDealUnTakeRewardEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.blackfriday.ConnectLineActivityService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * @Title: CumulativeLoginActivityManager
 * @ClassName: com.camelgames.doomsdayserver.service.activity.common.cumulativelogin.CumulativeLoginActivityManager.java
 * @Description: 累计登录管理器
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-06-30
 */
public class ConnectLineActivityManager extends ActivityManager {


    public static ConnectLineActivityManager instance;

    public ConnectLineActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<ConnectLineActivityConf> activityList = new CopyOnWriteArrayList<>();

    @Override
    public ActivityType getType() {
        return ActivityType.BlackFridayConnect;
    }

    @Override
    public void checkStatus() {

    }


    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        ConnectLineActivityConf conf = new ConnectLineActivityConf(newConf);
        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getBase().getId().longValue() == newConf.getId().longValue()) {
                activityList.set(i, conf);
                addFinishActEvent(newConf, conf, GameEnums.ConnectLineTypeEnum.Star.id());
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
            addFinishActEvent(newConf, conf, GameEnums.ConnectLineTypeEnum.Star.id());
        }
        return true;
    }

    private void addFinishActEvent(ActivityBaseConf newConf, ConnectLineActivityConf conf, int id) {
        if (conf.getType() == GameEnums.ConnectLineTypeEnum.Star.id()) {
            //更新时也再次添加任务
            addOutOfDateRwdsAutoGet(newConf);
        } else if (conf.getType() == GameEnums.ConnectLineTypeEnum.NorMal.id()) {
            //待实现连线完成活动结束后对应奖励的领取
        }
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        ConnectLineActivityConf removeConf = null;
        for (ConnectLineActivityConf conf : activityList) {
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

        ConnectLineActivityConf currentActivity = getCurrentActivity();
        if (currentActivity != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return activityExhibitionItem;
            } else if (worldUser.getCityLevel() > GlobalConf.instance.getTransferServerLevelLimit()) {
                ActivityExhibitionItem item = currentActivity.getBase().toExhibitonItem(language);
                if (item != null) {
                    item.actTheme = currentActivity.getTheme();
                    item.visibleHidden = currentActivity.getVisible();
                    return item;
                }
            }
        }

        return activityExhibitionItem;
    }

    private void addOutOfDateRwdsAutoGet(ActivityBaseConf newConf) {
        long now = Time.nowLong();
        long delay = Math.max(0, newConf.getEndTime() * Time.Second - now);
        if (delay > 0L) {
            LoggerService.debug("black friday connect line after act finish ,auto get un take reward:now:{}, delay:{}", LocalDateTime.now(), delay);
            ScheduleEventManager.instance.submit(new ConnectLineActDealUnTakeRewardEvent(newConf.getId(), delay + Time.Second * 5L));
        }
    }
    
    public void checkRewardUnTake(long actId) {
        checkRewardUnTake(actId, false);
    }

    public void checkRewardUnTake(long actId, boolean test) {
        ConnectLineActivityConf actConf = ConnectLineActivityManager.instance.getActivity(actId);
        if (actConf == null) {
            LoggerService.debug("black friday connect line act is null,actId:{}", actId);
            return;
        }

        int now = Time.nowInt();
        if (now < actConf.getBase().getEndTime() && !test) {
            LoggerService.debug("black friday connect line act is not finish,actId:{}, now:{}, actConf.getBase().getEndTime():{}", actId, now, actConf.getBase().getEndTime());
            return;
        }

        String sql = "select * from " + UserConnectLineData.EntryTableName + " where act_id = ?";
        List<UserConnectLineData> userLineDatas = ConnectLineActivityService.instance.getStorageManager().getDbTool().queryList(sql, UserConnectLineData.class, new Object[]{actId});

        LoggerService.debug("black friday connect line act auto take rwds, user act num:{}", userLineDatas.size());
        for (UserConnectLineData userLineData : userLineDatas) {
            LoggerService.debug("black friday connect line begin check un get reward,uid:{}", userLineData.getUserId());

            //检查是不是领取的数据和配置数据一样,已经领取完的跳过
            List<Integer> alreadyGetLvls = userLineData.getLvlRwds();
            Collections.sort(alreadyGetLvls);
            if (StringUtils.equals(actConf.getLvlRewardKeys().toString(), alreadyGetLvls.toString())) {
                LoggerService.debug("black friday connect line finish check un get reward,uid:{} already take all rwds!time:{}", userLineData.getUserId(), LocalDateTime.now());
                continue;
            }


            List<ViewStarLvlRwd> starLvlRwd = ConnectLineActivityService.instance.checkStarRwds(userLineData, actConf);
            List<Reward> allRwds = Lists.newArrayList();
            boolean isUpdate = false;
            for (ViewStarLvlRwd r : starLvlRwd) {
                if (!userLineData.hasRewardLvl(r.lvl) && r.status == 1) {
                    allRwds.addAll(actConf.getProcessMap().get(r.lvl).getRwds());
                    userLineData.getLvlRwds().add(r.lvl);
                    isUpdate = true;
                }
            }
            if (isUpdate) {
                sendConnectLineAutoTakeRwdsMail(MailType.ConnectLineAutoGetReward, userLineData.getUserId(), actConf, "100", "101", Lists.newArrayList(), allRwds);
                ConnectLineActivityService.instance.updateUserLineData(userLineData);
                LoggerService.debug("black friday connect line finish check un get reward,uid:{} ,auto taked,time:{}", userLineData.getUserId(), LocalDateTime.now());
            }
            LoggerService.debug("black friday connect line finish check un get reward,uid:{} with all take update:{}", userLineData.getUserId(), isUpdate);
        }

    }

    public static void sendConnectLineAutoTakeRwdsMail(MailType mailType, long userId, ConnectLineActivityConf conf, String titleId, String contentId, List<String> contentParams, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        ConnectLineAutoGetRewardMail mail = new ConnectLineAutoGetRewardMail();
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

    public ConnectLineActivityConf getCurrentActivity() {
        for (ConnectLineActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return conf;
            }
        }
        return null;
    }

    public ConnectLineActivityConf getActivity(long activityId) {
        for (ConnectLineActivityConf conf : activityList) {
            if (conf.getBase().getId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        ConnectLineActivityConf actConf = getCurrentActivity();
        if (actConf == null || !actConf.getBase().isValid()) {
            return result;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null || worldUser.getCityLevel() <= GlobalConf.instance.getTransferServerLevelLimit()) {
            LoggerService.debug("black friday connect line get tips cannot init user act data.uid:{},cityLvl:{}, datetime:{}", userId, worldUser != null ? worldUser.getCityLevel() : 0, LocalDateTime.now());
            return result;
        }
        UserConnectLineTaskAct userTask = ConnectLineActivityService.instance.getUserConnectLineAct(userId, actConf);
        if (userTask == null) {
            return result;
        }

        UserConnectLineData userLineData = ConnectLineActivityService.instance.getUserConnectLineLine(userId, actConf);

        if (userLineData != null) {
            List<ViewStarLvlRwd> views = ConnectLineActivityService.instance.checkStarRwds(userLineData, actConf);
            for (ViewStarLvlRwd viewStarLvlRwd : views) {
                if (viewStarLvlRwd.status == 1) {
                    result.add(actConf.getBase().getId());
                    result.add(1L);
                    return result;
                }
            }
        }

        List<Integer> userTasks = userTask.getTasks();
        int size = userTasks.size();
        for (int i = 0; i < size; i += 3) {
            if (userTasks.get(i + 1) == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id()) {
                result.add(actConf.getBase().getId());
                result.add(3L);
                return result;
            }
        }



        return result;
    }

    public List<ActivityExhibitionItem> getValidActivityItems(long userId) {

        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (ConnectLineActivityConf conf : this.activityList) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }


}
