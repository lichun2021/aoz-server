package com.camelgames.doomsdayserver.service;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.CheatResBuyer;
import com.camelgames.doomsdayserver.bean.CheatResSeller;
import com.camelgames.doomsdayserver.bean.TransferResLog;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class CheaterService {
    public static CheaterService instance;

    public CheaterService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public void create(CheatResSeller t) {
        this.storageManager.create(t);
    }

    public void delete(CheatResSeller t) {
        this.storageManager.delete(t);
    }

    public void update(CheatResSeller t) {
        this.storageManager.update(t);
    }

    public void create(CheatResBuyer t) {
        this.storageManager.create(t);
    }

    public void delete(CheatResBuyer t) {
        this.storageManager.delete(t);
    }

    public void update(CheatResBuyer t) {
        this.storageManager.update(t);
    }

    public void addTeleportLog(long userId) {
        CheatResSeller log = this.getDbTool(userId).findUniqueBy(CheatResSeller.class, "user_id", userId);
        if (log == null) {
            log = new CheatResSeller();
            this.getDbTool(userId).save(log);
        }
        if (!Time.isSameDay(Time.nowLong(), log.getAttackedTime() * 1000)) {
            log.setUserId(userId);
            log.setAttackedAfterTpCount(0);
            log.setAttackedTime(0);
            log.setIp(AccountExtService.instance.getUserIp(userId));
            log.setTeleportTime(Time.nowInt());
            log.setFood(0);
            log.setOil(0);
            log.setIron(0);
            log.setRareEarth(0);
            update(log);
        }
    }

    public boolean mayResTrade(long sellerId, List<Long> buyerIds) {
        CheatResSeller log = this.getDbTool(sellerId).findUniqueBy(CheatResSeller.class, "user_id", sellerId);
        if (log != null && (Time.nowInt() - log.getTeleportTime() < 600 || Time.nowInt() - log.getAttackedTime() < 600) && buyerIds.size() == 1) {
            long buyerId = buyerIds.get(0);
            UserInfo buyerUser = AccountService.instance.getUserInfo(buyerId);
            UserInfo sellerUser = AccountService.instance.getUserInfo(sellerId);
            double distance = MapNode.distance(buyerUser.getCityNodeId(), sellerUser.getCityNodeId());
            if (distance < 50) {
                return true;
            }
        }
        return false;
    }

    public void addSellerAttackedLog(long userId, Map<Integer, Integer> res) {
        CheatResSeller log = this.getDbTool(userId).findUniqueBy(CheatResSeller.class, "user_id", userId);
        if (log != null) {
            log.setAttackedAfterTpCount(log.getAttackedAfterTpCount() + 1);
            log.setAttackedTime(Time.nowInt());
            log.setFood(log.getFood() + (res.containsKey(GlobalType.food.id()) ? res.get(GlobalType.food.getId()) : 0));
            log.setOil(log.getOil() + (res.containsKey(GlobalType.oil.id()) ? res.get(GlobalType.oil.getId()) : 0));
            log.setIron(log.getIron() + (res.containsKey(GlobalType.iron.id()) ? res.get(GlobalType.iron.getId()) : 0));
            log.setRareEarth(log.getRareEarth() + (res.containsKey(GlobalType.rareEarth.id()) ? res.get(GlobalType.rareEarth.getId()) : 0));
            update(log);
        }
    }

    public void addBuyerAttackLog(long userId, long targetUserId, Map<Integer, Integer> res) {
        CheatResSeller sellerLog = this.getDbTool(targetUserId).findUniqueBy(CheatResSeller.class, "user_id", targetUserId);
        if (sellerLog != null) {
            List<CheatResBuyer> list = this.getDbTool(userId).findBy(CheatResBuyer.class, new String[] { "user_id", "target_user_id" }, new Object[] { userId, targetUserId });
            CheatResBuyer buyerLog = null;
            if (!list.isEmpty()) {
                buyerLog = list.get(0);
            }
            if (buyerLog == null) {
                buyerLog = new CheatResBuyer();
                buyerLog.setUserId(userId);
                buyerLog.setTargetUserId(targetUserId);
                buyerLog.setFirstAttackTime(Time.nowInt());
                buyerLog.setNodeId(AccountService.instance.getUserInfo(targetUserId).getCityNodeId());
                this.getDbTool(userId).save(buyerLog);
            }
            buyerLog.setFood(buyerLog.getFood() + (res.containsKey(GlobalType.food.id()) ? res.get(GlobalType.food.getId()) : 0));
            buyerLog.setOil(buyerLog.getOil() + (res.containsKey(GlobalType.oil.id()) ? res.get(GlobalType.oil.getId()) : 0));
            buyerLog.setIron(buyerLog.getIron() + (res.containsKey(GlobalType.iron.id()) ? res.get(GlobalType.iron.getId()) : 0));
            buyerLog.setRareEarth(buyerLog.getRareEarth() + (res.containsKey(GlobalType.rareEarth.id()) ? res.get(GlobalType.rareEarth.getId()) : 0));
            this.getDbTool(userId).update(buyerLog);

        }
    }

    public void addTransferResLog(long userId, long fromUserId, String method, Map<Integer, Integer> res) {
        SimpleDateFormat sdf = new SimpleDateFormat("yyMMdd");
        String dateStr = sdf.format(new Date());
        List<TransferResLog> list = this.getDbTool(userId).findBy(TransferResLog.class, new String[] { "user_id", "from_user_id", "method", "date" }, new Object[] { userId, fromUserId, method, dateStr });
        TransferResLog log = null;
        if (!list.isEmpty()) {
            log = list.get(0);
        }
        if (log == null) {
            log = new TransferResLog();
            log.setUserId(userId);
            log.setFromUserId(fromUserId);
            log.setMethod(method);
            log.setDate(dateStr);
            this.getDbTool(userId).save(log);
        }
        log.setFood(log.getFood() + (res.containsKey(GlobalType.food.id()) ? res.get(GlobalType.food.getId()) : 0));
        log.setOil(log.getOil() + (res.containsKey(GlobalType.oil.id()) ? res.get(GlobalType.oil.getId()) : 0));
        log.setIron(log.getIron() + (res.containsKey(GlobalType.iron.id()) ? res.get(GlobalType.iron.getId()) : 0));
        log.setRareEarth(log.getRareEarth() + (res.containsKey(GlobalType.rareEarth.id()) ? res.get(GlobalType.rareEarth.getId()) : 0));
        this.getDbTool(userId).update(log);
    }

    public JdbcDBTool getDbTool(long userId) {
        return GameStorageManager.getInstance().getDbToolByUserId(userId);
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void addScriptCheater(final long userId) {
        ScheduleEventManager.instance.submitOnCommit(new ScheduleEvent() {
            @Override
            public void exec() {
                boolean exist = CheaterService.this.getDbTool(userId).getJdbcTemplate().queryForInt("select count(1) from script_cheater where user_id=?", new Object[] { userId }) > 0;
                if (!exist) {
                    CheaterService.this.getDbTool(userId).getJdbcTemplate().update("insert into script_cheater(user_id,time,count) value(?,?,0)", new Object[] { userId, Time.nowLong() });
                } else {
                    CheaterService.this.getDbTool(userId).getJdbcTemplate().update("update script_cheater set time=?, count=count+1 where user_id=?", new Object[] { Time.nowLong(), userId });
                }
            }
        });
    }
}