package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.DecorateChrisTreeUser;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.DecorateChrisTreeActivityConf.ActivityItemConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.newPortfolioActivities.DecorateChrisTreeService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class DecorateChrisTreeActivityManager extends ActivityManager implements ActivityItemInterface {

    public static DecorateChrisTreeActivityManager instance;

    public DecorateChrisTreeActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<DecorateChrisTreeActivityConf> activityList = new CopyOnWriteArrayList<DecorateChrisTreeActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.EcorateChrisTree;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        DecorateChrisTreeActivityConf conf = new DecorateChrisTreeActivityConf(newConf);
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
        return isExist;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        DecorateChrisTreeActivityConf removeConf = null;
        for (DecorateChrisTreeActivityConf conf : activityList) {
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
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        List<DecorateChrisTreeActivityConf> curActList = this.getCurrentActivity();
        for (DecorateChrisTreeActivityConf curAct : curActList) {
            ActivityExhibitionItem view = curAct.toExhibitonItem(userId);
            if (view != null) {
                list.add(view);
            }
        }
        return list;
    }

    protected void sendActivity(DecorateChrisTreeActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible()) {
            return;
        }

        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            ActivityExhibitionItem item = activity.toExhibitonItem(userId);
            if (item != null) {
                CommonResponse.addUpdateView(userId, item);
            }
        }
    }

    protected void removeActivity(DecorateChrisTreeActivityConf activity) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getId());
        }
    }

    public List<DecorateChrisTreeActivityConf> getCurrentActivity() {
        List<DecorateChrisTreeActivityConf> list = Lists.newArrayList();
        for (DecorateChrisTreeActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                list.add(conf);
        }
        return list;
    }

    public DecorateChrisTreeActivityConf getActivityById(long id) {
        for (DecorateChrisTreeActivityConf conf : activityList) {
            if (conf.getId() == id && conf.isStarted() && !conf.isFinishedByActivePoints()) {
                return conf;
            }
        }
        return null;
    }
    
    public DecorateChrisTreeActivityConf getActivityByIdSpecial(long id) {
        for (DecorateChrisTreeActivityConf conf : activityList) {
            if (conf.getId() == id && conf.isStarted() && !conf.isFinishedByActivePoints()) {
                return conf;
            }
        }
        return null;
    }

    public DecorateChrisTreeActivityConf getActivity(long id) {
        for (DecorateChrisTreeActivityConf conf : activityList) {
            if (conf.getId() == id) {
                return conf;
            }
        }
        return null;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (!GlobalType.isActivityItem(gid)) {
            return ViewItemExtra.of(GameEnums.ItemViewType.None);
        }
        for (DecorateChrisTreeActivityConf conf : this.activityList) {
            if (conf.isStarted() && !conf.isFinished() && conf.getActivityItemConfs().containsKey(gid)) {
                LoggerService.debug("DecorateChrisTreeActivityConf :{},:{}",gid,conf.getBase().getEndTime());
                return ViewItemExtra.of(GameEnums.ItemViewType.ecorateChrisTree, conf.getBase().getId(), conf.getBase().getEndTime());
            }
            if (conf.isStarted() && !conf.isFinishedByActivePoints() && conf.isLimitGid(gid)) {
                LoggerService.debug("DecorateChrisTreeActivityConf1 :{},:{}",gid, conf.getEndTimeByActivePoints());
                return ViewItemExtra.of(GameEnums.ItemViewType.ecorateChrisTree, conf.getBase().getId(), conf.getEndTimeByActivePoints());
            }
        }
        return ViewItemExtra.of(GameEnums.ItemViewType.unknownItem);
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        boolean expired = false;
        for (DecorateChrisTreeActivityConf conf : this.activityList) {
            if (conf.isStarted()) {
                if (conf.getActivityItemConfs().containsKey(itemGid)) {
                    if (!conf.isFinished()) {
                        return false;
                    } else {
                        expired = true;
                    }
                }
                if (conf.isActivityPoints(itemGid)) {
                    if (!conf.isFinishedByActivePoints()) {
                        return false;
                    } else {
                        expired = true;
                    }
                }
            }
        }
        return expired;
    }
    
    public List<Long> getActTips(UserInfo user) {
        List<Long> result = new ArrayList<>();
        List<DecorateChrisTreeActivityConf> confs = getCurrentActivity();
        if (confs.isEmpty()) {
            return result;
        }
        for (DecorateChrisTreeActivityConf conf : confs) {
            DecorateChrisTreeUser tree = DecorateChrisTreeService.instance.getUserDecorateChrisTree(user.getId(), conf.getBase().getId());
            tree = DecorateChrisTreeService.instance.refShopTime(tree);
            Map<Integer, ActivityItemConf> activityItemConfMap = conf.getActivityItemConfs();
            Map<Integer, Reward> haveBuyItemMap = tree.getHaveBuyShopItemMap();
            for (ActivityItemConf itemConf : activityItemConfMap.values()) {
                if (enoughToBuy(user, itemConf, haveBuyItemMap)) {
                    result.add(conf.getBase().getId());
                    result.add(1L);
                    break;
                }
            }
        }
        return result;
    }
    
    private boolean enoughToBuy(UserInfo user, ActivityItemConf itemConf, Map<Integer, Reward> haveBuyItemMap) {
        int alreadyBuy = haveBuyItemMap.containsKey(itemConf.getGid()) ? haveBuyItemMap.get(itemConf.getGid()).getCount() : 0;
        for (Reward reward : itemConf.getItemBuy()) {
            if ( GlobalType.isResource(reward.getId()) ) {
                if (user.getTotalRes(GlobalType.get(reward.getId())) < reward.getCount() || alreadyBuy >= itemConf.getLimitBuy()) {
                    return false;
                }
            }/* else if ((reward.getId() == GlobalType.mojo.id() || reward.getId() == GlobalType.freeMojo.id())) {
                if (user.getMojoAndFreeMojo() < reward.getCount() ||
                        alreadyBuy >= itemConf.getLimitBuy())
                    return false;
            } */else {
                return false; // 目前只判断资源
            }
        }
        return !itemConf.getItemBuy().isEmpty();// 魂石配置的itemConf.getItemBuy()为空，不进行判断
    }

    public List<DecorateChrisTreeUser> getDecorateChrisTreeUsers(long userId) {
        List<DecorateChrisTreeUser> decorateChrisTreeUsers = Lists.newArrayList();
        List<DecorateChrisTreeActivityConf> confs = getCurrentActivity();
        if (confs.isEmpty()) {
            return decorateChrisTreeUsers;
        }
        for (DecorateChrisTreeActivityConf conf : confs) {
            DecorateChrisTreeUser decorateChrisTreeUser = DecorateChrisTreeService.instance.getUserDecorateChrisTree(userId, conf.getBase().getId());
            decorateChrisTreeUsers.add(decorateChrisTreeUser);
        }

        return decorateChrisTreeUsers;
    }
}
