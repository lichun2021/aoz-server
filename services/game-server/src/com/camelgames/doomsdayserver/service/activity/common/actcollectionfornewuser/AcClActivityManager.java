package com.camelgames.doomsdayserver.service.activity.common.actcollectionfornewuser;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.OpeningCatalog;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClLineData;
import com.camelgames.doomsdayserver.bean.activity.actcollectionfornewuser.UserAcClTaskAct;
import com.camelgames.doomsdayserver.configs.actcollectionfornewuser.AcClActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.blackfriday.ViewStarLvlRwd;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.actcollectionfornewuser.AcClActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;


public class AcClActivityManager extends ActivityManager {


    public static AcClActivityManager instance;

    public AcClActivityManager() {
        instance = this;
    }

    private List<AcClActivityConf> currentList() {
        OpeningCatalog current = ActivityConfManager.catalog();
        return current == null ? activityList : current.links();
    }

    protected CopyOnWriteArrayList<AcClActivityConf> activityList = new CopyOnWriteArrayList<>();

    @Override
    public ActivityType getType() {
        return ActivityType.ConnectLineForActCollections;
    }

    @Override
    public void checkStatus() {

    }


    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        AcClActivityConf conf = new AcClActivityConf(newConf);
        boolean isExist = false;
        for (int i = 0; i < activityList.size(); i++) {
            if (activityList.get(i).getBase().getId().longValue() == newConf.getId().longValue()) {
                activityList.set(i, conf);
                // addFinishActEvent(newConf, conf, GameEnums.ConnectLineTypeEnum.Star.id());
                isExist = true;
                break;
            }
        }
        if (!isExist) {
            activityList.add(conf);
            //addFinishActEvent(newConf, conf, GameEnums.ConnectLineTypeEnum.Star.id());
        }
        return true;
    }

    /*private void addFinishActEvent(ActivityBaseConf newConf, AcClActivityConf conf, int id) {
        if (conf.getType() == GameEnums.ConnectLineTypeEnum.Star.id()) {
            //更新时也再次添加任务
            addOutOfDateRwdsAutoGet(newConf);
        } else if (conf.getType() == GameEnums.ConnectLineTypeEnum.NorMal.id()) {
            //待实现连线完成活动结束后对应奖励的领取
        }
    }*/

    @Override
    public boolean removeActivityConf(long activityConfId) {
        AcClActivityConf removeConf = null;
        for (AcClActivityConf conf : activityList) {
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

        AcClActivityConf currentActivity = AcClActivityService.instance.periodFor(userId);
        if (currentActivity != null) {
            WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
            if (worldUser == null) {
                return activityExhibitionItem;
            } else if (worldUser.getCityLevel() >= currentActivity.getMinCityLv() ) {
                ActivityExhibitionItem item = currentActivity.getBase().toExhibitonItem(language);
                if (item != null) {
                    UserAcClTaskAct task = AcClActivityService.instance.getUserConnectLineAct(userId, currentActivity);
                    int now = Time.nowInt();
                    if (task != null && task.getStart() <= now && now < task.getEnd()) {
                        item.actTheme = currentActivity.getTheme();
                        item.visibleHidden = currentActivity.getVisible();
                        item.startTime = task.getStart();
                        item.endTime = Math.min(task.getEnd(), currentActivity.getBase().getEndTime());
                        return item;
                    }
                }
            } else {
                LoggerService.debug("Act Collection ActCollectionConf no exist...{}", userId);

            }
        }

        return activityExhibitionItem;
    }



    public AcClActivityConf getCurrentConf() {
        AcClActivityConf active=null;
        for (AcClActivityConf conf : currentList()) {
            if (conf.getBase().isEnable() && conf.getBase().isVisible() && conf.getBase().getStatus()==ActivityStatus.Valid
                    && conf.getBase().isValid() && Time.nowInt()<conf.getBase().getEndTime()) {
                if (active!=null) return null;
                active=conf;
            }
        }
        return active;
    }

    public AcClActivityConf getActivity(long activityId) {
        for (AcClActivityConf conf : currentList()) {
            if (conf.getBase().getId() == activityId) {
                return conf;
            }
        }
        return null;
    }



    public List<ActivityExhibitionItem> getValidActivityItems(long userId) {

        List<ActivityExhibitionItem> list = Lists.newArrayList();
        for (AcClActivityConf conf : currentList()) {
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            if (item != null) {
                list.add(item);
            }
        }
        return list;
    }

    public void syncAct(long userId,GameLanguage lang) {
        ActivityExhibitionItem actExtItem = this.getValidActivityExhibitionItem(lang, userId);
        if (actExtItem != null) {
            CommonResponse.addUpdateView(userId, actExtItem);
        }
    }

    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        AcClActivityConf actConf = AcClActivityService.instance.periodFor(userId);
        if (actConf == null || !actConf.getBase().isValid()) {
            return result;
        }
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null || worldUser.getCityLevel() < actConf.getMinCityLv()) {
            LoggerService.debug("ac connect line get tips cannot init user act data.uid:{},cityLvl:{}, datetime:{}", userId, worldUser != null ? worldUser.getCityLevel() : 0, LocalDateTime.now());
            return result;
        }
        UserAcClTaskAct userTask = AcClActivityService.instance.getUserConnectLineAct(userId, actConf);
        if (userTask == null) {
            return result;
        }

        int now= Time.nowInt();
        if (userTask.getStart()<=now&&now < userTask.getEnd()) {

            UserAcClLineData userLineData = AcClActivityService.instance.getUserConnectLineLine(userId, actConf);

            if (userLineData != null) {
                List<ViewStarLvlRwd> views = AcClActivityService.instance.checkStarRwds(userLineData, actConf);
                for (ViewStarLvlRwd viewStarLvlRwd : views) {
                    if (viewStarLvlRwd.status == 1) {
                        result.add(actConf.getBase().getId());
                        result.add(1L);
                        return result;
                    }
                }
            }

        /*List<Integer> userTasks = userTask.getTasks();
        int size = userTasks.size();
        for (int i = 0; i < size; i += 3) {
            if (userTasks.get(i + 1) == GameEnums.BlackFridayTaskStateEnum.COMPLETE.id()) {
                result.add(actConf.getBase().getId());
                result.add(3L);
                return result;
            }
        }*/
        }


        return result;
    }


}
