package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;

import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserConsumeActivityInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardLottoRandomPool;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.configs.Sheet;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCConsumeActivityBuy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetConsumeActivityData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityManager;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

//这个活动来自wao，从来没有在aoz使用过，活动道具相关处理存在隐患
@Deprecated
public class ConsumeActivityManager extends ActivityManager implements ActivityItemInterface {
    public static ConsumeActivityManager instance;
    private boolean changed = false;
    MojoConsumeConf conf;
    ActivityBaseConf currentActivityConf = null;
    private List<Integer> expiredItems = new ArrayList<Integer>();

    public static class ChestConf {
        public int count;
        public List<Reward> rewards;
    }

    public static class ViewConsumeActivityChest extends MessageBase {
        @MessageField(name = "c")
        public int count;
        @MessageField(name = "rew")
        public List<Reward> rewards;
        @MessageField(name = "o")
        public int opened;
    }

    public static class MojoConsumeConf {
        Reward item;
        List<ChestConf> chests = new ArrayList<ChestConf>();
        int mojo;
        RewardLottoRandomPool lotteryRewardPool;
        int stringId;
        String pic;
        String effect;
    }

    GameStorageManager storageManager;
    int lastSyncTime = Time.nowInt();

    public ConsumeActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.Consume;
    }

    @Override
    public void checkStatus() {
        if (changed) {
            updateConf();
        }
    }

    private void updateConf() {
        MojoConsumeConf newConf = null;
        ActivityBaseConf newActivityConf = null;
        for (ActivityBaseConf activityConf : ActivityConfManager.instance.getActivityConfMap().values()) {
            if (activityConf.getType() != this.getType()) {
                continue;
            }
            checkExpiredItem(activityConf);
            if (newActivityConf == null || activityConf.isValid()) {
                newActivityConf = activityConf;
            }
        }
        if (newActivityConf != null) {
            newConf = parseMojoConsumeConf(newActivityConf);
        }

        ActivityBaseConf oldActivityConf = this.currentActivityConf;
        this.currentActivityConf = newActivityConf;
        this.conf = newConf;
        syncView(oldActivityConf, newActivityConf);
        changed = false;
    }

    private MojoConsumeConf parseMojoConsumeConf(ActivityBaseConf newActivityConf) {
        MojoConsumeConf newConf = null;
        Element root = newActivityConf.getXml().getRootElement().element("draw");
        Sheet sheet = null;
        try {
            sheet = Sheet.create(root);
        } catch (Exception e) {
            if (root == null) {
                LoggerService.error("rootXml is null", e);
            } else {
                LoggerService.error(root.asXML(), e);
            }
        }

        if (sheet.getRows().size() > 0) {
            Row row = sheet.getRows().get(0);
            // Item Sub Reward Action
            newConf = new MojoConsumeConf();
            newConf.item = RewardUtil.from(row.getString("Item")).get(0);
            newConf.stringId = row.getInt("StringId");
            newConf.mojo = row.getInt("Sub");
            newConf.lotteryRewardPool = new RewardLottoRandomPool(true);
            newConf.lotteryRewardPool.setRewardProbability(row.getString("Reward"), "1,10000");
            newConf.chests = new ArrayList<ChestConf>();
            newConf.pic = row.getString("pic");
            newConf.effect = row.getString("effect");
            Element chestRoot = newActivityConf.getXml().getRootElement().element("boxes");
            try {
                sheet = Sheet.create(chestRoot);
            } catch (Exception e) {
                LoggerService.error(root.asXML(), e);
            }

            for (Row chestRow : sheet.getRows()) {
                ChestConf chestConf = new ChestConf();
                chestConf.count = chestRow.getInt("count");
                chestConf.rewards = RewardUtil.from(chestRow.getString("rewardbox").replace(";", ","));
                newConf.chests.add(chestConf);
            }
        }
        return newConf;

    }

    private void checkExpiredItem(ActivityBaseConf activityConf) {
        MojoConsumeConf conf = parseMojoConsumeConf(activityConf);
        if (conf != null) {
            int activityItem = conf.item.getId();
            if (!activityConf.isFinished()) {
                if (this.expiredItems.contains(activityItem)) {
                    this.expiredItems.remove(new Integer(activityItem));
                }
            } else {
                if (!this.expiredItems.contains(activityItem)) {
                    this.expiredItems.add(activityItem);
                }
            }
        }
    }

    private void syncView(ActivityBaseConf oldConf, ActivityBaseConf newConf) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);

            if (newConf != null && newConf.isVisible()) {
                if (wu == null) {
                    continue;
                }
                ActivityExhibitionItem item = newConf.toExhibitonItem(wu.getLanguage());
                if (item != null) {
                    if (oldConf != null && newConf.getId().equals(oldConf.getId())) {
                        CommonResponse.addUpdateView(userId, item);
                    } else {
                        CommonResponse.addCreateView(userId, item);
                        if (oldConf != null) {
                            CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, oldConf.getId());
                        }
                    }
                }
            } else {
                if (oldConf != null) {
                    CommonResponse.addDeleteView(userId, ActivityExhibitionItem.class, oldConf.getId());
                }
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


    public void create(UserConsumeActivityInfo itemInfo) {
        storageManager.create(itemInfo);
    }

    public void update(UserConsumeActivityInfo itemInfo) {
        storageManager.update(itemInfo);
    }

    public void delete(UserConsumeActivityInfo itemInfo) {
        storageManager.delete(itemInfo);
    }

    public UserConsumeActivityInfo getUserConsumeActivityInfo(long userId, long activityId) {
        List<UserConsumeActivityInfo> activityInfoList = storageManager.query(UserConsumeActivityInfo.class, userId);
        for (UserConsumeActivityInfo activityInfo : activityInfoList) {
            if (activityInfo.getActivityId() == activityId) {
                return activityInfo;
            }
        }
        return null;
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        List<ActivityExhibitionItem> retList = new ArrayList<ActivityExhibitionItem>();
        if (currentActivityConf != null && currentActivityConf.isValid() && currentActivityConf.isVisible()) {
            ActivityExhibitionItem item = currentActivityConf.toExhibitonItem(language);
            if (item != null) {
                retList.add(item);
            }
        }
        return retList;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public RPCGetConsumeActivityData.Response getUserData(UserInfo userInfo) {
        RPCGetConsumeActivityData.Response response = new RPCGetConsumeActivityData.Response();

        if (currentActivityConf == null || !currentActivityConf.isValid()) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        UserConsumeActivityInfo activityInfo = getUserConsumeActivityInfo(userInfo.getId(), currentActivityConf.getId());

        int consumedItemCount = 0;
        List<Integer> openedChestIndexList = null;
        if (activityInfo != null) {
            consumedItemCount = activityInfo.getBoughtCount();
            openedChestIndexList = activityInfo.getOpenedChestIndexes();
        }

        response.activityId = currentActivityConf.getId();
        response.consumedItemCount = consumedItemCount;
        response.consumeItem = conf.item;
        response.mojoPrice = conf.mojo;
        response.pic = conf.pic;
        response.effect = conf.effect;
        response.stringId = conf.stringId;
        int index = 0;
        for (ChestConf chestConf : conf.chests) {
            ViewConsumeActivityChest chest = new ViewConsumeActivityChest();
            chest.count = chestConf.count;
            chest.rewards = chestConf.rewards;
            if (openedChestIndexList == null || !openedChestIndexList.contains(index)) {
                chest.opened = 0;
            } else {
                chest.opened = 1;
            }
            response.chests.add(chest);
            index++;
        }
        return response;
    }

    public void openChest(UserInfo user, int index) {
        if (conf == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        UserConsumeActivityInfo activityInfo = getUserConsumeActivityInfo(user.getId(), this.currentActivityConf.getId());
        if (activityInfo == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        if (index > conf.chests.size() - 1) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        int boughtCount = activityInfo.getBoughtCount();
        if (activityInfo.getOpenedChestIndexes().contains(index)) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        ChestConf chestConf = conf.chests.get(index);
        if (chestConf.count > boughtCount) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        activityInfo.addOpenedChestIndex(index);
        this.update(activityInfo);
        RewardService.getInstance().giveRewards(user, chestConf.rewards);
    }

    public RPCConsumeActivityBuy.Response buy(UserInfo user, long activityId, int buyCount, boolean useMojo) {
        Assertion.isFalse(currentActivityConf == null || currentActivityConf.getId() != activityId, RPCErrorType.ErrorDataError, "consume error act id %d %d", user.getId(), activityId);
        Assertion.isFalse(buyCount != 1 && buyCount != 10, RPCErrorType.ErrorDataError, "consume error buy count {} {}", user.getId(), buyCount);
        UserConsumeActivityInfo activityInfo = getUserConsumeActivityInfo(user.getId(), activityId);
        if (activityInfo == null) {
            activityInfo = new UserConsumeActivityInfo();
            activityInfo.setUserId(user.getId());
            activityInfo.setActivityId(activityId);
            activityInfo.setBoughtCount(0);
            create(activityInfo);
        }
        List<Reward> totalRewards = new ArrayList<Reward>();
        RPCConsumeActivityBuy.Response response = new RPCConsumeActivityBuy.Response();
        for (int i = 0; i < buyCount; i++) {
            int gid = conf.item.getId();
            int level = conf.item.getLevel();
            int count = conf.item.getCount();
            ItemInfo item = ItemService.instance.getItem(user.getId(), gid, level);
            if (item == null || item.getCount() < count) {
                if (useMojo) {
                    RewardService.getInstance().pay(user, GlobalType.mojo.id(), conf.mojo);
                } else {
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
            } else {
                RewardService.getInstance().pay(user, conf.item);
            }

            List<Reward> rewards = conf.lotteryRewardPool.getRandomReward();
            RewardService.getInstance().giveRewards(user, rewards);
            totalRewards = RewardUtil.combine(totalRewards, rewards);
            activityInfo.setBoughtCount(activityInfo.getBoughtCount() + 1);
        }
        update(activityInfo);
        response.count = activityInfo.getBoughtCount();
        response.rewards = totalRewards;
        return response;
    }

    public boolean isExpiredTime(int itemGid) {
        return this.expiredItems.contains(itemGid);
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (this.expiredItems.contains(gid)) {
            return ViewItemExtra.of(ItemViewType.consume);
        }
        return ViewItemExtra.of(ItemViewType.unknownItem);
    }
}
