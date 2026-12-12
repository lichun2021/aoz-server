package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserCatchFishAct;
import com.camelgames.doomsdayserver.catchfish.CatchFishDataManager;
import com.camelgames.doomsdayserver.catchfish.beans.centerdb.CatchFishAct;
import com.camelgames.doomsdayserver.configs.CatchFishActivityConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.blackfriday.ConnectLineActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.service.CatchFishActivityService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.common.blackfriday.ConnectLineActivityManager;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 捕鱼活动
 * 
 * 
 * @author liming
 * @date   2022-05-26 17:32
 */
public class CatchFishActivityManager extends CommonActivityManager implements ActivityItemInterface {

    public static CatchFishActivityManager instance;
    
    public CatchFishActivityManager() {
        instance = this;
    }
    
    @Override
    public ActivityType getType() {
        return ActivityType.CatchFish;
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new CatchFishActivityConf();
    }
    
    public CatchFishActivityConf getCurrentActConf() {
        CatchFishAct currentAct = CatchFishDataManager.instance.getCurrentAct();
        if (currentAct == null) {
            return null;
        }
        return getActConfById(currentAct.getActId());
    }
    
    public CatchFishActivityConf getCurrentActConf(long userId) {
        CatchFishActivityConf conf = getCurrentActConf();
        if (conf != null && conf.isViewValid(userId)) {
            return conf;
        }
        return null;
    }
    
    public CatchFishActivityConf getActConfById(long actId) {
        return (CatchFishActivityConf) activityConfMap.get(actId);
    }
    
    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return Lists.newArrayList();
    }
    
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        List<ActivityExhibitionItem> retList = new ArrayList<>();
        CatchFishActivityConf actConf = getCurrentActConf();
        if (actConf == null) {
            return retList;
        }
        if (actConf.getBase().isVisible() && actConf.isViewValid(user.getId())) {
            ActivityExhibitionItem item = actConf.getBase().toExhibitonItem(user.getLanguage());
            if (item != null) {
                retList.add(item);
            }
        }
        return retList;
    }

    @Override
    public boolean isExpiredTime(int gid) {
        if (gid != GlobalType.itemCatchFishFood.id() && gid != GlobalType.itemCatchFishStealMap.id()) {
            return false;
        }
        CatchFishActivityConf actConf = getCurrentActConf();
        return actConf == null;
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (gid != GlobalType.itemCatchFishFood.getId()) {
            return ViewItemExtra.of(GameEnums.ItemViewType.unknownItem);
        }
        CatchFishActivityConf conf = getCurrentActConf();
        if (conf == null) {
            return ViewItemExtra.of(GameEnums.ItemViewType.CatchFishFood);
        }
        return ViewItemExtra.of(GameEnums.ItemViewType.CatchFishFood, conf.id(), conf.getBase().getEndTime());
    }
    
    @Override
    public void checkStatus() {
        super.checkStatus();
        // 配套的连线活动发奖时需要钓鱼活动的状态来区分邮件类型
        ConnectLineActivityConf connConf = ConnectLineActivityManager.instance.getCurrentActivity();
        CatchFishActivityConf actConf = this.getCurrentActConf();
        if (connConf != null && actConf != null) {
            connConf.setRelyActivityId(actConf.getBase().getId());
        }
    }

    public List<Long> getNewTips(long userId) {
        List<Long> ret = Lists.newArrayList();
        CatchFishActivityConf conf = getCurrentActConf();
        if (conf != null && conf.isShowNewTip()) {
            UserCatchFishAct userAct = CatchFishActivityService.instance.getUserCatchFishAct(userId, conf.id());
            if (userAct != null) {
                Set<Integer> subSet = GameUtility.computeSetSubtraction(conf.getNewTipsSet(), userAct.getFinishNewTips());
                if (!subSet.isEmpty()) {
                    ret.add(conf.id());
                    ret.add((long)subSet.size());
                }
            }
        }
        return ret;
    }
}
