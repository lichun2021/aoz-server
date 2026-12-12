package com.camelgames.doomsdayserver.service;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleCostItem;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.ItemConf.ItemLevelConf;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Lists;

public class AlliBattleItemService {

    public static AlliBattleItemService instance;

    protected GameStorageManager storageManager;

    public AlliBattleItemService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public AlliBattleCostItem addCostItemLog(UserInfo user, List<Reward> cost, String requestName) {
        AlliBattleCostItem item = null;
        if (cost.size() > 0) {

            item = new AlliBattleCostItem();
            item.setUserId(user.getId());
            item.setCost(cost);
            item.setRequestName(requestName);

            this.storageManager.create(item);
            LoggerService.debug("{} {}  , request:{} id:{} user:{} items:{}", AlliBattleCostItem.class.getSimpleName(), item.getStatus().name(), item.getRequestName(), item.getId(), item.getUserId(),
                    RewardUtil.to(item.getCost()));
        }
        return item;
    }

    public void update(AlliBattleCostItem item) {
        this.storageManager.update(item);
        LoggerService.debug("{} {}  , request:{} id:{} user:{} items:{}", AlliBattleCostItem.class.getSimpleName(), item.getStatus().name(), item.getRequestName(), item.getId(), item.getUserId(),
                RewardUtil.to(item.getCost()));
    }

    public List<Reward> getCostItem(UserInfo user, boolean useMojo, int gid, int level, int count) {
        if (count < 0)
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        if (useMojo) {
            int itemMojo = ItemConfManager.getInstance().getItemConf(gid).getLevelConf(level).getMojo();
            if (count > user.getMojoAndFreeMojo() / itemMojo) {
                throw RPCExceptions.error(RPCErrorType.ErrorDataError);
            }
        } else {
            ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), gid, level);
            if (itemInfo == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorItemNotExists);
            }
            Assertion.isTrue(itemInfo.getCount() > 0, RPCErrorType.ErrorDataError, "Item :[%d] left num %d must greater than 0", itemInfo.getGid(), itemInfo.getCount());
            Assertion.isTrue(itemInfo.getCount() - count >= 0, RPCErrorType.ErrorDataError, "Item :[%d, %d, %d]  num not enough %d", itemInfo.getGid(), itemInfo.getLevel(), itemInfo.getCount(),
                    count);

            ItemLevelConf conf = ItemConfManager.getInstance().getItemLevelConf(itemInfo.getGid(), itemInfo.getLevel());
            Assertion.notNull(conf, "ItemLevelConf Gid : %d     Level: %d not exist", RPCErrorType.ErrorDataError, itemInfo.getGid(), itemInfo.getLevel());
        }

        List<Reward> cost = Lists.newArrayList();
        if (useMojo) {
            int mojo = ItemConfManager.getInstance().getItemConf(gid).getLevelConf(level).getMojo() * count;
            cost.add(new Reward(GlobalType.freeMojo.id(), 0, mojo));
        } else {
            cost.add(new Reward(gid, level, count));
        }
        return cost;
    }

}
