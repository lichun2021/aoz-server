package com.camelgames.doomsdayserver.service;

import java.util.Map;

import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.WallInfo;
import com.camelgames.doomsdayserver.configs.BuildingConfManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.BurnToMoveCityEvent;
import com.camelgames.doomsdayserver.schedule.FinishWallBurnEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.CityNode;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;

public class WallService {
    public static WallService instance;
    private GameStorageManager storageManager;

    public WallService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public WallInfo createUserWallInfo(long uid) {
        WallInfo wall = new WallInfo();
        wall.setUserId(uid);
        wall.deltaHp(BuildingConfManager.getInstance().getWallHpByLv(0));
        storageManager.create(wall);
        return wall;
    }

    public void update(WallInfo wall) {
        storageManager.update(wall);
        UserInfo user = AccountService.instance.getUserInfo(wall.getUserId());
        CityService.instance.refreshUserEffects(user);
        CommonResponse.getMessage(wall.getUserId()).getUpdate().wall = ViewService.instance.createWallInfoView(wall.getUserId());
    }

    public void processLogin(UserInfo user) {
        WallInfo wallInfo = getWallInfo(user);
        if (!wallInfo.isFullHp() && !wallInfo.isRecovering() && !wallInfo.isBurning()) {
            wallInfo.startRecover();
            update(wallInfo);
        }
        LoggerService.debug("wall_info:" + wallInfo.getUserId() + " currenthp:" + wallInfo.getHp() + " burning:" + wallInfo.isBurning() + " recovering:" + wallInfo.isRecovering()
                + " finish_burn_time:" + wallInfo.getFinishBurnTime() + " start_burn_time:" + wallInfo.getStartBurnTime() + " start_recover_time:" + wallInfo.getStartRecoverTime());
    }

    public void create(WallInfo wall) {
        storageManager.create(wall);
    }

    public WallInfo getWallInfo(UserInfo user) {
        return getWallInfoByUid(user.getId());
    }

    public WallInfo getWallInfoByUid(long uid) {
        WallInfo wall = storageManager.getCross(WallInfo.class, uid);
        if (wall == null)
            wall = createUserWallInfo(uid);
        return wall;
    }

    public Map<Integer, Integer> getWallPuppet(UserInfo user) {
        WallInfo wall = getWallInfo(user);
        return wall.getPuppetMap();
    }

    public void burnToMove(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        WorldMapManager.instance.moveTo(user, CityMoveType.BurnToMove, null);
        WallInfo wall = getWallInfo(user);
        if (user.isDeadAccount()) {
            wall.resetHp(wall.maxHp() / 2);
        } else {
            wall.resetHp(wall.maxHp());
        }
        finishBurning(user.getId());
        LoggerService.debug("burn to move {}", userId);
    }

    public BurningBuild damage(UserInfo user) {
        WallInfo wall = getWallInfo(user);
        wall.damage();
        CityNode cityNode = (CityNode) MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
        cityNode.setBurning(true);
        cityNode.update();

        if (wall.getHp() == 0) {
            BurnToMoveCityEvent event = new BurnToMoveCityEvent(user.getId(), Time.nowInt() + 2);
            ScheduleEventManager.instance.submit(event);
        } else {
            FinishWallBurnEvent event = new FinishWallBurnEvent(user.getId(), wall.getFinishBurnTime());
            ScheduleEventManager.instance.submit(event);
        }

        this.update(wall);
        return BurningBuild.of(wall.getHp(), wall.maxHp(), wall.getFinishBurnTime() - wall.getStartBurnTime());
    }

    public void finishBurning(long uid) {
        UserInfo user = AccountService.instance.getUserInfo(uid);
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(uid);
        WallInfo wall = getWallInfo(user);
        wall.finishBurning();
        if (worldUser.isOnline()) {
            wall.startRecover();
        }
        update(wall);
        addWallHpLog(wall);
        MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(user.getCityNodeId());
        if (mapNode.isCity()) {
            CityNode cityNode = (CityNode) mapNode;
            cityNode.setBurning(false);
            cityNode.needSync();
            cityNode.update();
        }
    }

    public void upgradeWall(long uid, int lv) {
        WallInfo wall = getWallInfoByUid(uid);
        int prevLevelHp = BuildingConfManager.getInstance().getWallHpByLv(lv - 1);
        int levelHp = BuildingConfManager.getInstance().getWallHpByLv(lv);
        wall.deltaHp(levelHp - prevLevelHp);
        wall.setLevel(lv);
        update(wall);
        addWallHpLog(wall);
    }

    public void recoverHp(long uid, int hp) {
        WallInfo wall = getWallInfoByUid(uid);
        int recoverHp = Math.min(wall.maxHp() - wall.getHp(), hp);
        wall.deltaHp(recoverHp);
        update(wall);
        addWallHpLog(wall);
    }

    public void outfire(UserInfo user, boolean useMojo) {
        if (useMojo) {
            RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getWallOutfireMojo());
        }
        finishBurning(user.getId());
    }

    private void addWallHpLog(WallInfo wall) {
        try {
            RewardLog log = new RewardLog(wall.getHp(), 0, 0, String.valueOf(wall.isFullHp()), String.valueOf(wall.isBurning()));
            log.setLogName("wall_hp_recover");
            RequestContext.addRewardLog(wall.getUserId(), log);
        } catch (Exception e) {
            LoggerService.error("add wall hp recover log error");
        }
    }

}