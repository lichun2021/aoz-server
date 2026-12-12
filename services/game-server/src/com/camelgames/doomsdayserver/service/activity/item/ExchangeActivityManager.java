package com.camelgames.doomsdayserver.service.activity.item;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.item.ItemActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.ItemExchangeActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.ItemExchangeActivityConf.Exchange;
import com.camelgames.doomsdayserver.bean.activity.user.UserExchangeItemActivity;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ExchangeActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ItemActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCActivityExchange;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.ActivityTipService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.PaymentService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class ExchangeActivityManager extends ItemActivityManager  implements ActivityItemInterface{
    public static ExchangeActivityManager instance;

    public ExchangeActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.itemExchange;
    }


    public RPCActivityExchange.Response exchange(UserInfo user, int activityId, int exchangeId, int count) {
        RPCActivityExchange.Response response = new RPCActivityExchange.Response();
        ItemExchangeActivityConf conf = (ItemExchangeActivityConf) getConf(activityId);
        Assertion.isFalse(conf == null, RPCErrorType.ErrorItemNotExists, "exchange activity :[%d] activity is finished.", activityId);
        Exchange exchange = conf.getExchange(exchangeId);
        Assertion.isFalse(exchange == null, RPCErrorType.ErrorItemNotExists, "exchange activity :[%d] [%d] exchange id is not exist.", activityId, exchangeId);
        List<Reward> items = exchange.getExchangeTargets();
        if (exchange.buyLimit > 0) {
            UserExchangeItemActivity exchangeActivity = ActivityService.instance.getUserActivityByActivityId(UserExchangeItemActivity.class, user.getId(), activityId);
            if (exchangeActivity == null) {
                exchangeActivity = new UserExchangeItemActivity();
                exchangeActivity.setActivityId(activityId);
                exchangeActivity.setEnterTime(Time.nowLong());
                exchangeActivity.setUserId(user.getId());
                ActivityService.instance.createUserActivity(exchangeActivity);
            }
            Assertion.isTrue(exchangeActivity.getExchangeCount(exchangeId) + count <= exchange.buyLimit, RPCErrorType.ErrorActExchangeOutLimit, "exchange activity :[%d] [%d] exchange count is out limit.",
                    activityId, exchangeId, (exchangeActivity.getExchangeCount(exchangeId) + count));
            exchangeActivity.addExchangeCount(exchangeId, count);
            ActivityService.instance.update(exchangeActivity);
            response.count =exchangeActivity.getExchangeCount(exchangeId);
        }
        for (Reward reward : items) {
            if (GlobalType.mojo.getId() != reward.getId() && GlobalType.freeMojo.getId() != reward.getId()) {
                ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), reward.getId(), reward.getLevel());
                if (itemInfo == null) {
                    throw RPCExceptions.error(RPCErrorType.ErrorItemNotExists);
                }
                Assertion.isTrue(itemInfo.getCount() > 0, RPCErrorType.ErrorItemNotExists, "Item :[%d] left num %d must greater than 0", itemInfo.getGid(), reward.getCount());
                Assertion.isTrue(itemInfo.getCount() - (reward.getCount() * count) >= 0, RPCErrorType.ErrorItemNotExists, "Item :[%d, %d, %d]  num not enough %d", itemInfo.getGid(), itemInfo
                        .getLevel(), itemInfo.getCount(), reward.getCount());
            }
            RewardService.getInstance().pay(user, reward.getId(), reward.getCount() * count, reward.getLevel());
        }
        RewardService.getInstance().giveReward(user, exchange.product.getId(), exchange.product.getCount() * count, exchange.product.getLevel());
        RequestContext.addRewardLogExtData("city_level", String.valueOf(CityService.instance.getCityLevel(user.getId())));
        RequestContext.addRewardLogExtData("paid_amount", String.valueOf(PaymentService.instance.getPaidAmount(user.getId())));
        sendActivity(conf,user);
        response.rewards.add(new Reward(exchange.product.getId(), exchange.product.getLevel(), exchange.product.getCount() * count));
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }

    public List<Long> getActTips(long userId) {
        List<Long> result = new ArrayList<>();
        for (ItemActivityConf aconf : activityList) {
            ItemExchangeActivityConf conf = (ItemExchangeActivityConf) aconf;
            if (conf.getBase().isValid()) {
                List<Integer> actItemIds = conf.getAllActivityItemIds();
                for (int itemId : actItemIds) {
                    List<ItemInfo> items = ItemService.instance.getItems(userId, itemId);
                    if (!items.isEmpty()) {
                        result.add(conf.getBase().getId());
                        result.add(1L);
                        return result;
                    }
                }
            }
        }
        return result;
    }
    
    public boolean isExpiredTime(int itemGid) {
        boolean isExpiredTime = false;
        for (ItemActivityConf aconf : activityList) {
            ItemExchangeActivityConf conf = (ItemExchangeActivityConf) aconf;
            if (conf.isExchangeItme(itemGid)) {
                if (!conf.isFinished()) {
                    return false;
                } else {
                    isExpiredTime = true;
                }
            }
        }

        return isExpiredTime;
    }

    @Override
    protected ItemActivityConf createNewConf() {
        return new ItemExchangeActivityConf();
    }

    @Override
    protected void sendActRemove(long activityId) {
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            CommonResponse.addDeleteView(userId, ExchangeActivityMessage.class, activityId);
        }

    }

    @Override
    protected ItemActivityMessage getNewConfMessage() {
        return new ExchangeActivityMessage();
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        ItemActivityConf curConf = getCurrentActivity();
        if(curConf != null){
            ItemExchangeActivityConf conf = (ItemExchangeActivityConf) curConf;
            if(conf.isExchangeItme(gid)){
                return ViewItemExtra.of(ItemViewType.exchange,conf.getId(),conf.getBase().getEndTime());
            }
        }
        for (ItemActivityConf aconf : activityList) {
            ItemExchangeActivityConf conf = (ItemExchangeActivityConf) aconf;
            if (conf.isExchangeItme(gid)) {
                return ViewItemExtra.of(ItemViewType.exchange);
            }
        }

        return ViewItemExtra.of(ItemViewType.unknownItem);
    }

    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    @Override
    protected void syncDeleteActivityExhibition(ItemActivityConf conf) {
        this.sendActRemove(conf.getId());
    }

    @Override
    protected void syncUpdateActivityExhibition(ItemActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        this.sendActivity(conf);
    }

    @Override
    protected void syncCreateActivityExhibition(ItemActivityConf conf) {
        if (!conf.getBase().isVisible()) {
            return;
        }
        this.sendActivity(conf);
    }

}
