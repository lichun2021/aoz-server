package com.camelgames.doomsdayserver.legendwar;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.bean.legendwar.LegendWarFirstJoin;
import com.camelgames.doomsdayserver.bean.legendwar.LegendWarFreeJoin;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWarItemInfo;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.items.ItemService;

import java.util.List;

public class LegendService {

    public static LegendService instance;

    private GameStorageManager storageManager;

    public LegendService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createLegendWarFreeJoin(LegendWarFreeJoin free) {
        this.storageManager.create(free);
    }

    public void updateLegendWarFreeJoin(LegendWarFreeJoin free) {
        this.storageManager.update(free);
    }

    public LegendWarFreeJoin find(long warId, long userId) {
        List<LegendWarFreeJoin> list = this.storageManager.query(LegendWarFreeJoin.class, userId);
        for (LegendWarFreeJoin l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return null;
    }

    public void setFreeJoin(long warId, long userId, int newX, int newY) {
        boolean freeJoin = isFreeJoin(warId, userId);

        LegendWarFreeJoin join = this.find(warId, userId);
        if (join == null) {
            join = new LegendWarFreeJoin();
            join.setUserId(userId);
            join.setWarId(warId);
            join.setJoined(true);
            this.createLegendWarFreeJoin(join);
        } else {
            join.setJoined(true);
            this.updateLegendWarFreeJoin(join);
        }
        if (freeJoin) {
            return;
        }
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        if (ext.getLegendWarX() == newX && ext.getLegendWarY() == newY) {
            return;
        }
        int costMojo = ItemService.instance.costItemOrMojo(userId, GlobalType.itemLWTicket.id(), 0, 1);
        LegendWarService.instance.recordLog(userId, GlobalType.itemLWTicket.id(), 0, 1);
        LegendWarService.instance.recordUseItemLog(userId, GlobalType.itemLWTicket.id(), 0, 1, costMojo, 0, "ticket");
    }

    public boolean isFreeJoin(long warId, long userId) {
        LegendWarFreeJoin join = this.find(warId, userId);
        return join == null || !join.isJoined();
    }
    
    public int getJoinNum(long warId, long userId) {
        LegendWarFirstJoin first = this.findFirstJoin(warId, userId);
        if (first == null) {
            return 0;
        }
        return first.getJoinNum();
    }

    public void createLegendWarFirstJoin(LegendWarFirstJoin first) {
        this.storageManager.create(first);
    }

    public void updateLegendWarFirstJoin(LegendWarFirstJoin first) {
        this.storageManager.update(first);
    }

    public LegendWarFirstJoin findFirstJoin(long warId, long userId) {
        List<LegendWarFirstJoin> list = this.storageManager.query(LegendWarFirstJoin.class, userId);
        for (LegendWarFirstJoin l : list) {
            if (l.getWarId() == warId)
                return l;
        }
        return null;
    }

    public boolean isFirstJoin(long warId, long userId) {
        LegendWar war = LegendWarDataManager.instance.findWar(warId);
        LegendWarFirstJoin first = this.findFirstJoin(warId, userId);
        if (first == null) {
            first = new LegendWarFirstJoin();
            first.setUserId(userId);
            first.setWarId(warId);
            this.createLegendWarFirstJoin(first);
        }
        switch (war.getStatus()) {
        case Fight1:
            return !first.isJoined1();
        case Fight2:
            return !first.isJoined2();
        case Fight3:
            return !first.isJoined3();
        case Fight4:
            return !first.isJoined4();
        }
        return false;
    }

    public void setFirstJoin(long warId, long userId) {
        LegendWar war = LegendWarDataManager.instance.findWar(warId);
        LegendWarFirstJoin first = this.findFirstJoin(warId, userId);
        if (first == null) {
            first = new LegendWarFirstJoin();
            first.setUserId(userId);
            first.setWarId(warId);
            this.createLegendWarFirstJoin(first);
        }
        switch (war.getStatus()) {
        case Fight1:
            first.setJoined1(true);
            break;
        case Fight2:
            first.setJoined2(true);
            break;
        case Fight3:
            first.setJoined3(true);
            break;
        case Fight4:
            first.setJoined4(true);
            break;
        }
        this.updateLegendWarFirstJoin(first);
    }

    public void create(LegendWarItemInfo info) {
        this.storageManager.create(info);
    }

    public void update(LegendWarItemInfo info) {
        this.storageManager.update(info);
    }

    public List<LegendWarItemInfo> findItemInfos(long userId) {
        return this.storageManager.query(LegendWarItemInfo.class, userId);
    }

    public LegendWarItemInfo findItemInfo(long userId, long warId) {
        List<LegendWarItemInfo> infos = findItemInfos(userId);
        for (LegendWarItemInfo info : infos) {
            if (info.getWarId() == warId) {
                return info;
            }
        }
        return null;
    }

    public LegendWarItemInfo getOrCreateItemInfo(long userId, long warId) {
        LegendWarItemInfo info = findItemInfo(userId, warId);
        if (info == null) {
            info = new LegendWarItemInfo();
            info.setUserId(userId);
            info.setWarId(warId);
            LegendService.instance.create(info);
        }
        return info;
    }

}
