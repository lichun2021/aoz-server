package com.camelgames.crosskingdomwarserver.giveflower;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerActivity;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUser;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerRecord;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUserScore;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.Map;

public class GiveFlowerActivityService {
    public static GiveFlowerActivityService instance;
    protected GameStorageManager storageManager;
    public GiveFlowerActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new ProcessGiveFlowerRecordEvent(), Time.Minute, Time.Second / 2);
        ScheduleEventManager.instance.submitWithFixedDelay(new DeleteExpireGiveFlowerRecordEvent(), Time.Minute, Time.Minute);
    }

    public GiveFlowerActivity findActivity(long activityId, long serverId) {
        List<GiveFlowerActivity> activities = getStorageManager().query(GiveFlowerActivity.class, activityId);
        for (GiveFlowerActivity activity : activities) {
            if (activity.getServerId() == serverId) {
                return activity;
            }
        }
        return null;
    }

    public void createEntryObject(EntryObject object) {
        getStorageManager().create(object);
    }

    public void updateEntryObject(EntryObject object) {
        getStorageManager().update(object);
    }

    public GiveFlowerUser getGiveFlowerUser(long userId) {
        return this.getStorageManager().get(GiveFlowerUser.class, userId);
    }

    public GiveFlowerUserScore getGiveFlowerUserScore(long userId, long activityId) {
        List<GiveFlowerUserScore> userList = this.getStorageManager().query(GiveFlowerUserScore.class, userId);
        for (GiveFlowerUserScore userScore : userList) {
            if (userScore.getActivityId() == activityId) {
                return userScore;
            }
        }
        return null;
    }

    public void updateCrossUser(ViewUserSimple view) {
        GiveFlowerUser crossUser = getGiveFlowerUser(view.id);
        if (crossUser == null) {
            crossUser = new GiveFlowerUser();
            crossUser.setId(view.id);
            crossUser.setName(view.name);
            crossUser.setSystemIcon(view.icon);
            crossUser.setCustomIcon(view.customIcon);
            crossUser.setServerId(view.serverId);
            crossUser.setIconBox(view.iconBox);
            if (view.allianceFullName != null) {
                crossUser.setAllianceName(view.allianceFullName);
            }
            if (view.allianceShortName != null) {
                crossUser.setAllianceShortName(view.allianceShortName);
            }
            createEntryObject(crossUser);
        } else {
            crossUser.setName(view.name);
            crossUser.setSystemIcon(view.icon);
            crossUser.setCustomIcon(view.customIcon);
            crossUser.setServerId(view.serverId);
            crossUser.setIconBox(view.iconBox);
            if (view.allianceFullName != null) {
                crossUser.setAllianceName(view.allianceFullName);
            }
            if (view.allianceShortName != null) {
                crossUser.setAllianceShortName(view.allianceShortName);
            }
            updateEntryObject(crossUser);
        }
    }

    public void initActivityData(FifthAnniversaryGiveFlowerConf conf, List<Integer> serverIds) {
        Map<Integer, Integer> serverGroupMap = conf.getServerGroup();
        for (Integer serverId : serverIds) {
            if (serverGroupMap.keySet().contains(serverId)) {
                GiveFlowerActivity activity = findActivity(conf.id(), serverId);
                if (activity == null) {
                    activity = new GiveFlowerActivity();
                    activity.setActivityId(conf.id());
                    activity.setServerId(serverId);
                    activity.setGroupId(serverGroupMap.get(serverId));
                    activity.setRankReward(false);
                    getStorageManager().create(activity);
                }
            }
        }
    }

    public List<GiveFlowerRecord> queryUnprocessedRecord(long activityId) {
        String sql = "select * from " + GiveFlowerRecord.EntryTableName + " where activity_id=? and processed = 0 limit 1000;";
        return this.getStorageManager().getMysqlStorageProvider().getDbTool().queryList(sql, GiveFlowerRecord.class, new Object[] {activityId});
    }
}
