package com.camelgames.doomsdayserver.rpc.impl;

import java.util.HashMap;

import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserVip;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.WeekCardShopConf;
import com.camelgames.doomsdayserver.configs.WeekCardVipConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCDoWeekCardShopOp;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCTakeWeekCardDailyReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWeekCardShopItem;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserVipService;
import com.camelgames.doomsdayserver.service.WeekCardVipService;
import com.camelgames.tools.Time;

@RPCAnnotation
public class WeekCardVipHandler {
    /* TODO:周卡商店暂不移植，暂无weekcard_shop.xml配置
    @RPCMethodAnnotation
    public RPCDoWeekCardShopOp.Response doWeekCardShopOp(RequestContext context, RPCDoWeekCardShopOp.Request request) {
        UserInfo user = context.getUser();
        UserVip vip = UserVipService.instance.find(user.getId());
        long now = Time.nowLong();
        if (vip.getWeekCardShopRefreshTime() == 0 || !Time.isSameWeek(now, vip.getWeekCardShopRefreshTime())) {
            vip.setWeekCardShopRefreshTime(now);
            vip.setWeekCardShopBuyMap(new HashMap<Integer, Integer>());
            UserVipService.instance.update(vip);
            UserVipService.instance.refreshWeekCardShop(user.getId(),now);
        }
        int weekCardVipLvl = WeekCardVipService.instance.getWeekCardVipLevel(user.getId());
        if (request.opType == 1) {
            WeekCardShopConf conf = ConfigManager.getInstance().getWeekCardShopConfMap().get(request.buyId);
            Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d buy weekcard shop item %d not exists", user.getId(), request.buyId);
            Assertion.isTrue(conf.getLvl() <= weekCardVipLvl, RPCErrorType.ErrorDataError, "user %d buy weekcard shop item %d lvl not match", user.getId(), request.buyId);
            int buyCnt = request.buyCount;
            int maxCnt = request.buyCount;
            if (vip.getWeekCardShopBuyMap().containsKey(conf.getId())) {
                maxCnt += vip.getWeekCardShopBuyMap().get(conf.getId());
            }
            Assertion.isTrue(maxCnt <= conf.getMaxCnt(), RPCErrorType.ErrorDataError, "user %d buy item %d max", user.getId(), request.buyId);
            RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), buyCnt * conf.getNewPrice());
            RewardService.getInstance().giveReward(user, conf.getItem().getId(), conf.getItem().getCount() * buyCnt, conf.getItem().getLevel());
            vip.getWeekCardShopBuyMap().put(conf.getId(), maxCnt);
            UserVipService.instance.update(vip);
        }
        RPCDoWeekCardShopOp.Response resp = new RPCDoWeekCardShopOp.Response();
        for (WeekCardShopConf conf : ConfigManager.getInstance().getWeekCardShopConfMap().values()) {
            ViewWeekCardShopItem view = new ViewWeekCardShopItem();
            view.itemId = conf.getId();
            view.level = conf.getLvl();
            view.item = conf.getItem();
            view.oldPrice = conf.getOldPrice();
            view.newPrice = conf.getNewPrice();
            view.curCount = Math.min(conf.getMaxCnt(), vip.getWeekCardShopBuyMap().containsKey(conf.getId()) ? vip.getWeekCardShopBuyMap().get(conf.getId()) : 0);
            view.maxCount = conf.getMaxCnt();
            resp.items.add(view);
        }
        resp.timeleft = (int) ((Time.startOfWeek(vip.getWeekCardShopRefreshTime()) + Time.Week - now) / Time.Second);
        return resp;
    }
    */
    @RPCMethodAnnotation
    public RPCTakeWeekCardDailyReward.Response takeWeekCardDailyReward(RequestContext context, RPCTakeWeekCardDailyReward.Request request) {
        UserInfo user = context.getUser();

        int weekCardVipLvl = WeekCardVipService.instance.getWeekCardVipLevel(user.getId());
        WeekCardVipConf conf = ConfigManager.getInstance().getWeekCardVipConfMap().get(weekCardVipLvl);
        Assertion.isTrue(conf != null  && conf.getDailyRewards().size() > 0, RPCErrorType.ErrorDataError, "user %d weekcard vip level conf error", user.getId());
        UserVip vip = UserVipService.instance.find(user.getId());
        Assertion.isTrue(vip.getWeekCardDailyNextRewardTime() <= Time.nowLong(), RPCErrorType.ErrorDataError, "user %d weekcard vip reward time error", user.getId());

        RewardService.getInstance().giveRewards(user, conf.getDailyRewards());
        
        WeekCardVipService.instance.refreshWeekCardDailyNextRewardTime(user.getId());
        WeekCardVipService.instance.updateWeekCardVip(user.getId());
        RPCTakeWeekCardDailyReward.Response resp = new RPCTakeWeekCardDailyReward.Response();
        resp.harvestData = conf.getDailyRewards();
        return resp;
    }

}

