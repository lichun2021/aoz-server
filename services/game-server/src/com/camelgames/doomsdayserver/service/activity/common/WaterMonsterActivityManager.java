package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.WaterMonsterNodeInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.WaterMonsterActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.battle.NpcService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WaterMonsterNode;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;

public class WaterMonsterActivityManager extends ActivityManager {

    public static WaterMonsterActivityManager instance;

    public WaterMonsterActivityManager() {
        instance = this;
    }

    protected CopyOnWriteArrayList<WaterMonsterActivityConf> activityList = new CopyOnWriteArrayList<WaterMonsterActivityConf>();

    @Override
    public ActivityType getType() {
        return ActivityType.WaterMonster;
    }

    @Override
    public void checkStatus() {

    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        WaterMonsterActivityConf conf = new WaterMonsterActivityConf(newConf);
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
        WaterMonsterActivityConf removeConf = null;
        for (WaterMonsterActivityConf conf : activityList) {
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
        List<ActivityExhibitionItem> list = Lists.newArrayList();
        WaterMonsterActivityConf conf = getCurrentActivity();
        if (conf != null) {
            list.add(conf.getBase().toExhibitonItem(language));
        }
        return list;
    }

    protected void sendActivity(WaterMonsterActivityConf activity) {
        if (activity.isFinished() || !activity.getBase().isVisible())
            return;
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            ActivityExhibitionItem item = activity.getBase().toExhibitonItem(wu.getLanguage());
            if (item != null) {
                CommonResponse.addCreateView(userId, item);
            }
        }
    }

    protected void removeActivity(WaterMonsterActivityConf activity) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<WaterMonsterNodeInfo> infos = dbTool.findAll(WaterMonsterNodeInfo.class);
        for (WaterMonsterNodeInfo info : infos) {
            MapNode node = MapNodeManager.getInstance().getMapNodeRead(info.getNodeId());
            if (node.isNpc5()) {
                if (!node.isInBattle()) {
                    NpcService.instance.deleteWaterMonster((WaterMonsterNode) node);
                }
            } else {
                dbTool.delete(info);
            }
        }

        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activity.getBase().getId());
        }
    }

    public WaterMonsterActivityConf getCurrentActivity() {
        for (WaterMonsterActivityConf conf : activityList) {
            if (conf.isStarted() && !conf.isFinished())
                return conf;
        }
        return null;
    }

    public List<Reward> getKillReward(long activityId, int level) {
        WaterMonsterActivityConf currentAct = getSpecifyActConf(activityId);
        return currentAct != null && currentAct.getRewards().containsKey(level) ? currentAct.getRewards().get(level).getKillReward() : new ArrayList<Reward>();
    }

    public List<Reward> getDamageReward(long activityId, int level, long damageScore) {
        WaterMonsterActivityConf currentAct = getSpecifyActConf(activityId);
        return currentAct != null && currentAct.getRewards().containsKey(level) ? currentAct.getRewards().get(level).getDamageReward(damageScore) : new ArrayList<Reward>();
    }

    private WaterMonsterActivityConf getSpecifyActConf(long activityId) {
        for (WaterMonsterActivityConf temp : this.activityList) {
            if (temp.getId() == activityId) {
                return temp;
            }
        }
        return getCurrentActivity();
    }

}
