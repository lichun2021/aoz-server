package com.camelgames.doomsdayserver.royalwar;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStagePassOut;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarFirstJoin;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItem;
import com.camelgames.doomsdayserver.bean.royalwar.RoyalWarItemBuy;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConstantConf;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarFlagUser;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWRank;
import com.camelgames.doomsdayserver.royalwar.view.ViewRoyalWarItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;

import java.util.List;

public class RoyalService {

    public static RoyalService instance = new RoyalService();

    public GameStorageManager getStorageManager() {
        return AccountService.instance.getStorageManager();
    }

    public int getJoinFightCount(long warId, long userId) {
        RoyalWarFirstJoin first = this.findFirstJoin(warId, userId);
        return first == null ? 0 : first.getJoinFightCount();
    }

    public boolean isFirstJoin(RoyalWar war, long userId) {
        RoyalWarFirstJoin first = this.findFirstJoin(war.getId(), userId);
        if (first == null) {
            return true;
        }
        return first.isFirstJoin(war.getStatus());
    }

    public RoyalWarFirstJoin findFirstJoin(long warId, long userId) {
        List<RoyalWarFirstJoin> list = this.getStorageManager().query(RoyalWarFirstJoin.class, userId);
        for (RoyalWarFirstJoin l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return null;
    }

    public int getJoinMojo(long warId, long userId) {
        RoyalWarFirstJoin first = this.findFirstJoin(warId, userId);
        if (first == null) {
            return 0;
        } else {
            RoyalWarConstantConf constantConf = ConfigManager.getInstance().getRoyalWarConstantConf();
            int joinFightCount = first.getJoinFightCount();
            List<Integer> tickets = constantConf.getTicket();
            if (joinFightCount >= tickets.size()) {
                return -1;
            } else {
                return tickets.get(joinFightCount);
            }
        }
    }

    public int getJoinFightStageStates(RoyalWar war, long userId) {
        RoyalWarFirstJoin first = this.findFirstJoin(war.getId(), userId);
        if (first == null) {
            return 0;
        }

        RoyalWarFlagUser flagUser = RoyalWarDbToolManager.instance.findRoyalWarFlagUser(war.getId(), userId);
        if (flagUser == null) {
            return 0;
        }

        RoyalWarStagePassOut out = RoyalWarStagePassOut.NotJoin;
        if (RoyalWarStatus.inFight1Status(war.getStatus())) {
            out = flagUser.getFight1StagePassOut();
        } else if (RoyalWarStatus.inFight2Status(war.getStatus())) {
            out = flagUser.getFight2StagePassOut();
        } else if (RoyalWarStatus.inFight3Status(war.getStatus())) {
            out = flagUser.getFight3StagePassOut();
        }
        return out.id();
    }

    public void refreshUserRoyalWarAct(long userId, long actId) {
//        UserRoyalWarAct userRoyaleWarAct = findUserRoyaleWarAct(userId, actId);
//        if (userRoyaleWarAct == null) {
//            userRoyaleWarAct = new UserRoyaleWarAct();
//            userRoyaleWarAct.setUserId(userId);
//            userRoyaleWarAct.setActId(actId);
//            this.createUserRWAct(userRoyaleWarAct);
//        }
    }

    public void setFirstJoin(long warId, long userId) {
        RoyalWar war = RoyalWarDataManager.instance.findWar(warId);
        RoyalWarFirstJoin first = this.findFirstJoin(warId, userId);
        if (first == null) {
            first = new RoyalWarFirstJoin();
            first.setUserId(userId);
            first.setWarId(warId);
            this.createRoyalWarFirstJoin(first);
        }
        first.setFirstJoin(war.getStatus());
        this.updateRoyalWarFirstJoin(first);
    }

    public void createRoyalWarFirstJoin(RoyalWarFirstJoin firstJoin) {
        this.getStorageManager().create(firstJoin);
    }

    public void updateRoyalWarFirstJoin(RoyalWarFirstJoin firstJoin) {
        this.getStorageManager().update(firstJoin);
    }

    public RoyalWarItemBuy getOrCreateItemBuy(long warId, long userId) {
        RoyalWarItemBuy buy = this.findItemBuy(warId, userId);
        if (buy == null) {
            buy = new RoyalWarItemBuy();
            buy.setUserId(userId);
            buy.setWarId(warId);
            this.create(buy);
        }
        return buy;
    }

    public void create(RoyalWarItemBuy buy) {
        this.getStorageManager().create(buy);
        updateRoyalItem(buy.getUserId());
    }

    public void update(RoyalWarItemBuy buy) {
        this.getStorageManager().update(buy);
        updateRoyalItem(buy.getUserId());
    }

    public RoyalWarItemBuy findItemBuy(long warId, long userId) {
        List<RoyalWarItemBuy> list = this.getStorageManager().query(RoyalWarItemBuy.class, userId);
        for (RoyalWarItemBuy l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return null;
    }

    public List<RoyalWarItem> findItems(long userId) {
        return this.getStorageManager().query(RoyalWarItem.class, userId);
    }

    public RoyalWarItem findItem(long userId, int gid) {
        List<RoyalWarItem> items = this.findItems(userId);
        for (RoyalWarItem item : items) {
            if (item.getGid() == gid) {
                return item;
            }
        }
        return null;
    }

    public void create(RoyalWarItem item) {
        this.getStorageManager().create(item);
        updateRoyalItem(item.getUserId());
    }

    public void update(RoyalWarItem item) {
        this.getStorageManager().update(item);
        updateRoyalItem(item.getUserId());
    }

    public void delete(RoyalWarItem item) {
        this.getStorageManager().delete(item);
        updateRoyalItem(item.getUserId());
    }

    public void updateRoyalItem(long userId) {
        RoyalWar war = RoyalWarService.instance.getCurrentWar();
        if (war == null) {
            return;
        }
        List<RoyalWarItem> items = RoyalService.instance.findItems(userId);
        List<ViewRoyalWarItem> rwItems = Lists.newArrayList();
        for (RoyalWarItem item : items) {
            rwItems.add(item.toView());
        }
        CommonResponse.getUpdate(userId).rwItems = rwItems;
        RoyalWarItemBuy itemBuy = RoyalService.instance.getOrCreateItemBuy(war.getId(), userId);
        List<ViewRoyalWarItem> rwItemBuy = Lists.newArrayList();
        for (int gid : itemBuy.getItemBuy().keySet()) {
            ViewRoyalWarItem view = new ViewRoyalWarItem();
            view.gid = gid;
            view.buyCount = itemBuy.getItemBuy().get(gid);
            rwItemBuy.add(view);
        }
        CommonResponse.getUpdate(userId).rwItemBuy = rwItemBuy;
        List<ViewRoyalWarItem> rwItemUse = Lists.newArrayList();
        for (int gid : itemBuy.getItemUse().keySet()) {
            ViewRoyalWarItem view = new ViewRoyalWarItem();
            view.gid = gid;
            view.useCount = itemBuy.getItemUseCount(gid);
            rwItemUse.add(view);
        }
        CommonResponse.getUpdate(userId).rwItemUse = rwItemUse;
    }

    public ViewRWRank getTotalRank(long warId, long userId) {
        ViewRWRank rank = new ViewRWRank();
        rank.ranks = RoyalWarDataManager.instance.getTotalRank(warId, 100);
        rank.myRank = RoyalWarDataManager.instance.getTotalRank(warId, userId);
        return rank;
    }

    public ViewRWRank getFightRank(long warId, int fight, long userId) {
        ViewRWRank rank = new ViewRWRank();
        rank.ranks = RoyalWarDataManager.instance.getFightRank(warId, fight, 100);
        rank.myRank = RoyalWarDataManager.instance.getFightRank(warId, fight, userId);
        return rank;
    }
    
    public List<Long> queryRoyalWarItemBuyList(long warId) {
        JdbcDBTool jdbTool = this.getStorageManager().getMysqlStorageProvider().getDbTool();
        return jdbTool.getJdbcTemplate().queryForList("select user_id from " + RoyalWarItemBuy.EntryTableName + " where war_id = " + warId, Long.class);
    }
}

