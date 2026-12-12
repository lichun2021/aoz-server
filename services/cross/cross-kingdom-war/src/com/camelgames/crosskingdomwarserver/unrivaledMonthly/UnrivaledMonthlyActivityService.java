package com.camelgames.crosskingdomwarserver.unrivaledMonthly;

import com.camelgames.crosskingdomwarserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCrew;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRank;
import com.camelgames.doomsdayserver.unrivaledMonthly.centerdb.UnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.unrivaledMonthly.centerdb.UnrivaledMonthlyRecord;
import com.camelgames.doomsdayserver.unrivaledMonthly.centerdb.UnrivaledMonthlyUser;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.EntryObject;

import java.util.List;
import java.util.Map;

public class UnrivaledMonthlyActivityService {
    public static UnrivaledMonthlyActivityService instance;
    protected GameStorageManager storageManager;
    public UnrivaledMonthlyActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    public void createEntryObject(EntryObject object) {
        getStorageManager().create(object);
    }

    public void updateEntryObject(EntryObject object) {
        getStorageManager().update(object);
    }

    public UnrivaledMonthlyUser getUnrivaledMonthlyActivityUser(long userId) {
        return getStorageManager().get(UnrivaledMonthlyUser.class, userId);
    }

    public UnrivaledMonthlyRecord findRecord(long userId, long activityId) {
        List<UnrivaledMonthlyRecord> records = getStorageManager().query(UnrivaledMonthlyRecord.class, userId);
        for (UnrivaledMonthlyRecord record : records) {
            if (record.getActivityId() == activityId) {
                return record;
            }
        }
        return null;
    }

    public UnrivaledMonthlyActivity findActivity(long activityId, long serverId) {
        List<UnrivaledMonthlyActivity> activities = getStorageManager().query(UnrivaledMonthlyActivity.class, activityId);
        for (UnrivaledMonthlyActivity activity : activities) {
            if (activity.getServerId() == serverId) {
                return activity;
            }
        }
        return null;
    }
    public void initActivityData(UnrivaledMonthlyActivityConf conf, List<Integer> serverIds) {
        Map<Integer, Integer> serverGroupMap = conf.getServerGroupMap();
        for (Integer serverId : serverIds) {
            if (serverGroupMap.keySet().contains(serverId)) {
                UnrivaledMonthlyActivity activity = findActivity(conf.getId(), serverId);
                if (activity == null) {
                    activity = new UnrivaledMonthlyActivity();
                    activity.setActivityId(conf.getId());
                    activity.setServerId(serverId);
                    activity.setGroupId(serverGroupMap.get(serverId));
                    activity.setRankReward(false);
                    getStorageManager().create(activity);
                }
            }
        }
    }

    public void updateUserCrossData(ViewUnrivaledMonthlyActivityRank view, long activityId, int groupId) {
        updateCrossUser(view.user);
        updateUserRecord(view.user.id, activityId, groupId, view.user.commnRankScore.intValue(), view.crew);
    }

    private void updateCrossUser(ViewUserSimple view) {
        UnrivaledMonthlyUser crossUser = getUnrivaledMonthlyActivityUser(view.id);
        if (crossUser == null) {
            crossUser = new UnrivaledMonthlyUser();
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

    private void updateUserRecord(long userId, long activityId, int groupId, int score, ViewUnrivaledMonthlyActivityCrew viewCrew) {
        UnrivaledMonthlyRecord record = findRecord(userId, activityId);
        if (record == null) {
            record = new UnrivaledMonthlyRecord();
            record.setUserId(userId);
            record.setActivityId(activityId);
            record.setGroupId(groupId);
            record.setRankScore(score);
            fillCrew(viewCrew, record);
            createEntryObject(record);
        } else {
            if (score >= record.getRankScore()) {
                record.setRankScore(score);
                fillCrew(viewCrew, record);
                updateEntryObject(record);
            }
        }
    }

    private void fillCrew(ViewUnrivaledMonthlyActivityCrew viewCrew, UnrivaledMonthlyRecord record) {
        record.setHero1Gid(viewCrew.hero1Gid);
        record.setHero1SkinGid(viewCrew.hero1SkinGid);
        record.setHero2Gid(viewCrew.hero2Gid);
        record.setHero2SkinGid(viewCrew.hero2SkinGid);
        record.setHero3Gid(viewCrew.hero3Gid);
        record.setHero3SkinGid(viewCrew.hero3SkinGid);
        record.setHero4Gid(viewCrew.hero4Gid);
        record.setHero4SkinGid(viewCrew.hero4SkinGid);
    }

}
