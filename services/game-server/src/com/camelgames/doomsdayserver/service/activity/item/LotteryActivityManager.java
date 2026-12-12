package com.camelgames.doomsdayserver.service.activity.item;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.ItemViewType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.item.ItemActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.ItemLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.item.ItemLotteryActivityConf.ItemLottery;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ItemActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.LotteryActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.activity.ActivityItemInterface;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class LotteryActivityManager extends ItemActivityManager implements ActivityItemInterface {
    public static LotteryActivityManager instance;

    public LotteryActivityManager() {
        instance = this;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.itemLotto;
    }


    @Override
    public List<ActivityExhibitionItem> getValidActivityExhibitionItems(GameLanguage language) {
        return new ArrayList<ActivityExhibitionItem>();
    }

    public List<Reward> lottery(UserInfo user, int activityId, int id, int tcount) {

        ItemLotteryActivityConf conf = (ItemLotteryActivityConf) getConf(activityId);
        Assertion.isFalse(conf == null, RPCErrorType.ErrorDataError, "act :[%d] lottery activity is finished.", activityId);
        ItemLottery itemLottery = conf.getLottery(id);

        ItemInfo itemInfo = ItemService.instance.getItem(user.getId(), itemLottery.getSource().getId(), itemLottery.getSource().getLevel());
        if (itemInfo == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorItemNotExists);
        }
        Assertion.isTrue(itemInfo.getCount() > 0, RPCErrorType.ErrorDataError, "Item :[%d] left num %d must greater than 0", itemInfo.getGid(), itemInfo.getCount());
        Assertion.isTrue(itemInfo.getCount() - tcount >= 0, RPCErrorType.ErrorDataError, "Item :[%d, %d, %d]  num not enough %d", itemInfo.getGid(), itemInfo.getLevel(), itemInfo.getCount(), tcount);

        if (itemLottery.getKey() != null) {
            ItemInfo keyItme = ItemService.instance.getItem(user.getId(), itemLottery.getKey().getId(), itemLottery.getKey().getLevel());
            if (keyItme == null) {
                throw RPCExceptions.error(RPCErrorType.ErrorItemNotExists);
            }
            Assertion.isTrue(keyItme.getCount() > 0, RPCErrorType.ErrorDataError, "Item key:[%d] left num %d must greater than 0", keyItme.getGid(), keyItme.getCount());
            Assertion.isTrue(keyItme.getCount() - itemLottery.getKey().getCount() * tcount >= 0, RPCErrorType.ErrorDataError, "Item key:[%d, %d, %d]  num not enough %d", keyItme.getGid(), keyItme
                    .getLevel(), keyItme.getCount(), itemLottery.getKey().getCount() * tcount);
            RewardService.getInstance().pay(user, itemLottery.getKey().getId(), itemLottery.getKey().getCount() * tcount);
        }
        RewardService.getInstance().pay(user, itemLottery.getSource().getId(), itemLottery.getSource().getCount() * tcount);

        List<Reward> list = new ArrayList<Reward>();
        for (int i = 0; i < tcount; i++) {
            List<Reward> items = itemLottery.getRewards();
            list.addAll(items);
        }
        RewardService.getInstance().giveRewards(user, list);
        return Reward.getCombineRewards(list);
    }

    public boolean isExpiredTime(int itemGid) {
        boolean isExpiredTime = false;
        for (ItemActivityConf aconf : activityList) {
            ItemLotteryActivityConf conf = (ItemLotteryActivityConf) aconf;
            if (conf.isLotteryItem(itemGid)) {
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
        return new ItemLotteryActivityConf();
    }

    @Override
    protected ItemActivityMessage getNewConfMessage() {
        return new LotteryActivityMessage();
    }

    @Override
    public ViewItemExtra getActivityItemType(int gid) {
        if (!GlobalType.isActivityItem(gid)) {
            return ViewItemExtra.of(GameEnums.ItemViewType.None);
        }
        ItemActivityConf curConf = getCurrentActivity();
        if(curConf != null){
            ItemLotteryActivityConf conf = (ItemLotteryActivityConf) curConf;
            if(conf.isLotteryItem(gid)){
                return ViewItemExtra.of(ItemViewType.lottery,conf.getId(),conf.getBase().getEndTime());
            }
        }
        for (ItemActivityConf vconf : activityList) {
            ItemLotteryActivityConf conf = (ItemLotteryActivityConf) vconf;
            if (conf.isLotteryItem(gid)) {
                return ViewItemExtra.of(ItemViewType.lottery);
            }
        }
        return ViewItemExtra.of(ItemViewType.unknownItem);
    }
    
}
