package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.bean.Npc6NodeInfo;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.Npc6ActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserNpc6Activity;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.common.Npc6ActivityManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.Npc6Node;
import com.camelgames.tools.Time;

public class Npc6ActivityService {

    public static Npc6ActivityService instance;

    protected GameStorageManager storageManager;

    public Npc6ActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(Npc6NodeInfo npc) {
        this.storageManager.create(npc);
    }

    public void delete(Npc6NodeInfo npc) {
        this.storageManager.delete(npc);
    }

    public Npc6NodeInfo getNpc6NodeInfo(long id) {
        return this.storageManager.get(Npc6NodeInfo.class, id);
    }

    public void create(UserNpc6Activity userNpc6Activity) {
        this.storageManager.create(userNpc6Activity);
    }

    public void update(UserNpc6Activity userNpc6Activity) {
        this.storageManager.update(userNpc6Activity);
        Npc6ActivityConf act = Npc6ActivityManager.instance.getActivityById(userNpc6Activity.getActivityId());
        if (act != null) {
            CommonResponse.getUpdate(userNpc6Activity.getUserId()).npc6TodayTimes = Math.max(0, act.getMaxTimes() - userNpc6Activity.getTodayTimes());
        } else {
            CommonResponse.getUpdate(userNpc6Activity.getUserId()).npc6TodayTimes = 0;
        }
    }

    public UserNpc6Activity getUserNpc6Activity(long userId, long activityId) {
        List<UserNpc6Activity> list = this.storageManager.query(UserNpc6Activity.class, userId);
        for (UserNpc6Activity l : list) {
            if (l.getActivityId() == activityId)
                return l;
        }
        return null;
    }

    public void processLogin(UserInfo user) {
        Npc6ActivityConf currentAct = Npc6ActivityManager.instance.getCurrentActivity();
        if (currentAct != null) {
            this.refreshUserNpc6Activity(user.getId(), currentAct.getId());
        }
    }

    public void refreshUserNpc6Activity(long userId, long activityId) {
        Npc6ActivityConf currentAct = Npc6ActivityManager.instance.getActivityById(activityId);
        if (currentAct == null)
            return;
        UserNpc6Activity info = this.getUserNpc6Activity(userId, currentAct.getId());
        if (info == null) {
            info = new UserNpc6Activity();
            info.setUserId(userId);
            info.setActivityId(currentAct.getId());
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            this.create(info);
        }
        if (!Time.isSameDay(Time.nowLong(), info.getLastAttackTime() * Time.Second)) {
            info.setTodayTimes(0);
            info.setLastAttackTime(Time.nowInt());
            this.update(info);
        }
    }

    public Npc6NodeInfo createNPC6NodeInfo(long nodeId, int gid, int level, long activityId) {
        Npc6NodeInfo npc = new Npc6NodeInfo();
        npc.setNodeId(nodeId);
        npc.setGid(gid);
        npc.setLevel(level);
        npc.setActivityId(activityId);
        this.create(npc);
        return npc;
    }

    public void deleteNPC6NodeInfo(Npc6Node node) {
        Npc6NodeInfo npc = getNpc6NodeInfo(node.getInfoId());
        if (npc != null)
            this.delete(npc);
        node.delete();
    }

    public Npc6Node createNPC6Node(long nodeId, int gid, int level, long infoId, long activityId) {
        Npc6Node node = new Npc6Node(nodeId, gid, level, infoId, activityId);
        node.create();
        return node;
    }

    public void finishActivity() {
        List<Npc6NodeInfo> list = GameStorageManager.getInstance().getDbTool().findAll(Npc6NodeInfo.class);
        for (Npc6NodeInfo npc : list) {
            MapNode node = MapNodeManager.getInstance().getMapNodeWrite(npc.getNodeId());
            if (node != null && node.isNpc6() && !node.isInBattle()) {
                node.delete();
            }
            this.storageManager.delete(npc);
        }
    }

    public boolean canStartAttackNpc6March(long userId, long activityId) {
        Npc6ActivityService.instance.refreshUserNpc6Activity(userId, activityId);
        Npc6ActivityConf currentAct = Npc6ActivityManager.instance.getActivityById(activityId);
        if (currentAct == null) {
            return false;
        }
        UserNpc6Activity info = Npc6ActivityService.instance.getUserNpc6Activity(userId, currentAct.getId());
        int leftCount = currentAct.getMaxTimes() - info.getTodayTimes();
        for (TroopInfo troopInfo : TroopService.instance.getTroopInfoList(userId)) {
            if (!TroopService.instance.isWithdraw(troopInfo) && troopInfo.getMarchType() == MarchType.attackNpc6) {
                leftCount--;
            }
        }
        return leftCount > 0;
    }

}
