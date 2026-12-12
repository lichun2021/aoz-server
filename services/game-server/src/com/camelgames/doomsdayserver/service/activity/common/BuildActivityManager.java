package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserShop;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActUserTask;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.BuildActivityShop;
import com.camelgames.doomsdayserver.bean.activity.common.BuildActivityConf.PageStatus;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityDataManager;
import com.camelgames.doomsdayserver.buildActivity.BuildActivityService;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class BuildActivityManager extends CommonActivityManager implements ActivityItemInterface {

    public static BuildActivityManager instance;

    public BuildActivityManager() {
        instance = this;
    }

    @Override
    public boolean isExpiredTime(int itemGid) {
        if (itemGid != GlobalType.buildActivityCoin.id() && itemGid != GlobalType.buildActivityShopCoin.id()) {
            return false;
        }
        BuildAct act = BuildActivityDataManager.instance.getCurViewAct();
        if (act == null) {
            return true;
        } else {
            BuildActivityConf conf = act.getActConf();
            if (conf == null) {
                return true;
            }
            if (itemGid == GlobalType.buildActivityCoin.id()) {
                return Time.nowLong() >= act.getEndTime();
            } else {
                return Time.nowLong() >= act.getEndTime() + conf.getBase().getEndviewTime() * Time.Second;
            }
        }
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (gid != GlobalType.buildActivityCoin.id() && gid != GlobalType.buildActivityShopCoin.id()) {
            return ViewItemExtra.of(ItemViewType.unknownItem);
        }
        BuildAct act = BuildActivityDataManager.instance.getCurViewAct();
        if (act == null) {
            return ViewItemExtra.of(ItemViewType.BuildActivity);
        } else {
            if (gid == GlobalType.buildActivityCoin.id()) {
                return ViewItemExtra.of(ItemViewType.BuildActivity, act.getActId(), (int) (act.getEndTime() / 1000));
            } else {
                BuildActivityConf conf = act.getActConf();
                if (conf == null) {
                    return ViewItemExtra.of(ItemViewType.BuildActivity, act.getActId(), (int) (act.getEndTime() / 1000));
                } else {
                    return ViewItemExtra.of(ItemViewType.BuildActivity, act.getActId(), (int) ((act.getEndTime() + conf.getBase().getEndviewTime() * Time.Second) / 1000));
                }
            }
        }
    }

    @Override
    public ActivityType getType() {
        return ActivityType.Build;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new BuildActivityConf();
    }

    @Override
    public void checkStatus() {
        super.checkStatus();
    }

    public BuildActivityConf getCurrentActivityConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (BuildActivityConf) conf;
            }
        }
        return null;
    }

    public BuildActivityConf getActivityConf(long activityId) {
        if (!activityConfMap.containsKey(activityId)) {
            return null;
        }
        return (BuildActivityConf) activityConfMap.get(activityId);
    }

    public BuildActivityConf getActById(long activityId) {
        for (CommonActivityConf act : this.activityList) {
            if (act.getBase().getId() == activityId) {
                return (BuildActivityConf) act;
            }
        }
        return null;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId) {
        List<ActivityExhibitionItem> list = new ArrayList<>();
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        if (act != null) {
            BuildActivityConf conf = act.getActConf();
            if (conf != null) {
                ActivityExhibitionItem item = conf.toExhibitonItem(userId);
                if (item != null) {
                    list.add(item);
                }
            }
        }
        return list;
    }

    public List<Long> getActTips(UserInfo user) {
        List<Long> list = Lists.newArrayList();
        BuildAct act = BuildActivityDataManager.instance.getCurAct();
        if (act == null) {
            return list;
        }
        BuildActivityConf conf = act.getActConf();
        if (conf == null) {
            return list;
        }

        long count = 0;
        BuildActUserTask userTask = BuildActivityService.instance.getUserTask(user.getId(), act.getActId());
        if (userTask != null) {
            Map<Integer, Integer> pageReward = userTask.getPageReward();
            for (int page : pageReward.keySet()) {
                if (pageReward.get(page) == PageStatus.reward.id()) {
                    count++;
                }
            }
            Map<Integer, Integer> tasks = userTask.getTasks();
            Map<Integer, Integer> taskReward = userTask.getTaskReward();
            for (int gid : tasks.keySet()) {
                if (conf.getTaskGidConfs().get(gid).getTarget() <= tasks.getOrDefault(gid, 0) && taskReward.getOrDefault(gid, 0) == 0) {
                    count++;
                }
            }
        }
        BuildActUserShop userShop = BuildActivityService.instance.getUserShop(user.getId(), act.getActId());
        if (userShop != null) {
            int coin = ItemService.instance.getItemCount(user.getId(), GlobalType.buildActivityShopCoin.id(), 0);
            if (coin > 0) {
                Map<Integer, BuildActivityShop> shopConfs = conf.getShopGidConfs();
                for (int gid : shopConfs.keySet()) {
                    BuildActivityShop shopConf = shopConfs.get(gid);
                    if (userShop.getFloor() >= shopConf.getUnlockBuy() && userShop.getFloor() >= shopConf.getUnlockPage()
                            && shopConf.getCost() == null && userShop.getBuyCount().getOrDefault(gid, 0) < shopConf.getLimit()) {
                        count++;
                    }
                }
            }

            Map<Integer, Integer> stageStatus = userShop.getStageStatus();
            int score = userShop.getScore();
            Map<Integer, List<Reward>> stageRewards = conf.getScoreRewards();
            for (int cScore : stageRewards.keySet()) {
                if (score >= cScore && stageStatus.getOrDefault(cScore, 0) == 0) {
                    count++;
                }
            }
        }

        if (count > 0) {
            list.add(act.getActId());
            list.add(count);
        }
        return list;
    }

}
