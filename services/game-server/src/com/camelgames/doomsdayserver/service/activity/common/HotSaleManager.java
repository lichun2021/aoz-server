package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserHotSaleInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHotSaleItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.RefreshHotSaleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class HotSaleManager extends ActivityManager {
    public static HotSaleManager instance;
    private boolean changed = false;
    volatile List<HotSaleConf> itemList = new ArrayList<HotSaleConf>();
    GameStorageManager storageManager;
    volatile Map<Long, ActivityBaseConf> activityConfs = Maps.newConcurrentMap();
    int lastSyncTime = Time.nowInt();

    public HotSaleManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.HotSale;
    }

    @Override
    public void checkStatus() {
        if (changed) {
            updateConf();
        }
    }
    
    public void forceUpdate() {
        changed = true;
    }


    private void updateConf() {
        Map<Long, ActivityBaseConf> activityConfs = Maps.newConcurrentMap();

        ArrayList<HotSaleConf> itemList = new ArrayList<HotSaleConf>();
        int timeNow = Time.nowInt();
        for (ActivityBaseConf activityConf : ActivityConfManager.instance.getActivityConfMap().values()) {
            if (activityConf.getType() != this.getType() || !activityConf.isEnable() || !activityConf.isVisible()
                    || activityConf.getStatus() != com.camelgames.doomsdayserver.GameEnums.ActivityStatus.Valid) {
                continue;
            }
            activityConfs.put(activityConf.getId(), activityConf);
            Element root = activityConf.getXml().getRootElement().element("shop");
            Sheet sheet = null;
            try {
                sheet = Sheet.create(root);
            } catch (Exception e) {
                LoggerService.error(root.asXML(), e);
            }
            if (timeNow < activityConf.getBeginTime()) {
                ScheduleEventManager.instance.submit(new RefreshHotSaleEvent(activityConf.getId(), (activityConf.getBeginTime() - timeNow) * 1000L + 1));
            } else if (timeNow <= activityConf.getEndTime()) {
                for (Row row : sheet.rows) {
                    itemList.add(new HotSaleConf(activityConf.getId(), activityConf.getEndTime(), row));
                }
            }
        }
        Map<Long, ActivityBaseConf> oldConfs = this.activityConfs;
        this.activityConfs = activityConfs;
        this.itemList = itemList;
        syncView(oldConfs, activityConfs);
        changed = false;
    }

    private void syncView(Map<Long, ActivityBaseConf> oldConfs, Map<Long, ActivityBaseConf> newConfs) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            for (Long activityId : newConfs.keySet()) {
                ActivityBaseConf conf = newConfs.get(activityId);
                if (!conf.isVisible()) {
                    continue;
                }
                ActivityExhibitionItem item = conf.toExhibitonItem(wu.getLanguage());
                if (item != null) {
                    if (oldConfs.containsKey(activityId)) {
                        if (conf.getEndTime() > lastSyncTime && conf.getEndTime() < Time.nowInt()) {
                            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, conf.getId());
                        } else {
                            CommonResponse.addUpdateView(userId, item);
                        }
                    } else {
                        CommonResponse.addCreateView(userId, item);
                    }
                }
            }
            for (Long activityId : oldConfs.keySet()) {
                if (!newConfs.containsKey(activityId)) {
                    CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, activityId);
                }
            }

            if (oldConfs.size() > 0 && newConfs.size() == 0) {
                CommonResponse.getMessage(userId).getUpdate().hasHotSale = 0;
            } else if (oldConfs.size() == 0 && newConfs.size() > 0) {
                int isShow = 0;
                for (ActivityBaseConf conf : newConfs.values()) {
                    if (conf.isValid() && conf.isVisible()) {
                        isShow = 1;
                        break;
                    }
                }
                CommonResponse.getMessage(userId).getUpdate().hasHotSale = isShow;
            }
        }
        this.lastSyncTime = Time.nowInt();
    }

    @Override
    public boolean addActivityConf(ActivityBaseConf newConf) {
        changed = true;
        return true;
    }

    @Override
    public boolean removeActivityConf(long activityConfId) {
        changed = true;
        return true;
    }

    @Override
    public boolean updateActivityConf(ActivityBaseConf newConf) {
        changed = true;
        return true;
    }

    @Override
    public int getActivityLeftProcess(long userId, long activityId) {
        List<UserHotSaleInfo> items = storageManager.query(UserHotSaleInfo.class, userId);
        if (items.isEmpty()) {
            LoggerService.debug("UserHotSaleInfo data is empty:uid:{}, activityId:{}", userId, activityId);
            return itemList.size();
        }

        Map<Integer, UserHotSaleInfo> userHotSaleInfoMap = Maps.newHashMap();
        for (UserHotSaleInfo info : items) {
            userHotSaleInfoMap.put(info.getItemId(), info);
        }

        int allNum = 0;
        int getedNum = 0;
        for (HotSaleConf conf : itemList) {
            UserHotSaleInfo info = userHotSaleInfoMap.get(conf.getItemId());
            if (info != null) {
                getedNum += info.getBoughtCount();
                allNum += conf.getMaxCount();
            } else {
                allNum += conf.getMaxCount();
            }
        }
        return allNum - getedNum > 0 ? allNum - getedNum : GameEnums.ActivityLeftProcessValue.NoLeft.id();
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        for (ActivityBaseConf conf : activityConfs.values()) {
            if (conf.isValid() && conf.isVisible()) {
                ActivityExhibitionItem item = conf.toExhibitonItem(language);
                if (item != null) {
                    retList.add(item);
                }
            }
        }
        return retList;
    }

