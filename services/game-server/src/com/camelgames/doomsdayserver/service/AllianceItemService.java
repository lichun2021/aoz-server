package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceItem;
import com.camelgames.doomsdayserver.bean.AllianceItemTarget;
import com.camelgames.doomsdayserver.bean.AllianceItemTip;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

public class AllianceItemService {

    public static AllianceItemService instance;

    private GameStorageManager storageManager;

    public AllianceItemService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(AllianceItem item) {
        storageManager.update(item);
    }

    public void create(AllianceItem item) {
        storageManager.create(item);
    }

    public void delete(AllianceItem item) {
        storageManager.delete(item);
    }

    public List<AllianceItem> findByOwnerId(long allianceId) {
        return this.storageManager.query(AllianceItem.class, allianceId);
    }

    public AllianceItem find(long allianceId, int gid, int level) {
        for (AllianceItem temp : findByOwnerId(allianceId)) {
            if (temp.getGid() == gid && temp.getLevel() == level) {
                return temp;
            }
        }
        return null;
    }

    public void deltaAllianceItem(long allianceId, int gid, int level, int count) {
        AllianceItem item = find(allianceId, gid, level);
        if (item == null) {
            item = new AllianceItem();
            item.setAllianceId(allianceId);
            item.setGid(gid);
            item.setLevel(level);
            item.setCount(count);
            create(item);
        } else {
            item.setCount(item.getCount() + count);
        }

        if (item.getCount() == 0) {
            delete(item);
        } else {
            update(item);
        }
    }

    public void hasEnough(long allianceId, int gid, int level, int num) {
        AllianceItem item = find(allianceId, gid, level);
        int curCount = item == null ? 0 : item.getCount();
        Assertion.isTrue(curCount >= num, RPCErrorType.ErrorAllianceItemSellOut, "alliance %d item %d,%d count must bigger than one", allianceId, gid, level);
    }

    public void dismissAlliance(long allianceId) {
        List<AllianceItem> items = findByOwnerId(allianceId);
        for (AllianceItem item : items) {
            this.delete(item);
        }
    }
    
    public void increaseTarget(long allianceId, int gid, int level, int count) {
        if (allianceId == AllianceInfo.NO_ALLIANCE)
            return;
        AllianceItemTarget target = this.findTarget(allianceId, gid, level);
        if (target == null) {
            target = new AllianceItemTarget();
            target.setAllianceId(allianceId);
            target.setGid(gid);
            target.setLevel(level);
            target.changeCount(count);
            this.create(target);
        } else {
            target.changeCount(count);
            this.update(target);
        }

        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            AllianceItemTip tip = this.findTip(allianceId, member.getUserId(), gid, level);
            if (member.getRank() >= ConstantConfig.alliance_member_rank4) {
                if (tip == null) {
                    tip = new AllianceItemTip();
                    tip.setAllianceId(allianceId);
                    tip.setUserId(member.getUserId());
                    tip.setGid(gid);
                    tip.setLevel(level);
                    tip.changeCount(count);
                    this.createTip(tip);
                } else {
                    tip.changeCount(count);
                    this.updateTip(tip);
                }
            } else {
                if (tip != null) {
                    this.deleteTip(tip);
                }
            }
            tryUpdateAlliShopTarget(allianceId, member.getUserId());
        }
    }
    
    public void createTip(AllianceItemTip tip) {
        this.storageManager.create(tip);
    }

    public void updateTip(AllianceItemTip tip) {
        this.storageManager.update(tip);
    }

    public void deleteTip(AllianceItemTip tip) {
        this.storageManager.delete(tip);
    }
    
    
    public AllianceItemTip findTip(long allianceId, long userId, int gid, int level) {
        List<AllianceItemTip> tips = this.findTips(allianceId, userId);
        for (AllianceItemTip tip : tips) {
            if (tip.getGid() == gid && tip.getLevel() == level) {
                return tip;
            }
        }
        return null;
    }
    
    public List<AllianceItemTip> findTips(long allianceId, long userId) {
        List<AllianceItemTip> list = Lists.newArrayList();
        List<AllianceItemTip> tips = this.storageManager.query(AllianceItemTip.class, allianceId);
        for (AllianceItemTip tip : tips) {
            if (tip.getUserId() == userId) {
                list.add(tip);
            }
        }
        return list;
    }

    public AllianceItemTarget findTarget(long allianceId, int gid, int level) {
        List<AllianceItemTarget> list = this.findTargets(allianceId);
        for (AllianceItemTarget l : list) {
            if (l.getGid() == gid && l.getLevel() == level) {
                return l;
            }
        }
        return null;
    }
    
    public List<AllianceItemTarget> findTargets(long allianceId) {
        return this.storageManager.query(AllianceItemTarget.class, allianceId);
    }
    
    public void tryUpdateAlliShopTarget(long allianceId, long userId) {
        CommonResponse.getUpdate(userId).alliShopTarget = getTargetNum(allianceId, userId);
    }
    
    public int getTarget(long allianceId, int gid, int level) {
        AllianceItemTarget target = this.findTarget(allianceId, gid, level);
        return target == null ? 0 : target.getCount();
    }
    
    public int getTargetNum(long allianceId, long userId) {
        if (allianceId != AllianceInfo.NO_ALLIANCE && AllianceService.instance.isAllianceLeader(userId)) {
            List<AllianceItemTip> tips = this.findTips(allianceId, userId);
            return tips.isEmpty() ? 0 : 1;
        }
        return 0;
    }
    
    
    public void create(AllianceItemTarget target) {
        this.storageManager.create(target);
    }

    public void update(AllianceItemTarget target) {
        this.storageManager.update(target);
    }

    public void delete(AllianceItemTarget target) {
        this.storageManager.delete(target);
    }
    
    public void clearTip(long userId, long allianceId) {
        List<AllianceItemTip> tips = this.findTips(allianceId, userId);
        for (AllianceItemTip tip : tips) {
            this.deleteTip(tip);
        }
        CommonResponse.getUpdate(userId).alliShopTarget = 0;
    }
    
    public void decreaseTarget(long allianceId, int gid, int level, int count) {
        AllianceItemTarget target = this.findTarget(allianceId, gid, level);
        if (target != null) {
            target.changeCount(-count);
            if (target.getCount() > 0) {
                this.update(target);
            } else {
                this.delete(target);
            }
        }
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
        for (AllianceMember member : members) {
            AllianceItemTip tip = this.findTip(allianceId, member.getUserId(), gid, level);
            if (tip != null) {
                tip.changeCount(-count);
                if (tip.getCount() > 0) {
                    this.updateTip(tip);
                } else {
                    this.deleteTip(tip);
                }
            }
            tryUpdateAlliShopTarget(allianceId, member.getUserId());
        }
    }
}
