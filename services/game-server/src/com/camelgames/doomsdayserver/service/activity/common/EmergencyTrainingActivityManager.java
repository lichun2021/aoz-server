package com.camelgames.doomsdayserver.service.activity.common;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.EmergencyTrainingActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;
import com.camelgames.doomsdayserver.service.EmergencyTrainingArmyService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.ArrayList;
import java.util.List;

public class EmergencyTrainingActivityManager extends CommonActivityManager {

    public static EmergencyTrainingActivityManager instance;

    public EmergencyTrainingActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.EmergencyTraining;
    }

    @Override
    protected void onAddOrUpdateConf(CommonActivityConf conf) {
        EmergencyTrainingActivityService.instance.checkActivityState(conf);
    }

    @Override
    protected CommonActivityConf createConf(ActivityBaseConf newConf) {
        return new EmergencyTrainingActivityConf();
    }

    public EmergencyTrainingActivityConf getCurrentConf() {
        for (CommonActivityConf conf : activityList) {
            if (conf.getBase().isValid()) {
                return (EmergencyTrainingActivityConf) conf;
            }
        }
        return null;
    }

    public EmergencyTrainingActivityConf getConfById(long activityId) {
        return (EmergencyTrainingActivityConf) activityConfMap.get(activityId);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameEnums.GameLanguage language) {
        return Lists.newArrayList();
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(UserInfo user) {
        return getValidActivityExhibitionItems(user.getId(), user.getLanguage());
    }

    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(long userId, GameEnums.GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<>();
        EmergencyTrainingActivityConf actConf = getCurrentConf();
        if (actConf == null) {
            return retList;
        }
        if (actConf.getBase().isVisible() && actConf.isLevelValid(userId)) {
            ActivityExhibitionItem item = actConf.getBase().toExhibitonItem(language);
            if (item != null) {
                long cureSoldiersEndTime = EmergencyTrainingArmyService.instance.calcCureSoldiersEndTime(userId, item.id);
                if (cureSoldiersEndTime > 0L) {
                    item.etCureSoldiersEndTime = (int) (cureSoldiersEndTime / Time.Second);
                }
                retList.add(item);
            }
        }
        return retList;
    }

    public void updateCureSoldierTime(long userId) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
        List<ActivityExhibitionItem> exhibitionItems = getValidActivityExhibitionItems(userId, user.getLanguage());
        for (ActivityExhibitionItem item : exhibitionItems) {
            CommonResponse.addUpdateView(userId, item);
        }
    }
}