//    public List<ActivityBaseConf> getTickerConfList(long userId) {
//        UserInfo user = AccountService.instance.getUserInfo(userId);
//        List<ActivityBaseConf> list = Lists.newArrayList();
//        for (ActivityBaseConf conf : activityConfs.values()) {
//            if (conf.getTickerIds().isEmpty()) {
//                continue;
//            }
//            if (conf.isValid() && conf.isVisible()) {
//                ActivityExhibitionItem item = conf.toExhibitonItem(user.getLanguage());
//                if (item != null) {
//                    list.add(conf);
//                }
//            }
//        }
//        return list;
//    }

    public HotSaleConf getConf(long activityId, int itemId) {
        for (HotSaleConf conf : itemList) {
            if (conf.getItemId() == itemId && conf.getActivityId() == activityId) {
                return conf;
            }
        }
        return null;
    }

    public static class HotSaleConf {
        long activityId;
        int gid;
        int level;
        int count;
        int expireTime;
        int maxCount;
        int originalPrice;
        int price;
        int itemId;
        int minLvl = -1;
        int maxLvl = -1;
        int specialItem = 0;

        public HotSaleConf(long activityId, int expireTime, Row row) {
            this.activityId = activityId;
            this.expireTime = expireTime;
            Reward reward = RewardUtil.from(row.getString("item")).get(0);
            this.gid = reward.getId();
            this.level = ConfUtil.getDataLevel(reward.getLevel());
            this.count = reward.getCount();
            this.maxCount = row.getInt("max");
            this.originalPrice = row.getInt("original");
            this.price = row.getInt("price");
            this.itemId = row.getInt("item_id");
            this.minLvl = row.getInt("min_lvl", -1);
            this.maxLvl = row.getInt("max_lvl", -1);
            this.specialItem = row.getInt("special_item");
            // The special whole-lot client displays and sends maxCount in units, including old XML.
            if (activityId == 9100008L && itemId == 8 && specialItem == 1 && gid == 67436554
                    && count == 2 && level == 0 && maxCount == 15 && price == 600 && originalPrice == 1200
                    && minLvl == 1 && maxLvl == 40) this.count = 1;
        }

        public long getActivityId() {
            return activityId;
        }

        public int getGid() {
            return gid;
        }

        public int getLevel() {
            return level;
        }

        public int getCount() {
            return count;
        }

        public int getExpireTime() {
            return expireTime;
        }

        public int getMaxCount() {
            return maxCount;
        }

        public int getOriginalPrice() {
            return originalPrice;
        }

        public int getPrice() {
            return price;
        }

        public int getItemId() {
            return itemId;
        }

        public int getMinLvl() {
            return minLvl;
        }

        public int getMaxLvl() {
            return maxLvl;
        }
        
        public int getSpecialItem(){
            return specialItem;
        }

    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserHotSaleInfo itemInfo) {
        storageManager.create(itemInfo);
    }

    public void update(UserHotSaleInfo itemInfo) {
        storageManager.update(itemInfo);
    }

    public void delete(UserHotSaleInfo itemInfo) {
        storageManager.delete(itemInfo);
    }

    public UserHotSaleInfo getHotSaleItem(long userId, long activityId, int itemId) {
        List<UserHotSaleInfo> items = storageManager.query(UserHotSaleInfo.class, userId);
        for (UserHotSaleInfo item : items) {
            if (item.getActivityId() == activityId && item.getItemId() == itemId) {
                return item;
            }
        }
        return null;
    }

    public int getHotSaleBoughtCount(UserInfo user, long activityId, int itemId) {
        return GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForInt(
                "SELECT COALESCE(MAX(bought_count),0) FROM user_hotsale WHERE user_id=? AND activity_id=? AND item_id=?",
                new Object[]{user.getId(),activityId,itemId});
    }

    private boolean active(HotSaleConf conf) {
        if (conf == null || conf.price <= 0 || conf.count <= 0 || conf.expireTime <= Time.nowInt()) return false;
        ActivityBaseConf act = activityConfs.get(conf.activityId);
        return act != null && act.isEnable() && act.isVisible() && act.isValid()
                && act.getStatus() == com.camelgames.doomsdayserver.GameEnums.ActivityStatus.Valid
                && act.getEndTime() == conf.expireTime;
    }

    public void buyHotSaleItem(UserInfo user, long activityId, int itemId, int buyCount) {
        if (buyCount <= 0 || buyCount > 10000) {
            throw RPCExceptions.unknow();
        }
        HotSaleConf conf = getConf(activityId, itemId);
        Assertion.isTrue(active(conf), RPCErrorType.ErrorDataError, "Sale expired");
        if (buyCount > user.getMojoAndFreeMojo() / (conf.getPrice())) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if(conf.getSpecialItem() == 1){
            Assertion.isTrue(buyCount == conf.getMaxCount(), RPCErrorType.ErrorDataError, "user %d confid %d special Item max buy cont %d ,try to buy %d",user.getId(), conf.getGid(),conf.getCount(), buyCount);
        }
        org.springframework.jdbc.core.JdbcTemplate jdbc =
                com.camelgames.doomsdayserver.gameplay13885.OpeningEventLedger.transaction(user.getId());
        jdbc.update("INSERT INTO user_hotsale(user_id,activity_id,item_id,gid,level,count,special,bought_count)"
                + " VALUES(?,?,?,?,?,?,?,0) ON DUPLICATE KEY UPDATE id=id",
                new Object[]{user.getId(),activityId,itemId,conf.gid,conf.level,conf.count,conf.specialItem});
        Assertion.isTrue(active(conf) && conf == getConf(activityId,itemId), RPCErrorType.ErrorDataError, "Sale changed");
        int reserved = jdbc.update("UPDATE user_hotsale SET bought_count=bought_count+?"
                + " WHERE user_id=? AND activity_id=? AND item_id=? AND gid=? AND level=? AND bought_count<=?",
                new Object[]{buyCount,user.getId(),activityId,itemId,conf.gid,conf.level,conf.maxCount-buyCount});
        Assertion.isTrue(reserved == 1 && active(conf), RPCErrorType.ErrorDataError, "Purchase limit");
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), Math.multiplyExact(conf.price, buyCount));
        RewardService.getInstance().giveReward(user, conf.gid, Math.multiplyExact(conf.count, buyCount), conf.level);
    }

    public List<ViewHotSaleItem> getUserHotSaleItemViewList(UserInfo user) {
        List<ViewHotSaleItem> ret = new ArrayList<ViewHotSaleItem>();
        for (HotSaleConf conf : itemList) {
            if (active(conf)) {
                ViewHotSaleItem viewItem = new ViewHotSaleItem();
                viewItem.activityId = conf.activityId;
                viewItem.boughtCount = this.getHotSaleBoughtCount(user, conf.getActivityId(), conf.getItemId());
                viewItem.count = conf.getCount();
                viewItem.gid = conf.getGid();
                viewItem.leftTime = conf.getExpireTime() - Time.nowInt();
                viewItem.level = conf.getLevel();
                viewItem.maxCount = conf.maxCount;
                viewItem.originalPrice = conf.originalPrice;
                viewItem.price = conf.price;
                viewItem.itemId = conf.itemId;
                viewItem.minLvl = conf.getMinLvl();
                viewItem.maxLvl = conf.getMaxLvl();
                viewItem.specialItem = conf.getSpecialItem();
                ret.add(viewItem);
            }
        }
        return ret;
    }

    public boolean hasHotSale() {
        for (ActivityBaseConf conf : activityConfs.values()) {
            if (conf.isValid()) {
                return true;
            }
        }
        return false;
    }

//    @Override
//    public int getRemindActivityFlag(RemindTextConf remindTextConf) {
//        boolean hasStart = false;
//        boolean hasEnd = false;
//        int now = Time.nowInt();
//        if (this.getType().id() == remindTextConf.getActivityType()) {
//            for (ActivityBaseConf conf : activityConfs.values()) {
//                if (conf.isValid()) {
//                    if (now <= conf.getBeginTime() + remindTextConf.getStartMinute()) {
//                        hasStart = true;
//                    }
//                    if (conf.getEndTime() - remindTextConf.getEndMinute() <= now) {
//                        hasEnd = true;
//                    }
//                }
//            }
//        }
//        if (hasStart && hasEnd) {
//            return 3;
//        }
//        if (hasEnd) {
//            return 2;
//        }
//        if (hasStart) {
//            return 1;
//        }
//        return 0;
//    }

}
